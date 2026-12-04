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

package io.appium.java_client.plugins.executedriver;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static java.util.Locale.ROOT;
import static java.util.Objects.requireNonNull;
import static java.util.Optional.ofNullable;

/**
 * Options of the driver script execution.
 */
public class ScriptOptions {
    /**
     * Creates a new instance.
     */
    public ScriptOptions() {
    }

    private ScriptType scriptType;
    private Long timeoutMs;

    /**
     * Sets the script type.
     *
     * @param type the actual script type
     * @return self instance for chaining
     */
    public ScriptOptions withScriptType(ScriptType type) {
        this.scriptType = requireNonNull(type);
        return this;
    }

    /**
     * Sets the script execution timeout.
     * If this is not set then the maximum duration of the script
     * is not limited (e. g. may block forever).
     *
     * @param timeoutMs the timeout in milliseconds
     * @return self instance for chaining
     */
    public ScriptOptions withTimeout(long timeoutMs) {
        this.timeoutMs = timeoutMs;
        return this;
    }

    /**
     * Builds a values map for further usage in HTTP requests to Appium.
     *
     * @return The map containing the provided options
     */
    public Map<String, Object> build() {
        var map = new HashMap<String, Object>();
        ofNullable(scriptType).ifPresent(x -> map.put("type", x.name().toLowerCase(ROOT)));
        ofNullable(timeoutMs).ifPresent(x -> map.put("timeout", x));
        return Collections.unmodifiableMap(map);
    }
}
