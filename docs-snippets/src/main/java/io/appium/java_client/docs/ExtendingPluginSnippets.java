package io.appium.java_client.docs;

import io.appium.java_client.docs.acme.AcmeDriver;
import io.appium.java_client.docs.notes.NotesAdminClient;
import io.appium.java_client.docs.notes.NotesBy;
import io.appium.java_client.docs.notes.NotesPlugin;

import java.util.Map;

// The sample plugin client of "Writing a Plugin Client" is in the notes package
@SuppressWarnings("unused")
class ExtendingPluginSnippets {
    void sessionPlugin(AcmeDriver driver) {
        // --8<-- [start:usage]
        var notes = new NotesPlugin<>(driver);
        notes.addNote("checkout is slow");
        notes.driver().setVolume(3); // the methods of the driver stay reachable
        notes.driver().findElement(NotesBy.note("checkout is slow")).click();
        // --8<-- [end:usage]
    }

    void severalSettings(AcmeDriver driver) {
        // --8<-- [start:settingsTogether]
        driver.setSettings(Map.of(
                "maxNotes", 50,
                "pollInterval", 250));
        // --8<-- [end:settingsTogether]
    }

    void adminClient(AcmeDriver driver) {
        // --8<-- [start:adminUsage]
        var admin = new NotesAdminClient(driver);
        Map<String, Object> summary = admin.summary();
        // --8<-- [end:adminUsage]
    }
}
