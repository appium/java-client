/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.appium.java_client.pagefactory;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.annotations.Internal;
import io.appium.java_client.contexts.HasBrowserCheck;
import io.appium.java_client.internal.pagefactory.AppiumElementLocatorFactory;
import io.appium.java_client.internal.pagefactory.DefaultElementByBuilder;
import io.appium.java_client.internal.pagefactory.ElementInterceptor;
import io.appium.java_client.internal.pagefactory.ElementListInterceptor;
import io.appium.java_client.internal.pagefactory.OverrideWidgetReader;
import io.appium.java_client.internal.pagefactory.WidgetByBuilder;
import io.appium.java_client.internal.pagefactory.WidgetConstructorUtil;
import io.appium.java_client.internal.pagefactory.WidgetInterceptor;
import io.appium.java_client.internal.pagefactory.WidgetListInterceptor;
import io.appium.java_client.internal.pagefactory.bys.ContentMappedBy;
import io.appium.java_client.internal.pagefactory.bys.ContentType;
import io.appium.java_client.internal.pagefactory.locator.CacheableLocator;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.support.pagefactory.ByAll;
import io.appium.java_client.support.pagefactory.ByChained;
import io.appium.java_client.support.pagefactory.DefaultFieldDecorator;
import io.appium.java_client.support.pagefactory.ElementLocator;
import io.appium.java_client.support.pagefactory.FieldDecorator;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.Annotation;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static io.appium.java_client.internal.pagefactory.utils.ProxyFactory.getEnhancedInterfaceProxy;
import static io.appium.java_client.internal.pagefactory.utils.ProxyFactory.getEnhancedProxy;
import static io.appium.java_client.internal.pagefactory.utils.WebDriverUnpackUtility.unpackObjectFromSearchContext;
import static java.time.Duration.ofSeconds;
import static java.util.Objects.requireNonNull;

/**
 * Default decorator for use with PageFactory. Will decorate 1) all of the
 * WebElement fields, 2) List of WebElement that have a locator annotation
 * (the ones of the driver are registered in {@link NativeLocators}) with a proxy that locates the
 * elements using the passed in ElementLocatorFactory, and 3) non-static, non-final,
 * uninitialized {@link By} / {@link AppiumBy} fields annotated with Appium or Selenium
 * locator annotations (pre-initialized {@link By} fields are preserved when initialized via
 * {@link PageFactory#initElements}). When a field is declared with a narrow {@link By} subtype
 * (such as {@link AppiumBy}) and the built locator cannot be coerced to that subtype,
 * a warning is logged and the field is left {@code null}.
 * Please pay attention: fields of {@link WebElement}, {@link AppiumWebElement},
 * {@link By}, or {@link AppiumBy} are supported by this decorator.
 */
public class AppiumFieldDecorator implements FieldDecorator {

    private static final Logger LOG = LoggerFactory.getLogger(AppiumFieldDecorator.class);
    // Distinct from NONE: the driver gave no registration at all
    private static final NativeLocators UNREGISTERED = NativeLocators.builder().build();

    private static final List<Class<? extends WebElement>> AVAILABLE_ELEMENT_CLASSES = List.of(
            WebElement.class,
            AppiumWebElement.class
    );
    /** The default timeout of waiting for an element presence. */
    public static final Duration DEFAULT_WAITING_TIMEOUT = ofSeconds(1);
    private static final ThreadLocal<LocatorGroupStrategy> CURRENT_DEFAULT_STRATEGY =
            ThreadLocal.withInitial(() -> LocatorGroupStrategy.CHAIN);
    // widgets decorate their fields again on every rebind, so each field is reported once
    private static final ClassValue<Set<String>> WARNED_FIELDS = new ClassValue<>() {
        @Override
        protected Set<String> computeValue(Class<?> type) {
            return ConcurrentHashMap.newKeySet();
        }
    };
    private final WeakReference<WebDriver> webDriverReference;
    private final ElementFieldDecorator defaultElementFieldDecorator;
    private final AppiumElementLocatorFactory widgetLocatorFactory;
    private final NativeLocators nativeLocators;
    // a custom page context that answers isBrowser itself; nested widgets keep its answer
    @Nullable
    private final SearchContext contentContext;
    private final Duration duration;
    private final LocatorGroupStrategy defaultLocatorGroupStrategy;

    /**
     * For the library internals only.
     *
     * @return the result
     */
    @Internal
    public static LocatorGroupStrategy currentDefaultStrategy() {
        return CURRENT_DEFAULT_STRATEGY.get();
    }

    /**
     * Creates field decorator based on {@link SearchContext} and timeout {@code duration}.
     *
     * @param context  is an instance of {@link SearchContext}
     *                 It may be the instance of {@link WebDriver} or {@link WebElement} or
     *                 {@link Widget} or some other user's extension/implementation.
     * @param duration is a desired duration of the waiting for an element presence.
     */
    public AppiumFieldDecorator(SearchContext context, Duration duration) {
        this(context, duration, LocatorGroupStrategy.CHAIN);
    }

    /**
     * Creates field decorator based on {@link SearchContext}, timeout {@code duration},
     * and a custom default {@link LocatorGroupStrategy}.
     *
     * <p>Precedence order: the group strategy annotation of the driver on a field &gt; on a widget, page
     * or declaring class (including superclasses, interfaces, and enclosing classes)
     * &gt; {@code defaultLocatorGroupStrategy}. The native locators are taken from the driver
     * if it implements {@link HasNativeLocators}.
     *
     * @param context                     is an instance of {@link SearchContext}
     * @param duration                    is a desired duration of the waiting for an element presence.
     * @param defaultLocatorGroupStrategy is the default strategy used when the group strategy annotation
     *                                    is not present.
     */
    public AppiumFieldDecorator(
            SearchContext context,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy
    ) {
        this(context, duration, defaultLocatorGroupStrategy, resolveNativeLocators(context));
    }

    /**
     * Creates field decorator based on {@link SearchContext}, timeout {@code duration},
     * a custom default {@link LocatorGroupStrategy} and explicit native locators. Use it
     * if the driver does not implement {@link HasNativeLocators}.
     *
     * @param context                     is an instance of {@link SearchContext}
     * @param duration                    is a desired duration of the waiting for an element presence.
     * @param defaultLocatorGroupStrategy is the default strategy used when the group strategy annotation
     *                                    is not present.
     * @param nativeLocators              is the page-factory registration of the driver.
     */
    public AppiumFieldDecorator(
            SearchContext context,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy,
            NativeLocators nativeLocators
    ) {
        this.webDriverReference = requireWebDriverReference(context);
        this.nativeLocators = requireNonNull(nativeLocators, "Native locators must not be null");
        this.contentContext = contentContextOf(context);
        this.duration = duration;
        this.defaultLocatorGroupStrategy = requireNonNull(
                defaultLocatorGroupStrategy,
                "Default locator group strategy must not be null"
        );

        defaultElementFieldDecorator = new ElementFieldDecorator(
                new AppiumElementLocatorFactory(
                        context,
                        duration,
                        new DefaultElementByBuilder(nativeLocators, this.defaultLocatorGroupStrategy),
                        contentContext
                ),
                this.webDriverReference
        );
        widgetLocatorFactory = new AppiumElementLocatorFactory(
                context, duration, new WidgetByBuilder(nativeLocators, this.defaultLocatorGroupStrategy),
                contentContext
        );
    }

    /**
     * Creates field decorator based on {@link SearchContext} and the default timeout.
     *
     * @param context is an instance of {@link SearchContext}, for example {@link WebDriver},
     *                {@link WebElement} or {@link Widget}.
     */
    public AppiumFieldDecorator(SearchContext context) {
        this(context, DEFAULT_WAITING_TIMEOUT);
    }

    /**
     * Creates field decorator based on {@link SearchContext}, the default timeout,
     * and a custom default {@link LocatorGroupStrategy}.
     *
     * @param context                     is an instance of {@link SearchContext}
     * @param defaultLocatorGroupStrategy is the default strategy used when the group strategy annotation
     *                                    of the driver is not present.
     */
    public AppiumFieldDecorator(SearchContext context, LocatorGroupStrategy defaultLocatorGroupStrategy) {
        this(context, DEFAULT_WAITING_TIMEOUT, defaultLocatorGroupStrategy);
    }

    /**
     * Creates field decorator based on {@link SearchContext} and timeout {@code duration}.
     *
     * @param contextReference  reference to {@link SearchContext}
     *                          It may be the instance of {@link WebDriver} or {@link WebElement} or
     *                          {@link Widget} or some other user's extension/implementation.
     * @param duration is a desired duration of the waiting for an element presence.
     */
    @Internal
    public AppiumFieldDecorator(WeakReference<SearchContext> contextReference, Duration duration) {
        this(contextReference, duration, currentDefaultStrategy());
    }

    /**
     * For the library internals only.
     *
     * @param contextReference the value
     * @param duration the value
     * @param defaultLocatorGroupStrategy the value
     */
    @Internal
    public AppiumFieldDecorator(
            WeakReference<SearchContext> contextReference,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy
    ) {
        this(contextReference, duration, defaultLocatorGroupStrategy, null);
    }

    /**
     * For the library internals only.
     *
     * @param contextReference the value
     * @param duration the value
     * @param defaultLocatorGroupStrategy the value
     * @param explicitNativeLocators the value
     */
    @Internal
    public AppiumFieldDecorator(
            WeakReference<SearchContext> contextReference,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy,
            @Nullable NativeLocators explicitNativeLocators
    ) {
        this(contextReference, duration, defaultLocatorGroupStrategy, explicitNativeLocators, null);
    }

    /**
     * For the library internals only.
     *
     * @param contextReference the value
     * @param duration the value
     * @param defaultLocatorGroupStrategy the value
     * @param explicitNativeLocators the value
     * @param parentContentContext the content context of the enclosing page object
     */
    @Internal
    public AppiumFieldDecorator(
            WeakReference<SearchContext> contextReference,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy,
            @Nullable NativeLocators explicitNativeLocators,
            @Nullable SearchContext parentContentContext
    ) {
        var cr = contextReference.get();
        this.contentContext = parentContentContext != null ? parentContentContext : contentContextOf(cr);
        this.webDriverReference = requireWebDriverReference(cr);
        this.nativeLocators = explicitNativeLocators != null ? explicitNativeLocators : resolveNativeLocators(cr);
        this.duration = duration;
        this.defaultLocatorGroupStrategy = requireNonNull(
                defaultLocatorGroupStrategy,
                "Default locator group strategy must not be null"
        );

        defaultElementFieldDecorator = new ElementFieldDecorator(
                new AppiumElementLocatorFactory(
                        contextReference,
                        duration,
                        new DefaultElementByBuilder(nativeLocators, this.defaultLocatorGroupStrategy),
                        contentContext
                ),
                this.webDriverReference
        );
        widgetLocatorFactory = new AppiumElementLocatorFactory(
                contextReference,
                duration,
                new WidgetByBuilder(nativeLocators, this.defaultLocatorGroupStrategy),
                contentContext
        );
    }

    @Nullable
    private static SearchContext contentContextOf(@Nullable SearchContext context) {
        // drivers and elements are resolved per lookup
        return context instanceof HasBrowserCheck && !(context instanceof WebDriver) ? context : null;
    }

    private static NativeLocators resolveNativeLocators(@Nullable SearchContext searchContext) {
        return unpackObjectFromSearchContext(searchContext, HasNativeLocators.class)
                .map(HasNativeLocators::nativeLocators)
                .orElse(UNREGISTERED);
    }

    static Optional<Class<? extends Annotation>> nativeAnnotationOf(Field field) {
        return Arrays.stream(field.getAnnotations())
                .<Class<? extends Annotation>>map(Annotation::annotationType)
                .filter(x -> x.isAnnotationPresent(NativeLocator.class)
                        || x.isAnnotationPresent(NativeWidgetOverride.class))
                .findFirst();
    }

    private void warnIfNativeLocatorsAreIgnored(
            Field field, @Nullable Class<?> pageClass, @Nullable Class<?> widgetType) {
        var annotation = nativeAnnotationOf(field).orElse(null);
        Set<String> warned = WARNED_FIELDS.get(field.getDeclaringClass());
        if (annotation == null || warned.contains(field.getName())) {
            return;
        }
        if (nativeLocators == UNREGISTERED) {
            if (warned.add(field.getName())) {
                LOG.warn("The field '{}.{}' has @{}, but the driver does not provide native locators "
                                + "({}), so it is ignored. Use a driver class or pass {} to the {}.",
                        field.getDeclaringClass().getName(), field.getName(), annotation.getSimpleName(),
                        HasNativeLocators.class.getSimpleName(), NativeLocators.class.getSimpleName(),
                        AppiumFieldDecorator.class.getSimpleName());
            }
        } else if (hasNativeLocatorAnnotation(field) && !hasLocator(field, pageClass, widgetType)
                && warned.add(field.getName())) {
            LOG.warn("The field '{}.{}' has native locator annotations, but none applies here, so they are ignored. "
                            + "They may be meant for another driver, or for a custom context, which has to be passed "
                            + "to the {} instead of the driver.",
                    field.getDeclaringClass().getName(), field.getName(), AppiumFieldDecorator.class.getSimpleName());
        }
    }

    private static boolean hasNativeLocatorAnnotation(Field field) {
        return Arrays.stream(field.getAnnotations())
                .anyMatch(x -> x.annotationType().isAnnotationPresent(NativeLocator.class));
    }

    /** Whether the field, or its widget class, has a locator that applies here. */
    @SuppressWarnings("unchecked")
    private boolean hasLocator(Field field, @Nullable Class<?> pageClass, @Nullable Class<?> widgetType) {
        DefaultElementByBuilder builder = widgetType == null
                ? new DefaultElementByBuilder(nativeLocators, defaultLocatorGroupStrategy)
                : new WidgetByBuilder(nativeLocators, defaultLocatorGroupStrategy);
        builder.setAnnotated(field);
        builder.setDecorationContext(pageClass, widgetType == null || widgetType.isInterface()
                ? null : (Class<? extends Widget>) widgetType);
        return builder.buildNativeBy() != null || builder.buildDefaultBy() != null;
    }

    @NonNull
    private static WeakReference<WebDriver> requireWebDriverReference(SearchContext searchContext) {
        var wd = unpackObjectFromSearchContext(
                requireNonNull(searchContext, "The provided search context cannot be null"),
                WebDriver.class
        );
        return wd.map(WeakReference::new)
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format(
                                "No driver implementing %s interface could be extracted from the %s instance. "
                                        + "Is the provided search context valid?",
                                WebDriver.class.getName(), searchContext.getClass().getName()
                        )
                ));
    }

    private static final class ElementFieldDecorator extends DefaultFieldDecorator {
        private final AppiumElementLocatorFactory locatorFactory;
        private final WeakReference<WebDriver> webDriverReference;

        private ElementFieldDecorator(
                AppiumElementLocatorFactory factory,
                WeakReference<WebDriver> webDriverReference
        ) {
            super(factory);
            this.locatorFactory = factory;
            this.webDriverReference = webDriverReference;
        }

        private static List<Class<?>> resolveSingleFieldClasses(Field field, @Nullable Class<?> pageClass) {
            return resolveFieldClasses(field, pageClass);
        }

        private static List<Class<?>> resolveListClasses(Field field, @Nullable Class<?> pageClass) {
            return resolveListElementClasses(field, pageClass);
        }

        @Override
        protected WebElement proxyForLocator(ClassLoader ignored, ElementLocator locator) {
            return proxyForAnElement(locator, webDriverReference);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected List<WebElement> proxyForListLocator(ClassLoader ignored, ElementLocator locator) {
            return proxyForListLocator(locator, false);
        }

        @SuppressWarnings("unchecked")
        private List<WebElement> proxyForListLocator(ElementLocator locator, boolean adaptToAppiumElement) {
            ElementListInterceptor elementInterceptor = new ElementListInterceptor(locator, adaptToAppiumElement);
            return getEnhancedProxy(ArrayList.class, elementInterceptor);
        }

        @Override
        protected boolean isDecoratableList(Field field) {
            return resolveListClasses(field, PageFactory.getCurrentPageClass()).stream()
                    .anyMatch(AVAILABLE_ELEMENT_CLASSES::contains);
        }

        @Nullable
        private Object decorateElement(
                Field field,
                @Nullable Class<?> pageClass,
                List<Class<?>> fieldClasses,
                List<Class<?>> listElementClasses
        ) {
            boolean isElement = !List.class.isAssignableFrom(field.getType())
                    && (WebElement.class.isAssignableFrom(field.getType())
                            || fieldClasses.stream().anyMatch(AVAILABLE_ELEMENT_CLASSES::contains));
            boolean isList = !isElement
                    && listElementClasses.stream().anyMatch(AVAILABLE_ELEMENT_CLASSES::contains);
            if (!(isElement || isList)) {
                return null;
            }

            ElementLocator locator = locatorFactory.createLocator(field, pageClass, null);
            if (locator == null) {
                return null;
            }

            if (isElement) {
                return proxyForLocator(null, locator);
            }
            boolean adaptToAppiumElement = listElementClasses.stream()
                    .anyMatch(AppiumWebElement.class::isAssignableFrom);
            return proxyForListLocator(locator, adaptToAppiumElement);
        }
    }

    /**
     * For the library internals only.
     *
     * @param field the value
     * @return the result
     */
    @Nullable
    @Internal
    public static Class<? extends Widget> extractWidgetClass(Field field) {
        return extractWidgetClass(field, PageFactory.getCurrentPageClass());
    }

    /**
     * For the library internals only.
     *
     * @param field the value
     * @param pageClass the value
     * @return the result
     */
    @Nullable
    @Internal
    public static Class<? extends Widget> extractWidgetClass(Field field, @Nullable Class<?> pageClass) {
        return resolveWidgetClass(
                field,
                ElementFieldDecorator.resolveSingleFieldClasses(field, pageClass),
                ElementFieldDecorator.resolveListClasses(field, pageClass)
        );
    }

    @Nullable
    @SuppressWarnings("unchecked")
    private static Class<? extends Widget> resolveWidgetClass(
            Field field,
            List<Class<?>> fieldClasses,
            List<Class<?>> listElementClasses
    ) {
        List<Class<?>> candidates = List.class.isAssignableFrom(field.getType())
                ? listElementClasses
                : fieldClasses;
        for (Class<?> candidate : candidates) {
            if (Widget.class.isAssignableFrom(candidate)) {
                return (Class<? extends Widget>) candidate;
            }
        }
        return null;
    }

    /**
     * Widget class for a field, including an {@code @OverrideWidget} interface.
     *
     * @param field the page object field
     * @return the widget class or interface, or null
     */
    @Nullable
    @Internal
    public static Class<?> declaredWidgetType(Field field) {
        Class<?> pageClass = PageFactory.getCurrentPageClass();
        return declaredWidgetType(
                field,
                ElementFieldDecorator.resolveSingleFieldClasses(field, pageClass),
                ElementFieldDecorator.resolveListClasses(field, pageClass)
        );
    }

    @Nullable
    private static Class<?> declaredWidgetType(
            Field field,
            List<Class<?>> fieldClasses,
            List<Class<?>> listElementClasses
    ) {
        Class<? extends Widget> widgetClass = resolveWidgetClass(field, fieldClasses, listElementClasses);
        if (widgetClass != null) {
            return widgetClass;
        }
        List<Class<?>> candidates = List.class.isAssignableFrom(field.getType())
                ? listElementClasses
                : fieldClasses;
        for (Class<?> candidate : candidates) {
            if (isOverriddenWidgetInterface(candidate, field)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Decorated page object {@code field}.
     *
     * @param ignored class loader is ignored by current implementation
     * @param field   is {@link Field} of page object which is supposed to be decorated.
     * @return a field value or null.
     */
    public Object decorate(ClassLoader ignored, Field field) {
        LocatorGroupStrategy previous = CURRENT_DEFAULT_STRATEGY.get();
        CURRENT_DEFAULT_STRATEGY.set(defaultLocatorGroupStrategy);
        try {
            Class<?> pageClass = PageFactory.getCurrentPageClass();
            List<Class<?>> fieldClasses = ElementFieldDecorator.resolveSingleFieldClasses(field, pageClass);
            List<Class<?>> listElementClasses = ElementFieldDecorator.resolveListClasses(field, pageClass);
            Class<?> widgetClass = declaredWidgetType(field, fieldClasses, listElementClasses);
            warnIfNativeLocatorsAreIgnored(field, pageClass, widgetClass);
            Object result = decorateWidget(field, widgetClass, pageClass);
            if (result == null) {
                result = decorateBy(field, pageClass);
            }
            return result == null
                    ? defaultElementFieldDecorator.decorateElement(field, pageClass, fieldClasses, listElementClasses)
                    : result;
        } finally {
            if (previous == LocatorGroupStrategy.CHAIN) {
                CURRENT_DEFAULT_STRATEGY.remove();
            } else {
                CURRENT_DEFAULT_STRATEGY.set(previous);
            }
        }
    }

    @Nullable
    private Object decorateBy(Field field, @Nullable Class<?> pageClass) {
        Class<?> type = field.getType();
        int modifiers = field.getModifiers();
        if (!By.class.isAssignableFrom(type)
                || Modifier.isStatic(modifiers)
                || Modifier.isFinal(modifiers)
                || PageFactory.isCurrentPageFieldInitialized(field)) {
            return null;
        }

        DefaultElementByBuilder builder = new DefaultElementByBuilder(
                nativeLocators, defaultLocatorGroupStrategy
        );
        builder.setAnnotated(field);
        builder.setDecorationContext(pageClass, null);
        builder.assertValidAnnotations();

        By nativeBy = builder.buildNativeBy();
        By defaultBy = builder.buildDefaultBy();
        if (nativeBy == null && defaultBy == null) {
            return null;
        }
        if (type.isAssignableFrom(ContentMappedBy.class)) {
            By mapped = builder.buildMappedBy(defaultBy, nativeBy);
            return contentContext == null ? mapped : ((ContentMappedBy) mapped).withContentContext(contentContext);
        }

        By result = coerceToType(type, nativeBy);
        if (result == null) {
            result = coerceToType(type, defaultBy);
        }
        if (result == null) {
            By built = nativeBy != null ? unwrapSingleBy(nativeBy) : unwrapSingleBy(defaultBy);
            LOG.warn(
                    "Cannot decorate field '{}.{}' of narrow type {}: built locator {} ({}) is not assignable to {}",
                    field.getDeclaringClass().getName(),
                    field.getName(),
                    type.getName(),
                    built,
                    built != null ? built.getClass().getName() : "null",
                    type.getName()
            );
        }
        return result;
    }

    @Nullable
    private static By coerceToType(Class<?> type, @Nullable By candidate) {
        if (candidate == null) {
            return null;
        }
        if (type.isInstance(candidate)) {
            return candidate;
        }
        By unwrapped = unwrapSingleBy(candidate);
        return type.isInstance(unwrapped) ? unwrapped : null;
    }

    @Nullable
    private static By unwrapSingleBy(@Nullable By by) {
        By current = by;
        while (true) {
            By[] bys;
            if (current instanceof ByChained) {
                bys = ((ByChained) current).getBys();
            } else if (current instanceof ByAll) {
                bys = ((ByAll) current).getBys();
            } else {
                break;
            }
            if (bys.length != 1) {
                break;
            }
            current = bys[0];
        }
        return current;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    private Object decorateWidget(
            Field field,
            @Nullable Class<?> widgetType,
            @Nullable Class<?> pageClass
    ) {
        if (widgetType == null) {
            return null;
        }
        boolean isAlist = List.class.isAssignableFrom(field.getType());
        Class<? extends Widget> locatorType = widgetType.isInterface()
                ? null
                : (Class<? extends Widget>) widgetType;

        CacheableLocator locator = widgetLocatorFactory.createLocator(field, pageClass, locatorType);
        Map<ContentType, Constructor<? extends Widget>> map =
                OverrideWidgetReader.read(widgetType, field, nativeLocators);

        if (isAlist) {
            return getEnhancedProxy(
                    ArrayList.class,
                    new WidgetListInterceptor(
                            locator,
                            webDriverReference,
                            map,
                            widgetType,
                            duration,
                            defaultLocatorGroupStrategy,
                            nativeLocators,
                            contentContext
                    )
            );
        }

        WidgetInterceptor interceptor = new WidgetInterceptor(
                locator,
                webDriverReference,
                null,
                map,
                duration,
                defaultLocatorGroupStrategy,
                nativeLocators,
                contentContext
        );
        if (widgetType.isInterface()) {
            return getEnhancedInterfaceProxy(widgetType, interceptor);
        }

        //noinspection unchecked
        Class<? extends Widget> widgetClass = (Class<? extends Widget>) widgetType;
        Constructor<? extends Widget> constructor = WidgetConstructorUtil.findConvenientConstructor(widgetClass);
        return getEnhancedProxy(
                widgetClass,
                new Class[]{constructor.getParameterTypes()[0]},
                new Object[]{proxyForAnElement(locator, webDriverReference)},
                interceptor
        );
    }

    /**
     * True when {@code type} is a widget contract rather than a {@link WebElement}.
     * A widget override annotation on an element field keeps the normal element proxy.
     *
     * @param type the field type, or the list element type
     * @param field the annotated field
     * @return whether the type should be decorated as an interface widget
     */
    static boolean isOverriddenWidgetInterface(Class<?> type, Field field) {
        return type.isInterface()
                && !WebElement.class.isAssignableFrom(type)
                && (field.isAnnotationPresent(OverrideWidget.class)
                || Stream.of(field.getAnnotations())
                        .anyMatch(a -> a.annotationType().isAnnotationPresent(NativeWidgetOverride.class)));
    }

    private static WebElement proxyForAnElement(
            ElementLocator locator,
            WeakReference<WebDriver> webDriverReference
    ) {
        ElementInterceptor elementInterceptor = new ElementInterceptor(locator, webDriverReference);
        return getEnhancedProxy(AppiumWebElement.class, elementInterceptor);
    }
}
