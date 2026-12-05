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
import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.pagefactory.OverrideWidget;
import io.appium.java_client.pagefactory.Widget;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import static io.appium.java_client.internal.pagefactory.WidgetConstructorUtil.findConvenientConstructor;

/**
 * Reads the widget classes that are declared for the content types.
 */
public class OverrideWidgetReader {
    private static final Class<? extends Widget> EMPTY = Widget.class;
    private static final String HTML = "html";

    private OverrideWidgetReader() {
    }

    private static Class<?> getConvenientClass(Class<?> declaredClass, Class<? extends Widget> overridden) {
        Class<?> convenientClass = EMPTY.equals(overridden) ? declaredClass : overridden;

        if (!declaredClass.isAssignableFrom(convenientClass)) {
            throw new IllegalArgumentException(
                    new InstantiationException(declaredClass.getName()
                            + " is not assignable from "
                            + convenientClass.getName()));
        }

        return convenientClass;
    }

    /**
     * Gets the widget class that is declared for the default or the HTML content.
     *
     * @param declaredClass the declared class
     * @param annotatedElement the annotated element
     * @return the widget class
     */
    public static Class<?> getDefaultOrHTMLWidgetClass(Class<?> declaredClass, AnnotatedElement annotatedElement) {
        OverrideWidget overrideWidget = annotatedElement.getAnnotation(OverrideWidget.class);
        return getConvenientClass(declaredClass, overrideWidget == null ? EMPTY : overrideWidget.html());
    }

    static Class<?> getNativeWidgetClass(Class<?> declaredClass,
                                               AnnotatedElement annotatedElement, NativeLocators nativeLocators) {
        Class<? extends Annotation> type = nativeLocators.widgetOverrideAnnotation().orElse(null);
        if (type == null) {
            return getDefaultOrHTMLWidgetClass(declaredClass, annotatedElement);
        }
        Annotation annotation = annotatedElement.getAnnotation(type);
        return getConvenientClass(declaredClass, annotation == null
                ? EMPTY : nativeLocators.widgetOverride(annotation));
    }

    /**
     * Interfaces have no widget constructor. A missing platform override stays unresolved
     * until that content type is used, matching a partial {@code @OverrideWidget}.
     */
    @SuppressWarnings("unchecked")
    private static Constructor<? extends Widget> findConstructor(Class<?> clazz) {
        if (clazz == null || clazz.isInterface() || !Widget.class.isAssignableFrom(clazz)) {
            return null;
        }
        return findConvenientConstructor((Class<? extends Widget>) clazz);
    }

    private static Constructor<? extends Widget> getConstructorOfADefaultOrHTMLWidget(
            Class<?> declaredClass, AnnotatedElement annotatedElement) {
        return findConstructor(getDefaultOrHTMLWidgetClass(declaredClass, annotatedElement));
    }

    private static Constructor<? extends Widget> getConstructorOfNativeWidgets(
            Class<?> declaredClass, AnnotatedElement annotatedElement, NativeLocators nativeLocators) {
        return findConstructor(getNativeWidgetClass(declaredClass, annotatedElement, nativeLocators));
    }

    /**
     * Reads the widget constructors by the content type.
     *
     * @param declaredClass the declared class
     * @param annotatedElement the annotated element
     * @param nativeLocators the native locators
     * @return the constructors by the content type
     */
    public static Map<ContentType, Constructor<? extends Widget>> read(
            Class<?> declaredClass, AnnotatedElement annotatedElement, NativeLocators nativeLocators) {
        Map<ContentType, Constructor<? extends Widget>> result = new HashMap<>();
        result.put(ContentType.HTML_OR_DEFAULT,
                getConstructorOfADefaultOrHTMLWidget(declaredClass, annotatedElement));
        result.put(ContentType.NATIVE_SPECIFIC,
                getConstructorOfNativeWidgets(declaredClass, annotatedElement, nativeLocators));
        return result;
    }
}
