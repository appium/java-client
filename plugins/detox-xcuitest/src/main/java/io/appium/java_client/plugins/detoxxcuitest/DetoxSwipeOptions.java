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

import java.util.HashMap;
import java.util.Map;

/** How to swipe across an element. */
public final class DetoxSwipeOptions {
    private final Map<String, Object> arguments = new HashMap<>();

    /** Creates options with the defaults of the plugin. */
    public DetoxSwipeOptions() {
    }

    /**
     * How fast the gesture is.
     *
     * @param speed the speed
     * @return self instance for chaining
     */
    public DetoxSwipeOptions setSpeed(DetoxSpeed speed) {
        arguments.put("speed", speed.getName());
        return this;
    }

    /**
     * How far to swipe, as a fraction of the size of the element.
     *
     * @param offset from 0 to 1, the default is 0.75
     * @return self instance for chaining
     */
    public DetoxSwipeOptions setOffset(double offset) {
        arguments.put("offset", DetoxArgs.fraction(offset, "offset"));
        return this;
    }

    /**
     * Where the gesture starts, as fractions of the size of the element.
     *
     * @param x from 0 (left) to 1 (right)
     * @param y from 0 (top) to 1 (bottom)
     * @return self instance for chaining
     */
    public DetoxSwipeOptions setStartPoint(double x, double y) {
        arguments.put("startX", DetoxArgs.fraction(x, "startX"));
        arguments.put("startY", DetoxArgs.fraction(y, "startY"));
        return this;
    }

    Map<String, Object> toArguments() {
        return arguments;
    }
}
