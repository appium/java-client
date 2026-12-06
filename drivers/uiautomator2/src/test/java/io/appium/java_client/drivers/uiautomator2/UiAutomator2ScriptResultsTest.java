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

package io.appium.java_client.drivers.uiautomator2;

import io.appium.java_client.drivers.uiautomator2.appmanagement.ApplicationState;
import io.appium.java_client.drivers.uiautomator2.connection.ConnectionState;
import io.appium.java_client.drivers.uiautomator2.connection.ConnectionStateBuilder;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins how the driver turns the value of a {@code mobile:} script into the return type of the command.
 */
class UiAutomator2ScriptResultsTest {
    private static final String SCRIPT = "POST /session/s1/execute/sync";

    private final StubAppiumServer server = new StubAppiumServer("Android");

    @AfterEach
    void stopServer() {
        server.close();
    }

    /** Creates a driver whose every script returns the given JSON value. */
    private UiAutomator2Driver driverReturning(String jsonValue) {
        server.respond(SCRIPT, "{\"value\":" + jsonValue + "}");
        return new UiAutomator2Driver(server.url(), new UiAutomator2Options());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> scriptArgs() {
        return ((List<Map<String, Object>>) server.lastBody().get("args")).get(0);
    }

    @Test
    void readsTheConnectionState() {
        var driver = driverReturning("{\"wifi\":true,\"data\":false,\"airplaneMode\":true}");

        ConnectionState state = driver.getConnection();

        assertEquals("mobile: getConnectivity", server.lastBody().get("script"));
        assertTrue(state.isWiFiEnabled());
        assertFalse(state.isDataEnabled());
        assertTrue(state.isAirplaneModeEnabled());
    }

    @Test
    void setsTheConnectionStateAndReadsItBack() {
        var driver = driverReturning("{\"wifi\":true,\"data\":true,\"airplaneMode\":false}");

        ConnectionState state = driver.setConnection(
                new ConnectionStateBuilder().withWiFiEnabled().withDataEnabled().build());

        assertEquals(List.of(SCRIPT, SCRIPT), server.requests().subList(server.requests().size() - 2,
                server.requests().size()));
        assertEquals("mobile: getConnectivity", server.lastBody().get("script"));
        assertTrue(state.isWiFiEnabled());
        assertTrue(state.isDataEnabled());
        assertFalse(state.isAirplaneModeEnabled());
    }

    @Test
    void togglesTheOppositeOfTheCurrentConnectivity() {
        var driver = driverReturning("{\"wifi\":true,\"data\":false,\"airplaneMode\":true}");

        driver.toggleWifi();
        assertEquals("mobile: setConnectivity", server.lastBody().get("script"));
        assertEquals(Map.of("wifi", false), scriptArgs());

        driver.toggleData();
        assertEquals(Map.of("data", true), scriptArgs());

        driver.toggleAirplaneMode();
        assertEquals(Map.of("airplaneMode", false), scriptArgs());
    }

    @Test
    void readsTheBatteryInfo() {
        var driver = driverReturning("{\"level\":0.8,\"state\":2}");

        AndroidBatteryInfo info = driver.getBatteryInfo();

        assertEquals("mobile: batteryInfo", server.lastBody().get("script"));
        assertEquals(0.8, info.getLevel());
        assertEquals(AndroidBatteryInfo.BatteryState.CHARGING, info.getState());
    }

    @Test
    void mapsEveryBatteryStateCode() {
        var expected = Map.of(
                1, AndroidBatteryInfo.BatteryState.UNKNOWN,
                2, AndroidBatteryInfo.BatteryState.CHARGING,
                3, AndroidBatteryInfo.BatteryState.DISCHARGING,
                4, AndroidBatteryInfo.BatteryState.NOT_CHARGING,
                5, AndroidBatteryInfo.BatteryState.FULL,
                42, AndroidBatteryInfo.BatteryState.UNKNOWN
        );
        expected.forEach((code, state) -> {
            var driver = driverReturning("{\"level\":1.0,\"state\":" + code + "}");
            assertEquals(state, driver.getBatteryInfo().getState(), "state code " + code);
        });
    }

    @Test
    void returnsTheBooleanOfTheStateChecks() {
        assertTrue(driverReturning("true").isAppInstalled("com.foo"));
        assertFalse(driverReturning("false").isAppInstalled("com.foo"));
        assertTrue(driverReturning("true").isDeviceLocked());
        assertTrue(driverReturning("true").isKeyboardShown());
        assertTrue(driverReturning("true").isLocationServicesEnabled());
        assertTrue(driverReturning("true").terminateApp("com.foo"));
        assertFalse(driverReturning("false").removeApp("com.foo"));
    }

    @Test
    void mapsTheApplicationStateCodes() {
        var expected = List.of(
                ApplicationState.NOT_INSTALLED,
                ApplicationState.NOT_RUNNING,
                ApplicationState.RUNNING_IN_BACKGROUND_SUSPENDED,
                ApplicationState.RUNNING_IN_BACKGROUND,
                ApplicationState.RUNNING_IN_FOREGROUND
        );
        for (int code = 0; code < expected.size(); code++) {
            var driver = driverReturning(String.valueOf(code));
            assertEquals(expected.get(code), driver.queryAppState("com.foo"), "state code " + code);
            assertEquals(Map.of("bundleId", "com.foo", "appId", "com.foo"), scriptArgs());
        }
    }

    @Test
    void unlocksOnlyALockedDevice() {
        var unlocked = driverReturning("false");
        unlocked.unlockDevice();
        assertEquals("mobile: isLocked", server.lastBody().get("script"));

        var locked = driverReturning("true");
        locked.unlockDevice();
        assertEquals("mobile: unlock", server.lastBody().get("script"));
    }

    @Test
    void decodesThePulledFiles() {
        var driver = driverReturning("\"aGVsbG8=\"");

        assertEquals("hello", new String(driver.pullFile("/sdcard/a.txt"), StandardCharsets.UTF_8));
        assertEquals("mobile: pullFile", server.lastBody().get("script"));
        assertEquals(Map.of("remotePath", "/sdcard/a.txt"), scriptArgs());

        assertEquals("hello", new String(driver.pullFolder("/sdcard"), StandardCharsets.UTF_8));
        assertEquals("mobile: pullFolder", server.lastBody().get("script"));
        assertEquals(Map.of("remotePath", "/sdcard"), scriptArgs());
    }

    @Test
    void encodesThePushedFile() throws IOException {
        var driver = driverReturning("null");
        File file = File.createTempFile("pushed", ".txt");
        try {
            Files.writeString(file.toPath(), "hello");

            driver.pushFile("/sdcard/a.txt", file);

            assertEquals("mobile: pushFile", server.lastBody().get("script"));
            assertEquals(Map.of("remotePath", "/sdcard/a.txt", "payload", "aGVsbG8="), scriptArgs());
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }

    @Test
    void decodesTheClipboardText() {
        var driver = driverReturning("\"aGVsbG8=\"");

        assertEquals("hello", driver.getClipboardText());
        assertEquals("mobile: getClipboard", server.lastBody().get("script"));
        assertEquals(Map.of("contentType", "plaintext"), scriptArgs());
    }

    @Test
    void readsTheAppStrings() {
        var driver = driverReturning("{\"app_name\":\"Demo\"}");

        assertEquals(Map.of("app_name", "Demo"), driver.getAppStringMap());
        assertEquals("mobile: getAppStrings", server.lastBody().get("script"));
    }

    @Test
    void readsThePerformanceData() {
        var driver = driverReturning("[[\"user\",\"kernel\"],[\"1\",\"2\"]]");

        List<List<Object>> data = driver.getPerformanceData("com.foo", "cpuinfo", 1000);

        assertEquals(List.of(List.of("user", "kernel"), List.of("1", "2")), data);
        assertEquals("mobile: getPerformanceData", server.lastBody().get("script"));
        assertEquals(Map.of("packageName", "com.foo", "dataType", "cpuinfo"), scriptArgs());
    }

    @Test
    void readsTheSupportedPerformanceDataTypes() {
        var driver = driverReturning("[\"cpuinfo\",\"memoryinfo\"]");

        assertEquals(List.of("cpuinfo", "memoryinfo"), driver.getSupportedPerformanceDataTypes());
        assertEquals("mobile: getPerformanceDataTypes", server.lastBody().get("script"));
    }

    @Test
    void readsTheDeviceDetails() {
        var driver = driverReturning("420");
        assertEquals(420L, driver.getDisplayDensity());
        assertEquals("mobile: getDisplayDensity", server.lastBody().get("script"));

        driver = driverReturning("{\"statusBar\":{\"visible\":true}}");
        assertEquals(Map.of("statusBar", Map.of("visible", true)), driver.getSystemBars());
        assertEquals("mobile: getSystemBars", server.lastBody().get("script"));
    }

    @Test
    void readsTheCurrentActivityAndPackage() {
        var driver = driverReturning("\".ApiDemos\"");
        assertEquals(".ApiDemos", driver.currentActivity());
        assertEquals("mobile: getCurrentActivity", server.lastBody().get("script"));

        driver = driverReturning("\"io.appium.android.apis\"");
        assertEquals("io.appium.android.apis", driver.getCurrentPackage());
        assertEquals("mobile: getCurrentPackage", server.lastBody().get("script"));
    }

    @Test
    void readsTheDeviceTime() {
        var driver = driverReturning("\"2026-12-06T10:00:00+00:00\"");

        assertEquals("2026-12-06T10:00:00+00:00", driver.getDeviceTime());
        assertEquals("mobile: getDeviceTime", server.lastBody().get("script"));
    }
}
