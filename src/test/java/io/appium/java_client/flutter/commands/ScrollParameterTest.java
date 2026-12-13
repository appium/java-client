package io.appium.java_client.flutter.commands;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ScrollParameterTest {
    private static final AppiumBy.FlutterBy TARGET = AppiumBy.flutterText("Playwright");

    @Test
    void sendsTheDragDurationInMilliseconds() {
        assertEquals(300L, new ScrollParameter(TARGET).setDragDuration(Duration.ofMillis(300))
                .toJson().get("dragDuration"));
        assertEquals(2000L, new ScrollParameter(TARGET).setDragDuration(Duration.ofSeconds(2))
                .toJson().get("dragDuration"));
    }

    @Test
    void leavesTheDragDurationToTheServerIfNotSet() {
        assertFalse(new ScrollParameter(TARGET).toJson().containsKey("dragDuration"));
    }
}
