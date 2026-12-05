package io.appium.java_client.drivers.uiautomator2;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SettingTest extends BaseAndroidTest {

    @Test public void ignoreUnimportantViewsTest() {
        driver.ignoreUnimportantViews(true);
        assertEquals(true, driver.getSettings()
                .get(AndroidSetting.IGNORE_UNIMPORTANT_VIEWS.toString()));

        driver.ignoreUnimportantViews(false);
        assertEquals(false, driver.getSettings()
                .get(AndroidSetting.IGNORE_UNIMPORTANT_VIEWS.toString()));
    }

    @Test public void configuratorTest() {
        driver.configuratorSetActionAcknowledgmentTimeout(Duration.ofMillis(500));
        assertJSONElementContains(AndroidSetting.WAIT_ACTION_ACKNOWLEDGMENT_TIMEOUT, 500);

        driver.configuratorSetKeyInjectionDelay(Duration.ofMillis(400));
        assertJSONElementContains(AndroidSetting.KEY_INJECTION_DELAY, 400);

        driver.configuratorSetScrollAcknowledgmentTimeout(Duration.ofMillis(300));
        assertJSONElementContains(AndroidSetting.WAIT_SCROLL_ACKNOWLEDGMENT_TIMEOUT, 300);

        driver.configuratorSetWaitForIdleTimeout(Duration.ofMillis(600));
        assertJSONElementContains(AndroidSetting.WAIT_FOR_IDLE_TIMEOUT, 600);

        driver.configuratorSetWaitForSelectorTimeout(Duration.ofSeconds(1));
        assertJSONElementContains(AndroidSetting.WAIT_FOR_SELECTOR_TIMEOUT, 1000);
    }

    @Test public void testNormalizeTagNames() {
        assertEquals(false, driver.getSettings()
            .get(AndroidSetting.NORMALIZE_TAG_NAMES.toString()));
        driver.normalizeTagNames(true);
        assertEquals(true, driver.getSettings()
            .get(AndroidSetting.NORMALIZE_TAG_NAMES.toString()));
    }

    @Test public void testSetShouldUseCompactResponses() {
        assertEquals(true, driver.getSettings()
            .get(AndroidSetting.SHOULD_USE_COMPACT_RESPONSES.toString()));
        driver.setShouldUseCompactResponses(false);
        assertEquals(false, driver.getSettings()
            .get(AndroidSetting.SHOULD_USE_COMPACT_RESPONSES.toString()));
    }

    @Test public void testSetElementResponseAttributes() {
        assertEquals("", driver.getSettings()
            .get(AndroidSetting.ELEMENT_RESPONSE_ATTRIBUTES.toString()));
        driver.setElementResponseAttributes("type,label");
        assertEquals("type,label", driver.getSettings()
            .get(AndroidSetting.ELEMENT_RESPONSE_ATTRIBUTES.toString()));
    }

    @Test public void testAllowInvisibleElements() {
        assertEquals(false, driver.getSettings()
            .get(AndroidSetting.ALLOW_INVISIBLE_ELEMENTS.toString()));
        driver.allowInvisibleElements(true);
        assertEquals(true, driver.getSettings()
            .get(AndroidSetting.ALLOW_INVISIBLE_ELEMENTS.toString()));
    }

    @Test public void testEnableNotificationListener() {
        assertEquals(true, driver.getSettings()
            .get(AndroidSetting.ENABLE_NOTIFICATION_LISTENER.toString()));
        driver.enableNotificationListener(false);
        assertEquals(false, driver.getSettings()
            .get(AndroidSetting.ENABLE_NOTIFICATION_LISTENER.toString()));
    }

    @Test public void testShutdownOnPowerDisconnect() {
        assertEquals(true, driver.getSettings()
            .get(AndroidSetting.SHUTDOWN_ON_POWER_DISCONNECT.toString()));
        driver.shutdownOnPowerDisconnect(false);
        assertEquals(false, driver.getSettings()
            .get(AndroidSetting.SHUTDOWN_ON_POWER_DISCONNECT.toString()));
    }

    @Test public void testSetTrackScrollEvents() {
        assertEquals(true, driver.getSettings()
            .get(AndroidSetting.TRACK_SCROLL_EVENTS.toString()));
        driver.setTrackScrollEvents(false);
        assertEquals(false, driver.getSettings()
            .get(AndroidSetting.TRACK_SCROLL_EVENTS.toString()));
    }

    @Test public void testSettingByString() {
        assertEquals(true, driver.getSettings()
                .get("shouldUseCompactResponses"));
        driver.setSetting("shouldUseCompactResponses", false);
        assertEquals(false, driver.getSettings()
                .get("shouldUseCompactResponses"));
        driver.setSetting("shouldUseCompactResponses", true);
        assertEquals(true, driver.getSettings()
                .get("shouldUseCompactResponses"));
    }

    @Test public void setMultipleSettings() {
        EnumMap<AndroidSetting, Object> enumSettings = new EnumMap<>(AndroidSetting.class);
        enumSettings.put(AndroidSetting.IGNORE_UNIMPORTANT_VIEWS, true);
        enumSettings.put(AndroidSetting.ELEMENT_RESPONSE_ATTRIBUTES, "type,label");
        driver.setSettings(enumSettings);
        Map<String, Object> actual = driver.getSettings();
        assertEquals(true, actual.get(AndroidSetting.IGNORE_UNIMPORTANT_VIEWS.toString()));
        assertEquals("type,label", actual.get(AndroidSetting.ELEMENT_RESPONSE_ATTRIBUTES.toString()));

        Map<String, Object> mapSettings = new HashMap<>();
        mapSettings.put(AndroidSetting.IGNORE_UNIMPORTANT_VIEWS.toString(), false);
        mapSettings.put(AndroidSetting.ELEMENT_RESPONSE_ATTRIBUTES.toString(), "");
        driver.setSettings(mapSettings);
        actual = driver.getSettings();
        assertEquals(false, actual.get(AndroidSetting.IGNORE_UNIMPORTANT_VIEWS.toString()));
        assertEquals("", actual.get(AndroidSetting.ELEMENT_RESPONSE_ATTRIBUTES.toString()));
    }

    private void assertJSONElementContains(AndroidSetting setting, long value) {
        assertEquals(driver.getSettings().get(setting.toString()), value);
    }
}
