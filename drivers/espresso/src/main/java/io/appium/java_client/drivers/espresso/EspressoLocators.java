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

package io.appium.java_client.drivers.espresso;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.io.Serializable;

/**
 * The locator strategies of the Espresso driver. It extends {@link AppiumBy} only to inherit its
 * static factories, so one import is enough.
 */
public abstract class EspressoLocators extends AppiumBy {
    /**
     * Creates a new locator.
     *
     * @param selector the name of the locator strategy
     * @param locatorString the locator value
     * @param locatorName the name of the factory method, used in the string representation
     */
    protected EspressoLocators(String selector, String locatorString, String locatorName) {
        super(selector, locatorString, locatorName);
    }

    /**
     * This locator strategy is only available in Espresso Driver mode.
     *
     * @param dataMatcherString is a valid json string detailing hamcrest matcher for Espresso onData().
     *                          See <a href="http://appium.io/docs/en/writing-running-appium/android/espresso-datamatcher-selector/">
     *                          the documentation</a> for more details
     * @return an instance of {@link ByAndroidDataMatcher}
     */
    public static By androidDataMatcher(final String dataMatcherString) {
        return new ByAndroidDataMatcher(dataMatcherString);
    }

    /**
     * This locator strategy is only available in Espresso Driver mode.
     *
     * @param viewMatcherString is a valid json string detailing hamcrest matcher for Espresso onView().
     *                          See <a href="http://appium.io/docs/en/writing-running-appium/android/espresso-datamatcher-selector/">
     *                          the documentation</a> for more details
     * @return an instance of {@link ByAndroidViewMatcher}
     */
    public static By androidViewMatcher(final String viewMatcherString) {
        return new ByAndroidViewMatcher(viewMatcherString);
    }

    /**
     * This locator strategy is available in Espresso Driver mode.
     *
     * @param tag is a view tag string
     * @return an instance of {@link ByAndroidViewTag}
     * @since Appium 1.8.2 beta
     */
    public static By androidViewTag(final String tag) {
        return new ByAndroidViewTag(tag);
    }

    /**
     * Matches the elements whose text is exactly equal to the given value: {@code TextView} elements
     * (Espresso {@code withText}) and Compose semantics nodes ({@code hasText}). An empty string is allowed.
     *
     * @param text is the exact text of the element, may be empty
     * @return an instance of {@link ByAndroidText}
     */
    public static By androidText(final String text) {
        return new ByAndroidText(text);
    }

    /**
     * Locates elements by an Espresso data matcher (Espresso driver only).
     */
    public static class ByAndroidDataMatcher extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByAndroidDataMatcher(String locatorString) {
            super("-android datamatcher", locatorString, "androidDataMatcher");
        }
    }

    /**
     * Locates elements by an Espresso view matcher (Espresso driver only).
     */
    public static class ByAndroidViewMatcher extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByAndroidViewMatcher(String locatorString) {
            super("-android viewmatcher", locatorString, "androidViewMatcher");
        }
    }

    /**
     * Locates elements by an Android view tag (Espresso driver only).
     */
    public static class ByAndroidViewTag extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given tag.
         *
         * @param tag the view tag
         */
        public ByAndroidViewTag(String tag) {
            super("-android viewtag", tag, "androidViewTag");
        }
    }

    /**
     * Locates elements by their exact text, which may be empty (Espresso driver only).
     */
    public static class ByAndroidText extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given text.
         *
         * @param text the exact element text
         */
        protected ByAndroidText(String text) {
            super("text", text, "androidText", true);
        }
    }
}
