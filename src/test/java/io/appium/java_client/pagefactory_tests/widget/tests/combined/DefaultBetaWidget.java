package io.appium.java_client.pagefactory_tests.widget.tests.combined;

import io.appium.java_client.pagefactory_tests.widget.tests.DefaultStubWidget;
import io.appium.java_client.teststubs.beta.StubBetaFindBy;
import org.openqa.selenium.WebElement;

import java.util.List;

public class DefaultBetaWidget extends DefaultStubWidget {

    public static String BETA_AUTOMATION_SUB_WIDGET_LOCATOR = "BETA_AUTOMATION_SOME_SUB_LOCATOR";

    @StubBetaFindBy(betaPredicate = "BETA_AUTOMATION_SOME_SUB_LOCATOR")
    private DefaultBetaWidget singleWidget;

    @StubBetaFindBy(betaPredicate = "BETA_AUTOMATION_SOME_SUB_LOCATOR")
    private List<DefaultBetaWidget> multipleWidgets;

    protected DefaultBetaWidget(WebElement element) {
        super(element);
    }

    @Override
    public DefaultBetaWidget getSubWidget() {
        return singleWidget;
    }

    @Override
    public List<DefaultBetaWidget> getSubWidgets() {
        return multipleWidgets;
    }
}
