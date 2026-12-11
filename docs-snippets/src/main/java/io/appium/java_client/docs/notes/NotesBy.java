package io.appium.java_client.docs.notes;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

// --8<-- [start:locators]
public abstract class NotesBy {
    public static final String NOTE = "-notes note";

    public static By note(String text) {
        return new ByNote(text);
    }

    public static class ByNote extends AppiumBy {
        protected ByNote(String text) {
            super(NOTE, text, "note");
        }
    }
}
// --8<-- [end:locators]
