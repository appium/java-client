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

package io.appium.java_client.drivers.uiautomator2.battery;

import io.appium.java_client.ExecutesMethod;

/**
 * Provides access to the battery information of the device under test.
 *
 * @param <T> the platform-specific {@link BatteryInfo} type
 */
public interface HasBattery<T extends BatteryInfo> extends ExecutesMethod {

    /**
     * Retrieves battery info from the device under test.
     *
     * @return BatteryInfo instance, containing the battery information
     */
    T getBatteryInfo();
}
