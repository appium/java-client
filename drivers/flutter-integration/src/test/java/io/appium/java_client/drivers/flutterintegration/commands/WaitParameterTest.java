package io.appium.java_client.drivers.flutterintegration.commands;

import io.appium.java_client.drivers.flutterintegration.FlutterBy;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class WaitParameterTest {
    private static final FlutterBy LOCATOR = FlutterBy.flutterKey("message_field");

    @Test
    void sendsTheTimeoutAsANumberOfSeconds() {
        Map<String, Object> params = new WaitParameter()
                .setLocator(LOCATOR)
                .setTimeout(Duration.ofSeconds(10))
                .toJson();

        assertEquals(10L, params.get("timeout"));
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
