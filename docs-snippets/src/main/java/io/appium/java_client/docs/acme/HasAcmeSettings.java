package io.appium.java_client.docs.acme;

import io.appium.java_client.HasSettings;

import java.time.Duration;

// --8<-- [start:settings]
public interface HasAcmeSettings extends HasSettings {
    String POLL_INTERVAL = "pollInterval";

    // The enum Setting has no entry for the setting of the driver, so use its name
    default void setPollInterval(Duration interval) {
        setSetting(POLL_INTERVAL, interval.toMillis());
    }
}
// --8<-- [end:settings]
