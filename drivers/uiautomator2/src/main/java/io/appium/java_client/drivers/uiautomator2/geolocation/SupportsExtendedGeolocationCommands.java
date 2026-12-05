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

package io.appium.java_client.drivers.uiautomator2.geolocation;

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Commands;

import java.util.Map;

/** Provides setting of the geo location with the extended Android parameters. */
public interface SupportsExtendedGeolocationCommands extends ExecutesMethod {

    /**
     * Allows to set geo location with extended parameters
     * available for Android platform.
     *
     * @param location The location object to set.
     */
    default void setLocation(AndroidGeoLocation location) {
        CommandExecutionHelper.execute(this, Map.entry(UiAutomator2Commands.SET_LOCATION,
                Map.of("location", location.build())
        ));
    }
}
