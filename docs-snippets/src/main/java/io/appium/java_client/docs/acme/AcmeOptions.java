package io.appium.java_client.docs.acme;

import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.remote.options.SupportsAppOption;
import io.appium.java_client.remote.options.SupportsDeviceNameOption;
import org.openqa.selenium.Capabilities;

import java.util.Map;

// --8<-- [start:options]
public class AcmeOptions extends BaseOptions<AcmeOptions> implements
        SupportsAppOption<AcmeOptions>,
        SupportsDeviceNameOption<AcmeOptions>,
        SupportsAcmeDeviceIpOption<AcmeOptions> {
    public static final String AUTOMATION_NAME = "Acme";
    public static final String PLATFORM_NAME = "Acme";

    public AcmeOptions() {
        setCommonOptions();
    }

    // BaseOptions#clone and #merge call this constructor by reflection: it must be public
    public AcmeOptions(Capabilities source) {
        super(source);
        setCommonOptions();
    }

    public AcmeOptions(Map<String, ?> source) {
        super(source);
        setCommonOptions();
    }

    private void setCommonOptions() {
        setPlatformName(PLATFORM_NAME);
        setAutomationName(AUTOMATION_NAME);
    }
}
// --8<-- [end:options]
