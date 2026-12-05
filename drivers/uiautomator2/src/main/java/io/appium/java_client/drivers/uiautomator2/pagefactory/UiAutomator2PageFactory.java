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

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Locators;
import io.appium.java_client.pagefactory.NativeLocators;

/** The page-factory registration of the UiAutomator2 driver. */
public final class UiAutomator2PageFactory {
    /** The annotations and the locator strategies of the UiAutomator2 native content. */
    // The deprecated UiSelector locator stays available through the uiAutomator member
    @SuppressWarnings("deprecation")
    public static final NativeLocators LOCATORS = NativeLocators.builder()
            .locators(UiAutomator2FindBy.class, UiAutomator2FindBys.class, UiAutomator2FindAll.class)
            .strategy("uiAutomator", UiAutomator2Locators::androidUIAutomator)
            .strategy("androidClassChain", UiAutomator2Locators::androidClassChain)
            .strategy("androidPredicate", UiAutomator2Locators::androidPredicateString)
            .groupStrategy(UiAutomator2HowToUseLocators.class, UiAutomator2HowToUseLocators::value)
            .widgetOverride(UiAutomator2OverrideWidget.class, UiAutomator2OverrideWidget::value)
            .build();

    private UiAutomator2PageFactory() {
    }
}
