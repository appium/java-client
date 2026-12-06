package io.appium.java_client.docs.acme;

import io.appium.java_client.AppiumCommand;
import io.appium.java_client.AppiumCommandInfo;

import java.util.Map;

// --8<-- [start:commands]
public final class AcmeCommands {
    public static final String GET_VOLUME = "acmeGetVolume";
    public static final String SET_VOLUME = "acmeSetVolume";

    public static final Map<String, AppiumCommandInfo> COMMANDS = Map.of(
            GET_VOLUME, AppiumCommand.getC("/session/:sessionId/acme/volume"),
            SET_VOLUME, AppiumCommand.postC("/session/:sessionId/acme/volume"));

    private AcmeCommands() {
    }
}
// --8<-- [end:commands]
