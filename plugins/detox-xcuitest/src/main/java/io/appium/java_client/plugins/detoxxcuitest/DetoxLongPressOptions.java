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

/** Where and how long to press. */
public final class DetoxLongPressOptions {
    private final Map<String, Object> arguments = new HashMap<>();

    /** Creates options with the defaults of the plugin. */
    public DetoxLongPressOptions() {
    }

    /**
     * How long to press.
     *
     * @param duration not negative; the default is the one of Detox
     * @return self instance for chaining
     */
    public DetoxLongPressOptions setDuration(Duration duration) {
        arguments.put("duration", DetoxArgs.millis(duration, "The duration"));
        return this;
    }

    /**
     * The point to press, in the coordinates of the element.
     *
     * @param x points from the left edge of the element
     * @param y points from the top edge of the element
     * @return self instance for chaining
     */
    public DetoxLongPressOptions setPoint(double x, double y) {
        arguments.put("x", DetoxArgs.finite(x, "x"));
        arguments.put("y", DetoxArgs.finite(y, "y"));
        return this;
    }

    Map<String, Object> toArguments() {
        return arguments;
    }
}
