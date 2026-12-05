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

package io.appium.java_client.drivers.gecko.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

import static java.util.Locale.ROOT;

/**
 * Support for the {@code verbosity} capability: the Geckodriver log verbosity level.
  *
  * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsVerbosityOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code verbosity} capability.
     */
    String VERBOSITY_OPTION = "verbosity";

    /**
     * The verbosity level of driver logging.
     * By default, minimum verbosity is applied.
     *
     * @param verbosity Verbosity value.
     * @return self instance for chaining.
     */
    default T setVerbosity(Verbosity verbosity) {
        return amend(VERBOSITY_OPTION, verbosity.name().toLowerCase(ROOT));
    }

    /**
     * Get the verbosity level of driver logging.
     *
     * @return Verbosity value.
     */
    default Optional<Verbosity> getVerbosity() {
        return Optional.ofNullable(getCapability(VERBOSITY_OPTION))
                .map(String::valueOf)
                .map(verbosity -> verbosity.toUpperCase(ROOT))
                .map(Verbosity::valueOf);
    }
}
