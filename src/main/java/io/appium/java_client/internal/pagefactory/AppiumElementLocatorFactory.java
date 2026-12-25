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

import io.appium.java_client.internal.pagefactory.bys.builder.AppiumByBuilder;
import io.appium.java_client.internal.pagefactory.locator.CacheableElementLocatorFactory;
import io.appium.java_client.internal.pagefactory.locator.CacheableLocator;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.pagefactory.WithTimeout;
import io.appium.java_client.support.PageFactory;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.SearchContext;

import java.lang.ref.WeakReference;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.time.Duration;

import static io.appium.java_client.pagefactory.AppiumFieldDecorator.extractWidgetClass;
import static java.util.Optional.ofNullable;

/** Factory of locators for Appium-specific page object annotations. */
public class AppiumElementLocatorFactory implements CacheableElementLocatorFactory {
    private final SearchContext searchContext;
    private final WeakReference<SearchContext> searchContextReference;
    private final Duration duration;
    private final AppiumByBuilder builder;
    @Nullable
    private final SearchContext contentContext;

    /**
     * Creates a new element locator factory.
     *
     * @param searchContext     The context to use when finding the element
     * @param duration          timeout parameters for the elements to be found
     * @param builder           is handler of Appium-specific page object annotations
     */
    public AppiumElementLocatorFactory(
            SearchContext searchContext,
            Duration duration,
            AppiumByBuilder builder
    ) {
        this(searchContext, duration, builder, null);
    }

    /**
     * Creates a new element locator factory of a page object with its own content context.
     *
     * @param searchContext     The context to use when finding the element
     * @param duration          timeout parameters for the elements to be found
     * @param builder           is handler of Appium-specific page object annotations
     * @param contentContext    decides the content type of nested lookups, or null
     */
    public AppiumElementLocatorFactory(
            SearchContext searchContext,
            Duration duration,
            AppiumByBuilder builder,
            @Nullable SearchContext contentContext
    ) {
        this.contentContext = contentContext;
        this.searchContext = searchContext;
        this.searchContextReference = null;
        this.duration = duration;
        this.builder = builder;
    }

    /**
     * Creates a new element locator factory.
     *
     * @param searchContextReference     The context reference to use when finding the element
     * @param duration                   timeout parameters for the elements to be found
     * @param builder                    is handler of Appium-specific page object annotations
     */
    public AppiumElementLocatorFactory(
            WeakReference<SearchContext> searchContextReference,
            Duration duration,
            AppiumByBuilder builder
    ) {
        this(searchContextReference, duration, builder, null);
    }

    /**
     * Creates a new element locator factory of a page object with its own content context.
     *
     * @param searchContextReference     The context reference to use when finding the element
     * @param duration                   timeout parameters for the elements to be found
     * @param builder                    is handler of Appium-specific page object annotations
     * @param contentContext             decides the content type of nested lookups, or null
     */
    public AppiumElementLocatorFactory(
            WeakReference<SearchContext> searchContextReference,
            Duration duration,
            AppiumByBuilder builder,
            @Nullable SearchContext contentContext
    ) {
        this.contentContext = contentContext;
        this.searchContextReference = searchContextReference;
        this.searchContext = null;
        this.duration = duration;
        this.builder = builder;
    }

    /**
     * Creates the locator of the annotated field.
     *
     * @param field the field
     * @return the locator
     */
    @Nullable
    @Override
    public CacheableLocator createLocator(Field field) {
        Class<?> pageClass = PageFactory.getCurrentPageClass();
        return createLocator(field, pageClass, extractWidgetClass(field, pageClass));
    }

    /**
     * Creates the locator of the annotated field.
     *
     * @param field the field
     * @param pageClass the page class
     * @param widgetClass the widget class
     * @return the locator
     */
    @Nullable
    public CacheableLocator createLocator(
            Field field,
            @Nullable Class<?> pageClass,
            @Nullable Class<? extends Widget> widgetClass
    ) {
        return createLocator((AnnotatedElement) field, pageClass, widgetClass);
    }

    /**
     * Creates the locator of the annotated field.
     *
     * @param annotatedElement the annotated element
     * @return the locator
     */
    @Nullable
    @Override
    public CacheableLocator createLocator(AnnotatedElement annotatedElement) {
        Class<?> pageClass = PageFactory.getCurrentPageClass();
        Class<? extends Widget> widgetClass = annotatedElement instanceof Field
                ? extractWidgetClass((Field) annotatedElement, pageClass)
                : null;
        return createLocator(annotatedElement, pageClass, widgetClass);
    }

    @Nullable
    private CacheableLocator createLocator(
            AnnotatedElement annotatedElement,
            @Nullable Class<?> pageClass,
            @Nullable Class<? extends Widget> widgetClass
    ) {
        Duration customDuration = resolveCustomDuration(annotatedElement, pageClass, widgetClass);
        builder.setAnnotated(annotatedElement);
        if (builder instanceof DefaultElementByBuilder) {
            ((DefaultElementByBuilder) builder).setDecorationContext(pageClass, widgetClass);
        }
        try {
            return ofNullable(builder.buildBy())
                    .map(by -> {
                        var isLookupCached = builder.isLookupCached();
                        return searchContextReference != null
                            ? new AppiumElementLocator(
                                    searchContextReference, by, isLookupCached, customDuration, contentContext)
                            : new AppiumElementLocator(
                                    searchContext, by, isLookupCached, customDuration, contentContext);
                    })
                    .orElse(null);
        } finally {
            if (builder instanceof DefaultElementByBuilder) {
                ((DefaultElementByBuilder) builder).setDecorationContext(null, null);
            }
            // unleak element reference after the locator is built
            builder.setAnnotated(null);
        }
    }

    private Duration resolveCustomDuration(
            AnnotatedElement annotatedElement,
            @Nullable Class<?> pageClass,
            @Nullable Class<? extends Widget> widgetClass
    ) {
        if (annotatedElement.isAnnotationPresent(WithTimeout.class)) {
            return toDuration(annotatedElement.getAnnotation(WithTimeout.class));
        }

        if (annotatedElement instanceof Field) {
            Field field = (Field) annotatedElement;
            if (widgetClass != null) {
                WithTimeout widgetTimeout = findClassTimeout(widgetClass);
                if (widgetTimeout != null) {
                    return toDuration(widgetTimeout);
                }
            }
            if (pageClass != null && field.getDeclaringClass().isAssignableFrom(pageClass)) {
                WithTimeout pageTimeout = findClassTimeout(pageClass);
                if (pageTimeout != null) {
                    return toDuration(pageTimeout);
                }
            }
            WithTimeout declaringTimeout = findClassTimeout(field.getDeclaringClass());
            if (declaringTimeout != null) {
                return toDuration(declaringTimeout);
            }
        } else if (annotatedElement instanceof Class<?>) {
            WithTimeout classTimeout = findClassTimeout((Class<?>) annotatedElement);
            if (classTimeout != null) {
                return toDuration(classTimeout);
            }
        }

        return duration;
    }

    @Nullable
    private static WithTimeout findClassTimeout(@Nullable Class<?> clazz) {
        for (Class<?> current = clazz; current != null; current = current.getEnclosingClass()) {
            WithTimeout annotation = current.getAnnotation(WithTimeout.class);
            if (annotation != null) {
                return annotation;
            }
        }
        return null;
    }

    private static Duration toDuration(WithTimeout withTimeout) {
        return Duration.of(withTimeout.time(), withTimeout.chronoUnit());
    }
}
