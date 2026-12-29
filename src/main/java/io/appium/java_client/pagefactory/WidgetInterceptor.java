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

import io.appium.java_client.pagefactory.bys.ContentType;
import io.appium.java_client.pagefactory.interceptors.InterceptorOfASingleElement;
import io.appium.java_client.pagefactory.locator.CacheableLocator;
import io.appium.java_client.pagefactory.locator.FurtherRoots;
import io.appium.java_client.support.PageFactory;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsElement;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;

import static io.appium.java_client.internal.ElementHelpers.sameElement;
import static io.appium.java_client.internal.ElementHelpers.unwrapElement;
import static io.appium.java_client.pagefactory.ThrowableUtil.extractReadableException;
import static io.appium.java_client.pagefactory.bys.ContentType.HTML_OR_DEFAULT;
import static io.appium.java_client.pagefactory.bys.ContentType.NATIVE_MOBILE_SPECIFIC;
import static io.appium.java_client.pagefactory.utils.ProxyFactory.getEnhancedInterfaceProxy;
import static io.appium.java_client.pagefactory.utils.WebDriverUnpackUtility.getCurrentContentType;

/**
 * Proxy interceptor class for widgets.
 *
 * <p>When a nested {@code findElement} or {@code findElements} misses inside the first
 * matching root, the same lookup is repeated against later roots supplied by
 * {@link CacheableLocator#furtherRoots(WebElement, io.appium.java_client.pagefactory.bys.ContentType)}.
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
    private WeakReference<WebElement> cachedElementReference;
    // Interface list proxies do not store the element. Hold it until the widget, which keeps it, exists.
    private WebElement elementUntilWidgetCreated;

    /**
     * Creates a new interceptor.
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

    WidgetInterceptor(
            @Nullable CacheableLocator locator,
            WeakReference<WebDriver> driverReference,
            @Nullable WeakReference<WebElement> cachedElementReference,
            Map<ContentType, Constructor<? extends Widget>> instantiationMap,
            Duration duration,
            LocatorGroupStrategy defaultLocatorGroupStrategy
    ) {
        super(locator, driverReference);
        this.cachedElementReference = cachedElementReference;
        this.elementUntilWidgetCreated = cachedElementReference == null ? null : cachedElementReference.get();
        this.instantiationMap = instantiationMap;
        this.duration = duration;
        this.defaultLocatorGroupStrategy = defaultLocatorGroupStrategy;
    }

    /**
     * Creates a proxy for a widget declared as an interface.
     * If the interface is a {@link WebElement} then the proxy also gives access to the widget root.
     */
    static Object createInterfaceProxy(Class<?> widgetType, WidgetInterceptor interceptor) {
        return WebElement.class.isAssignableFrom(widgetType)
                ? getEnhancedInterfaceProxy(widgetType, interceptor, WrapsElement.class)
                : getEnhancedInterfaceProxy(widgetType, interceptor);
    }

    @Override
    protected Object getObject(WebElement element, Method method, Object[] args) throws Throwable {
        ContentType type = dependsOnContent() ? getCurrentContentType(element) : NATIVE_MOBILE_SPECIFIC;
        if (!isCached(type)) {
            rejectAbstractWidget(type);
            bind(type, element);
        }
        return invoke(cachedInstances.get(type), method, args);
    }

    private boolean dependsOnContent() {
        Constructor<? extends Widget> constructor = instantiationMap.get(HTML_OR_DEFAULT);
        boolean isSameClass = constructor != null && constructor.equals(instantiationMap.get(NATIVE_MOBILE_SPECIFIC));
        boolean isSameLocator = locator == null
                || locator instanceof AppiumElementLocator && !((AppiumElementLocator) locator).dependsOnContent();
        return !isSameClass || !isSameLocator;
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
                    "No concrete @OverrideWidget class is declared for %s. "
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
                new AppiumFieldDecorator(new WeakReference<>(widget), duration, defaultLocatorGroupStrategy),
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
        // WebElement interface proxies inherit Object's identity methods, including list items.
        // They are compared by the root element. Widget classes keep the methods they have.
        if (obj instanceof WebElement && !(obj instanceof Widget) && method.getDeclaringClass() == Object.class) {
            if ("equals".equals(method.getName())) {
                return args[0] instanceof WebElement && sameElement(obj, args[0]);
            }
            if ("hashCode".equals(method.getName())) {
                return Objects.hashCode(unwrapElement(obj));
            }
        }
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
