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

import io.appium.java_client.drivers.wincore.options.WincoreOptions;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.OutputType;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The green path of the driver: a session on Notepad, its page source, a screenshot and the end of the session.
 */
class WincoreDriverTest {
    private static AppiumDriverLocalService service;
    private static WincoreDriver driver;

    @BeforeAll
    static void startSession() {
        service = new AppiumServiceBuilder().withIPAddress("127.0.0.1").usingAnyFreePort().build();
        service.start();
        driver = new WincoreDriver(service.getUrl(), new WincoreOptions().setApp("C:\\Windows\\notepad.exe"));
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
        assertTrue(driver.getPageSource().startsWith("<"));
    }

    @Test
    void takesAScreenshot() {
        assertTrue(driver.getScreenshotAs(OutputType.BASE64).startsWith("iVBOR"));
    }
}
