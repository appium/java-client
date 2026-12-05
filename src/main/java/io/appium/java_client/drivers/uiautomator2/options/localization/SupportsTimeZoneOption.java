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

package io.appium.java_client.drivers.uiautomator2.options.localization;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * Provides getters and setters for the {@code timeZone} capability.
 *
 * @param <T> options type, used for chaining.
 */
public interface SupportsTimeZoneOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /**
     * Name of the {@code timeZone} capability.
     */
    String TIME_ZONE_OPTION = "timeZone";

    /**
     * Sets the time zone identifier used to override the device time zone.
     *
     * @param timeZone Valid TZ database identifier, for example {@code America/New_York}.
     * @return self instance for chaining.
     */
    default T setTimeZone(String timeZone) {
        return amend(TIME_ZONE_OPTION, timeZone);
    }

    /**
     * Get the time zone identifier configured for the device.
     *
     * @return Time zone identifier.
     */
    default Optional<String> getTimeZone() {
        return Optional.ofNullable((String) getCapability(TIME_ZONE_OPTION));
    }
}
