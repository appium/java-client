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

package io.appium.java_client.drivers.xcuitest;

import io.appium.java_client.drivers.xcuitest.appmanagement.ApplicationState;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins how the driver turns the value of a {@code mobile:} script into the return type of the command.
 */
class XCUITestScriptResultsTest {
    private static final String SCRIPT = "POST /session/s1/execute/sync";

    private final StubAppiumServer server = new StubAppiumServer("iOS");

    @AfterEach
    void stopServer() {
        server.close();
    }

    /** Creates a driver whose every script returns the given JSON value. */
    private XCUITestDriver driverReturning(String jsonValue) {
        server.respond(SCRIPT, "{\"value\":" + jsonValue + "}");
        return new XCUITestDriver(server.url(), new XCUITestOptions());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> scriptArgs() {
        return ((List<Map<String, Object>>) server.lastBody().get("args")).get(0);
    }

    @Test
    void readsTheBatteryInfo() {
        var driver = driverReturning("{\"level\":0.5,\"state\":2}");

        XCUITestBatteryInfo info = driver.getBatteryInfo();

        assertEquals("mobile: batteryInfo", server.lastBody().get("script"));
        assertEquals(0.5, info.getLevel());
        assertEquals(XCUITestBatteryInfo.BatteryState.CHARGING, info.getState());
    }

    @Test
    void mapsEveryBatteryStateCode() {
        var expected = Map.of(
                0, XCUITestBatteryInfo.BatteryState.UNKNOWN,
                1, XCUITestBatteryInfo.BatteryState.UNPLUGGED,
                2, XCUITestBatteryInfo.BatteryState.CHARGING,
                3, XCUITestBatteryInfo.BatteryState.FULL,
                42, XCUITestBatteryInfo.BatteryState.UNKNOWN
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

        assertEquals("hello", new String(driver.pullFile("@com.foo/a.txt"), StandardCharsets.UTF_8));
        assertEquals("mobile: pullFile", server.lastBody().get("script"));
        assertEquals(Map.of("remotePath", "@com.foo/a.txt"), scriptArgs());

        assertEquals("hello", new String(driver.pullFolder("@com.foo"), StandardCharsets.UTF_8));
        assertEquals("mobile: pullFolder", server.lastBody().get("script"));
        assertEquals(Map.of("remotePath", "@com.foo"), scriptArgs());
    }

    @Test
    void decodesTheClipboardText() {
        var driver = driverReturning("\"aGVsbG8=\"");

        assertEquals("hello", driver.getClipboardText());
        assertEquals("mobile: getClipboard", server.lastBody().get("script"));
        assertEquals(Map.of("contentType", "plaintext"), scriptArgs());
    }

    @Test
    void decodesTheClipboardUrl() throws IOException {
        var driver = driverReturning("\"aHR0cHM6Ly9hcHBpdW0uaW8=\"");

        assertEquals(new URL("https://appium.io"), driver.getClipboardUrl());
        assertEquals(Map.of("contentType", "url"), scriptArgs());
    }

    @Test
    void encodesAndDecodesTheClipboardImage() throws IOException {
        var image = new BufferedImage(3, 2, BufferedImage.TYPE_INT_RGB);
        var driver = driverReturning("null");

        driver.setClipboardImage(image);

        assertEquals("mobile: setClipboard", server.lastBody().get("script"));
        assertEquals("image", scriptArgs().get("contentType"));
        var sent = ImageIO.read(new ByteArrayInputStream(
                Base64.getMimeDecoder().decode((String) scriptArgs().get("content"))));
        assertEquals(3, sent.getWidth());
        assertEquals(2, sent.getHeight());

        var png = new ByteArrayOutputStream();
        ImageIO.write(image, "png", png);
        var reading = driverReturning("\"" + Base64.getEncoder().encodeToString(png.toByteArray()) + "\"");
        var received = reading.getClipboardImage();
        assertEquals(3, received.getWidth());
        assertEquals(2, received.getHeight());
        assertEquals(Map.of("contentType", "image"), scriptArgs());
    }

    @Test
    void readsTheAppStrings() {
        var driver = driverReturning("{\"app_name\":\"Demo\"}");

        assertEquals(Map.of("app_name", "Demo"), driver.getAppStringMap());
        assertEquals("mobile: getAppStrings", server.lastBody().get("script"));
    }

    @Test
    void readsTheDeviceTime() {
        var driver = driverReturning("\"2026-12-06T10:00:00+00:00\"");

        assertEquals("2026-12-06T10:00:00+00:00", driver.getDeviceTime());
        assertEquals("mobile: getDeviceTime", server.lastBody().get("script"));
    }
}
