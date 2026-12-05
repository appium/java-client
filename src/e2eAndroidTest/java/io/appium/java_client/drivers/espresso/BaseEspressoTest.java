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
import io.appium.java_client.service.local.AppiumServerHasNotBeenStartedLocallyException;
import io.appium.java_client.utils.TestUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

@SuppressWarnings("checkstyle:HideUtilityClassConstructor")
public class BaseEspressoTest {

    private static AppiumDriverLocalService service;
    protected static EspressoDriver driver;

    /**
     * initialization.
     */
    @BeforeAll public static void beforeClass() {
        service = AppiumDriverLocalService.buildDefaultService();
        service.start();

        if (service == null || !service.isRunning()) {
            throw new AppiumServerHasNotBeenStartedLocallyException(
                "An appium server node is not started!");
        }

        EspressoOptions options = new EspressoOptions()
                .setDeviceName("Android Emulator")
                .setApp(TestUtils.ANDROID_APIDEMOS_APK_URL)
                .eventTimings();
        driver = new EspressoDriver(service.getUrl(), options);
    }

    /**
     * finishing.
     */
    @AfterAll public static void afterClass() {
        if (driver != null) {
            driver.quit();
        }
        if (service != null) {
            service.stop();
        }
    }
}
