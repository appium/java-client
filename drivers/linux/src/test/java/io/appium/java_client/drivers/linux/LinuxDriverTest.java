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

package io.appium.java_client.drivers.linux;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.linux.appmanagement.AppTarget;
import io.appium.java_client.drivers.linux.appmanagement.ApplicationState;
import io.appium.java_client.drivers.linux.input.ScrollOptions;
import io.appium.java_client.drivers.linux.options.LinuxOptions;
import io.appium.java_client.drivers.linux.pagefactory.LinuxPageFactory;
import io.appium.java_client.drivers.linux.screenstream.ScreenStreamOptions;
import io.appium.java_client.drivers.linux.screenstream.StreamKind;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinuxDriverTest {
    private static final String EXECUTE = "POST /session/s1/execute/sync";

    private final StubAppiumServer server = new StubAppiumServer("Linux");

    @AfterEach
    void stopServer() {
        server.close();
    }

    private LinuxDriver driver() {
        return new LinuxDriver(server.url(), new LinuxOptions());
    }

    private void respond(String value) {
        server.respond(EXECUTE, "{\"value\":" + value + "}");
    }

    private void assertScript(String script, Map<String, ?> args) {
        assertEquals(EXECUTE, server.lastRequest());
        assertEquals(script, server.lastBody().get("script"));
        assertEquals(args.isEmpty() ? List.of() : List.of(args), server.lastBody().get("args"));
    }

    @Test
    void registersThePageFactoryOfTheDriver() {
        assertSame(LinuxPageFactory.LOCATORS, driver().nativeLocators());
    }

    @Test
    void managesApplications() {
        var driver = driver();
        respond("{\"windows\":[\"w1\"]}");

        assertEquals(List.of("w1"), driver.launchApp(AppTarget.path("gedit"), List.of("-n"), Map.of("A", "b")));
        assertScript("linux: launchApp", Map.of("appPath", "gedit", "arguments", List.of("-n"),
                "environment", Map.of("A", "b")));

        driver.launchApp(AppTarget.process(7));
        assertScript("linux: launchApp", Map.of("processId", 7.0));

        driver.activateApp();
        assertScript("linux: activateApp", Map.of());

        driver.activateApp(AppTarget.path("gedit"));
        assertScript("linux: activateApp", Map.of("appPath", "gedit"));

        respond("{\"terminated\":true,\"windows\":[\"w1\"]}");
        var result = driver.terminateApp();
        assertScript("linux: terminateApp", Map.of());
        assertTrue(result.isTerminated());
        assertEquals(List.of("w1"), result.getWindows());

        driver.terminateApp(AppTarget.path("gedit"));
        assertScript("linux: terminateApp", Map.of("appPath", "gedit"));
    }

    @Test
    void readsTheApplicationState() {
        var driver = driver();
        respond("{\"state\":4,\"windows\":[{\"handle\":\"w1\",\"name\":\"Editor\",\"active\":true,"
                + "\"minimized\":false,\"displayId\":\"DP-1\"}]}");

        var status = driver.queryAppState(AppTarget.path("gedit"));

        assertScript("linux: queryAppState", Map.of("appPath", "gedit"));
        assertEquals(ApplicationState.RUNNING_IN_FOREGROUND, status.getState());
        var window = status.getWindows().get(0);
        assertEquals("w1", window.getHandle());
        assertEquals("Editor", window.getName());
        assertTrue(window.isActive());
        assertFalse(window.isMinimized());
        assertEquals(Optional.empty(), window.isMaximized());
        assertEquals(Optional.of("DP-1"), window.getDisplayId());

        respond("{\"state\":1,\"windows\":[]}");
        assertEquals(ApplicationState.NOT_RUNNING, driver.queryAppState().getState());
        assertScript("linux: queryAppState", Map.of());
    }

    @Test
    void listsApplications() {
        var driver = driver();
        respond("[{\"name\":\"gedit\",\"pid\":7},{\"name\":\"unknown\",\"pid\":null}]");

        var apps = driver.listApplications();

        assertScript("linux: listApplications", Map.of());
        assertEquals("gedit", apps.get(0).getName());
        assertEquals(Optional.of(7L), apps.get(0).getProcessId());
        assertEquals(Optional.empty(), apps.get(1).getProcessId());
    }

    @Test
    void transfersTheClipboardTextAsBase64() {
        var driver = driver();
        var text = "café ".repeat(20);

        driver.setClipboardText(text);
        var content = java.util.Base64.getEncoder()
                .encodeToString(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertScript("linux: setClipboard", Map.of("content", content));

        respond("\"" + content + "\"");
        assertEquals(text, driver.getClipboardText());
        assertScript("linux: getClipboard", Map.of());
    }

    @Test
    void readsDisplaysAndScreenshots() {
        var driver = driver();
        respond("[{\"id\":\"DP-1\",\"name\":\"Dell\",\"rect\":{\"x\":1,\"y\":2,\"width\":30,\"height\":40},"
                + "\"pixelWidth\":60,\"pixelHeight\":80,\"scale\":2,\"primary\":true}]");

        var display = driver.listDisplays().get(0);
        assertScript("linux: listDisplays", Map.of());
        assertEquals(new Rectangle(1, 2, 40, 30), display.getRect());
        assertEquals(60, display.getPixelWidth());
        assertEquals(80, display.getPixelHeight());
        assertEquals(2.0, display.getScale());
        assertTrue(display.isPrimary());

        respond("[{\"id\":\"DP-1\",\"primary\":true,\"payload\":\"AQI=\"}]");
        assertEquals("DP-1", driver.takeDisplayScreenshots().get(0).getId());
        assertScript("linux: screenshots", Map.of());
        assertArrayEquals(new byte[]{1, 2},
                driver.takeDisplayScreenshot("DP-1").getScreenshot(OutputType.BYTES));
        assertScript("linux: screenshots", Map.of("displayId", "DP-1"));

        respond("\"AQI=\"");
        assertArrayEquals(new byte[]{1, 2}, driver.takeWindowScreenshot(OutputType.BYTES));
        assertScript("linux: windowScreenshot", Map.of());
    }

    @Test
    void scrolls() {
        var driver = driver();

        driver.scroll(new ScrollOptions().setOffset(1, 2).setDelta(0, 100).setDuration(Duration.ofSeconds(1)));

        assertScript("linux: scroll", Map.of("x", 1.0, "y", 2.0, "deltaX", 0.0, "deltaY", 100.0, "duration", 1000.0));
    }

    @Test
    void scrollsFromAPlainOrDecoratedElement() {
        var driver = driver();
        server.respond("POST /session/s1/element",
                "{\"value\":{\"element-6066-11e4-a52e-4f735466cecf\":\"e1\"}}");
        var decorated = new EventFiringDecorator<>(WebDriver.class, new WebDriverListener() {}).decorate(driver);
        var locator = AppiumBy.className("list");

        for (var element : List.of(driver.findElement(locator), decorated.findElement(locator))) {
            driver.scroll(new ScrollOptions().setElement(element));
            assertScript("linux: scroll", Map.of("elementId", "e1"));
        }
    }

    @Test
    void streamsTheScreen() {
        var driver = driver();
        respond("{\"streamId\":\"m1\",\"kind\":\"video\",\"tracks\":[\"video\"],\"codec\":\"h264\","
                + "\"capture\":\"pipewire\",\"width\":10,\"height\":20}");

        var stream = driver.startScreenStream(new ScreenStreamOptions()
                .setKind(StreamKind.VIDEO).setFps(30).setBatchInterval(Duration.ofMillis(10)));

        assertScript("linux: startMediaStream", Map.of("kind", "video", "fps", 30.0, "batchMs", 10.0));
        assertEquals("m1", stream.getStreamId());
        assertEquals(StreamKind.VIDEO, stream.getKind());
        assertEquals(List.of("video"), stream.getTracks());
        assertEquals("h264", stream.getCodec());
        assertEquals("pipewire", stream.getCapture());
        assertEquals(10, stream.getWidth());
        assertEquals(20, stream.getHeight());

        driver.stopScreenStream("m1");
        assertScript("linux: stopMediaStream", Map.of("streamId", "m1"));

        respond("{\"supported\":true,\"kinds\":[\"jpeg\"],\"audio\":false,\"videoUnavailable\":\"no codec\"}");
        var capabilities = driver.getScreenStreamCapabilities();
        assertScript("linux: getMediaStreamCapabilities", Map.of());
        assertTrue(capabilities.isSupported());
        assertEquals(List.of(StreamKind.JPEG), capabilities.getKinds());
        assertFalse(capabilities.isAudioSupported());
        assertEquals(Optional.of("no codec"), capabilities.getVideoUnavailableReason());
        assertEquals(Optional.empty(), capabilities.getAudioUnavailableReason());
    }

    @Test
    void switchesContextsAndDescribesThem() {
        var driver = driver();
        server.respond("GET /session/s1/contexts", "{\"value\":[\"NATIVE_APP\",\"WEBVIEW_1\"]}");

        assertEquals(2, driver.getContextHandles().size());
        driver.context("WEBVIEW_1");
        assertEquals("POST /session/s1/context", server.lastRequest());

        respond("[{\"id\":\"NATIVE_APP\"}]");
        assertEquals("NATIVE_APP", driver.getContextDetails(Duration.ofSeconds(1)).get(0).get("id"));
        assertScript("linux: getContexts", Map.of("waitForWebviewMs", 1000.0));
    }

    @Test
    void rejectsABlankApplicationTarget() {
        assertThrows(IllegalArgumentException.class, () -> AppTarget.path(" "));
        assertThrows(IllegalArgumentException.class, () -> AppTarget.process(0));
    }
}
