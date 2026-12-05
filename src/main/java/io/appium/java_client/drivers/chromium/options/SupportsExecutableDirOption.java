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
 * Support for the {@code executableDir} capability: the directory where Chrome driver executables are stored.
  *
  * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsExecutableDirOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code executableDir} capability.
     */
    String EXECUTABLE_DIR = "executableDir";

    /**
     * A directory containing any number of chromedriver/msedgedriver binaries.
     * If set, the driver will search it for the binary matching the browser version.
     *
     * @param directory of chromedriver/msedgedriver binaries.
     * @return self instance for chaining.
     */
    default T setExecutableDir(String directory) {
        return amend(EXECUTABLE_DIR, directory);
    }

    /**
     * Get the directory containing chromedriver/msedgedriver binaries.
     *
     * @return directory of the driver binaries.
     */
    default Optional<String> getExecutableDir() {
        return Optional.ofNullable((String) getCapability(EXECUTABLE_DIR));
    }
}
