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

package io.appium.java_client.drivers.linux;

import io.appium.java_client.drivers.linux.options.LinuxOptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Platform;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LinuxOptionsTest {
    @Test
    void setsThePlatformAndAutomationNames() {
        var options = new LinuxOptions();

        assertEquals(Platform.LINUX, options.getPlatformName());
        assertEquals("Linux", options.getAutomationName().orElseThrow());
    }

    @Test
    void usesTheCapabilityNamesOfTheDriver() {
        var options = new LinuxOptions()
                .setAppPath("gnome-calculator")
                .setProcessId(42)
                .setArguments(List.of("--new"))
                .setEnvironment(Map.of("A", "b"))
                .setLaunchTimeout(Duration.ofSeconds(30))
                .setClickSettleDelay(Duration.ofMillis(100))
                .searchAllWindows()
                .skipAppKill()
                .enableWebview()
                .setWebviewDevtoolsPort(9222)
                .setChromedriverExecutable("/usr/bin/chromedriver")
                .setChromedriverExecutableDir("/opt/drivers")
                .setChromedriverForwardBiDi(true);

        var expected = Map.ofEntries(
                Map.entry("appium:appPath", "gnome-calculator"),
                Map.entry("appium:processId", 42L),
                Map.entry("appium:arguments", List.of("--new")),
                Map.entry("appium:environment", Map.of("A", "b")),
                Map.entry("appium:launchTimeout", 30000L),
                Map.entry("appium:clickSettleDelay", 100L),
                Map.entry("appium:searchAllWindows", true),
                Map.entry("appium:skipAppKill", true),
                Map.entry("appium:webviewEnabled", true),
                Map.entry("appium:webviewDevtoolsPort", 9222),
                Map.entry("appium:chromedriverExecutable", "/usr/bin/chromedriver"),
                Map.entry("appium:chromedriverExecutableDir", "/opt/drivers"),
                Map.entry("appium:chromedriverForwardBiDi", true));
        expected.forEach((name, value) -> assertEquals(value, options.asMap().get(name), name));
    }

    @Test
    void readsBackTheCapabilities() {
        var options = new LinuxOptions(Map.of("appium:processId", 42, "appium:launchTimeout", 1500));

        assertEquals(42L, options.getProcessId().orElseThrow());
        assertEquals(Duration.ofMillis(1500), options.getLaunchTimeout().orElseThrow());
    }
}
