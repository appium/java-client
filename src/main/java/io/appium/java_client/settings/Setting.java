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

package io.appium.java_client.settings;

import io.appium.java_client.annotations.ExtensionApi;

/**
 * An Appium setting that can be set and toggled during a test session. Drivers and plugins
 * implement it with their own enums, for example {@code AndroidSetting}, {@code XCUITestSetting} or
 * {@code ImagesSetting}.
 * <br>
 * <a href="https://appium.io/docs/en/advanced-concepts/settings/">
 *   https://appium.io/docs/en/advanced-concepts/settings/</a>
 */
@ExtensionApi
public interface Setting {

    /**
     * The name of the setting as the server knows it.
     *
     * @return the setting name
     */
    String getName();

    /**
     * Creates a setting for a name that has no enum, e.g. a setting of a third-party driver or plugin.
     *
     * @param name the name of the setting as the server knows it; must not be empty
     * @return a setting with the given name
     */
    static Setting of(String name) {
        return new NamedSetting(name);
    }
}
