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
import io.appium.java_client.http.HttpMethod;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.remote.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;

import static io.appium.java_client.testkit.TestUtils.waitUntilTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class XCUITestDriverTest extends AppXCUITestTest {
    @BeforeEach
    public void setupEach() {
        if (driver.queryAppState(BUNDLE_ID).ordinal() < ApplicationState.RUNNING_IN_FOREGROUND.ordinal()) {
            driver.activateApp(BUNDLE_ID);
        }
    }

    @Test
    public void addCustomCommandTest() {
        driver.addCommand(HttpMethod.GET, "/appium/sessions", "getSessions");
        final Response getSessions = driver.execute("getSessions");
        assertNotNull(getSessions.getSessionId());
    }

    @Test
    public void addCustomCommandWithSessionIdTest() {
        driver.addCommand(HttpMethod.GET, "/session/" + driver.getSessionId() + "/appium/settings",
                "getSessionSettings");
        final Response getSessionSettings = driver.execute("getSessionSettings");
        assertNotNull(getSessionSettings.getSessionId());
    }

    @Test
    public void addCustomCommandWithElementIdTest() {
        var usernameEdit = driver.findElement(USERNAME_EDIT_PREDICATE);
        driver.addCommand(HttpMethod.POST,
                String.format("/session/%s/appium/element/%s/value", driver.getSessionId(),
                        ((AppiumWebElement) usernameEdit).getId()), "setNewValue");
        final Response setNewValue = driver.execute("setNewValue",
                Map.of("id", ((AppiumWebElement) usernameEdit).getId(), "text", "foo"));
        assertNotNull(setNewValue.getSessionId());
    }

    @Test public void pullFileTest() {
        byte[] data = driver.pullFile(String.format("@%s/VodQAReactNative", BUNDLE_ID));
        assertThat(data.length, greaterThan(0));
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
