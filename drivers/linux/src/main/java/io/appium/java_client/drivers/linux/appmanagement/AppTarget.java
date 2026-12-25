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

package io.appium.java_client.drivers.linux.appmanagement;

import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * Names an application by its executable or by the id of a running process.
 */
public final class AppTarget {
    private final Map<String, Object> arguments;

    private AppTarget(String name, Object value) {
        this.arguments = Map.of(name, value);
    }

    /**
     * Names an application by its executable.
     *
     * @param appPath an absolute path on the server host, or a name resolved through {@code PATH}
     * @return the target
     */
    public static AppTarget path(String appPath) {
        if (requireNonNull(appPath, "appPath").isBlank()) {
            throw new IllegalArgumentException("appPath must not be blank");
        }
        return new AppTarget("appPath", appPath);
    }

    /**
     * Names an application by a running process, or a parent of it.
     *
     * @param processId the process id
     * @return the target
     */
    public static AppTarget process(long processId) {
        if (processId <= 0) {
            throw new IllegalArgumentException("processId must be positive");
        }
        return new AppTarget("processId", processId);
    }

    Map<String, Object> toArguments() {
        return arguments;
    }
}
