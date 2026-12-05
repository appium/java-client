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

package io.appium.java_client.teststubs.android;

import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.teststubs.StubLocators;

/** The page-factory registration of the StubAndroid driver. */
public final class StubAndroidPageFactory {
    /** The annotations and the locator strategies of the StubAndroid native content. */
    // The deprecated UiSelector locator stays available through the uiAutomator member
    @SuppressWarnings("deprecation")
    public static final NativeLocators LOCATORS = NativeLocators.builder()
            .locators(StubAndroidFindBy.class, StubAndroidFindBys.class, StubAndroidFindAll.class)
            .strategy("uiAutomator", StubLocators::androidUIAutomator)
            .strategy("androidClassChain", StubLocators::androidClassChain)
            .strategy("androidPredicate", StubLocators::androidPredicateString)
            .groupStrategy(StubAndroidHowToUseLocators.class, StubAndroidHowToUseLocators::value)
            .widgetOverride(StubAndroidOverrideWidget.class, StubAndroidOverrideWidget::value)
            .build();

    private StubAndroidPageFactory() {
    }
}
