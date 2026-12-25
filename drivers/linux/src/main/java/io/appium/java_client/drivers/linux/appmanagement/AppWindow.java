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
 * A window of an application.
 */
public final class AppWindow {
    private final Map<String, Object> data;

    AppWindow(Map<String, Object> data) {
        this.data = data;
    }

    /**
     * The window handle, as {@code getWindowHandles} returns it for the application under test.
     *
     * @return the handle
     */
    public String getHandle() {
        return (String) data.get("handle");
    }

    /**
     * The window title.
     *
     * @return the title
     */
    public String getName() {
        return (String) data.get("name");
    }

    /**
     * Whether it is the active window.
     *
     * @return true if it is active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(data.get("active"));
    }

    /**
     * Whether it is minimized.
     *
     * @return true if it is minimized
     */
    public boolean isMinimized() {
        return Boolean.TRUE.equals(data.get("minimized"));
    }

    /**
     * Whether it is maximized.
     *
     * @return the flag, or empty if the compositor does not tell
     */
    public Optional<Boolean> isMaximized() {
        return Optional.ofNullable((Boolean) data.get("maximized"));
    }

    /**
     * Whether it is full screen.
     *
     * @return the flag, or empty if the compositor does not tell
     */
    public Optional<Boolean> isFullScreen() {
        return Optional.ofNullable((Boolean) data.get("fullscreen"));
    }

    /**
     * The id of the display that shows most of the window.
     *
     * @return the display id, or empty if unknown
     */
    public Optional<String> getDisplayId() {
        return Optional.ofNullable((String) data.get("displayId"));
    }

    @Override
    public String toString() {
        return "AppWindow" + data;
    }
}
