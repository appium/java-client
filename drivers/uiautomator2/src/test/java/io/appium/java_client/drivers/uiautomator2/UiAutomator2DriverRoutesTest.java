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

import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.DeviceRotation;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the requests and the responses of the commands that have their own routes or go through the settings API.
 */
class UiAutomator2DriverRoutesTest {
    private final StubAppiumServer server = new StubAppiumServer("Android");

    @AfterEach
    void stopServer() {
        server.close();
    }

    private UiAutomator2Driver driver() {
        return new UiAutomator2Driver(server.url(), new UiAutomator2Options());
    }

    @Test
    void sharesTheSessionOfAnotherDriver() {
        var source = driver();
        var shared = new UiAutomator2Driver(source);
        server.respond("GET /session/s1/source", "{\"value\":\"<hierarchy/>\"}");

        assertEquals(source.getSessionId(), shared.getSessionId());
        assertSame(source.getCommandExecutor(), shared.getCommandExecutor());
        assertEquals("<hierarchy/>", shared.getPageSource());
        assertEquals("GET /session/s1/source", server.lastRequest());
    }

    @Test
    void setsASettingByEnum() {
        driver().setShouldUseCompactResponses(false);

        assertEquals("POST /session/s1/appium/settings", server.lastRequest());
        assertEquals(Map.of("settings", Map.of("shouldUseCompactResponses", false)), server.lastBody());
    }

    @Test
    void setsASettingByName() {
        driver().setSetting("customSetting", 5);

        assertEquals("POST /session/s1/appium/settings", server.lastRequest());
        assertEquals(Map.of("settings", Map.of("customSetting", 5.0)), server.lastBody());
    }

    @Test
    void setsSeveralSettingsAtOnce() {
        driver().setSettings(Map.of(
                AndroidSetting.ALLOW_INVISIBLE_ELEMENTS.toString(), true,
                AndroidSetting.ELEMENT_RESPONSE_ATTRIBUTES.toString(), "text,displayed"));

        assertEquals("POST /session/s1/appium/settings", server.lastRequest());
        assertEquals(Map.of("settings", Map.of(
                "allowInvisibleElements", true,
                "elementResponseAttributes", "text,displayed")), server.lastBody());
    }

    @Test
    void readsTheSettings() {
        server.respond("GET /session/s1/appium/settings",
                "{\"value\":{\"shouldUseCompactResponses\":true,\"waitForIdleTimeout\":10000}}");

        var settings = driver().getSettings();

        assertEquals("GET /session/s1/appium/settings", server.lastRequest());
        assertEquals(true, settings.get("shouldUseCompactResponses"));
        assertEquals(10000L, settings.get("waitForIdleTimeout"));
    }

    @Test
    void setsTheRotation() {
        driver().rotate(new DeviceRotation(0, 0, 90));

        assertEquals("POST /session/s1/rotation", server.lastRequest());
        assertEquals(Map.of("x", 0.0, "y", 0.0, "z", 90.0), server.lastBody());
    }

    @Test
    void readsTheRotation() {
        server.respond("GET /session/s1/rotation", "{\"value\":{\"x\":0,\"y\":0,\"z\":270}}");

        assertEquals(new DeviceRotation(0, 0, 270), driver().rotation());
        assertEquals("GET /session/s1/rotation", server.lastRequest());
    }

    @Test
    void setsTheLocationWithTheAltitude() {
        driver().setLocation(new Location(45, 46, 100.0));

        assertEquals("POST /session/s1/location", server.lastRequest());
        assertEquals(Map.of("location", Map.of("latitude", 45.0, "longitude", 46.0, "altitude", 100.0)),
                server.lastBody());
    }

    @Test
    void omitsTheMissingAltitude() {
        driver().setLocation(new Location(45, 46, null));

        assertEquals(Map.of("location", Map.of("latitude", 45.0, "longitude", 46.0)), server.lastBody());
    }

    @Test
    void readsTheLocationWithoutTheAltitude() {
        server.respond("GET /session/s1/location", "{\"value\":{\"latitude\":1,\"longitude\":2}}");

        var location = driver().getLocation();

        assertEquals(1.0, location.getLatitude());
        assertEquals(2.0, location.getLongitude());
        assertNull(location.getAltitude());
    }

    @Test
    void executesTheCdpCommand() {
        server.respond("POST /session/s1/goog/cdp/execute", "{\"value\":{\"cookies\":[]}}");

        var result = driver().executeCdpCommand("Page.getCookies", Map.of("a", "b"));

        assertEquals("POST /session/s1/goog/cdp/execute", server.lastRequest());
        assertEquals(Map.of("cmd", "Page.getCookies", "params", Map.of("a", "b")), server.lastBody());
        assertTrue(((List<?>) result.get("cookies")).isEmpty());
    }

    @Test
    void sendsEmptyCdpParametersByDefault() {
        server.respond("POST /session/s1/goog/cdp/execute", "{\"value\":{}}");

        driver().executeCdpCommand("Page.getCookies");

        assertEquals(Map.of("cmd", "Page.getCookies", "params", Map.of()), server.lastBody());
    }

    @Test
    void startsTheRecordingWithTheOptions() {
        server.respond("POST /session/s1/appium/start_recording_screen", "{\"value\":\"\"}");

        driver().startRecordingScreen(new AndroidStartScreenRecordingOptions()
                .withTimeLimit(Duration.ofSeconds(5))
                .withBitRate(1000)
                .withVideoSize("1280x720"));

        assertEquals("POST /session/s1/appium/start_recording_screen", server.lastRequest());
        assertEquals(Map.of("options", Map.of("timeLimit", 5.0, "bitRate", 1000.0, "videoSize", "1280x720")),
                server.lastBody());
    }

    @Test
    void returnsTheRecordedVideo() {
        server.respond("POST /session/s1/appium/stop_recording_screen", "{\"value\":\"AAAA\"}");

        assertEquals("AAAA", driver().stopRecordingScreen());
        assertEquals("POST /session/s1/appium/stop_recording_screen", server.lastRequest());
        assertFalse(server.lastBody().containsKey("options"));
    }

    @Test
    void stopsTheRecordingWithTheOptions() {
        server.respond("POST /session/s1/appium/stop_recording_screen", "{\"value\":\"AAAA\"}");

        driver().stopRecordingScreen(new AndroidStopScreenRecordingOptions());

        assertEquals("POST /session/s1/appium/stop_recording_screen", server.lastRequest());
        assertTrue(server.lastBody().containsKey("options"));
    }
}
