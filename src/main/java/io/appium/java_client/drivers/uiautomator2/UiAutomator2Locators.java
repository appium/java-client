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

package io.appium.java_client.drivers.uiautomator2;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.io.Serializable;

/**
 * The locator strategies of the UiAutomator2 driver. It extends {@link AppiumBy} only to inherit its
 * static factories, so one import is enough.
 */
public abstract class UiAutomator2Locators extends AppiumBy implements Serializable {
    /**
     * Creates a new locator.
     *
     * @param selector the name of the locator strategy
     * @param locatorString the locator value
     * @param locatorName the name of the factory method, used in the string representation
     */
    protected UiAutomator2Locators(String selector, String locatorString, String locatorName) {
        super(selector, locatorString, locatorName);
    }

    /**
     * Refer to <a href="https://developer.android.com/training/testing/ui-automator">UI Automator</a> .
     *
     * @param uiautomatorText is Android UIAutomator string
     * @return an instance of {@link ByAndroidUIAutomator}
     * @deprecated Google is going to remove {@code UiSelector} and {@code UiScrollable} from the UiAutomator
     *     framework, so this strategy is going to stop working. Use {@link #androidPredicateString(String)} or
     *     {@link #androidClassChain(String)} to find elements, and {@code mobile: scroll} or
     *     {@code mobile: scrollGesture} to scroll. See
     *     <a href="https://appium.github.io/appium-uiautomator2-driver/latest/guides/migrating-from-uiscrollable/">
     *     Migrating from UiScrollable and UiSelector</a>.
     */
    @Deprecated
    public static By androidUIAutomator(final String uiautomatorText) {
        return new ByAndroidUIAutomator(uiautomatorText);
    }

    /**
     * This locator strategy is available in UiAutomator2 Driver mode since driver version 10.1.0.
     *
     * @param androidClassChainString is a valid class chain locator string.
     *                                See <a href="https://appium.github.io/appium-uiautomator2-driver/latest/guides/android-class-chain/">
     *                                the documentation</a> for more details
     * @return an instance of {@link ByAndroidClassChain}
     */
    public static By androidClassChain(final String androidClassChainString) {
        return new ByAndroidClassChain(androidClassChainString);
    }

    /**
     * This locator strategy is available in UiAutomator2 Driver mode since driver version 10.2.0.
     * It finds all elements below the search root that satisfy the predicate, for example
     * {@code text == 'Gallery' AND clickable == true}.
     *
     * @param androidPredicateString is a valid predicate string.
     *                               See <a href="https://appium.github.io/appium-uiautomator2-driver/latest/guides/android-class-chain/#predicate-string-strategy">
     *                               the documentation</a> for more details
     * @return an instance of {@link ByAndroidPredicateString}
     */
    public static By androidPredicateString(final String androidPredicateString) {
        return new ByAndroidPredicateString(androidPredicateString);
    }

    /**
     * Locates elements by an Android UIAutomator expression.
     *
     * @deprecated Google is going to remove {@code UiSelector} and {@code UiScrollable} from the UiAutomator
     *     framework. Use {@link ByAndroidPredicateString} or {@link ByAndroidClassChain} instead.
     */
    @Deprecated
    public static class ByAndroidUIAutomator extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param uiautomatorText the UIAutomator expression
         */
        public ByAndroidUIAutomator(String uiautomatorText) {
            super("-android uiautomator", uiautomatorText, "androidUIAutomator");
        }
    }

    /**
     * Locates elements by an Android class chain (UiAutomator2 driver only).
     */
    public static class ByAndroidClassChain extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByAndroidClassChain(String locatorString) {
            super("-android class chain", locatorString, "androidClassChain");
        }
    }

    /**
     * Locates elements by an Android predicate string (UiAutomator2 driver only).
     */
    public static class ByAndroidPredicateString extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByAndroidPredicateString(String locatorString) {
            super("-android predicate string", locatorString, "androidPredicateString");
        }
    }
}
