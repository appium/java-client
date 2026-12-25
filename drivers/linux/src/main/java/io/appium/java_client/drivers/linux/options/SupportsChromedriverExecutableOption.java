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
 * Support for the {@code chromedriverExecutable} capability: the Chromedriver of the web views.
 *
 * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsChromedriverExecutableOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code chromedriverExecutable} capability.
     */
    String CHROMEDRIVER_EXECUTABLE_OPTION = "chromedriverExecutable";

    /**
     * The path of the Chromedriver on the server host. It takes priority over {@code chromedriverExecutableDir}.
     *
     * @param value the capability value.
     * @return self instance for chaining.
     */
    default T setChromedriverExecutable(String value) {
        return amend(CHROMEDRIVER_EXECUTABLE_OPTION, value);
    }

    /**
     * Gets the {@code chromedriverExecutable} capability.
     *
     * @return The capability value.
     */
    default Optional<String> getChromedriverExecutable() {
        return new CapabilityReader(this).get(CHROMEDRIVER_EXECUTABLE_OPTION, String.class);
    }
}
