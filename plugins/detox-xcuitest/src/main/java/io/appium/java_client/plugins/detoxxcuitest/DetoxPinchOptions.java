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

/** How to pinch. The default speed is fast for a pinch by scale and slow for a pinch by direction. */
public final class DetoxPinchOptions {
    private final Map<String, Object> arguments = new HashMap<>();

    /** Creates options with the defaults of the plugin. */
    public DetoxPinchOptions() {
    }

    /**
     * How fast the gesture is.
     *
     * @param speed the speed
     * @return self instance for chaining
     */
    public DetoxPinchOptions setSpeed(DetoxSpeed speed) {
        arguments.put("speed", speed.getName());
        return this;
    }

    /**
     * The angle of the line between the fingers.
     *
     * @param radians the angle, 0 by default
     * @return self instance for chaining
     */
    public DetoxPinchOptions setAngle(double radians) {
        arguments.put("angle", DetoxArgs.finite(radians, "angle"));
        return this;
    }

    Map<String, Object> toArguments() {
        return arguments;
    }
}
