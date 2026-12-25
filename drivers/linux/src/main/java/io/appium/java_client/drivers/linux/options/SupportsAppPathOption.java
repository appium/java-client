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

package io.appium.java_client.drivers.linux.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import io.appium.java_client.remote.options.CapabilityReader;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Support for the {@code appPath} capability: the executable of the application under test.
 *
 * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsAppPathOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code appPath} capability.
     */
    String APP_PATH_OPTION = "appPath";

    /**
     * The executable to launch: an absolute path on the server host, or a name resolved through {@code PATH}.
     * Give it or {@code processId}; without both the session starts without an application.
     *
     * @param value the capability value.
     * @return self instance for chaining.
     */
    default T setAppPath(String value) {
        return amend(APP_PATH_OPTION, value);
    }

    /**
     * Gets the {@code appPath} capability.
     *
     * @return The capability value.
     */
    default Optional<String> getAppPath() {
        return new CapabilityReader(this).get(APP_PATH_OPTION, String.class);
    }
}
