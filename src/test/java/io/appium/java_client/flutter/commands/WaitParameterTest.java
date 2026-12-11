package io.appium.java_client.flutter.commands;

import io.appium.java_client.AppiumBy;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.json.Json;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class WaitParameterTest {
    private static final AppiumBy.FlutterBy LOCATOR = AppiumBy.flutterKey("message_field");

    @Test
    void sendsTheTimeoutAsANumberOfSeconds() {
        Map<String, Object> params = new WaitParameter()
                .setLocator(LOCATOR)
                .setTimeout(Duration.ofSeconds(10))
                .toJson();

        assertEquals(10L, params.get("timeout"));
        Map<String, Object> sent = new Json().toType(new Json().toJson(params), Json.MAP_TYPE);
        assertEquals(10L, sent.get("timeout"));
    }

    @Test
    void roundsAPartialSecondUp() {
        assertEquals(2L, new WaitParameter().setLocator(LOCATOR).setTimeout(Duration.ofMillis(1500))
                .toJson().get("timeout"));
        assertEquals(1L, new WaitParameter().setLocator(LOCATOR).setTimeout(Duration.ofMillis(1))
                .toJson().get("timeout"));
        assertEquals(0L, new WaitParameter().setLocator(LOCATOR).setTimeout(Duration.ZERO)
                .toJson().get("timeout"));
    }

    @Test
    void leavesTheTimeoutToTheServerIfNotSet() {
        assertFalse(new WaitParameter().setLocator(LOCATOR).toJson().containsKey("timeout"));
    }
}
