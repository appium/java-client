package io.appium.java_client.docs.acme;

import io.appium.java_client.settings.Setting;

// --8<-- [start:settings]
public enum AcmeSetting implements Setting {
    SCREENSHOT_QUALITY("screenshotQuality"),
    POLL_INTERVAL("pollInterval");

    private final String name;

    AcmeSetting(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
// --8<-- [end:settings]
