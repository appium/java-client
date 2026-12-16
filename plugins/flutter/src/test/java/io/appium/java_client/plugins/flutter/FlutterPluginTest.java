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

package io.appium.java_client.plugins.flutter;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriverException;

import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlutterPluginTest {
    private static final String EXECUTE = "POST /session/s1/execute/sync";
    private static final FlutterFinder INCREMENT = FlutterFinder.byValueKey("increment");
    // outside the basic multilingual plane
    private static final String EMOJI = new String(Character.toChars(0x1F600));
    private static final FlutterFinder LIST = FlutterFinder.byType("ListView");

    private final StubAppiumServer server = new StubAppiumServer("Android");
    private AppiumDriver driver;
    private FlutterPlugin<AppiumDriver> flutter;

    @BeforeEach
    void connect() {
        driver = new AppiumDriver(server.url(), new ImmutableCapabilities("platformName", "Android"));
        flutter = new FlutterPlugin<>(driver);
    }

    @AfterEach
    void stopServer() {
        server.close();
    }

    private void assertScript(String name, Object... args) {
        assertEquals(EXECUTE, server.lastRequest());
        assertEquals("flutter:" + name, server.lastBody().get("script"));
        assertEquals(List.of(args), server.lastBody().get("args"));
    }

    @Test
    void wrapsTheDriverWithoutChangingIt() {
        assertSame(driver, flutter.driver());
    }

    @Test
    void sendsTheFindersAsIdsAndTheTimeoutsInMilliseconds() {
        flutter.waitFor(INCREMENT);
        assertScript("waitFor", INCREMENT.getId());

        flutter.waitFor(INCREMENT, Duration.ofSeconds(10));
        assertScript("waitFor", INCREMENT.getId(), 10_000.0);

        flutter.waitForAbsent(INCREMENT, Duration.ofMillis(500));
        assertScript("waitForAbsent", INCREMENT.getId(), 500.0);

        flutter.waitForTappable(INCREMENT);
        assertScript("waitForTappable", INCREMENT.getId());
    }

    @Test
    void checksTheConditions() {
        server.respond(EXECUTE, "{\"value\":true}");
        assertTrue(flutter.checkCondition(WaitCondition.ABSENT, INCREMENT));
        assertScript("checkCondition", "waitForAbsent", INCREMENT.getId());

        server.respond(EXECUTE, "{\"value\":false}");
        assertFalse(flutter.checkCondition(WaitCondition.TAPPABLE, INCREMENT, Duration.ofSeconds(2)));
        assertScript("checkCondition", "waitForTappable", INCREMENT.getId(), 2000.0);
    }

    @Test
    void asserts() {
        flutter.assertVisible(INCREMENT);
        assertScript("assertVisible", INCREMENT.getId());
        flutter.assertNotVisible(INCREMENT, Duration.ofSeconds(1));
        assertScript("assertNotVisible", INCREMENT.getId(), 1000.0);
        flutter.assertTappable(INCREMENT);
        assertScript("assertTappable", INCREMENT.getId());
    }

    @Test
    void synchronizes() {
        flutter.waitForCondition("NoPendingFrameCondition");
        assertScript("waitForCondition", "NoPendingFrameCondition");
        flutter.waitUntilNoTransientCallbacks();
        assertScript("waitUntilNoTransientCallbacks");
        flutter.waitUntilNoTransientCallbacks(Duration.ofSeconds(3));
        assertScript("waitUntilNoTransientCallbacks", 3000.0);
        flutter.waitForFirstFrame();
        assertScript("waitForFirstFrame");

        server.respond(EXECUTE, "{\"value\":{\"isError\":false,\"response\":{}}}");
        assertEquals(Map.of("isError", false, "response", Map.of()), flutter.setFrameSync(false));
        assertScript("setFrameSync", false);
        flutter.setFrameSync(true, Duration.ofSeconds(1));
        assertScript("setFrameSync", true, 1000.0);
    }

    @Test
    void tapsAndEntersText() {
        flutter.clickElement(INCREMENT);
        assertScript("clickElement", INCREMENT.getId());
        flutter.clickElement(INCREMENT, Duration.ofSeconds(2));
        assertScript("clickElement", INCREMENT.getId(), Map.of("timeout", 2000.0));

        flutter.longTap(INCREMENT);
        assertScript("longTap", INCREMENT.getId());
        flutter.longTap(INCREMENT, Duration.ofSeconds(2));
        assertScript("longTap", INCREMENT.getId(), Map.of("durationMilliseconds", 2000.0));
        flutter.longTap(INCREMENT, Duration.ofSeconds(2), 30);
        assertScript("longTap", INCREMENT.getId(), Map.of("durationMilliseconds", 2000.0, "frequency", 30.0));
        assertThrows(IllegalArgumentException.class, () -> flutter.longTap(INCREMENT, Duration.ofSeconds(1), 0));

        flutter.enterText("hello");
        assertScript("enterText", "hello");
        flutter.setTextEntryEmulation(true);
        assertScript("setTextEntryEmulation", true);
        flutter.sendTextInputAction(TextInputAction.CONTINUE_ACTION);
        assertScript("sendTextInputAction", "continueAction");
    }

    @Test
    void scrolls() {
        flutter.scroll(LIST, 0, -200, Duration.ofMillis(300));
        assertScript("scroll", LIST.getId(),
                Map.of("dx", 0.0, "dy", -200.0, "durationMilliseconds", 300.0, "frequency", 60.0));
        flutter.scroll(LIST, 10, 0, Duration.ofMillis(300), 30);
        assertScript("scroll", LIST.getId(),
                Map.of("dx", 10.0, "dy", 0.0, "durationMilliseconds", 300.0, "frequency", 30.0));
        assertThrows(IllegalArgumentException.class, () -> flutter.scroll(LIST, 0, 0, Duration.ofMillis(300)));
        assertThrows(IllegalArgumentException.class, () -> flutter.scroll(LIST, 0, 1, Duration.ofMillis(300), 0));
        assertThrows(IllegalArgumentException.class,
                () -> flutter.scroll(LIST, Double.NaN, 0, Duration.ofMillis(300)));
        assertThrows(IllegalArgumentException.class,
                () -> flutter.scroll(LIST, 0, Double.POSITIVE_INFINITY, Duration.ofMillis(300)));
        assertThrows(IllegalArgumentException.class, () -> flutter.scrollIntoView(INCREMENT, Double.NaN));

        flutter.scrollIntoView(INCREMENT);
        assertScript("scrollIntoView", INCREMENT.getId());
        flutter.scrollIntoView(INCREMENT, 0.5);
        assertScript("scrollIntoView", INCREMENT.getId(), Map.of("alignment", 0.5));
        flutter.scrollIntoView(INCREMENT, 0.5, Duration.ofSeconds(4));
        assertScript("scrollIntoView", INCREMENT.getId(), Map.of("alignment", 0.5, "timeout", 4000.0));
    }

    @Test
    void scrollsUntilTheItemIsThere() {
        var item = FlutterFinder.byText("Item 15");
        var options = ScrollUntilOptions.builder(item)
                .dyScroll(-200)
                .duration(Duration.ofMillis(200))
                .frequency(30)
                .alignment(0.5)
                .waitTimeout(Duration.ofSeconds(20))
                .build();

        flutter.scrollUntilVisible(LIST, options);
        assertScript("scrollUntilVisible", LIST.getId(), Map.of(
                "item", item.getId(), "dyScroll", -200.0, "durationMilliseconds", 200.0, "frequency", 30.0,
                "alignment", 0.5, "waitTimeoutMilliseconds", 20_000.0));

        flutter.scrollUntilTapable(LIST, options);
        assertEquals("flutter:scrollUntilTapable", server.lastBody().get("script"));
    }

    @Test
    void checksTheScrollOptions() {
        var builder = ScrollUntilOptions.builder(INCREMENT);
        assertThrows(IllegalStateException.class, builder::build);
        assertThrows(IllegalStateException.class, () -> builder.dxScroll(0).dyScroll(0).build());
        assertThrows(IllegalArgumentException.class, () -> builder.waitTimeout(Duration.ofDays(30)));
        assertThrows(IllegalArgumentException.class, () -> builder.duration(Duration.ofSeconds(Long.MAX_VALUE)));
        assertThrows(IllegalArgumentException.class, () -> builder.frequency(0));
        assertThrows(IllegalArgumentException.class, () -> builder.dxScroll(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> builder.waitTimeout(Duration.ofSeconds(-1)));
    }

    @Test
    void readsTheGeometry() {
        server.respond(EXECUTE, "{\"value\":{\"dx\":10.5,\"dy\":20}}");

        assertEquals(new FlutterOffset(10.5, 20), flutter.getCenter(INCREMENT));
        assertScript("getCenter", INCREMENT.getId());
        assertEquals(new FlutterOffset(10.5, 20), flutter.getTopLeft(INCREMENT));
        assertScript("getTopLeft", INCREMENT.getId());
        flutter.getTopRight(INCREMENT);
        assertScript("getTopRight", INCREMENT.getId());
        flutter.getBottomLeft(INCREMENT);
        assertScript("getBottomLeft", INCREMENT.getId());
        flutter.getBottomRight(INCREMENT);
        assertScript("getBottomRight", INCREMENT.getId());
        flutter.getOffset(INCREMENT, OffsetType.BOTTOM_RIGHT);
        assertScript("getOffset", INCREMENT.getId(), Map.of("offsetType", "bottomRight"));

        server.respond(EXECUTE, "{\"value\":null}");
        assertThrows(WebDriverException.class, () -> flutter.getCenter(INCREMENT));
    }

    @Test
    void readsTheDiagnostics() {
        server.respond(EXECUTE, "{\"value\":\"tree\"}");
        assertEquals("tree", flutter.getRenderTree());
        assertScript("getRenderTree");
        assertEquals("tree", flutter.getLayerTree());
        assertScript("getLayerTree");
        flutter.getLayerTree(Duration.ofSeconds(2));
        assertScript("getLayerTree", 2000.0);

        server.respond(EXECUTE, "{\"value\":{\"properties\":[]}}");
        assertEquals(Map.of("properties", List.of()), flutter.getWidgetDiagnostics(INCREMENT));
        assertScript("getWidgetDiagnostics", INCREMENT.getId());
        flutter.getRenderObjectDiagnostics(INCREMENT, 2, false);
        assertScript("getRenderObjectDiagnostics", INCREMENT.getId(),
                Map.of("subtreeDepth", 2.0, "includeProperties", false));
        assertThrows(IllegalArgumentException.class, () -> flutter.getWidgetDiagnostics(INCREMENT, -1, true));

        server.respond(EXECUTE, "{\"value\":true}");
        assertTrue(flutter.setSemantics(true));
        assertScript("setSemantics", true);
        flutter.setSemantics(false, Duration.ofSeconds(1));
        assertScript("setSemantics", false, 1000.0);

        server.respond(EXECUTE, "{\"value\":7}");
        assertEquals(7, flutter.getSemanticsId(INCREMENT));
        assertScript("getSemanticsId", INCREMENT.getId());
    }

    @Test
    void talksToTheVm() {
        server.respond(EXECUTE, "{\"value\":\"ok\"}");
        assertEquals("ok", flutter.checkHealth());
        assertScript("checkHealth");

        server.respond(EXECUTE, "{\"value\":null}");
        assertNull(flutter.getVmServiceUrl());
        assertScript("getVMServiceUrl");

        server.respond(EXECUTE, "{\"value\":{\"type\":\"Isolate\"}}");
        assertEquals(Map.of("type", "Isolate"), flutter.getVmInfo());
        assertScript("getVMInfo");
        flutter.getIsolate();
        assertScript("getIsolate");
        flutter.getIsolate("isolates/2");
        assertScript("getIsolate", "isolates/2");
        flutter.setIsolateId("isolates/2");
        assertScript("setIsolateId", "isolates/2");

        flutter.clearTimeline();
        assertScript("clearTimeline");
        flutter.forceGc();
        assertScript("forceGC");
        flutter.reconnect();
        assertScript("connectObservatoryWsUrl");
    }

    @Test
    void callsTheExtensionsOfTheApp() {
        server.respond(EXECUTE, "{\"value\":{\"isError\":false,\"response\":{\"message\":\"hi\"}}}");

        flutter.requestData("ping");
        assertScript("requestData", "ping");
        flutter.getTextWithCommandExtension("title");
        assertScript("getTextWithCommandExtension", Map.of("findBy", "title"));
        flutter.dragAndDropWithCommandExtension(Map.of("from", "a"));
        assertScript("dragAndDropWithCommandExtension", Map.of("from", "a"));
        flutter.customCommandExtension("myCommand", Map.of("x", "y"));
        assertScript("customCommandExtension", Map.of("command", "myCommand", "args", Map.of("x", "y")));
    }

    @Test
    void runsAnyScript() {
        server.respond(EXECUTE, "{\"value\":\"result\"}");

        String result = flutter.executeFlutterScript("somethingNew", INCREMENT, 5, Map.of("a", "b"));

        assertEquals("result", result);
        assertScript("somethingNew", INCREMENT.getId(), 5.0, Map.of("a", "b"));
    }

    @Test
    void elementsUseTheIdOfTheFinder() {
        server.respond("GET /session/s1/element/" + INCREMENT.getId() + "/text", "{\"value\":\"3\"}");
        var element = flutter.element(INCREMENT);

        assertEquals(INCREMENT, element.getFinder());
        assertEquals(INCREMENT.getId(), element.getId());
        element.click();
        assertEquals("POST /session/s1/element/" + INCREMENT.getId() + "/click", server.lastRequest());
        assertEquals("3", element.getText());
        element.sendKeys("a", "b", EMOJI);
        assertEquals("POST /session/s1/element/" + INCREMENT.getId() + "/value", server.lastRequest());
        assertEquals("ab" + EMOJI, server.lastBody().get("text"));
        assertEquals(List.of("a", "b", EMOJI), server.lastBody().get("value"));
        element.clear();
        assertEquals("POST /session/s1/element/" + INCREMENT.getId() + "/clear", server.lastRequest());
    }

    @Test
    void rejectsNullArgumentsWithAMessage() {
        var nullPointer = assertThrows(NullPointerException.class, () -> flutter.getTextWithCommandExtension(null));
        assertEquals("findBy", nullPointer.getMessage());
        assertThrows(NullPointerException.class, () -> flutter.scrollUntilVisible(LIST, null));
        assertThrows(NullPointerException.class, () -> flutter.scrollUntilTapable(LIST, null));
        assertThrows(NullPointerException.class, () -> flutter.customCommandExtension("c", null));
        assertThrows(NullPointerException.class, () -> flutter.waitFor((FlutterFinder) null));
    }

    @Test
    void doesNotSendTheUnsupportedCommandsOfAnElementToTheHostDriver() {
        var element = flutter.element(INCREMENT);
        final var before = server.requests().size();

        assertThrows(UnsupportedOperationException.class, element::isDisplayed);
        assertThrows(UnsupportedOperationException.class, element::getRect);
        assertThrows(UnsupportedOperationException.class, element::getLocation);
        assertThrows(UnsupportedOperationException.class, element::getSize);
        assertThrows(UnsupportedOperationException.class, element::isEnabled);
        assertThrows(UnsupportedOperationException.class, element::submit);
        assertThrows(UnsupportedOperationException.class, () -> element.getAttribute("a"));
        assertThrows(UnsupportedOperationException.class, () -> element.findElement(By.id("a")));
        assertThrows(UnsupportedOperationException.class, () -> element.getScreenshotAs(OutputType.BYTES));
        assertEquals(before, server.requests().size());
    }

    @Test
    void sendsTheRegularExpressionOfALabel() {
        flutter.waitFor(FlutterFinder.bySemanticsLabel(Pattern.compile("count.*")));
        assertEquals(EXECUTE, server.lastRequest());
        assertTrue(new String(Base64.getUrlDecoder().decode(
                (String) ((List<?>) server.lastBody().get("args")).get(0))).contains("\"isRegExp\":true"));
    }
}
