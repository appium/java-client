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

package io.appium.java_client;

import io.appium.java_client.drivers.uiautomator2.AndroidSetting;
import io.appium.java_client.drivers.xcuitest.XCUITestSetting;
import io.appium.java_client.plugins.images.ImagesSetting;
import io.appium.java_client.remote.Response;
import io.appium.java_client.settings.HasSettings;
import io.appium.java_client.settings.Setting;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HasSettingsTest {

    private static final class RecordingDriver implements HasSettings {
        private String command;
        private Map<String, ?> parameters;

        @Override
        public Response execute(String driverCommand, Map<String, ?> parameters) {
            this.command = driverCommand;
            this.parameters = parameters;
            return new Response();
        }

        @Override
        public Response execute(String driverCommand) {
            this.command = driverCommand;
            return new Response();
        }
    }

    @Test
    void settingsOfDifferentOwnersExposeTheServerName() {
        assertEquals("waitForIdleTimeout", AndroidSetting.WAIT_FOR_IDLE_TIMEOUT.getName());
        assertEquals("nativeWebTap", XCUITestSetting.NATIVE_WEB_TAP.getName());
        assertEquals("imageMatchThreshold", ImagesSetting.IMAGE_MATCH_THRESHOLD.getName());
        assertEquals("imageMatchThreshold", ImagesSetting.IMAGE_MATCH_THRESHOLD.toString());
    }

    @Test
    void setsASingleSettingFromAnyImplementation() {
        RecordingDriver driver = new RecordingDriver();
        driver.setSetting(ImagesSetting.IMAGE_MATCH_THRESHOLD, 0.8);

        assertEquals("setSettings", driver.command);
        assertEquals(Map.of("settings", Map.of("imageMatchThreshold", 0.8)), driver.parameters);
    }

    @Test
    void setsSettingsFromAnEnumMapOfAnyImplementation() {
        RecordingDriver driver = new RecordingDriver();
        EnumMap<XCUITestSetting, Object> settings = new EnumMap<>(XCUITestSetting.class);
        settings.put(XCUITestSetting.NATIVE_WEB_TAP, true);
        settings.put(XCUITestSetting.MJPEG_SERVER_FRAMERATE, 10);
        driver.setSettings(settings);

        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("nativeWebTap", true);
        expected.put("mjpegServerFramerate", 10);
        assertEquals(Map.of("settings", expected), driver.parameters);
    }

    @Test
    void appliesSettingsOfDifferentOwnersInOneRequest() {
        Map<Setting, Object> settings = new LinkedHashMap<>();
        settings.put(AndroidSetting.WAIT_FOR_IDLE_TIMEOUT, 100);
        settings.put(ImagesSetting.IMAGE_MATCH_THRESHOLD, 0.8);
        settings.put(Setting.of("customSetting"), "x");
        RecordingDriver driver = new RecordingDriver();
        driver.applySettings(settings);

        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("waitForIdleTimeout", 100);
        expected.put("imageMatchThreshold", 0.8);
        expected.put("customSetting", "x");
        assertEquals("setSettings", driver.command);
        assertEquals(Map.of("settings", expected), driver.parameters);
    }

    @Test
    void rejectsTheSameSettingGivenTwice() {
        Map<Setting, Object> settings = new LinkedHashMap<>();
        // different keys with the same server-side name
        settings.put(AndroidSetting.SHOULD_USE_COMPACT_RESPONSES, true);
        settings.put(XCUITestSetting.SHOULD_USE_COMPACT_RESPONSES, false);

        assertThrows(IllegalArgumentException.class, () -> new RecordingDriver().applySettings(settings));
    }

    @Test
    void createsASettingFromAName() {
        Setting setting = Setting.of("customSetting");

        assertEquals("customSetting", setting.getName());
        assertEquals("customSetting", setting.toString());
        assertEquals(Setting.of("customSetting"), setting);
        assertThrows(IllegalArgumentException.class, () -> Setting.of(""));
        assertThrows(IllegalArgumentException.class, () -> Setting.of(null));
    }

    @Test
    void setsASettingCreatedFromAName() {
        RecordingDriver driver = new RecordingDriver();
        driver.setSetting(Setting.of("customSetting"), true);

        assertEquals(Map.of("settings", Map.of("customSetting", true)), driver.parameters);
    }
}
