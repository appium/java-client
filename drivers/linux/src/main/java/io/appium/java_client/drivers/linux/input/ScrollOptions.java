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

package io.appium.java_client.drivers.linux.input;

import io.appium.java_client.remote.AppiumWebElement;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsElement;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Where and how far to scroll with the mouse wheel.
 */
public final class ScrollOptions {
    private final Map<String, Object> arguments = new HashMap<>();

    /** Creates options that scroll nowhere until a delta is set. */
    public ScrollOptions() {
    }

    /**
     * Counts the position from the element instead of the current window.
     *
     * @param element the origin; may be wrapped by a decorator or a page object
     * @return self instance for chaining
     * @throws IllegalArgumentException if it is not an element of an Appium driver
     */
    public ScrollOptions setElement(WebElement element) {
        var target = element;
        while (target instanceof WrapsElement) {
            target = ((WrapsElement) target).getWrappedElement();
        }
        if (!(target instanceof AppiumWebElement)) {
            throw new IllegalArgumentException("Not an element of an Appium driver: " + element);
        }
        arguments.put("elementId", ((AppiumWebElement) target).getId());
        return this;
    }

    /**
     * The offset from the origin in pixels.
     *
     * @param x the horizontal offset
     * @param y the vertical offset
     * @return self instance for chaining
     */
    public ScrollOptions setOffset(int x, int y) {
        arguments.put("x", x);
        arguments.put("y", y);
        return this;
    }

    /**
     * How far to scroll in pixels.
     *
     * @param deltaX to the right; negative scrolls left
     * @param deltaY down; negative scrolls up
     * @return self instance for chaining
     */
    public ScrollOptions setDelta(int deltaX, int deltaY) {
        arguments.put("deltaX", deltaX);
        arguments.put("deltaY", deltaY);
        return this;
    }

    /**
     * How long the scroll takes; it is done at once by default.
     *
     * @param duration the duration
     * @return self instance for chaining
     */
    public ScrollOptions setDuration(Duration duration) {
        arguments.put("duration", duration.toMillis());
        return this;
    }

    Map<String, Object> toArguments() {
        return arguments;
    }
}
