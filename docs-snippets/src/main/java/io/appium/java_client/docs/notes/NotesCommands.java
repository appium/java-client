package io.appium.java_client.docs.notes;

import io.appium.java_client.AppiumCommandInfo;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileCommand;

import java.util.Map;

// --8<-- [start:commands]
public final class NotesCommands {
    public static final String ADD_NOTE = "notesAdd";
    public static final String GET_NOTES = "notesGet";

    public static final Map<String, AppiumCommandInfo> COMMANDS = Map.of(
            ADD_NOTE, MobileCommand.postC("/session/:sessionId/appium/notes"),
            GET_NOTES, MobileCommand.getC("/session/:sessionId/appium/notes"));

    private NotesCommands() {
    }

    public static void addTo(AppiumDriver driver) {
        COMMANDS.forEach((name, info) -> driver.addCommand(info.getMethod(), info.getUrl(), name));
    }
}
// --8<-- [end:commands]
