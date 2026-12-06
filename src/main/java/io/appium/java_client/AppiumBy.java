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

package io.appium.java_client;

import io.appium.java_client.annotations.ExtensionApi;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.openqa.selenium.By;
import org.openqa.selenium.By.Remotable;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;

import java.io.Serializable;
import java.util.List;


/**
 * The base class of the locator strategies supported by Appium.
 */
@EqualsAndHashCode(callSuper = true)
@ExtensionApi
public abstract class AppiumBy extends By implements Remotable {

    @Getter
    private final Parameters remoteParameters;
    private final String locatorName;

    /**
     * Creates a new locator.
     *
     * @param selector the name of the locator strategy
     * @param locatorString the locator value; must not be empty
     * @param locatorName the name of the factory method, used in the string representation
     */
    protected AppiumBy(String selector, String locatorString, String locatorName) {
        this(selector, locatorString, locatorName, false);
    }

    /**
     * Creates a new locator.
     *
     * @param selector the name of the locator strategy
     * @param locatorString the locator value
     * @param locatorName the name of the factory method, used in the string representation
     * @param allowEmpty whether an empty locator value is valid for this strategy
     */
    protected AppiumBy(String selector, String locatorString, String locatorName, boolean allowEmpty) {
        if (locatorString == null || !allowEmpty && locatorString.isEmpty()) {
            throw new IllegalArgumentException("Must supply a not empty locator value.");
        }
        this.remoteParameters = new Parameters(selector, locatorString);
        this.locatorName = locatorName;
    }

    @Override
    public List<WebElement> findElements(SearchContext context) {
        return context.findElements(this);
    }

    @Override
    public WebElement findElement(SearchContext context) {
        return context.findElement(this);
    }

    @Override
    public String toString() {
        return String.format("%s.%s: %s", AppiumBy.class.getSimpleName(), locatorName, remoteParameters.value());
    }

    /**
     * About Android accessibility
     * https://developer.android.com/intl/ru/training/accessibility/accessible-app.html
     * About iOS accessibility
     * https://developer.apple.com/library/ios/documentation/UIKit/Reference/
     * UIAccessibilityIdentification_Protocol/index.html
     *
     * @param accessibilityId id is a convenient UI automation accessibility Id.
     * @return an instance of {@link ByAccessibilityId}
     */
    public static By accessibilityId(final String accessibilityId) {
        return new ByAccessibilityId(accessibilityId);
    }

    /**
     * For IOS it is the full name of the XCUI element and begins with XCUIElementType.
     * For Android it is the full name of the UIAutomator2 class (e.g.: android.widget.TextView)
     *
     * @param selector the class name of the element
     * @return an instance of {@link ByClassName}
     */
    public static By className(final String selector) {
        return new ByClassName(selector);
    }

    /**
     * For IOS the element name.
     * For Android it is the resource identifier.
     *
     * @param selector element id
     * @return an instance of {@link ById}
     */
    public static By id(final String selector) {
        return new ById(selector);
    }

    /**
     * For IOS the element name.
     * For Android it is the resource identifier.
     *
     * @param selector element id
     * @return an instance of {@link ByName}
     */
    public static By name(final String selector) {
        return new ByName(selector);
    }

    /**
     * Creates a locator for any strategy supported by the server. This is the extension point for driver and
     * plugin modules and for third-party drivers: they should wrap it in a named factory
     * (for example {@code ImagesBy.image(...)}) instead of making their users write the strategy name by hand.
     *
     * @param strategy the name of the locator strategy as the server knows it, e.g. {@code -image}
     * @param value the locator value; must not be empty
     * @return an instance of {@link ByStrategy}
     */
    public static By of(final String strategy, final String value) {
        return of(strategy, value, strategy);
    }

    /**
     * Same as {@link #of(String, String)}, but with a custom name used in the string representation of the locator.
     *
     * @param strategy the name of the locator strategy as the server knows it, e.g. {@code -image}
     * @param value the locator value; must not be empty
     * @param locatorName the name of the factory method, used in the string representation
     * @return an instance of {@link ByStrategy}
     */
    public static By of(final String strategy, final String value, final String locatorName) {
        return new ByStrategy(strategy, value, locatorName);
    }

    /**
     * This type of locator requires the use of the 'customFindModules' capability and a
     * separately-installed element finding plugin.
     *
     * @param selector selector to pass to the custom element finding plugin
     * @return an instance of {@link ByCustom}
     * @since Appium 1.9.2
     */
    public static By custom(final String selector) {
        return new ByCustom(selector);
    }

    /**
     * Locates elements by their accessibility id.
     */
    public static class ByAccessibilityId extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given accessibility id.
         *
         * @param accessibilityId the accessibility id
         */
        public ByAccessibilityId(String accessibilityId) {
            super("accessibility id", accessibilityId, "accessibilityId");
        }
    }

    /**
     * Locates elements by the id (the name on iOS, the resource id on Android).
     */
    public static class ById extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given id.
         *
         * @param selector the element id
         */
        protected ById(String selector) {
            super("id", selector, "id");
        }
    }

    /**
     * Locates elements by the name.
     */
    public static class ByName extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given name.
         *
         * @param selector the element name
         */
        protected ByName(String selector) {
            super("name", selector, "name");
        }
    }

    /**
     * Locates elements by the class name.
     */
    public static class ByClassName extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given class name.
         *
         * @param selector the class name
         */
        protected ByClassName(String selector) {
            super("class name", selector, "className");
        }
    }

    /**
     * Locates elements by a strategy given by its server-side name, see {@link AppiumBy#of(String, String)}.
     */
    public static class ByStrategy extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given strategy.
         *
         * @param strategy the name of the locator strategy
         * @param value the locator value
         * @param locatorName the name of the factory method, used in the string representation
         */
        protected ByStrategy(String strategy, String value, String locatorName) {
            super(requireStrategy(strategy), value, locatorName);
        }

        private static String requireStrategy(String strategy) {
            if (strategy == null || strategy.isEmpty()) {
                throw new IllegalArgumentException("Must supply a not empty locator strategy.");
            }
            return strategy;
        }
    }

    /**
     * Locates elements using a custom element finding plugin.
     */
    public static class ByCustom extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given selector.
         *
         * @param selector the selector to pass to the plugin
         */
        protected ByCustom(String selector) {
            super("-custom", selector, "custom");
        }
    }
}
