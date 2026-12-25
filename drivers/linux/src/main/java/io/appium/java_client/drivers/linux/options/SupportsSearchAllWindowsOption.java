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
 * Support for the {@code searchAllWindows} capability: the scope of lookups.
 *
 * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsSearchAllWindowsOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code searchAllWindows} capability.
     */
    String SEARCH_ALL_WINDOWS_OPTION = "searchAllWindows";

    /**
     * Whether lookups and the page source cover all windows after a window switch. False by default.
     *
     * @param value the capability value.
     * @return self instance for chaining.
     */
    default T setSearchAllWindows(boolean value) {
        return amend(SEARCH_ALL_WINDOWS_OPTION, value);
    }

    /**
     * Keeps searching all windows after a window switch.
     *
     * @return self instance for chaining.
     */
    default T searchAllWindows() {
        return amend(SEARCH_ALL_WINDOWS_OPTION, true);
    }

    /**
     * Gets the {@code searchAllWindows} capability.
     *
     * @return The capability value.
     */
    default Optional<Boolean> doesSearchAllWindows() {
        return new CapabilityReader(this).getBoolean(SEARCH_ALL_WINDOWS_OPTION);
    }
}
