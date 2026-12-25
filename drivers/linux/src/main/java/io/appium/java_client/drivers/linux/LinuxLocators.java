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

package io.appium.java_client.drivers.linux;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.io.Serializable;

/**
 * The locator strategies of the Linux driver. It extends {@link AppiumBy} only to inherit its
 * static factories, so one import is enough. The syntax of both strategies is described in
 * <a href="https://appium.github.io/appium-linux-driver/latest/reference/predicate-and-class-chain/">
 * the documentation</a>.
 */
public abstract class LinuxLocators extends AppiumBy {
    /**
     * Creates a new locator.
     *
     * @param selector the name of the locator strategy
     * @param locatorString the locator value
     * @param locatorName the name of the factory method, used in the string representation
     */
    protected LinuxLocators(String selector, String locatorString, String locatorName) {
        super(selector, locatorString, locatorName);
    }

    /**
     * Finds elements by a predicate over their properties.
     *
     * @param predicate e.g. {@code role == 'button' AND name BEGINSWITH 'Sub'}
     * @return an instance of {@link ByLinuxPredicateString}
     */
    public static By linuxPredicateString(final String predicate) {
        return new ByLinuxPredicateString(predicate);
    }

    /**
     * Finds elements by a chain of role names with predicates and indexes.
     *
     * @param classChain e.g. {@code **&#47;frame/button[2]}
     * @return an instance of {@link ByLinuxClassChain}
     */
    public static By linuxClassChain(final String classChain) {
        return new ByLinuxClassChain(classChain);
    }

    /**
     * Locates elements by a predicate string (Linux driver only).
     */
    public static class ByLinuxPredicateString extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByLinuxPredicateString(String locatorString) {
            super("-linux predicate string", locatorString, "linuxPredicateString");
        }
    }

    /**
     * Locates elements by a class chain (Linux driver only).
     */
    public static class ByLinuxClassChain extends AppiumBy implements Serializable {
        /**
         * Creates a new instance for the given locator.
         *
         * @param locatorString the locator string
         */
        protected ByLinuxClassChain(String locatorString) {
            super("-linux class chain", locatorString, "linuxClassChain");
        }
    }
}
