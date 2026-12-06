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

import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.DeviceRotation;
import org.openqa.selenium.ScreenOrientation;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the requests and the responses of the commands that have their own routes or go through the settings API.
 */
class XCUITestDriverRoutesTest {
    private final StubAppiumServer server = new StubAppiumServer("iOS");

    @AfterEach
    void stopServer() {
        server.close();
    }

    private XCUITestDriver driver() {
        return new XCUITestDriver(server.url(), new XCUITestOptions());
    }

    @Test
    void setsASettingByEnum() {
        driver().setShouldUseCompactResponses(false);

        assertEquals("POST /session/s1/appium/settings", server.lastRequest());
        assertEquals(Map.of("settings", Map.of("shouldUseCompactResponses", false)), server.lastBody());
    }

    @Test
    void setsTheTypedSettings() {
        var driver = driver();

        driver.nativeWebTap(true);
        assertEquals(Map.of("settings", Map.of("nativeWebTap", true)), server.lastBody());

        driver.setMjpegServerFramerate(60);
        assertEquals(Map.of("settings", Map.of("mjpegServerFramerate", 60.0)), server.lastBody());

        driver.setElementResponseAttributes("type,label");
        assertEquals(Map.of("settings", Map.of("elementResponseAttributes", "type,label")), server.lastBody());

        driver.setKeyboardPrediction(true);
        assertEquals(Map.of("settings", Map.of("keyboardPrediction", true)), server.lastBody());
    }

    @Test
    void setsASettingByName() {
        driver().setSetting("customSetting", 5);

        assertEquals("POST /session/s1/appium/settings", server.lastRequest());
        assertEquals(Map.of("settings", Map.of("customSetting", 5.0)), server.lastBody());
    }

    @Test
    void setsSeveralSettingsAtOnce() {
        var settings = new EnumMap<XCUITestSetting, Object>(XCUITestSetting.class);
        settings.put(XCUITestSetting.KEYBOARD_PREDICTION, true);
        settings.put(XCUITestSetting.ELEMENT_RESPONSE_ATTRIBUTES, "type,label");

        driver().setSettings(settings);

        assertEquals("POST /session/s1/appium/settings", server.lastRequest());
        assertEquals(Map.of("settings", Map.of(
                "keyboardPrediction", true,
                "elementResponseAttributes", "type,label")), server.lastBody());
    }

    @Test
    void readsTheSettings() {
        server.respond("GET /session/s1/appium/settings",
                "{\"value\":{\"shouldUseCompactResponses\":true,\"mjpegServerFramerate\":10}}");

        var settings = driver().getSettings();

        assertEquals("GET /session/s1/appium/settings", server.lastRequest());
        assertEquals(true, settings.get("shouldUseCompactResponses"));
        assertEquals(10L, settings.get("mjpegServerFramerate"));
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
    void setsAndReadsTheOrientation() {
        server.respond("GET /session/s1/orientation", "{\"value\":\"LANDSCAPE\"}");
        var driver = driver();

        driver.rotate(ScreenOrientation.LANDSCAPE);
        assertEquals("POST /session/s1/orientation", server.lastRequest());
        assertEquals(Map.of("orientation", "LANDSCAPE"), server.lastBody());

        assertEquals(ScreenOrientation.LANDSCAPE, driver.getOrientation());
        assertEquals("GET /session/s1/orientation", server.lastRequest());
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
    void startsTheRecordingWithTheOptions() {
        server.respond("POST /session/s1/appium/start_recording_screen", "{\"value\":\"\"}");

        driver().startRecordingScreen(new XCUITestStartScreenRecordingOptions()
                .withTimeLimit(Duration.ofSeconds(5))
                .withFps(10)
                .withVideoScale("1280:720"));

        assertEquals("POST /session/s1/appium/start_recording_screen", server.lastRequest());
        assertEquals(Map.of("options", Map.of("timeLimit", 5.0, "videoFps", 10.0, "videoScale", "1280:720")),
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

        driver().stopRecordingScreen(new XCUITestStopScreenRecordingOptions());

        assertEquals("POST /session/s1/appium/stop_recording_screen", server.lastRequest());
        assertTrue(server.lastBody().containsKey("options"));
    }

    @Test
    void handlesTheAlertThroughTheDriverRoutes() {
        server.respond("GET /session/s1/alert/text", "{\"value\":\"Are you sure?\"}");
        var alert = driver().switchTo().alert();

        assertEquals("Are you sure?", alert.getText());

        alert.accept();
        assertEquals("POST /session/s1/alert/accept", server.lastRequest());

        alert.dismiss();
        assertEquals("POST /session/s1/alert/dismiss", server.lastRequest());

        alert.sendKeys("foo");
        assertEquals("POST /session/s1/alert/text", server.lastRequest());
        assertEquals(Map.of("value", "foo"), server.lastBody());
    }
}
