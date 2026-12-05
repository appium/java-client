package io.appium.java_client.drivers.flutterintegration.commands;

import io.appium.java_client.drivers.flutterintegration.FlutterBy;
import org.openqa.selenium.By;

import java.util.Map;

/**
 * The base class of the parameters of the Flutter integration driver commands.
 */
public abstract class FlutterCommandParameter {
    /**
     * Creates a new instance.
     */
    public FlutterCommandParameter() {
    }

    /**
     * Parses an Appium Flutter locator into a Map representation suitable for Flutter Integration Driver.
     *
     * @param by The FlutterBy instance representing the locator to parse.
     * @return A Map containing the parsed locator information with keys using and value.
     */
    protected static Map<String, Object> parseFlutterLocator(FlutterBy by) {
        By.Remotable.Parameters parameters = by.getRemoteParameters();
        return Map.of(
                "using", parameters.using(),
                "value", parameters.value()
        );
    }

    /**
     * Converts the parameters to the format expected by the Flutter integration driver.
     *
     * @return the command arguments
     */
    public abstract Map<String, Object> toJson();
}
