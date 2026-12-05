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

package io.appium.java_client.drivers.xcuitest;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.io.Serializable;

/**
 * The locator strategies of the XCUITest driver. It extends {@link AppiumBy} only to inherit its
 * static factories, so one import is enough.
 */
public abstract class XCUITestLocators extends AppiumBy implements Serializable {
    /**
     * Creates a new locator.
     *
     * @param selector the name of the locator strategy
     * @param locatorString the locator value
     * @param locatorName the name of the factory method, used in the string representation
     */
    protected XCUITestLocators(String selector, String locatorString, String locatorName) {
        super(selector, locatorString, locatorName);
    }

    /**
     * This locator strategy is available in XCUITest Driver mode.
     *
     * @param iOSClassChainString is a valid class chain locator string.
     *                            See <a href="https://github.com/facebookarchive/WebDriverAgent/wiki/Class-Chain-Queries-Construction-Rules">
     *                            the documentation</a> for more details
     * @return an instance of {@link ByIosClassChain}
     */
    public static By iOSClassChain(final String iOSClassChainString) {
        return new ByIosClassChain(iOSClassChainString);
    }

    /**
     * This locator strategy is available in XCUITest Driver mode.
     *
     * @param iOSNsPredicateString is an iOS NsPredicate String
     * @return an instance of {@link ByIosNsPredicate}
     */
    public static By iOSNsPredicateString(final String iOSNsPredicateString) {
        return new ByIosNsPredicate(iOSNsPredicateString);
    }

    /**
     * Locates elements by an iOS class chain (XCUITest driver only).
     */
    public static class ByIosClassChain extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByIosClassChain(String locatorString) {
            super("-ios class chain", locatorString, "iOSClassChain");
        }
    }

    /**
     * Locates elements by an iOS NSPredicate string (XCUITest driver only).
     */
    public static class ByIosNsPredicate extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByIosNsPredicate(String locatorString) {
            super("-ios predicate string", locatorString, "iOSNsPredicate");
        }
    }
}
