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

import java.time.Duration;
import java.util.Optional;

/**
 * Support for the {@code launchTimeout} capability: how long to wait for the application.
 *
 * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsLaunchTimeoutOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code launchTimeout} capability.
     */
    String LAUNCH_TIMEOUT_OPTION = "launchTimeout";

    /**
     * How long to wait for the app to appear on the accessibility bus, and again for its tree to settle.
     * 20 seconds by default.
     *
     * @param value the capability value.
     * @return self instance for chaining.
     */
    default T setLaunchTimeout(Duration value) {
        return amend(LAUNCH_TIMEOUT_OPTION, value.toMillis());
    }

    /**
     * Gets the {@code launchTimeout} capability.
     *
     * @return The capability value.
     */
    default Optional<Duration> getLaunchTimeout() {
        return new CapabilityReader(this).getDuration(LAUNCH_TIMEOUT_OPTION);
    }
}
