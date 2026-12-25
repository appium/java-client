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
 * Support for the {@code webviewEnabled} capability: the web view contexts.
 *
 * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsWebviewEnabledOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code webviewEnabled} capability.
     */
    String WEBVIEW_ENABLED_OPTION = "webviewEnabled";

    /**
     * Whether to make the web views of a Chromium based app (Electron, Chrome, CEF) available as contexts.
     *
     * @param value the capability value.
     * @return self instance for chaining.
     */
    default T setWebviewEnabled(boolean value) {
        return amend(WEBVIEW_ENABLED_OPTION, value);
    }

    /**
     * Makes the web views of the application under test available as contexts.
     *
     * @return self instance for chaining.
     */
    default T enableWebview() {
        return amend(WEBVIEW_ENABLED_OPTION, true);
    }

    /**
     * Gets the {@code webviewEnabled} capability.
     *
     * @return The capability value.
     */
    default Optional<Boolean> isWebviewEnabled() {
        return new CapabilityReader(this).getBoolean(WEBVIEW_ENABLED_OPTION);
    }
}
