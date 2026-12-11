package io.appium.java_client.drivers.flutterintegration;

import io.appium.java_client.drivers.flutterintegration.options.SupportsFlutterElementWaitTimeoutOption;
import io.appium.java_client.drivers.flutterintegration.options.SupportsFlutterEnableMockCamera;
import io.appium.java_client.drivers.flutterintegration.options.SupportsFlutterServerLaunchTimeoutOption;
import io.appium.java_client.drivers.flutterintegration.options.SupportsFlutterSystemPortOption;
import io.appium.java_client.remote.options.BaseOptions;
import org.openqa.selenium.Capabilities;

import java.util.Map;

/**
 * Provides options specific to the Appium Flutter Integration Driver.
 *
 * <p>The platform options (app, device, ...) are set on the options of the platform driver
 * and added with {@link #merge(Capabilities)}.</p>
 *
 * <p>For more details, refer to the
 * <a href="https://github.com/AppiumTestDistribution/appium-flutter-integration-driver#capabilities-for-appium-flutter-integration-driver">capabilities documentation</a></p>
 */
public class FlutterDriverOptions extends BaseOptions<FlutterDriverOptions> implements
        SupportsFlutterSystemPortOption<FlutterDriverOptions>,
        SupportsFlutterServerLaunchTimeoutOption<FlutterDriverOptions>,
        SupportsFlutterElementWaitTimeoutOption<FlutterDriverOptions>,
        SupportsFlutterEnableMockCamera<FlutterDriverOptions> {
    /** The automation name of the driver. */
    public static final String AUTOMATION_NAME = "FlutterIntegration";

    /**
     * Creates a new instance with the default Flutter driver options.
     */
    public FlutterDriverOptions() {
        setDefaultOptions();
    }

    /**
     * Creates a new instance from the given capabilities with the default Flutter driver options.
     *
     * @param source the capabilities to copy
     */
    public FlutterDriverOptions(Capabilities source) {
        super(source);
        setDefaultOptions();
    }

    /**
     * Creates a new instance from the given map with the default Flutter driver options.
     *
     * @param source the capabilities to copy
     */
    public FlutterDriverOptions(Map<String, ?> source) {
        super(source);
        setDefaultOptions();
    }

    /**
     * Merges the given capabilities, for example the options of UiAutomator2, XCUITest or Mac2 that the
     * server passes to the platform driver. The automation name stays {@code FlutterIntegration}.
     *
     * @param extraCapabilities the capabilities to merge
     * @return the merged options
     */
    @Override
    public FlutterDriverOptions merge(Capabilities extraCapabilities) {
        return setDefaultOptions(super.merge(extraCapabilities));
    }

    private void setDefaultOptions() {
        setDefaultOptions(this);
    }

    private FlutterDriverOptions setDefaultOptions(FlutterDriverOptions flutterDriverOptions) {
        return flutterDriverOptions.setAutomationName(AUTOMATION_NAME);
    }
}
