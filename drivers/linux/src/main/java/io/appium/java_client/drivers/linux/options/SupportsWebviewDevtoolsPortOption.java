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
 * Support for the {@code webviewDevtoolsPort} capability: the debugging port of the web views.
 *
 * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsWebviewDevtoolsPortOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code webviewDevtoolsPort} capability.
     */
    String WEBVIEW_DEVTOOLS_PORT_OPTION = "webviewDevtoolsPort";

    /**
     * The debugging port of the web views. Required with {@code noReset} or {@code processId}; otherwise a free
     * port in 10900-11000 is chosen by default.
     *
     * @param value the capability value.
     * @return self instance for chaining.
     */
    default T setWebviewDevtoolsPort(int value) {
        return amend(WEBVIEW_DEVTOOLS_PORT_OPTION, value);
    }

    /**
     * Gets the {@code webviewDevtoolsPort} capability.
     *
     * @return The capability value.
     */
    default Optional<Integer> getWebviewDevtoolsPort() {
        return new CapabilityReader(this).getInteger(WEBVIEW_DEVTOOLS_PORT_OPTION);
    }
}
