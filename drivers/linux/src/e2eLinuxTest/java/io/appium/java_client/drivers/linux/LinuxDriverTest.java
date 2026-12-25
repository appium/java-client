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

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.linux.options.LinuxOptions;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The green path of the driver: a session on GNOME Calculator, its page source, a lookup and the end of the session.
 */
class LinuxDriverTest {
    private static AppiumDriverLocalService service;
    private static LinuxDriver driver;

    @BeforeAll
    static void startSession() {
        service = new AppiumServiceBuilder().withIPAddress("127.0.0.1").usingAnyFreePort().build();
        service.start();
        driver = new LinuxDriver(service.getUrl(), new LinuxOptions().setAppPath("gnome-calculator"));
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
        assertTrue(driver.getPageSource().contains("<"));
    }

    @Test
    void findsElements() {
        assertFalse(driver.findElements(AppiumBy.className("button")).isEmpty());
        assertFalse(driver.findElements(LinuxLocators.linuxPredicateString("role == 'button'")).isEmpty());
        assertFalse(driver.findElements(LinuxLocators.linuxClassChain("**/button")).isEmpty());
    }

    @Test
    void queriesTheApplication() {
        assertFalse(driver.listApplications().isEmpty());
        assertFalse(driver.queryAppState().getWindows().isEmpty());
    }
}
