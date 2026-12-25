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

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DetoxXcuitestPluginTest {
    private static final String EXECUTE = "POST /session/s1/execute/sync";
    private static final String ELEMENT = "element-6066-11e4-a52e-4f735466cecf";

    private final StubAppiumServer server = new StubAppiumServer("iOS");
    private AppiumDriver driver;
    private DetoxXcuitestPlugin<AppiumDriver> detox;
    private WebElement element;
    private WebElement target;

    @BeforeEach
    void connect() {
        driver = new AppiumDriver(server.url(), new ImmutableCapabilities("platformName", "iOS"));
        detox = new DetoxXcuitestPlugin<>(driver);
        element = find("e1");
        target = find("e2");
    }

    @AfterEach
    void stopServer() {
        server.close();
    }

    private WebElement find(String id) {
        server.respond("POST /session/s1/element", "{\"value\":{\"" + ELEMENT + "\":\"" + id + "\"}}");
        return driver.findElement(DetoxBy.predicate("id == '" + id + "'"));
    }

    private void assertScript(String name, Object... args) {
        assertEquals(EXECUTE, server.lastRequest());
        assertEquals("mobile: " + name, server.lastBody().get("script"));
        assertEquals(List.of(args), server.lastBody().get("args"));
    }

    @Test
    void wrapsTheDriverWithoutChangingIt() {
        assertSame(driver, detox.driver());
    }

    @Test
    void findsWithThePredicateStrategyAsItIs() {
        assertEquals(Map.of("using", "-detox predicate", "value", "id == 'e2'"), server.lastBody());
    }

    @Test
    void readsTheStatusAndReloads() {
        server.respond(EXECUTE, "{\"value\":{\"app_status\":\"idle\"}}");
        assertEquals(Map.of("app_status", "idle"), detox.detoxStatus());
        assertScript("detoxStatus");

        detox.reloadReactNative();
        assertScript("detoxReloadReactNative");
    }

    @Test
    void swipesAndScrolls() {
        detox.swipe(element, DetoxDirection.LEFT);
        assertScript("detoxSwipe", Map.of("elementId", "e1", "direction", "left"));

        detox.swipe(element, DetoxDirection.UP,
                new DetoxSwipeOptions().setSpeed(DetoxSpeed.SLOW).setOffset(0.5).setStartPoint(0, 1));
        assertScript("detoxSwipe", Map.of("elementId", "e1", "direction", "up", "speed", "slow",
                "offset", 0.5, "startX", 0.0, "startY", 1.0));

        detox.scroll(element, DetoxDirection.DOWN, 300);
        assertScript("detoxScroll", Map.of("elementId", "e1", "direction", "down", "pixels", 300.0));

        detox.scrollTo(element, DetoxEdge.BOTTOM, new DetoxScrollOptions().setStartPoint(0.5, 0.5));
        assertScript("detoxScrollTo", Map.of("elementId", "e1", "edge", "bottom", "startX", 0.5, "startY", 0.5));
    }

    @Test
    void pressesAndDrags() {
        detox.longPress(element);
        assertScript("detoxLongPress", Map.of("elementId", "e1"));

        detox.longPress(element,
                new DetoxLongPressOptions().setDuration(Duration.ofSeconds(2)).setPoint(10, 20));
        assertScript("detoxLongPress", Map.of("elementId", "e1", "duration", 2000.0, "x", 10.0, "y", 20.0));

        detox.longPressAndDrag(element, target, Duration.ofSeconds(1), new DetoxDragOptions()
                .setStartPoint(0.1, 0.2)
                .setEndPoint(0.3, 0.4)
                .setSpeed(DetoxSpeed.FAST)
                .setHoldDuration(Duration.ofMillis(500)));
        assertScript("detoxLongPressAndDrag", Map.of("elementId", "e1", "targetElementId", "e2",
                "duration", 1000.0, "startX", 0.1, "startY", 0.2, "endX", 0.3, "endY", 0.4,
                "speed", "fast", "holdDuration", 500.0));

        detox.tap(element, 1, 2);
        assertScript("detoxTap", Map.of("elementId", "e1", "x", 1.0, "y", 2.0));

        detox.multiTap(element, 2);
        assertScript("detoxMultiTap", Map.of("elementId", "e1", "times", 2.0));
    }

    @Test
    void pinches() {
        detox.pinch(element, 1.5);
        assertScript("detoxPinch", Map.of("elementId", "e1", "scale", 1.5));

        detox.pinch(element, DetoxPinchDirection.INWARD,
                new DetoxPinchOptions().setSpeed(DetoxSpeed.SLOW).setAngle(1.0));
        assertScript("detoxPinchWithAngle",
                Map.of("elementId", "e1", "direction", "inward", "speed", "slow", "angle", 1.0));
    }

    @Test
    void controlsTheWidgets() {
        detox.tapKey(element, DetoxKey.BACKSPACE);
        assertScript("detoxTapKey", Map.of("elementId", "e1", "key", "backspace"));

        detox.replaceText(element, "");
        assertScript("detoxReplaceText", Map.of("elementId", "e1", "text", ""));

        detox.adjustSlider(element, 0.25);
        assertScript("detoxAdjustSlider", Map.of("elementId", "e1", "position", 0.25));

        detox.setPickerColumn(element, 0, "100");
        assertScript("detoxSetPickerColumn", Map.of("elementId", "e1", "column", 0.0, "value", "100"));

        detox.setDatePickerDate(element, OffsetDateTime.of(2026, 12, 24, 9, 30, 0, 5, ZoneOffset.UTC));
        assertScript("detoxSetDatePicker", Map.of("elementId", "e1", "date", "2026-12-24T09:30:00Z"));

        detox.setDatePickerDate(element, OffsetDateTime.of(2026, 1, 2, 3, 4, 5, 0, ZoneOffset.ofHours(2)));
        assertScript("detoxSetDatePicker", Map.of("elementId", "e1", "date", "2026-01-02T03:04:05+02:00"));
    }

    @Test
    void acceptsADecoratedElement() {
        var decorated = new EventFiringDecorator<WebDriver>(WebDriver.class, new WebDriverListener() {
        }).decorate(driver);
        server.respond("POST /session/s1/element", "{\"value\":{\"" + ELEMENT + "\":\"e3\"}}");

        detox.multiTap(decorated.findElement(DetoxBy.predicate("id == 'e3'")), 1);
        assertScript("detoxMultiTap", Map.of("elementId", "e3", "times", 1.0));
    }

    @Test
    void rejectsWhatThePluginRejectsBeforeTheRequest() {
        final var count = server.requests().size();
        assertThrows(IllegalArgumentException.class, () -> detox.multiTap(element, 0));
        assertThrows(IllegalArgumentException.class, () -> detox.pinch(element, 0));
        assertThrows(IllegalArgumentException.class, () -> detox.adjustSlider(element, 1.1));
        assertThrows(IllegalArgumentException.class, () -> detox.setPickerColumn(element, -1, "1"));
        assertThrows(IllegalArgumentException.class, () -> detox.scroll(element, DetoxDirection.UP, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new DetoxSwipeOptions().setStartPoint(-0.1, 0));
        assertEquals(count, server.requests().size());
    }
}
