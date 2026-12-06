package io.appium.java_client.docs.notes;

import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;

import java.util.List;
import java.util.Map;

// --8<-- [start:mixin]
public interface HasNotes extends ExecutesMethod {
    default void addNote(String text) {
        CommandExecutionHelper.execute(this, Map.entry(NotesCommands.ADD_NOTE, Map.of("text", text)));
    }

    default List<String> getNotes() {
        return CommandExecutionHelper.execute(this, NotesCommands.GET_NOTES);
    }
}
// --8<-- [end:mixin]
