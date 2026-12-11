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

package io.appium.java_client.drivers.xcuitest.options;

import io.appium.java_client.drivers.xcuitest.options.other.CommandTimeouts;
import io.appium.java_client.drivers.xcuitest.options.simulator.Permissions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SuppressWarnings("ConstantConditions")
public class XCUITestOptionsTest {
    @Test
    public void canBuildXcuiTestOptions() throws MalformedURLException {
        XCUITestOptions options = new XCUITestOptions();
        assertEquals(Platform.IOS, options.getPlatformName());
        assertEquals(XCUITestOptions.AUTOMATION_NAME, options.getAutomationName().orElse(null));
        options.setNewCommandTimeout(Duration.ofSeconds(10))
                .noReset()
                .setWdaBaseUrl("http://localhost:8000")
                .setPermissions(new Permissions()
                        .withAppPermissions("com.apple.MobileSafari",
                                Map.of("calendar", "YES")))
                .setSafariWebInspectorMaxFrameLength(10)
                .setCommandTimeouts(new CommandTimeouts()
                        .withCommandTimeout("yolo", Duration.ofSeconds(1)));
        assertEquals(Duration.ofSeconds(10), options.getNewCommandTimeout().orElse(null));
        assertEquals(new URL("http://localhost:8000"), options.getWdaBaseUrl().orElse(null));
        assertNotNull(options.getPermissions()
                .map(v -> v.getAppPermissions("com.apple.MobileSafari"))
                .orElse(null));
        assertEquals(10L, (long) options.getSafariWebInspectorMaxFrameLength().orElse(0));
        assertEquals(1L, options.getCommandTimeouts().orElse(null).left()
                .getCommandTimeout("yolo").orElse(null).getSeconds());
    }

    @Test
    public void preservesCustomPlatformName() {
        var tvOpts = new XCUITestOptions().setPlatformName("tvOS");
        assertEquals(tvOpts, tvOpts.clone());
        assertEquals("tvOS", tvOpts.merge(new ImmutableCapabilities("appium:udid", "tv-1"))
                .getCapability("platformName"));
        assertEquals("tvOS", new XCUITestOptions(Map.of("platformName", "tvOS")).getCapability("platformName"));
        assertEquals(Platform.IOS, new XCUITestOptions(Map.of("platformName", "")).getPlatformName());
        assertEquals(Platform.IOS, new XCUITestOptions(Map.of("platformName", Platform.ANY)).getPlatformName());
        assertEquals(Platform.IOS, new XCUITestOptions(Map.of("platformName", "  ")).getPlatformName());
        assertEquals(Platform.IOS, new XCUITestOptions(Map.of("appium:udid", "tv-1")).getPlatformName());
    }
}
