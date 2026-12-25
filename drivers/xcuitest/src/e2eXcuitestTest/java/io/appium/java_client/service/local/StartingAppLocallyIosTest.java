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

import io.appium.java_client.drivers.xcuitest.BaseXCUITestTest;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Platform;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Objects;

import static io.appium.java_client.drivers.xcuitest.options.SupportsDeviceNameOption.DEVICE_NAME_OPTION;
import static io.appium.java_client.remote.CapabilityType.PLATFORM_NAME;
import static io.appium.java_client.testkit.TestUtils.IOS_SIM_VODQA_RELEASE_URL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartingAppLocallyIosTest {
    @Test
    void startingIOSAppWithCapabilitiesOnlyTest() throws MalformedURLException {
        var appUrl = new URL(IOS_SIM_VODQA_RELEASE_URL);
        XCUITestOptions options = new XCUITestOptions()
                .setPlatformVersion(BaseXCUITestTest.PLATFORM_VERSION)
                .setDeviceName(BaseXCUITestTest.DEVICE_NAME)
                .setIsHeadless(true)
                .setApp(appUrl)
                .setWdaLaunchTimeout(BaseXCUITestTest.WDA_LAUNCH_TIMEOUT);
        XCUITestDriver driver = new XCUITestDriver(options);
        try {
            XCUITestOptions caps = new XCUITestOptions(driver.getCapabilities());

            assertEquals(XCUITestOptions.AUTOMATION_NAME, caps.getAutomationName().orElse(null));
            assertEquals(Platform.IOS, caps.getPlatformName());
            assertNotNull(caps.getDeviceName().orElse(null));
            assertEquals(BaseXCUITestTest.PLATFORM_VERSION, caps.getPlatformVersion().orElse(null));
            assertEquals(appUrl.toString(), caps.getApp().orElse(null));
        } finally {
            driver.quit();
        }
    }

    @Test
    void startingIOSAppWithCapabilitiesAndServiceTest() throws MalformedURLException {
        var appUrl = new URL(IOS_SIM_VODQA_RELEASE_URL);
        XCUITestOptions options = new XCUITestOptions()
                .setPlatformVersion(BaseXCUITestTest.PLATFORM_VERSION)
                .setDeviceName(BaseXCUITestTest.DEVICE_NAME)
                .setIsHeadless(true)
                .setApp(appUrl)
                .setWdaLaunchTimeout(BaseXCUITestTest.WDA_LAUNCH_TIMEOUT);

        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withTimeout(BaseXCUITestTest.SERVER_START_TIMEOUT);

        XCUITestDriver driver = new XCUITestDriver(builder, options);
        try {
            Capabilities caps = driver.getCapabilities();
            assertTrue(Objects.requireNonNull(caps.getCapability(PLATFORM_NAME))
                    .toString().equalsIgnoreCase("iOS"));
            assertNotNull(caps.getCapability(DEVICE_NAME_OPTION));
        } finally {
            driver.quit();
        }
    }

    @Test
    void startingIOSAppWithCapabilitiesAndFlagsOnServerSideTest() throws MalformedURLException {
        var appUrl = new URL(IOS_SIM_VODQA_RELEASE_URL);
        XCUITestOptions serverOptions = new XCUITestOptions()
                .setPlatformVersion(BaseXCUITestTest.PLATFORM_VERSION)
                .setDeviceName(BaseXCUITestTest.DEVICE_NAME)
                .setIsHeadless(true)
                .setWdaLaunchTimeout(BaseXCUITestTest.WDA_LAUNCH_TIMEOUT);

        XCUITestOptions clientOptions = new XCUITestOptions()
                .setApp(appUrl);

        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withTimeout(BaseXCUITestTest.SERVER_START_TIMEOUT)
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
