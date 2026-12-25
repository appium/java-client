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

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/** How to drag an element onto another one. */
public final class DetoxDragOptions {
    private final Map<String, Object> arguments = new HashMap<>();

    /** Creates options with the defaults of the plugin. */
    public DetoxDragOptions() {
    }

    /**
     * Where the gesture starts, as fractions of the size of the element.
     *
     * @param x from 0 (left) to 1 (right)
     * @param y from 0 (top) to 1 (bottom)
     * @return self instance for chaining
     */
    public DetoxDragOptions setStartPoint(double x, double y) {
        arguments.put("startX", DetoxArgs.fraction(x, "startX"));
        arguments.put("startY", DetoxArgs.fraction(y, "startY"));
        return this;
    }

    /**
     * Where to drop, as fractions of the size of the target element; its center by default.
     *
     * @param x from 0 (left) to 1 (right)
     * @param y from 0 (top) to 1 (bottom)
     * @return self instance for chaining
     */
    public DetoxDragOptions setEndPoint(double x, double y) {
        arguments.put("endX", DetoxArgs.fraction(x, "endX"));
        arguments.put("endY", DetoxArgs.fraction(y, "endY"));
        return this;
    }

    /**
     * How fast the gesture is.
     *
     * @param speed the speed
     * @return self instance for chaining
     */
    public DetoxDragOptions setSpeed(DetoxSpeed speed) {
        arguments.put("speed", speed.getName());
        return this;
    }

    /**
     * How long to hold over the target before dropping.
     *
     * @param duration not negative, 1 second by default
     * @return self instance for chaining
     */
    public DetoxDragOptions setHoldDuration(Duration duration) {
        arguments.put("holdDuration", DetoxArgs.millis(duration, "The hold duration"));
        return this;
    }

    Map<String, Object> toArguments() {
        return arguments;
    }
}
