package io.appium.java_client.drivers.flutterintegration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.ImmutableCapabilities;
import org.openqa.selenium.Platform;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
