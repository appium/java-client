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

package io.appium.java_client.plugins.executedriver;

import io.appium.java_client.drivers.chromium.ChromiumDriver;
import io.appium.java_client.drivers.chromium.options.ChromiumOptions;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Platform;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The green path of the plugin against a real server: a script runs inside the session of a browser driver.
 */
class ExecuteDriverE2eTest {
    private static final String PAGE = "data:text/html,<title>scripted</title><p id='greeting'>hello</p>";

    private static AppiumDriverLocalService service;
    private static ChromiumDriver driver;
    private static ExecuteDriverPlugin<ChromiumDriver> scripts;

    @BeforeAll
    static void startSession() {
        service = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withArgument(GeneralServerFlag.USE_PLUGINS, "execute-driver")
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "chromium:execute_driver_script")
                .build();
        service.start();
        var options = new ChromiumOptions().withBrowserName("chrome");
        options.setPlatformName(hostPlatform());
        // headless: the CI runner has no display
        options.setCapability("goog:chromeOptions", Map.of("args", List.of("--headless=new", "--no-sandbox")));
        driver = new ChromiumDriver(service.getUrl(), options);
        scripts = new ExecuteDriverPlugin<>(driver);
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
    void runsAScriptInTheSession() {
        driver.get(PAGE);

        var value = scripts.executeDriverScript(
                "const el = await driver.$('#greeting'); return await el.getText();");

        assertEquals("hello", value.getResult());
    }

    @Test
    void returnsTheLogsOfAScript() {
        var value = scripts.executeDriverScript("console.log('from the script'); return 1;");

        assertEquals(List.of("from the script"), value.getLogs().get("log"));
    }
}
