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

package io.appium.java_client.internal.pagefactory;

import io.appium.java_client.internal.pagefactory.bys.ContentType;
import io.appium.java_client.internal.pagefactory.interceptors.InterceptorOfASingleElement;
import io.appium.java_client.internal.pagefactory.locator.CacheableLocator;
import io.appium.java_client.internal.pagefactory.locator.FurtherRoots;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.LocatorGroupStrategy;
import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.support.PageFactory;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

import static io.appium.java_client.internal.pagefactory.ThrowableUtil.extractReadableException;
import static io.appium.java_client.internal.pagefactory.utils.WebDriverUnpackUtility.getCurrentContentType;

/**
 * Proxy interceptor class for widgets.
 *
 * <p>When a nested {@code findElement} or {@code findElements} misses inside the first
 * matching root, the same lookup is repeated against later roots supplied by
 * {@link CacheableLocator#furtherRoots(WebElement, io.appium.java_client.internal.pagefactory.bys.ContentType)}.
 * The widget method is invoked once.
 * A click or any other action that already ran is not repeated, and a
 * {@code NoSuchElementException} thrown by the method itself is not treated as a missed
 * root. The wrapped element stays the real located element unless the locator declares
 * further roots. In that case nested lookups still apply the whole {@code By} to one
 * root before the next. A value returned without being looked up, such as a lazy proxy,
 * tries the later roots when that value is actually searched.
 */
public class WidgetInterceptor extends InterceptorOfASingleElement {

    private final Map<ContentType, Constructor<? extends Widget>> instantiationMap;
    private final Map<ContentType, Widget> cachedInstances = new HashMap<>();
    private final Duration duration;
    private final LocatorGroupStrategy defaultLocatorGroupStrategy;
    @Nullable
    private final NativeLocators nativeLocators;
    @Nullable
    private final SearchContext contentContext;
    private WeakReference<WebElement> cachedElementReference;
    // Interface list proxies do not store the element. Hold it until the widget, which keeps it, exists.
    private WebElement elementUntilWidgetCreated;

    /**
     * Creates a new interceptor. The native locators of the nested widgets are taken from the driver
     * ({@link io.appium.java_client.pagefactory.HasNativeLocators}).
     *
     * @param locator the locator of the widget element
     * @param driverReference the reference to the driver
     * @param cachedElementReference the reference to the cached widget element
     * @param instantiationMap the widget constructors mapped by the content type
     * @param duration the timeout of waiting for an element presence
     */
    public WidgetInterceptor(
            @Nullable CacheableLocator locator,
            WeakReference<WebDriver> driverReference,
            @Nullable WeakReference<WebElement> cachedElementReference,
            Map<ContentType, Constructor<? extends Widget>> instantiationMap,
            Duration duration
    ) {
        this(
                locator,
                driverReference,
                cachedElementReference,
                instantiationMap,
                duration,
                AppiumFieldDecorator.currentDefaultStrategy()
        );
    }

    /**
     * Creates the interceptor of a widget.
     *
     * @param locator the locator
     * @param driverReference the driver reference
     * @param cachedElementReference the cached element reference
     * @param instantiationMap the instantiation map
     * @param duration the duration
     * @param defaultLocatorGroupStrategy the default locator group strategy
     */
    public WidgetInterceptor(
            @Nullable CacheableLocator locator,
            WeakReference<WebDriver> driverReference,
            @Nullable WeakReference<WebElement> cachedElementReference,
            Map<ContentType, Constructor<? extends Widget>> instantiationMap,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy
    ) {
        this(locator, driverReference, cachedElementReference, instantiationMap, duration,
                defaultLocatorGroupStrategy, null);
    }

    /**
     * Creates the interceptor of a widget.
     *
     * @param locator the locator
     * @param driverReference the driver reference
     * @param cachedElementReference the cached element reference
     * @param instantiationMap the instantiation map
     * @param duration the duration
     * @param defaultLocatorGroupStrategy the default locator group strategy
     * @param nativeLocators the native locators
     */
    public WidgetInterceptor(
            @Nullable CacheableLocator locator,
            WeakReference<WebDriver> driverReference,
            @Nullable WeakReference<WebElement> cachedElementReference,
            Map<ContentType, Constructor<? extends Widget>> instantiationMap,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy,
            @Nullable NativeLocators nativeLocators
    ) {
        this(locator, driverReference, cachedElementReference, instantiationMap, duration,
                defaultLocatorGroupStrategy, nativeLocators, null);
    }

    /**
     * Creates the interceptor of a widget of a page object with its own content context.
     *
     * @param locator the locator
     * @param driverReference the driver reference
     * @param cachedElementReference the cached element reference
     * @param instantiationMap the instantiation map
     * @param duration the duration
     * @param defaultLocatorGroupStrategy the default locator group strategy
     * @param nativeLocators the native locators
     * @param contentContext decides the content type instead of the widget element, or null
     */
    public WidgetInterceptor(
            @Nullable CacheableLocator locator,
            WeakReference<WebDriver> driverReference,
            @Nullable WeakReference<WebElement> cachedElementReference,
            Map<ContentType, Constructor<? extends Widget>> instantiationMap,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy,
            @Nullable NativeLocators nativeLocators,
            @Nullable SearchContext contentContext
    ) {
        super(locator, driverReference);
        this.contentContext = contentContext;
        this.nativeLocators = nativeLocators;
        this.cachedElementReference = cachedElementReference;
        this.elementUntilWidgetCreated = cachedElementReference == null ? null : cachedElementReference.get();
        this.instantiationMap = instantiationMap;
        this.duration = duration;
        this.defaultLocatorGroupStrategy = defaultLocatorGroupStrategy;
    }

    @Override
    public Object getObject(WebElement element, Method method, Object[] args) throws Throwable {
        ContentType type = getCurrentContentType(contentContext == null ? element : contentContext);
        if (!isCached(type)) {
            rejectAbstractWidget(type);
            bind(type, element);
        }
        return invoke(cachedInstances.get(type), method, args);
    }

    private boolean isCached(ContentType type) {
        WebElement cachedElement = cachedElementReference == null ? null : cachedElementReference.get();
        if (cachedElement == null || !cachedInstances.containsKey(type)) {
            return false;
        }
        return locator == null || ((CacheableLocator) locator).isLookUpCached();
    }

    private void rejectAbstractWidget(ContentType type) throws InstantiationException {
        Constructor<? extends Widget> constructor = instantiationMap.get(type);
        if (constructor == null) {
            throw new InstantiationException(String.format(
                    "No concrete widget class is declared for %s by @OverrideWidget "
                            + "or by the override annotation of the driver. "
                            + "A field typed as an interface needs a widget class for this content.",
                    type));
        }
        Class<? extends Widget> clazz = constructor.getDeclaringClass();
        if (Modifier.isAbstract(clazz.getModifiers())) {
            throw new InstantiationException(
                    String.format("%s is abstract so it cannot be instantiated", clazz.getName())
            );
        }
    }

    private void bind(ContentType type, WebElement root) throws Throwable {
        FurtherRoots later = locator instanceof CacheableLocator
                ? ((CacheableLocator) locator).furtherRoots(root, type)
                : FurtherRoots.none();
        WebElement widgetRoot = later.isPresent()
                ? SearchingWidgetRoot.wrap(root, later::iterator)
                : root;
        Widget widget = instantiationMap.get(type).newInstance(widgetRoot);
        PageFactory.initElements(
                new AppiumFieldDecorator(new WeakReference<>(widget), duration, defaultLocatorGroupStrategy,
                        nativeLocators, contentContext),
                widget
        );
        cachedElementReference = new WeakReference<>(root);
        cachedInstances.put(type, widget);
        elementUntilWidgetCreated = null;
    }

    private static Object invoke(Widget widget, Method method, Object[] args) throws Throwable {
        try {
            method.setAccessible(true);
            return method.invoke(widget, args);
        } catch (Throwable thrown) {
            throw extractReadableException(thrown);
        }
    }

    @Override
    public Object call(Object obj, Method method, Object[] args, Callable<?> original) throws Throwable {
        WebElement element = referencedElement();
        return locator == null && element != null
                ? getObject(element, method, args)
                : super.call(obj, method, args, original);
    }

    private WebElement referencedElement() {
        WebElement cached = cachedElementReference == null ? null : cachedElementReference.get();
        return cached != null ? cached : elementUntilWidgetCreated;
    }
}
