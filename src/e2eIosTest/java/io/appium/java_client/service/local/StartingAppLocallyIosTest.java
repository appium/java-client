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

package io.appium.java_client.service.local;

import io.appium.java_client.remote.AutomationName;
import io.appium.java_client.remote.MobilePlatform;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.appium.java_client.xcuitest.BaseIOSTest;
import io.appium.java_client.xcuitest.XCUITestDriver;
import io.appium.java_client.xcuitest.options.XCUITestOptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Platform;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Objects;

import static io.appium.java_client.remote.CapabilityType.PLATFORM_NAME;
import static io.appium.java_client.remote.options.SupportsDeviceNameOption.DEVICE_NAME_OPTION;
import static io.appium.java_client.utils.TestUtils.IOS_SIM_VODQA_RELEASE_URL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartingAppLocallyIosTest {
    @Test
    void startingIOSAppWithCapabilitiesOnlyTest() throws MalformedURLException {
        var appUrl = new URL(IOS_SIM_VODQA_RELEASE_URL);
        XCUITestOptions options = new XCUITestOptions()
                .setPlatformVersion(BaseIOSTest.PLATFORM_VERSION)
                .setDeviceName(BaseIOSTest.DEVICE_NAME)
                .setApp(appUrl)
                .setWdaLaunchTimeout(BaseIOSTest.WDA_LAUNCH_TIMEOUT);
        XCUITestDriver driver = new XCUITestDriver(options);
        try {
            XCUITestOptions caps = new XCUITestOptions(driver.getCapabilities());

            assertEquals(AutomationName.IOS_XCUI_TEST, caps.getAutomationName().orElse(null));
            assertEquals(Platform.IOS, caps.getPlatformName());
            assertNotNull(caps.getDeviceName().orElse(null));
            assertEquals(BaseIOSTest.PLATFORM_VERSION, caps.getPlatformVersion().orElse(null));
            assertEquals(appUrl.toString(), caps.getApp().orElse(null));
        } finally {
            driver.quit();
        }
    }

    @Test
    void startingIOSAppWithCapabilitiesAndServiceTest() throws MalformedURLException {
        var appUrl = new URL(IOS_SIM_VODQA_RELEASE_URL);
        XCUITestOptions options = new XCUITestOptions()
                .setPlatformVersion(BaseIOSTest.PLATFORM_VERSION)
                .setDeviceName(BaseIOSTest.DEVICE_NAME)
                .setApp(appUrl)
                .setWdaLaunchTimeout(BaseIOSTest.WDA_LAUNCH_TIMEOUT);

        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withTimeout(BaseIOSTest.SERVER_START_TIMEOUT);

        XCUITestDriver driver = new XCUITestDriver(builder, options);
        try {
            Capabilities caps = driver.getCapabilities();
            assertTrue(Objects.requireNonNull(caps.getCapability(PLATFORM_NAME))
                    .toString().equalsIgnoreCase(MobilePlatform.IOS));
            assertNotNull(caps.getCapability(DEVICE_NAME_OPTION));
        } finally {
            driver.quit();
        }
    }

    @Test
    void startingIOSAppWithCapabilitiesAndFlagsOnServerSideTest() throws MalformedURLException {
        var appUrl = new URL(IOS_SIM_VODQA_RELEASE_URL);
        XCUITestOptions serverOptions = new XCUITestOptions()
                .setPlatformVersion(BaseIOSTest.PLATFORM_VERSION)
                .setDeviceName(BaseIOSTest.DEVICE_NAME)
                .setWdaLaunchTimeout(BaseIOSTest.WDA_LAUNCH_TIMEOUT);

        XCUITestOptions clientOptions = new XCUITestOptions()
                .setApp(appUrl);

        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withTimeout(BaseIOSTest.SERVER_START_TIMEOUT)
                .withCapabilities(serverOptions);

        XCUITestDriver driver = new XCUITestDriver(builder, clientOptions);
        try {
            XCUITestOptions caps = new XCUITestOptions(driver.getCapabilities());
            assertEquals(Platform.IOS, caps.getPlatformName());
            assertNotNull(caps.getDeviceName().orElse(null));
            assertFalse(driver.isBrowser());
        } finally {
            driver.quit();
        }
    }
}
