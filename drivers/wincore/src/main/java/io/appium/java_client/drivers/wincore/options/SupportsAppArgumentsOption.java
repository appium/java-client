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

package io.appium.java_client.drivers.wincore.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Support for the {@code appArguments} capability: the command line arguments for the application under test.
  *
  * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsAppArgumentsOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code appArguments} capability.
     */
    String APP_ARGUMENTS_OPTION = "appArguments";

    /**
     * Application arguments string.
     *
     * @param args E.g. "/?"
     * @return self instance for chaining.
     */
    default T setAppArguments(String args) {
        return amend(APP_ARGUMENTS_OPTION, args);
    }

    /**
     * Get application arguments.
     *
     * @return Application arguments.
     * @deprecated Misnamed getter, use {@link #getAppArguments()} instead.
     */
    @Deprecated
    default Optional<String> setAppArguments() {
        return getAppArguments();
    }

    /**
     * Get application arguments.
     *
     * @return Application arguments.
     */
    default Optional<String> getAppArguments() {
        return Optional.ofNullable((String) getCapability(APP_ARGUMENTS_OPTION));
    }
}
