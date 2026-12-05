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

    // Two owners of settings, as drivers and plugins are
    private enum OwnerASetting implements Setting {
        WAIT_FOR_IDLE_TIMEOUT("waitForIdleTimeout"),
        SHOULD_USE_COMPACT_RESPONSES("shouldUseCompactResponses");

        private final String name;

        OwnerASetting(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    private enum OwnerBSetting implements Setting {
        NATIVE_WEB_TAP("nativeWebTap"),
        MJPEG_SERVER_FRAMERATE("mjpegServerFramerate"),
        SHOULD_USE_COMPACT_RESPONSES("shouldUseCompactResponses");

        private final String name;

        OwnerBSetting(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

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
        assertEquals("waitForIdleTimeout", OwnerASetting.WAIT_FOR_IDLE_TIMEOUT.getName());
        assertEquals("nativeWebTap", OwnerBSetting.NATIVE_WEB_TAP.getName());
    }

    @Test
    void setsASingleSettingFromAnyImplementation() {
        RecordingDriver driver = new RecordingDriver();
        driver.setSetting(OwnerBSetting.NATIVE_WEB_TAP, true);

        assertEquals("setSettings", driver.command);
        assertEquals(Map.of("settings", Map.of("nativeWebTap", true)), driver.parameters);
    }

    @Test
    void setsSettingsFromAnEnumMapOfAnyImplementation() {
        RecordingDriver driver = new RecordingDriver();
        EnumMap<OwnerBSetting, Object> settings = new EnumMap<>(OwnerBSetting.class);
        settings.put(OwnerBSetting.NATIVE_WEB_TAP, true);
        settings.put(OwnerBSetting.MJPEG_SERVER_FRAMERATE, 10);
        driver.setSettings(settings);

        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("nativeWebTap", true);
        expected.put("mjpegServerFramerate", 10);
        assertEquals(Map.of("settings", expected), driver.parameters);
    }

    @Test
    void appliesSettingsOfDifferentOwnersInOneRequest() {
        Map<Setting, Object> settings = new LinkedHashMap<>();
        settings.put(OwnerASetting.WAIT_FOR_IDLE_TIMEOUT, 100);
        settings.put(OwnerBSetting.NATIVE_WEB_TAP, true);
        settings.put(Setting.of("customSetting"), "x");
        RecordingDriver driver = new RecordingDriver();
        driver.applySettings(settings);

        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("waitForIdleTimeout", 100);
        expected.put("nativeWebTap", true);
        expected.put("customSetting", "x");
        assertEquals("setSettings", driver.command);
        assertEquals(Map.of("settings", expected), driver.parameters);
    }

    @Test
    void rejectsTheSameSettingGivenTwice() {
        Map<Setting, Object> settings = new LinkedHashMap<>();
        // different keys with the same server-side name
        settings.put(OwnerASetting.SHOULD_USE_COMPACT_RESPONSES, true);
        settings.put(OwnerBSetting.SHOULD_USE_COMPACT_RESPONSES, false);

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
