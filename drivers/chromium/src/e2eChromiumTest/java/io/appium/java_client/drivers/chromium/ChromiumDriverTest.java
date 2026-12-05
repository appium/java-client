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
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Platform;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The green path of the driver: a session, a page, an element and the end of the session.
 */
class ChromiumDriverTest {
    private static final String PAGE = "data:text/html,<title>chromium</title><p id='greeting'>hello</p>";

    private static AppiumDriverLocalService service;
    private static ChromiumDriver driver;

    @BeforeAll
    static void startSession() {
        service = new AppiumServiceBuilder().withIPAddress("127.0.0.1").usingAnyFreePort().build();
        service.start();
        var options = new ChromiumOptions().withBrowserName("Chrome");
        options.setPlatformName(hostPlatform());
        // headless: the CI runner has no display
        options.setCapability("goog:chromeOptions", Map.of("args", List.of("--headless=new", "--no-sandbox")));
        driver = new ChromiumDriver(service.getUrl(), options);
    }

    private static String hostPlatform() {
        var current = Platform.getCurrent();
        return current.is(Platform.MAC) ? "Mac" : current.is(Platform.WINDOWS) ? "Windows" : "Linux";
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
    void opensAPageAndFindsAnElement() {
        driver.get(PAGE);

        assertEquals("chromium", driver.getTitle());
        assertEquals("hello", driver.findElement(By.cssSelector("#greeting")).getText());
    }
}
