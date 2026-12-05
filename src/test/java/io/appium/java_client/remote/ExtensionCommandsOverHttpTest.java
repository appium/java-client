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

package io.appium.java_client.remote;

import io.appium.java_client.drivers.uiautomator2.PowerACState;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks the commands that the drivers send for the features that have `mobile:` or `windows:` extensions
 * or only the driver-level commands.
 */
class ExtensionCommandsOverHttpTest {
    private final StubAppiumServer server = new StubAppiumServer("Android")
            .respond("POST /session/s1/appium/start_recording_screen", "{\"value\":\"\"}")
            .respond("GET /session/s1/location", "{\"value\":{\"latitude\":1,\"longitude\":2,\"altitude\":3}}");

    @AfterEach
    void stopServer() {
        server.close();
    }

    @Test
    void emulatorPowerStateUsesTheDriverExtension() {
        var driver = new UiAutomator2Driver(server.url(), new UiAutomator2Options());

        driver.setPowerAC(PowerACState.OFF);

        assertEquals("POST /session/s1/execute/sync", server.lastRequest());
        assertEquals("mobile: powerAc", server.lastBody().get("script"));
        assertEquals(List.of(Map.of("state", "off")), server.lastBody().get("args"));
    }

    @Test
    void driverRoutesAreRegisteredByTheDriverClass() {
        var driver = new UiAutomator2Driver(server.url(), new UiAutomator2Options());

        driver.startRecordingScreen();
        assertEquals("POST /session/s1/appium/start_recording_screen", server.lastRequest());

        driver.getLocation();
        assertEquals("GET /session/s1/location", server.lastRequest());
    }
}
