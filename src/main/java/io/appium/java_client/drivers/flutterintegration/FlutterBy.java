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

package io.appium.java_client.drivers.flutterintegration;

import io.appium.java_client.AppiumBy;

import java.io.Serializable;
import java.util.Map;

/**
 * The locator strategies of the Flutter integration driver. It extends {@link AppiumBy} only to inherit its
 * static factories, so one import is enough.
 */
public abstract class FlutterBy extends AppiumBy {
    /**
     * Creates a new Flutter locator.
     *
     * @param selector the name of the locator strategy
     * @param locatorString the locator value
     * @param locatorName the name of the factory method, used in the string representation
     */
    protected FlutterBy(String selector, String locatorString, String locatorName) {
        super(selector, locatorString, locatorName);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode.
     *
     * @param selector is the value defined to the key attribute of the flutter element
     * @return an instance of {@link ByFlutterKey}
     */
    public static FlutterBy flutterKey(final String selector) {
        return new ByFlutterKey(selector);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode.
     *
     * @param selector is the Type of widget mounted in the app tree
     * @return an instance of {@link ByFlutterType}
     */
    public static FlutterBy flutterType(final String selector) {
        return new ByFlutterType(selector);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode.
     *
     * @param selector is the text that is present on the widget
     * @return an instance of {@link ByFlutterText}
     */
    public static FlutterBy flutterText(final String selector) {
        return new ByFlutterText(selector);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode.
     *
     * @param selector is the text that is partially present on the widget
     * @return an instance of {@link ByFlutterTextContaining}
     */
    public static FlutterBy flutterTextContaining(final String selector) {
        return new ByFlutterTextContaining(selector);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode.
     *
     * @param semanticsLabel represents the value assigned to the label attribute of semantics element
     * @return an instance of {@link ByFlutterSemanticsLabel}
     */
    public static FlutterBy flutterSemanticsLabel(final String semanticsLabel) {
        return new ByFlutterSemanticsLabel(semanticsLabel);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode since version 1.4.0.
     *
     * @param of represents the parent widget locator
     * @param matching represents the descendant widget locator to match
     * @param matchRoot determines whether to include the root widget in the search
     * @param skipOffstage determines whether to skip offstage widgets
     * @return an instance of {@link ByFlutterDescendant}
     */
    public static FlutterBy flutterDescendant(
            final FlutterBy of,
            final FlutterBy matching,
            boolean matchRoot,
            boolean skipOffstage) {
        return new ByFlutterDescendant(of, matching, matchRoot, skipOffstage);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode since version 1.4.0.
     *
     * @param of represents the parent widget locator
     * @param matching represents the descendant widget locator to match
     * @return an instance of {@link ByFlutterDescendant}
     */
    public static FlutterBy flutterDescendant(final FlutterBy of, final FlutterBy matching) {
        return flutterDescendant(of, matching, false, true);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode since version 1.4.0.
     *
     * @param of represents the child widget locator
     * @param matching represents the ancestor widget locator to match
     * @param matchRoot determines whether to include the root widget in the search
     * @return an instance of {@link ByFlutterAncestor}
     */
    public static FlutterBy flutterAncestor(final FlutterBy of, final FlutterBy matching, boolean matchRoot) {
        return new ByFlutterAncestor(of, matching, matchRoot);
    }

    /**
     * This locator strategy is available in FlutterIntegration Driver mode since version 1.4.0.
     *
     * @param of represents the child widget locator
     * @param matching represents the ancestor widget locator to match
     * @return an instance of {@link ByFlutterAncestor}
     */
    public static FlutterBy flutterAncestor(final FlutterBy of, final FlutterBy matching) {
        return flutterAncestor(of, matching, false);
    }

    /**
     * Locates Flutter widgets by their type.
     */
    public static class ByFlutterType extends FlutterBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByFlutterType(String locatorString) {
            super("-flutter type", locatorString, "flutterType");
        }
    }

    /**
     * Locates Flutter widgets by the value of their key.
     */
    public static class ByFlutterKey extends FlutterBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByFlutterKey(String locatorString) {
            super("-flutter key", locatorString, "flutterKey");
        }
    }

    /**
     * Locates Flutter widgets by their semantics label.
     */
    public static class ByFlutterSemanticsLabel extends FlutterBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByFlutterSemanticsLabel(String locatorString) {
            super("-flutter semantics label", locatorString, "flutterSemanticsLabel");
        }
    }

    /**
     * Locates Flutter widgets by their text.
     */
    public static class ByFlutterText extends FlutterBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByFlutterText(String locatorString) {
            super("-flutter text", locatorString, "flutterText");
        }
    }

    /**
     * Locates Flutter widgets by a part of their text.
     */
    public static class ByFlutterTextContaining extends FlutterBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByFlutterTextContaining(String locatorString) {
            super("-flutter text containing", locatorString, "flutterTextContaining");
        }
    }

    /**
     * Locates Flutter widgets that are descendants of another widget.
     */
    public static class ByFlutterDescendant extends FlutterByHierarchy implements Serializable {
        /**
         * Creates a new instance for the given locators.
         *
         * @param of the parent widget locator
         * @param matching the descendant widget locator to match
         * @param matchRoot whether to include the root widget in the search
         * @param skipOffstage whether to skip offstage widgets
         */
        protected ByFlutterDescendant(FlutterBy of, FlutterBy matching, boolean matchRoot, boolean skipOffstage) {
            super(
                    "-flutter descendant",
                    of,
                    matching,
                    Map.of("matchRoot", matchRoot, "skipOffstage", skipOffstage), "flutterDescendant");
        }
    }

    /**
     * Locates Flutter widgets that are ancestors of another widget.
     */
    public static class ByFlutterAncestor extends FlutterByHierarchy implements Serializable {
        /**
         * Creates a new instance for the given locators.
         *
         * @param of the child widget locator
         * @param matching the ancestor widget locator to match
         * @param matchRoot whether to include the root widget in the search
         */
        protected ByFlutterAncestor(FlutterBy of, FlutterBy matching, boolean matchRoot) {
            super(
                    "-flutter ancestor",
                    of,
                    matching,
                    Map.of("matchRoot", matchRoot), "flutterAncestor");
        }
    }
}
