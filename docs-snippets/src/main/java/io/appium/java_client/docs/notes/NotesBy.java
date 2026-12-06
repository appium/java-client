package io.appium.java_client.docs.notes;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

// --8<-- [start:locators]
public abstract class NotesBy extends AppiumBy {
    public static final String NOTE = "-notes note";

    protected NotesBy(String selector, String locatorString, String locatorName) {
        super(selector, locatorString, locatorName);
    }

    public static By note(String text) {
        return AppiumBy.of(NOTE, text, "note");
    }
}
// --8<-- [end:locators]
