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

import io.appium.java_client.pagefactory.LocatorGroupStrategy;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Defines how a group of {@link UiAutomator2FindBy} annotations is used. It can be placed on a field
 * or on a page object / {@link io.appium.java_client.pagefactory.Widget} class or interface
 * (inherited by subclasses). Precedence: field &gt; widget class &gt; page/declaring class
 * &gt; the default of {@link io.appium.java_client.pagefactory.AppiumFieldDecorator}.
 */
@Inherited
@Retention(RetentionPolicy.RUNTIME) @Target({ElementType.FIELD, ElementType.TYPE})
public @interface UiAutomator2HowToUseLocators {
    /**
     * The strategy of using the group of locators.
     *
     * @return the strategy
     */
    LocatorGroupStrategy value() default LocatorGroupStrategy.CHAIN;
}
