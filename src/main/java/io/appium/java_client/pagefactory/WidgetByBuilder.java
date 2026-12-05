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

import org.openqa.selenium.By;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;

import static io.appium.java_client.pagefactory.OverrideWidgetReader.getDefaultOrHTMLWidgetClass;
import static io.appium.java_client.pagefactory.OverrideWidgetReader.getMobileNativeWidgetClass;
import static java.util.Optional.ofNullable;

/** Builds locators of widgets from Appium-specific page object annotations. */
public class WidgetByBuilder extends DefaultElementByBuilder {

    /**
     * Creates a new builder.
     *
     * @param nativeLocators the page-factory registration of the current driver
     */
    public WidgetByBuilder(NativeLocators nativeLocators) {
        super(nativeLocators);
    }

    /**
     * Creates a new builder with a custom default {@link LocatorGroupStrategy}.
     *
     * @param nativeLocators the page-factory registration of the current driver
     * @param defaultLocatorGroupStrategy the default strategy used when the driver's group strategy
     *                                    annotation is not present
     */
    public WidgetByBuilder(
            NativeLocators nativeLocators,
            LocatorGroupStrategy defaultLocatorGroupStrategy
    ) {
        super(nativeLocators, defaultLocatorGroupStrategy);
    }

    private By getByFromDeclaredClass(WhatIsNeeded whatIsNeeded) {
        AnnotatedElement annotatedElement = annotatedElementContainer.getAnnotated();
        Field field = (Field) annotatedElement;

        By result = null;
        try {
            Class<?> declaredClass = resolveWidgetClassForField(field);
            if (declaredClass == null) {
                declaredClass = AppiumFieldDecorator.declaredWidgetType(field);
            }
            if (declaredClass == null) {
                return null;
            }

            Class<?> convenientClass;

            if (whatIsNeeded.equals(WhatIsNeeded.DEFAULT_OR_HTML)) {
                convenientClass = getDefaultOrHTMLWidgetClass(declaredClass, field);
            } else {
                convenientClass = getMobileNativeWidgetClass(declaredClass, field, nativeLocators);
            }

            while (result == null && convenientClass != null && !convenientClass.equals(Object.class)) {
                setAnnotated(convenientClass);
                if (whatIsNeeded.equals(WhatIsNeeded.DEFAULT_OR_HTML)) {
                    result = super.buildDefaultBy();
                } else {
                    result = super.buildMobileNativeBy();
                }

                convenientClass = convenientClass.getSuperclass();
            }
            return result;
        } finally {
            if (field != null) {
                setAnnotated(field);
            }
        }
    }

    @Override protected By buildDefaultBy() {
        return ofNullable(super.buildDefaultBy())
                .orElseGet(() -> getByFromDeclaredClass(WhatIsNeeded.DEFAULT_OR_HTML));
    }

    @Override protected By buildMobileNativeBy() {
        return ofNullable(super.buildMobileNativeBy())
                .orElseGet(() -> getByFromDeclaredClass(WhatIsNeeded.MOBILE_NATIVE));
    }

    private enum WhatIsNeeded {
        DEFAULT_OR_HTML,
        MOBILE_NATIVE
    }
}
