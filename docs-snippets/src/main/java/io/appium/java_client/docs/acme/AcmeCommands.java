package io.appium.java_client.docs.acme;

import io.appium.java_client.AppiumCommandInfo;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileCommand;

import java.util.Map;

// --8<-- [start:commands]
public final class AcmeCommands {
    public static final String GET_VOLUME = "acmeGetVolume";
    public static final String SET_VOLUME = "acmeSetVolume";

    public static final Map<String, AppiumCommandInfo> COMMANDS = Map.of(
            GET_VOLUME, MobileCommand.getC("/session/:sessionId/acme/volume"),
            SET_VOLUME, MobileCommand.postC("/session/:sessionId/acme/volume"));

    private AcmeCommands() {
    }

    // The driver knows the commands only after they are added to it
    public static void addTo(AppiumDriver driver) {
        COMMANDS.forEach((name, info) -> driver.addCommand(info.getMethod(), info.getUrl(), name));
    }
}
// --8<-- [end:commands]
