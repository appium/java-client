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

package io.appium.java_client.teststubs;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/** The locator strategies of the two stub native families. */
public final class StubLocators {
    private StubLocators() {
    }

    public static By alphaQuery(String value) {
        return AppiumBy.of("-alpha query", value, "alphaQuery");
    }

    public static By alphaClassChain(String value) {
        return AppiumBy.of("-alpha class chain", value, "alphaClassChain");
    }

    public static By alphaPredicate(String value) {
        return AppiumBy.of("-alpha predicate", value, "alphaPredicate");
    }

    public static By betaClassChain(String value) {
        return AppiumBy.of("-beta class chain", value, "betaClassChain");
    }

    public static By betaPredicate(String value) {
        return AppiumBy.of("-beta predicate", value, "betaPredicate");
    }
}
