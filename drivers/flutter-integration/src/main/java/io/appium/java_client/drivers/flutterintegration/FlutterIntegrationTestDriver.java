package io.appium.java_client.drivers.flutterintegration;

import org.openqa.selenium.WebDriver;

/**
 * The {@code FlutterDriver} interface represents a driver that controls interactions with
 * Flutter applications, extending WebDriver and providing additional capabilities for
 * interacting with Flutter-specific elements and behaviors.
 *
 * <p>It is implemented by {@link FlutterIntegrationDriver}, which serves all the platforms.</p>
 *
 * @see WebDriver
 * @see SupportsGestureOnFlutterElements
 * @see SupportsScrollingOfFlutterElements
 * @see SupportsWaitingForFlutterElements
 */
public interface FlutterIntegrationTestDriver extends
        WebDriver,
        SupportsGestureOnFlutterElements,
        SupportsScrollingOfFlutterElements,
        SupportsWaitingForFlutterElements,
        SupportsFlutterCameraMocking {
}
