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

package io.appium.java_client.drivers.uiautomator2;

import io.appium.java_client.drivers.uiautomator2.appmanagement.ApplicationState;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Base64;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The commands of the driver whose wire format is only checked by a real server. The request
 * and the result mapping of the other commands are covered by the unit tests of the module.
 */
public class AndroidDriverTest extends BaseAndroidTest {

    @Test
    public void getStatusTest() {
        assertThat(driver.getStatus().get("build").toString(), Matchers.containsString("."));
    }

    @Test
    public void isAppInstalledTest() {
        assertTrue(driver.isAppInstalled(APP_ID));
        assertFalse(driver.isAppInstalled("foo"));
    }

    @Test
    public void closeAppTest() {
        driver.executeScript("mobile: terminateApp", Map.of("appId", APP_ID));
        driver.executeScript("mobile: activateApp", Map.of("appId", APP_ID));
        assertEquals(".ApiDemos", driver.currentActivity());
    }

    @Test
    public void testApplicationsManagement() throws InterruptedException {
        String appId = driver.getCurrentPackage();
        assertEquals(APP_ID, appId);
        assertThat(driver.queryAppState(appId), equalTo(ApplicationState.RUNNING_IN_FOREGROUND));
        Thread.sleep(500);
        driver.runAppInBackground(Duration.ofSeconds(-1));
        assertThat(driver.queryAppState(appId), lessThan(ApplicationState.RUNNING_IN_FOREGROUND));
        Thread.sleep(500);
        driver.activateApp(appId);
        assertThat(driver.queryAppState(appId), equalTo(ApplicationState.RUNNING_IN_FOREGROUND));
    }

    @Test
    public void pushAndPullFileTest() {
        String content = "The eventual code is no more than the deposit of your understanding. ~E. W. Dijkstra";
        driver.pushFile("/data/local/tmp/remote.txt", Base64.getEncoder().encode(content.getBytes()));
        assertEquals(content, new String(driver.pullFile("/data/local/tmp/remote.txt")));
    }
}
