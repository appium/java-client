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

package io.appium.java_client.drivers.uiautomator2.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import io.appium.java_client.remote.options.CapabilityReader;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Support for the {@code skipLogCapture} capability: whether the driver skips capturing device logs.
 * Only the XCUITest driver defines it; Android drivers use {@code skipLogcatCapture}.
  *
  * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsSkipLogCaptureOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code skipLogCapture} capability.
     */
    String SKIP_LOG_CAPTURE_OPTION = "skipLogCapture";

    /**
     * Skips capturing system logs.
     *
     * @return self instance for chaining.
     */
    default T skipLogCapture() {
        return amend(SKIP_LOG_CAPTURE_OPTION, true);
    }

    /**
     * Skips to start capturing system logs. Log-related commands won't work
     * if the capability is enabled. Defaults to false.
     *
     * @param value Set it to true in order to skip system log capture.
     * @return self instance for chaining.
     */
    default T setSkipLogCapture(boolean value) {
        return amend(SKIP_LOG_CAPTURE_OPTION, value);
    }

    /**
     * Get whether to skip capturing system logs.
     *
     * @return True or false.
     */
    default Optional<Boolean> doesSkipLogCapture() {
        return new CapabilityReader(this).getBoolean(SKIP_LOG_CAPTURE_OPTION);
    }
}
