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

import io.appium.java_client.drivers.xcuitest.appmanagement.ApplicationState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static io.appium.java_client.testkit.TestUtils.waitUntilTrue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** The green path of the driver: one session, the iOS locators, app management and a file transfer. */
public class XCUITestDriverTest extends AppXCUITestTest {
    @BeforeEach
    public void setupEach() {
        if (driver.queryAppState(BUNDLE_ID).ordinal() < ApplicationState.RUNNING_IN_FOREGROUND.ordinal()) {
            driver.activateApp(BUNDLE_ID);
        }
    }

    @Test
    public void findElementsTest() {
        assertNotEquals(0, driver.findElements(LOGIN_LINK_ID).size());
        assertNotEquals(0, driver.findElements(USERNAME_EDIT_PREDICATE).size());
        assertNotEquals(0, driver.findElements(VODQA_LOGO_CLASS_CHAIN).size());
    }

    @Test
    public void pullFileTest() {
        byte[] data = driver.pullFile(String.format("@%s/VodQAReactNative", BUNDLE_ID));
        assertNotEquals(0, data.length);
    }

    @Test
    public void applicationsManagementTest() {
        driver.runAppInBackground(Duration.ofSeconds(-1));
        waitUntilTrue(
                () -> driver.queryAppState(BUNDLE_ID).ordinal() < ApplicationState.RUNNING_IN_FOREGROUND.ordinal(),
                Duration.ofSeconds(10), Duration.ofSeconds(1));
        driver.activateApp(BUNDLE_ID);
        waitUntilTrue(
                () -> driver.queryAppState(BUNDLE_ID) == ApplicationState.RUNNING_IN_FOREGROUND,
                Duration.ofSeconds(10), Duration.ofSeconds(1));
    }
}
