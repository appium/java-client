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

package io.appium.java_client.drivers.chromium;

import io.appium.java_client.drivers.chromium.options.ChromiumOptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Platform;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("ConstantConditions")
class ChromiumOptionsTest {
    @Test
    void canBuildChromiumOptions() {
        // Given
        // When
        ChromiumOptions options = new ChromiumOptions();

        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .setPlatformName(Platform.MAC.name())
                .withBrowserName("Chrome")
                .setAutodownloadEnabled(true)
                .setBuildCheckDisabled(true)
                .setChromeDriverPort(5485)
                .setExecutable("/absolute/executable/path")
                .setLogPath("/wonderful/log/path")
                .setVerbose(true);

        // Then
        assertEquals(ChromiumOptions.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        assertEquals("Chrome", options.getBrowserName());
        assertTrue(options.isAutodownloadEnabled().orElse(null));
        assertTrue(options.isBuildCheckDisabled().orElse(null));
        assertEquals(5485, options.getChromeDriverPort().orElse(null));
        assertFalse(options.getExecutableDir().isPresent());
        assertEquals("/absolute/executable/path", options.getExecutable().orElse(null));
        assertEquals("/wonderful/log/path", options.getLogPath().orElse(null));
        assertFalse(options.isUseSystemExecutable().isPresent());
        assertTrue(options.isVerbose().orElse(null));
    }
}
