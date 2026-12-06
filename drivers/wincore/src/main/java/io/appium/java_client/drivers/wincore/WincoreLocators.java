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

package io.appium.java_client.drivers.wincore;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.io.Serializable;

/**
 * The locator strategies of the Wincore driver. It extends {@link AppiumBy} only to inherit its
 * static factories, so one import is enough.
 */
public abstract class WincoreLocators extends AppiumBy {
    /**
     * Creates a new locator.
     *
     * @param selector the name of the locator strategy
     * @param locatorString the locator value
     * @param locatorName the name of the factory method, used in the string representation
     */
    protected WincoreLocators(String selector, String locatorString, String locatorName) {
        super(selector, locatorString, locatorName);
    }

    /**
     * Finds elements by a UI Automation condition. See
     * <a href="https://appium.github.io/appium-wincore-driver/latest/reference/windows-uiautomation/">
     * the documentation</a> for more details.
     *
     * @param condition is a UI Automation condition expression, for example
     *                  {@code new PropertyCondition(AutomationElement.NameProperty, 'OK')}
     * @return an instance of {@link ByWindowsUIAutomation}
     */
    public static By windowsUIAutomation(final String condition) {
        return new ByWindowsUIAutomation(condition);
    }

    /**
     * Locates elements by a UI Automation condition (Wincore driver only).
     */
    public static class ByWindowsUIAutomation extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given condition.
         *
         * @param condition the UI Automation condition expression
         */
        protected ByWindowsUIAutomation(String condition) {
            super("-windows uiautomation", condition, "windowsUIAutomation");
        }
    }
}
