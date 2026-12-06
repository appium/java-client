package io.appium.java_client.docs.acme;

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;

import java.util.Map;

// --8<-- [start:capability]
public interface HasAcmeVolume extends ExecutesMethod {
    default int getVolume() {
        Number volume = CommandExecutionHelper.execute(this, AcmeCommands.GET_VOLUME);
        return volume.intValue();
    }

    default void setVolume(int level) {
        CommandExecutionHelper.execute(this, Map.entry(AcmeCommands.SET_VOLUME, Map.of("level", level)));
    }

    // A server-side execute method: the request is POST /session/:sessionId/execute/sync
    default void pressKey(String key) {
        CommandExecutionHelper.executeScript(this, "acme: pressKey", Map.of("key", key));
    }
}
// --8<-- [end:capability]
