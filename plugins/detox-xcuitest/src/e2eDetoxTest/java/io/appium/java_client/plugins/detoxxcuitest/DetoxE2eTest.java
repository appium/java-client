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

package io.appium.java_client.plugins.detoxxcuitest;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.plugins.detoxxcuitest.pagefactory.DetoxFindBy;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.appium.java_client.support.PageFactory;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.Optional;

import static io.appium.java_client.testkit.TestUtils.IOS_SIM_VODQA_RELEASE_URL;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The green path of the client against the real plugin on a simulator. */
class DetoxE2eTest {
    static class DoubleTapScreen {
        @DetoxFindBy(predicate = "id == 'doubleTapMe'")
        WebElement button;
    }

    @Test
    void runsAGestureInTheDetoxContext() throws MalformedURLException {
        var service = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withTimeout(Duration.ofMinutes(3))
                .withArgument(GeneralServerFlag.USE_PLUGINS, "detox-xcuitest")
                .build();
        service.start();
        try {
            var options = new XCUITestOptions()
                    .setPlatformVersion(Optional.ofNullable(System.getenv("IOS_PLATFORM_VERSION")).orElse("26.0"))
                    .setDeviceName(Optional.ofNullable(System.getenv("IOS_DEVICE_NAME")).orElse("iPhone 17"))
                    .setIsHeadless(true)
                    .setApp(URI.create(IOS_SIM_VODQA_RELEASE_URL).toURL())
                    .setCommandTimeouts(Duration.ofSeconds(240))
                    .setWdaLaunchTimeout(Duration.ofMinutes(4));
            var prebuiltWda = System.getenv("PREBUILT_WDA_PATH");
            if (prebuiltWda != null) {
                options.usePreinstalledWda().setPrebuiltWdaPath(prebuiltWda);
            }
            DetoxOptions.builder().connectTimeout(Duration.ofMinutes(2)).build().applyTo(options);

            var driver = new XCUITestDriver(service.getUrl(), options);
            try {
                driver.context(DetoxContext.DETOX.getName());
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
                driver.findElement(AppiumBy.accessibilityId("login")).click();
                driver.findElement(AppiumBy.accessibilityId("doubleTap")).click();

                var detox = new DetoxXcuitestPlugin<>(driver);
                var screen = new DoubleTapScreen();
                PageFactory.initElements(new AppiumFieldDecorator(detox.pageContext()), screen);
                detox.multiTap(screen.button, 2);

                // alerts are XCUITest's job
                driver.context(DetoxContext.NATIVE_APP.getName());
                var alert = driver.switchTo().alert().getText();
                assertTrue(alert.contains("Double tap successful"), alert);
            } finally {
                driver.quit();
            }
        } finally {
            service.stop();
        }
    }
}
