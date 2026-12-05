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

package io.appium.java_client.drivers.espresso;

import io.appium.java_client.drivers.espresso.options.EspressoOptions;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;

import static io.appium.java_client.testkit.TestUtils.ANDROID_APIDEMOS_APK_URL;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The green path of the driver: a session on ApiDemos, its page source, an element, a screenshot and the end of the
 * session. The first session builds the Espresso server, which takes minutes.
 */
class EspressoDriverTest {
    private static AppiumDriverLocalService service;
    private static EspressoDriver driver;

    @BeforeAll
    static void startSession() {
        service = AppiumDriverLocalService.buildDefaultService();
        service.start();
        var options = new EspressoOptions()
                .setDeviceName("Android Emulator")
                .setApp(ANDROID_APIDEMOS_APK_URL);
        driver = new EspressoDriver(service.getUrl(), options);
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
        assertTrue(driver.getPageSource().contains("android.widget"));
    }

    @Test
    void findsElements() {
        assertFalse(driver.findElements(By.className("android.widget.TextView")).isEmpty());
    }

    @Test
    void takesAScreenshot() {
        assertTrue(driver.getScreenshotAs(OutputType.BASE64).startsWith("iVBOR"));
    }
}
