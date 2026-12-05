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

package io.appium.java_client.drivers.xcuitest;

import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import org.junit.jupiter.api.BeforeAll;

import java.time.Duration;

public class BaseSafariTest extends BaseXCUITestTest {
    private static final Duration WEBVIEW_CONNECT_TIMEOUT = Duration.ofSeconds(30);

    @BeforeAll public static void beforeClass() {
        startAppiumServer();

        XCUITestOptions options = new XCUITestOptions()
                .withBrowserName(XCUITestOptions.BROWSER_SAFARI)
                .setDeviceName(DEVICE_NAME)
                .setPlatformVersion(PLATFORM_VERSION)
                .setWebviewConnectTimeout(WEBVIEW_CONNECT_TIMEOUT)
                .setWdaLaunchTimeout(WDA_LAUNCH_TIMEOUT);
        if (PREBUILT_WDA_PATH != null) {
            options.usePreinstalledWda().setPrebuiltWdaPath(PREBUILT_WDA_PATH);
        }
        driver = new XCUITestDriver(service.getUrl(), options);
    }
}
