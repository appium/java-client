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

package io.appium.java_client.teststubs.alpha;

import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.teststubs.StubLocators;

/** The page-factory registration of the StubAlpha driver. */
public final class StubAlphaPageFactory {
    /** The annotations and the locator strategies of the StubAlpha native content. */
    // The deprecated UiSelector locator stays available through the alphaQuery member
    @SuppressWarnings("deprecation")
    public static final NativeLocators LOCATORS = NativeLocators.builder()
            .locators(StubAlphaFindBy.class, StubAlphaFindBys.class, StubAlphaFindAll.class)
            .strategy("alphaQuery", StubLocators::alphaQuery)
            .strategy("alphaClassChain", StubLocators::alphaClassChain)
            .strategy("alphaPredicate", StubLocators::alphaPredicate)
            .groupStrategy(StubAlphaHowToUseLocators.class, StubAlphaHowToUseLocators::value)
            .widgetOverride(StubAlphaOverrideWidget.class, StubAlphaOverrideWidget::value)
            .build();

    private StubAlphaPageFactory() {
    }
}
