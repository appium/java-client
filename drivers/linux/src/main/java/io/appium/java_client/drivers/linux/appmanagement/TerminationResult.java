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

import java.util.List;
import java.util.Map;

/**
 * The result of terminating an application.
 */
public final class TerminationResult {
    private final boolean terminated;
    private final List<String> windows;

    TerminationResult(Map<String, Object> data) {
        this.terminated = Boolean.TRUE.equals(data.get("terminated"));
        //noinspection unchecked
        this.windows = List.copyOf((List<String>) data.get("windows"));
    }

    /**
     * Whether the application was running.
     *
     * @return true if it was terminated
     */
    public boolean isTerminated() {
        return terminated;
    }

    /**
     * The handles of the windows that went away with the application.
     *
     * @return the window handles
     */
    public List<String> getWindows() {
        return windows;
    }
}
