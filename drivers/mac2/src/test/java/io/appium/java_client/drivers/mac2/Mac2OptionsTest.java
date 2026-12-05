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

package io.appium.java_client.drivers.mac2;

import io.appium.java_client.drivers.mac2.options.AppleScriptData;
import io.appium.java_client.drivers.mac2.options.Mac2Options;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Platform;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Mac2OptionsTest {
    @Test
    void canBuildMac2Options() {
        Mac2Options options = new Mac2Options();
        assertEquals(Platform.MAC, options.getPlatformName());
        assertEquals(Mac2Options.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .skipAppKill()
                .setPrerun(new AppleScriptData().withScript("yolo prescript"))
                .setPostrun(new AppleScriptData().withCommand("yolo command"));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals("yolo prescript", options.getPrerun().orElse(null).getScript().orElse(null));
        assertEquals("yolo command", options.getPostrun().orElse(null).getCommand().orElse(null));
        assertTrue(options.doesSkipAppKill().orElse(false));
    }
}
