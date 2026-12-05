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

package io.appium.java_client.drivers.espresso.options;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EspressoOptionsParityTest {

    @Test
    void espressoNewOptionsDefaultToEmpty() {
        var options = new EspressoOptions();
        assertEquals(Optional.empty(), options.doesAdbListenAllNetwork());
        assertEquals(Optional.empty(), options.doesAllowOfflineDevices());
        assertEquals(Optional.empty(), options.doesDontStopAppOnReset());
        assertEquals(Optional.empty(), options.getAutoWebviewName());
        assertEquals(Optional.empty(), options.doesChromedriverForwardBiDi());
        assertEquals(Optional.empty(), options.doesChromedriverGrantPermissions());
        assertEquals(Optional.empty(), options.doesEnableWebviewDetailsCollection());
        assertEquals(Optional.empty(), options.getTimeZone());
        assertEquals(Optional.empty(), options.doesSkipSettingsAppReinstall());
    }

    @Test
    void espressoChainedMethodsPopulateCapabilities() {
        var options = new EspressoOptions()
                .enableBiDi()
                .adbListenAllNetwork()
                .allowOfflineDevices()
                .dontStopAppOnReset()
                .setAutoWebviewName("com.example.espresso")
                .chromedriverForwardBiDi()
                .chromedriverGrantPermissions()
                .disableWebviewDetailsCollection()
                .setTimeZone("Asia/Ho_Chi_Minh")
                .skipSettingsAppReinstall();

        assertEquals(Optional.of(true), options.getWebSocketUrl());
        assertEquals(Optional.of(true), options.doesAdbListenAllNetwork());
        assertEquals(Optional.of(true), options.doesAllowOfflineDevices());
        assertEquals(Optional.of(true), options.doesDontStopAppOnReset());
        assertEquals(Optional.of("com.example.espresso"), options.getAutoWebviewName());
        assertEquals(Optional.of(true), options.doesChromedriverForwardBiDi());
        assertEquals(Optional.of(true), options.doesChromedriverGrantPermissions());
        assertEquals(Optional.of(false), options.doesEnableWebviewDetailsCollection());
        assertEquals(Optional.of("Asia/Ho_Chi_Minh"), options.getTimeZone());
        assertEquals(Optional.of(true), options.doesSkipSettingsAppReinstall());

        Map<String, Object> capMap = options.asMap();
        assertEquals(true, capMap.get("appium:adbListenAllNetwork"));
        assertEquals(true, capMap.get("appium:allowOfflineDevices"));
        assertEquals(true, capMap.get("appium:dontStopAppOnReset"));
        assertEquals("com.example.espresso", capMap.get("appium:autoWebviewName"));
        assertEquals(true, capMap.get("appium:chromedriverForwardBiDi"));
        assertEquals(true, capMap.get("appium:chromedriverGrantPermissions"));
        assertEquals(false, capMap.get("appium:enableWebviewDetailsCollection"));
        assertEquals("Asia/Ho_Chi_Minh", capMap.get("appium:timeZone"));
        assertEquals(true, capMap.get("appium:skipSettingsAppReinstall"));
    }

    @Test
    void booleanSettersSupportFalseAndTrueOverrides() {
        var espresso = new EspressoOptions()
                .setAdbListenAllNetwork(false)
                .setAllowOfflineDevices(false)
                .setDontStopAppOnReset(false)
                .setChromedriverForwardBiDi(false)
                .setChromedriverGrantPermissions(false)
                .setEnableWebviewDetailsCollection(false)
                .setSkipSettingsAppReinstall(false);

        assertEquals(Optional.of(false), espresso.doesAdbListenAllNetwork());
        assertEquals(Optional.of(false), espresso.doesAllowOfflineDevices());
        assertEquals(Optional.of(false), espresso.doesDontStopAppOnReset());
        assertEquals(Optional.of(false), espresso.doesChromedriverForwardBiDi());
        assertEquals(Optional.of(false), espresso.doesChromedriverGrantPermissions());
        assertEquals(Optional.of(false), espresso.doesEnableWebviewDetailsCollection());
        assertEquals(Optional.of(false), espresso.doesSkipSettingsAppReinstall());

        espresso.setChromedriverForwardBiDi(true)
                .setEnableWebviewDetailsCollection(true)
                .setSkipSettingsAppReinstall(true);
        assertTrue(espresso.doesChromedriverForwardBiDi().orElse(false));
        assertTrue(espresso.doesEnableWebviewDetailsCollection().orElse(false));
        assertTrue(espresso.doesSkipSettingsAppReinstall().orElse(false));
    }

    @Test
    void copyConstructorsCoerceAndPreserveNewOptions() {
        var espresso = new EspressoOptions(new ImmutableCapabilities(Map.of(
                "appium:chromedriverForwardBiDi", true,
                "appium:skipSettingsAppReinstall", true,
                "appium:timeZone", "Europe/London",
                "appium:autoWebviewName", "com.example.app"
        )));
        assertEquals(Optional.of(true), espresso.doesChromedriverForwardBiDi());
        assertEquals(Optional.of(true), espresso.doesSkipSettingsAppReinstall());
        assertEquals(Optional.of("Europe/London"), espresso.getTimeZone());
        assertEquals(Optional.of("com.example.app"), espresso.getAutoWebviewName());
    }
}
