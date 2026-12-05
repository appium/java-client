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

package io.appium.java_client.drivers.wincore;

import io.appium.java_client.drivers.wincore.options.WincoreOptions;
import io.appium.java_client.drivers.wincore.pagefactory.WincorePageFactory;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WincoreDriverTest {
    private final StubAppiumServer server = new StubAppiumServer("Windows")
            .respond("POST /session/s1/appium/device/pull_file", "{\"value\":\""
                    + Base64.getEncoder().encodeToString("data".getBytes(StandardCharsets.UTF_8)) + "\"}")
            .respond("GET /session/s1/contexts", "{\"value\":[\"NATIVE_APP\",\"WEBVIEW_1\"]}")
            .respond("GET /session/s1/context", "{\"value\":\"WEBVIEW_1\"}");

    @AfterEach
    void stopServer() {
        server.close();
    }

    @Test
    void registersTheWidgetOverrideOfTheDriver() {
        var driver = new WincoreDriver(server.url(), new WincoreOptions());

        assertSame(WincorePageFactory.LOCATORS, driver.nativeLocators());
    }

    @Test
    void wincoreFilesAreTransferredWithTheDriverCommands() {
        var driver = new WincoreDriver(server.url(), new WincoreOptions());

        assertArrayEquals("data".getBytes(StandardCharsets.UTF_8), driver.pullFile("C:\\a.txt"));
        assertEquals("POST /session/s1/appium/device/pull_file", server.lastRequest());
        assertEquals(Map.of("path", "C:\\a.txt"), server.lastBody());

        driver.pushFile("C:\\b.txt", "ZGF0YQ==".getBytes(StandardCharsets.UTF_8));
        assertEquals("POST /session/s1/appium/device/push_file", server.lastRequest());
        assertEquals(Map.of("path", "C:\\b.txt", "data", "ZGF0YQ=="), server.lastBody());

        assertThrows(UnsupportedOperationException.class, () -> driver.pullFolder("C:\\dir"));
    }

    @Test
    void wincoreAppIsLaunchedAndClosedWithTheDriverExtensions() {
        var driver = new WincoreDriver(server.url(), new WincoreOptions());

        driver.closeApp();
        assertEquals("windows: closeApp", server.lastBody().get("script"));

        driver.launchApp();
        assertEquals("windows: launchApp", server.lastBody().get("script"));
    }

    @Test
    void wincoreSwitchesContexts() {
        var driver = new WincoreDriver(server.url(), new WincoreOptions());

        assertEquals(Set.of("NATIVE_APP", "WEBVIEW_1"), driver.getContextHandles());
        assertEquals("GET /session/s1/contexts", server.lastRequest());

        assertEquals("WEBVIEW_1", driver.getContext());
        assertEquals("GET /session/s1/context", server.lastRequest());

        driver.context("WEBVIEW_1");
        assertEquals("POST /session/s1/context", server.lastRequest());
        assertEquals(Map.of("name", "WEBVIEW_1"), server.lastBody());

        assertTrue(driver.isBrowser());
    }
}
