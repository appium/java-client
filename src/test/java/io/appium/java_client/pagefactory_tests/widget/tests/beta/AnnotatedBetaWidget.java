package io.appium.java_client.pagefactory_tests.widget.tests.beta;

import io.appium.java_client.pagefactory_tests.widget.tests.combined.DefaultBetaWidget;
import io.appium.java_client.teststubs.beta.StubBetaFindBy;
import org.openqa.selenium.WebElement;

@StubBetaFindBy(betaPredicate = "BETA_AUTOMATION_SOME_ROOT_LOCATOR")
public class AnnotatedBetaWidget extends DefaultBetaWidget {
    public static String BETA_AUTOMATION_ROOT_WIDGET_LOCATOR = "BETA_AUTOMATION_SOME_ROOT_LOCATOR";

    protected AnnotatedBetaWidget(WebElement element) {
        super(element);
    }
}
