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

package io.appium.java_client.drivers.uiautomator2.pagefactory;

import io.appium.java_client.pagefactory.NativeWidgetOverride;
import io.appium.java_client.pagefactory.Widget;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Sets the widget class for the UiAutomator2 native content. The class must be a subclass of the field type,
 * or an implementation of the field type when that type is an interface, and must not be abstract.
 */
@NativeWidgetOverride
@Retention(RetentionPolicy.RUNTIME) @Target({ElementType.FIELD})
public @interface UiAutomator2OverrideWidget {
    /**
     * The widget class.
     *
     * @return a class which extends {@link Widget}
     */
    Class<? extends Widget> value();
}
