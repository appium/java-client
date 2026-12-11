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

package io.appium.java_client.drivers.safari;

import io.appium.java_client.drivers.safari.options.SafariOptions;
import io.appium.java_client.drivers.safari.options.WebrtcData;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("ConstantConditions")
class SafariOptionsTest {
    @Test
    void canBuildSafariOptions() {
        SafariOptions options = new SafariOptions();
        assertEquals(Platform.IOS, options.getPlatformName());
        assertEquals(SafariOptions.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .safariUseSimulator()
                .setWebkitWebrtc(new WebrtcData()
                        .withDisableIceCandidateFiltering(true)
                        .withDisableInsecureMediaCapture(true)
            );
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertTrue(options.doesSafariUseSimulator().orElse(false));
        assertTrue(options.getWebkitWebrtc().orElse(null)
                .doesDisableIceCandidateFiltering().orElse(false));
        assertTrue(options.getWebkitWebrtc().orElse(null)
                .doesDisableInsecureMediaCapture().orElse(false));
    }

    @Test
    void preservesCustomPlatformName() {
        var macSafari = new SafariOptions().setPlatformName(Platform.MAC.toString());
        assertEquals(macSafari, macSafari.clone());
        assertEquals(Platform.MAC, macSafari.merge(new ImmutableCapabilities("browserVersion", "17"))
                .getPlatformName());
        assertEquals(Platform.MAC, new SafariOptions(Map.of("platformName", "Mac")).getPlatformName());
        assertEquals(Platform.IOS, new SafariOptions(Map.of("platformName", "")).getPlatformName());
        assertEquals(Platform.IOS, new SafariOptions(Map.of("platformName", "  ")).getPlatformName());
    }
}
