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

package io.appium.java_client.drivers.chromium.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Support for the {@code executable} capability: the path to a custom Chrome driver executable.
  *
  * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsExecutableOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code executable} capability.
     */
    String EXECUTABLE = "executable";

    /**
     * The absolute path to a chromedriver/msedgedriver binary.
     * If set, the driver will use it instead of its own binary.
     *
     * @param path absolute path to the binary.
     * @return self instance for chaining.
     */
    default T setExecutable(String path) {
        return amend(EXECUTABLE, path);
    }

    /**
     * Get the absolute path to a chromedriver/msedgedriver binary.
     *
     * @return executable absolute path.
     */
    default Optional<String> getExecutable() {
        return Optional.ofNullable((String) getCapability(EXECUTABLE));
    }
}
