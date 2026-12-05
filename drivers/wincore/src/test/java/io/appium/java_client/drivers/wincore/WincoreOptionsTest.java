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

package io.appium.java_client.drivers.wincore;

import io.appium.java_client.drivers.wincore.options.PowerShellData;
import io.appium.java_client.drivers.wincore.options.WincoreOptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Platform;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("ConstantConditions")
class WincoreOptionsTest {
    @Test
    void canBuildWincoreOptions() {
        WincoreOptions options = new WincoreOptions();
        assertEquals(Platform.WINDOWS, options.getPlatformName());
        assertEquals(WincoreOptions.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        options.setShouldCloseApp(false)
                .setDelayBeforeClick(Duration.ofMillis(150))
                .setSmoothPointerMove("ease-in")
                .setPerfMetrics(true)
                .setForceQuit(true)
                .setPrerun(new PowerShellData().withScript("yolo prescript"));
        assertEquals(false, options.isShouldCloseApp().orElse(null));
        assertEquals(Duration.ofMillis(150), options.getDelayBeforeClick().orElse(null));
        assertEquals("ease-in", options.getSmoothPointerMove().orElse(null));
        assertTrue(options.isPerfMetrics().orElse(false));
        assertTrue(options.isForceQuit().orElse(false));
        assertEquals("yolo prescript", options.getPrerun().orElse(null).getScript().orElse(null));
        assertEquals(150L, options.asMap().get("appium:delayBeforeClick"));
        assertEquals(true, options.asMap().get("ms:forcequit"));
    }

    @Test
    void wincoreWaitForAppLaunchRespectsTheDriverUnitDetection() {
        var options = new WincoreOptions();
        var cases = new Object[][] {
            {Duration.ofSeconds(90), 90L, Duration.ofSeconds(90)},
            {Duration.ofSeconds(120), 120L, Duration.ofSeconds(120)},
            {Duration.ofSeconds(121), 121_000L, Duration.ofSeconds(121)},
            {Duration.ofMinutes(3), 180_000L, Duration.ofMinutes(3)},
            {Duration.ofMillis(1500), 1500L, Duration.ofMillis(1500)},
            {Duration.ofMillis(50), 1L, Duration.ofSeconds(1)},
        };
        for (var c : cases) {
            options.setWaitForAppLaunch((Duration) c[0]);
            assertEquals(c[1], options.asMap().get("ms:waitForAppLaunch"));
            assertEquals(c[2], options.doesWaitForAppLaunch().orElse(null));
        }
    }
}
