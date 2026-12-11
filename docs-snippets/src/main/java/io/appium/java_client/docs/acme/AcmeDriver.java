package io.appium.java_client.docs.acme;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.AppiumCommandExecutor;
import org.openqa.selenium.Capabilities;

import java.net.URL;

// --8<-- [start:driver]
public class AcmeDriver extends AppiumDriver implements HasAcmeVolume, HasAcmeSettings {
    private static final String PLATFORM_NAME = AcmeOptions.PLATFORM_NAME;
    private static final String AUTOMATION_NAME = AcmeOptions.AUTOMATION_NAME;

    // Runs right after super(...) in every constructor, when the session exists already
    {
        AcmeCommands.addTo(this);
    }

    public AcmeDriver(AppiumCommandExecutor executor, Capabilities capabilities) {
        super(executor, ensurePlatformAndAutomationNames(capabilities, PLATFORM_NAME, AUTOMATION_NAME));
    }

    public AcmeDriver(URL remoteAddress, Capabilities capabilities) {
        super(remoteAddress, ensurePlatformAndAutomationNames(capabilities, PLATFORM_NAME, AUTOMATION_NAME));
    }

    public AcmeDriver(AppiumClientConfig clientConfig, Capabilities capabilities) {
        super(clientConfig, ensurePlatformAndAutomationNames(capabilities, PLATFORM_NAME, AUTOMATION_NAME));
    }

    // Connects to a running session, for debugging
    public AcmeDriver(URL remoteSessionAddress) {
        super(remoteSessionAddress, PLATFORM_NAME, AUTOMATION_NAME);
    }
}
// --8<-- [end:driver]
