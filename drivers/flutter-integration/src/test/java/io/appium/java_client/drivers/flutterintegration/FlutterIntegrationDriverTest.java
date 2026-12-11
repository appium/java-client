package io.appium.java_client.drivers.flutterintegration;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.testkit.StubAppiumServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlutterIntegrationDriverTest {
    private final StubAppiumServer server = new StubAppiumServer("Android");

    @AfterEach
    void stopServer() {
        server.close();
    }

    @Test
    void attachedDriverTalksToTheSameSession() {
        var options = new FlutterDriverOptions().setPlatformName("Android");
        var flutter = new FlutterIntegrationDriver(server.url(), options);

        var nativeDriver = flutter.makeNativeDriver(AppiumDriver.class);
        server.respond("GET /session/s1/source", "{\"value\":\"<hierarchy/>\"}");

        assertEquals(flutter.getSessionId(), nativeDriver.getSessionId());
        assertSame(flutter.getCommandExecutor(), nativeDriver.getCommandExecutor());
        assertEquals("<hierarchy/>", nativeDriver.getPageSource());
        assertEquals("GET /session/s1/source", server.lastRequest());
    }

    @Test
    void attachedDriverDoesNotQuitTheSession() {
        var flutter = new FlutterIntegrationDriver(server.url(), new FlutterDriverOptions().setPlatformName("Android"));
        var nativeDriver = flutter.makeNativeDriver(AppiumDriver.class);

        assertThrows(UnsupportedOperationException.class, nativeDriver::quit);
        flutter.quit();
        assertEquals("DELETE /session/s1", server.lastRequest());
    }

    @Test
    void classWithoutTheConstructorIsRejected() {
        var flutter = new FlutterIntegrationDriver(server.url(), new FlutterDriverOptions().setPlatformName("Android"));

        assertThrows(IllegalArgumentException.class,
                () -> flutter.makeNativeDriver(FlutterIntegrationDriver.class));
    }
}
