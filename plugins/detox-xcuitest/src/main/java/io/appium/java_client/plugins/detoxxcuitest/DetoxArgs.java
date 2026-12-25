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

package io.appium.java_client.plugins.detoxxcuitest;

import io.appium.java_client.remote.AppiumWebElement;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsElement;

import java.time.Duration;

import static java.util.Objects.requireNonNull;

/** The checks of the arguments that the plugin would reject, so that a mistake fails before the request. */
final class DetoxArgs {
    private DetoxArgs() {
    }

    static String elementId(WebElement element) {
        var target = requireNonNull(element, "Element");
        while (target instanceof WrapsElement) {
            target = ((WrapsElement) target).getWrappedElement();
        }
        if (!(target instanceof AppiumWebElement)) {
            throw new IllegalArgumentException("Not an element of an Appium driver: " + element);
        }
        return ((AppiumWebElement) target).getId();
    }

    static long millis(Duration duration, String what) {
        if (requireNonNull(duration, what).isNegative()) {
            throw new IllegalArgumentException(what + " must not be negative");
        }
        return duration.toMillis();
    }

    static double finite(double value, String what) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(what + " must be a finite number");
        }
        return value;
    }

    static double fraction(double value, String what) {
        if (!(value >= 0 && value <= 1)) {
            throw new IllegalArgumentException(what + " must be between 0 and 1: " + value);
        }
        return value;
    }

    static int atLeast(int value, int min, String what) {
        if (value < min) {
            throw new IllegalArgumentException(what + " must be at least " + min + ": " + value);
        }
        return value;
    }
}
