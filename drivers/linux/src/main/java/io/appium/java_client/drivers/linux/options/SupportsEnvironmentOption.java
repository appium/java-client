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
import org.openqa.selenium.Capabilities;

import java.util.Map;
import java.util.Optional;

/**
 * Support for the {@code environment} capability: the environment of the launched app.
 *
 * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsEnvironmentOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code environment} capability.
     */
    String ENVIRONMENT_OPTION = "environment";

    /**
     * Extra environment variables of the launched app. The driver sets the accessibility variables itself,
     * and these can override them.
     *
     * @param environment the variables by their names.
     * @return self instance for chaining.
     */
    default T setEnvironment(Map<String, String> environment) {
        return amend(ENVIRONMENT_OPTION, environment);
    }

    /**
     * Gets the {@code environment} capability.
     *
     * @return The environment variables.
     */
    default Optional<Map<String, String>> getEnvironment() {
        //noinspection unchecked
        return Optional.ofNullable((Map<String, String>) getCapability(ENVIRONMENT_OPTION));
    }
}
