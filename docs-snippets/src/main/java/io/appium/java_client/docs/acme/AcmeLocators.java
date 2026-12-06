package io.appium.java_client.docs.acme;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

// --8<-- [start:locators]
public abstract class AcmeLocators extends AppiumBy {
    public static final String LABEL = "-acme label";

    protected AcmeLocators(String selector, String locatorString, String locatorName) {
        super(selector, locatorString, locatorName);
    }

    public static By label(String label) {
        return AppiumBy.of(LABEL, label, "label");
    }
}
// --8<-- [end:locators]
