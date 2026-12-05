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

import io.appium.java_client.drivers.mac2.options.Mac2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.OutputType;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The green path of the driver: a session on Finder, its page source, a screenshot and the end of the session.
 * It needs Xcode Helper to have the Accessibility permission.
 */
class Mac2DriverTest {
    private static AppiumDriverLocalService service;
    private static Mac2Driver driver;

    @BeforeAll
    static void startSession() {
        service = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withTimeout(Duration.ofMinutes(2))
                .build();
        service.start();
        // the first session builds WebDriverAgentMac, which takes minutes
        var options = new Mac2Options().setServerStartupTimeout(Duration.ofMinutes(10));
        driver = new Mac2Driver(service.getUrl(), options);
    }

    @AfterAll
    static void stopSession() {
        if (driver != null) {
            driver.quit();
        }
        if (service != null) {
            service.stop();
        }
    }

    @Test
    void readsThePageSource() {
        assertTrue(driver.getPageSource().contains("<?xml"));
    }

    @Test
    void takesAScreenshot() {
        assertTrue(driver.getScreenshotAs(OutputType.BASE64).startsWith("iVBOR"));
    }
}
