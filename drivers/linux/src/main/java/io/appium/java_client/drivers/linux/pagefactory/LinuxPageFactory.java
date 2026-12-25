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

package io.appium.java_client.drivers.linux.pagefactory;

import io.appium.java_client.drivers.linux.LinuxLocators;
import io.appium.java_client.pagefactory.NativeLocators;

/** The page-factory registration of the Linux driver. */
public final class LinuxPageFactory {
    /** The annotations and the locator strategies of the Linux native content. */
    public static final NativeLocators LOCATORS = NativeLocators.builder()
            .locators(LinuxFindBy.class, LinuxFindBys.class, LinuxFindAll.class)
            .strategy("linuxClassChain", LinuxLocators::linuxClassChain)
            .strategy("linuxPredicate", LinuxLocators::linuxPredicateString)
            .groupStrategy(LinuxHowToUseLocators.class, LinuxHowToUseLocators::value)
            .widgetOverride(LinuxOverrideWidget.class, LinuxOverrideWidget::value)
            .build();

    private LinuxPageFactory() {
    }
}
