package io.appium.java_client.docs.notes;

import io.appium.java_client.settings.Setting;

// --8<-- [start:settings]
public enum NotesSetting implements Setting {
    MAX_NOTES("maxNotes");

    private final String name;

    NotesSetting(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
// --8<-- [end:settings]
