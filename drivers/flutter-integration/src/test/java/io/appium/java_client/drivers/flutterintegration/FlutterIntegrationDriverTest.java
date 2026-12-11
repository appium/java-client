package io.appium.java_client.drivers.flutterintegration;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlutterIntegrationDriverTest {
    private final StubAppiumServer server = new StubAppiumServer("Android");

    @AfterEach
    void stopServer() {
        server.close();
    }

    @Test
    void nativeDriverTalksToTheSameSession() {
        var options = new FlutterDriverOptions().setPlatformName("Android");
        var flutter = new FlutterIntegrationDriver(server.url(), options);

        var nativeDriver = flutter.nativeDriver(url -> new AppiumDriver(url, "Android", "UiAutomator2"));
        server.respond("GET /session/s1/source", "{\"value\":\"<hierarchy/>\"}");

        assertEquals(flutter.getSessionId(), nativeDriver.getSessionId());
        assertEquals("<hierarchy/>", nativeDriver.getPageSource());
        assertEquals("GET /session/s1/source", server.lastRequest());
    }
}
