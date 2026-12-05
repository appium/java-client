package io.appium.java_client.drivers.flutterintegration.options;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.CanSetCapability;
import io.appium.java_client.remote.options.CapabilityReader;
import org.openqa.selenium.Capabilities;

import java.util.Optional;

/**
 * The interface for the options that enable the Flutter mock camera.
 *
 * @param <T> the type of the options class, returned for chaining
 */
public interface SupportsFlutterEnableMockCamera<T extends BaseOptions<T>> extends
        Capabilities, CanSetCapability<T> {
    /** The name of the Flutter mock camera capability. */
    String FLUTTER_ENABLE_MOCK_CAMERA_OPTION = "flutterEnableMockCamera";

    /**
     * Sets the 'flutterEnableMockCamera' capability to the specified value.
     *
     * @param value the value to set for the 'flutterEnableMockCamera' capability
     * @return an instance of type {@code T} with the updated capability set
     */
    default T setFlutterEnableMockCamera(boolean value) {
        return amend(FLUTTER_ENABLE_MOCK_CAMERA_OPTION, value);
    }

    /**
     * Retrieves the current value of the 'flutterEnableMockCamera' capability, if available.
     *
     * @return an {@code Optional<Boolean>} containing the current value of the capability,
     */
    default Optional<Boolean> doesFlutterEnableMockCamera() {
        return new CapabilityReader(this).getBoolean(FLUTTER_ENABLE_MOCK_CAMERA_OPTION);
    }
}
