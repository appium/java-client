package io.appium.java_client.pagefactory_tests.widget.tests.alpha;

import io.appium.java_client.teststubs.alpha.StubAlphaFindBy;
import org.openqa.selenium.WebElement;

@StubAlphaFindBy(alphaQuery = "SOME_ROOT_LOCATOR")
public class AnnotatedAlphaWidget extends DefaultAlphaWidget {
    public static String ALPHA_ROOT_WIDGET_LOCATOR = "SOME_ROOT_LOCATOR";

    protected AnnotatedAlphaWidget(WebElement element) {
        super(element);
    }
}
