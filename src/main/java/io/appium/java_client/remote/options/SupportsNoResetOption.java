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

package io.appium.java_client.remote.options;

import org.openqa.selenium.Capabilities;

import java.util.Optional;

import static io.appium.java_client.remote.options.BaseOptions.CapabilityHelpers.toSafeBoolean;

/**
 * Support for the {@code noReset} capability: whether the application state is preserved between sessions.
  *
  * @param <T> the concrete options type, returned for chaining
 */
public interface SupportsNoResetOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code noReset} capability.
     */
    String NO_RESET_OPTION = "noReset";

    /**
     * Set the app not to do a reset. Cannot be combined with {@code fullReset}.
     *
     * @return self instance for chaining.
     */
    default T noReset() {
        return setNoReset(true);
    }

    /**
     * Set whether the app does not do a reset. Cannot be combined with {@code fullReset}.
     *
     * @param bool is whether the app does not do a reset.
     * @return self instance for chaining.
     */
    default T setNoReset(boolean bool) {
        return amend(NO_RESET_OPTION, bool);
    }

    /**
     * Get whether the app does not do a reset.
     *
     * @return true if the app does not do a reset.
     */
    default Optional<Boolean> doesNoReset() {
        return Optional.ofNullable(toSafeBoolean(getCapability(NO_RESET_OPTION)));
    }
}
