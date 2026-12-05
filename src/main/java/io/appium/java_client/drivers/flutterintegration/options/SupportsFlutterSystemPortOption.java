package io.appium.java_client.drivers.flutterintegration.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import io.appium.java_client.remote.options.CapabilityReader;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * The interface for the options that set the Flutter server port.
 *
 * @param <T> the type of the options class, returned for chaining
 */
public interface SupportsFlutterSystemPortOption<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /** The name of the Flutter server port capability. */
    String FLUTTER_SYSTEM_PORT_OPTION = "flutterSystemPort";

    /**
     * Set the port where Flutter server starts. By default the first free port
     * in the 10000..11000 range is used.
     *
     * @param flutterSystemPort is the port number
     * @return self instance for chaining.
     */
    default T setFlutterSystemPort(int flutterSystemPort) {
        return amend(FLUTTER_SYSTEM_PORT_OPTION, flutterSystemPort);
    }

    /**
     * Get the number of the port Flutter server starts on the system.
     *
     * @return Port number
     */
    default Optional<Integer> getFlutterSystemPort() {
        return new CapabilityReader(this).getInteger(FLUTTER_SYSTEM_PORT_OPTION);
    }
}
