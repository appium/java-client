package io.appium.java_client.docs.acme;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

// --8<-- [start:locators]
public abstract class AcmeLocators {
    public static final String LABEL = "-acme label";

    public static By label(String label) {
        return new ByLabel(label);
    }

    public static class ByLabel extends AppiumBy {
        protected ByLabel(String label) {
            super(LABEL, label, "label");
        }
    }
}
// --8<-- [end:locators]
