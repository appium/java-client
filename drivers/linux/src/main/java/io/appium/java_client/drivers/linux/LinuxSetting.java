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

package io.appium.java_client.drivers.linux;

import io.appium.java_client.settings.Setting;

/**
 * The settings of the Linux driver, see
 * <a href="https://appium.github.io/appium-linux-driver/latest/reference/settings/">the settings reference</a>.
 */
public enum LinuxSetting implements Setting {
    /**
     * What a find with more matches than the driver remembers does: {@code "throw"} (default) fails,
     * {@code "truncate"} returns the first matches.
     */
    ELEMENTS_CACHE_OVERFLOW_POLICY("elementsCacheOverflowPolicy");

    private final String name;

    LinuxSetting(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
