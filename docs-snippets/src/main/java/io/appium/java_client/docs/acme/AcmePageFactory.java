package io.appium.java_client.docs.acme;

import io.appium.java_client.pagefactory.NativeLocators;

// --8<-- [start:pageFactory]
public final class AcmePageFactory {
    public static final NativeLocators LOCATORS = NativeLocators.builder()
            .locators(AcmeFindBy.class, AcmeFindBys.class, AcmeFindAll.class)
            .strategy("label", AcmeLocators::label)
            .groupStrategy(AcmeHowToUseLocators.class, AcmeHowToUseLocators::value)
            .widgetOverride(AcmeOverrideWidget.class, AcmeOverrideWidget::value)
            .build();

    private AcmePageFactory() {
    }
}
// --8<-- [end:pageFactory]
