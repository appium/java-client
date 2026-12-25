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
import java.util.Optional;

/**
 * An application that is registered on the accessibility bus.
 */
public final class AccessibleApplication {
    private final Map<String, Object> data;

    AccessibleApplication(Map<String, Object> data) {
        this.data = data;
    }

    /**
     * The accessible name of the application.
     *
     * @return the name
     */
    public String getName() {
        return (String) data.get("name");
    }

    /**
     * The process that owns the application.
     *
     * @return the process id, or empty if unknown
     */
    public Optional<Long> getProcessId() {
        return Optional.ofNullable((Number) data.get("pid")).map(Number::longValue);
    }

    @Override
    public String toString() {
        return "AccessibleApplication{name=" + getName() + ", pid=" + data.get("pid") + "}";
    }
}
