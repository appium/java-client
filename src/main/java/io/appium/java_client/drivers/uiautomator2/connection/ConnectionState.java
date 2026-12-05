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

package io.appium.java_client.drivers.uiautomator2.connection;

/** Network connection state of an Android device, represented as a bit mask. */
public class ConnectionState {
    /** Bit mask of the airplane mode flag. */
    public static final long AIRPLANE_MODE_MASK = 0b001;
    /** Bit mask of the Wi-Fi flag. */
    public static final long WIFI_MASK = 0b010;
    /** Bit mask of the mobile data flag. */
    public static final long DATA_MASK = 0b100;

    private final long bitMask;

    /**
     * Gets the raw connection state bit mask.
     *
     * @return the bit mask combining the airplane mode, Wi-Fi and data flags.
     */
    public long getBitMask() {
        return bitMask;
    }

    /**
     * Creates a connection state from the given bit mask.
     *
     * @param bitMask the bit mask combining the airplane mode, Wi-Fi and data flags.
     */
    public ConnectionState(long bitMask) {
        this.bitMask = bitMask;
    }

    /**
     * Is airplane mode enabled or not.
     *
     * @return true if airplane mode is enabled.
     */
    public boolean isAirplaneModeEnabled() {
        return (bitMask & AIRPLANE_MODE_MASK) != 0;
    }

    /**
     * Is Wi-Fi connection enabled or not.
     *
     * @return true if Wi-Fi connection is enabled.
     */
    public boolean isWiFiEnabled() {
        return (bitMask & WIFI_MASK) != 0;
    }

    /**
     * Is data connection enabled or not.
     *
     * @return true if data connection is enabled.
     */
    public boolean isDataEnabled() {
        return (bitMask & DATA_MASK) != 0;
    }
}

