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
import java.util.stream.Collectors;

/**
 * The state of an application and its windows.
 */
public final class ApplicationStatus {
    private final ApplicationState state;
    private final List<AppWindow> windows;

    ApplicationStatus(Map<String, Object> data) {
        this.state = ApplicationState.ofCode(((Number) data.get("state")).longValue());
        //noinspection unchecked
        this.windows = ((List<Map<String, Object>>) data.get("windows")).stream()
                .map(AppWindow::new)
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * The state of the application.
     *
     * @return the state
     */
    public ApplicationState getState() {
        return state;
    }

    /**
     * The windows of the application; empty if it is not running.
     *
     * @return the windows
     */
    public List<AppWindow> getWindows() {
        return windows;
    }
}
