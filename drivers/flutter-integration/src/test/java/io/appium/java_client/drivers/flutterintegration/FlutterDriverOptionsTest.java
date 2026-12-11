package io.appium.java_client.drivers.flutterintegration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

class FlutterDriverOptionsTest {

    @Test
    void mergeKeepsFlutterAutomationName() {
        var platformCaps = new ImmutableCapabilities(
                "platformName", "Android",
                "appium:automationName", "UiAutomator2",
                "appium:app", "/path/to/app.apk");
        var options = new FlutterDriverOptions().merge(platformCaps);

        assertEquals("FlutterIntegration", options.getAutomationName().orElseThrow());
        assertEquals(Platform.ANDROID, options.getPlatformName());
        assertEquals("/path/to/app.apk", options.getCapability("appium:app"));
    }

    @Test
    void mergeOfCapabilitiesWithoutAutomationNameAddsIt() {
        var options = new FlutterDriverOptions().merge(new ImmutableCapabilities("platformName", "iOS"));

        assertEquals("FlutterIntegration", options.getAutomationName().orElseThrow());
        assertEquals(Platform.IOS, options.getPlatformName());
    }

    @Test
    void mergeReturnsNewInstanceAndKeepsSource() {
        var source = new FlutterDriverOptions();
        var merged = source.merge(new ImmutableCapabilities("platformName", "Mac"));

        assertNotSame(source, merged);
        assertNull(source.getPlatformName());
    }
}
