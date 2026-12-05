package io.appium.java_client.drivers.flutter;

import io.appium.java_client.drivers.flutter.commands.ScrollParameter;
import org.openqa.selenium.WebElement;

/**
 * The interface for the drivers that can scroll to Flutter elements.
 */
public interface SupportsScrollingOfFlutterElements extends CanExecuteFlutterScripts {

    /**
     * Scrolls to make an element visible on the screen.
     *
     * @param parameter The parameters for scrolling, specifying element details.
     * @return The WebElement that was scrolled to.
     */
    default WebElement scrollTillVisible(ScrollParameter parameter) {
        return (WebElement) executeFlutterCommand("scrollTillVisible", parameter);
    }
}
