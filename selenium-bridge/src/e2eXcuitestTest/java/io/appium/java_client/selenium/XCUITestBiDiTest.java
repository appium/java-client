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

package io.appium.java_client.selenium;

import io.appium.java_client.drivers.xcuitest.AppXCUITestTest;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.bidi.log.LogEntry;
import org.openqa.selenium.bidi.module.LogInspector;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static io.appium.java_client.contexts.HasBrowserCheck.NATIVE_CONTEXT;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class XCUITestBiDiTest extends AppXCUITestTest {
    private static final Duration LOGS_TIMEOUT = Duration.ofSeconds(15);

    // The events arrive asynchronously and the device log can be quiet: do something, then wait for the first entry
    private void provokeLogs(List<LogEntry> logs) {
        driver.getPageSource();
        driver.activateApp(BUNDLE_ID);
        var deadline = System.nanoTime() + LOGS_TIMEOUT.toNanos();
        while (logs.isEmpty() && System.nanoTime() < deadline) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    @Test
    public void listenForIosLogsOfAllContexts() {
        var selenium = SeleniumBridge.asRemoteWebDriver(driver);
        var logs = new CopyOnWriteArrayList<LogEntry>();
        try (var logInspector = new LogInspector(selenium)) {
            logInspector.onLog(logs::add);
            provokeLogs(logs);
        } finally {
            selenium.closeBiDi();
        }
        assertFalse(logs.isEmpty());
    }

    @Test
    public void listenForIosLogsOfTheNativeContext() {
        var selenium = SeleniumBridge.asRemoteWebDriver(driver);
        var logs = new CopyOnWriteArrayList<LogEntry>();
        try (var logInspector = new LogInspector(NATIVE_CONTEXT, selenium)) {
            logInspector.onLog(logs::add);
            provokeLogs(logs);
        } finally {
            selenium.closeBiDi();
        }
        assertFalse(logs.isEmpty());
    }
}
