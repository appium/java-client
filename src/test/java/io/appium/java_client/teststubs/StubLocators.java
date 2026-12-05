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

/** The locator strategies of the stub native families: same strategy names as the real drivers use. */
public final class StubLocators {
    private StubLocators() {
    }

    public static By androidUIAutomator(String value) {
        return AppiumBy.of("-android uiautomator", value, "androidUIAutomator");
    }

    public static By androidClassChain(String value) {
        return AppiumBy.of("-android class chain", value, "androidClassChain");
    }

    public static By androidPredicateString(String value) {
        return AppiumBy.of("-android predicate string", value, "androidPredicateString");
    }

    public static By iOSClassChain(String value) {
        return AppiumBy.of("-ios class chain", value, "iOSClassChain");
    }

    public static By iOSNsPredicateString(String value) {
        return AppiumBy.of("-ios predicate string", value, "iOSNsPredicate");
    }
}
