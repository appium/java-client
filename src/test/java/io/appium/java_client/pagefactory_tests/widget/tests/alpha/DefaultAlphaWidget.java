package io.appium.java_client.pagefactory_tests.widget.tests.alpha;

import io.appium.java_client.pagefactory_tests.widget.tests.DefaultStubWidget;
import io.appium.java_client.teststubs.alpha.StubAlphaFindBy;
import org.openqa.selenium.WebElement;

import java.util.List;

public class DefaultAlphaWidget extends DefaultStubWidget {

    public static String ALPHA_SUB_WIDGET_LOCATOR = "SOME_SUB_LOCATOR";

    @StubAlphaFindBy(alphaQuery = "SOME_SUB_LOCATOR")
    private DefaultAlphaWidget singleWidget;

    @StubAlphaFindBy(alphaQuery = "SOME_SUB_LOCATOR")
    private List<DefaultAlphaWidget> multipleWidgets;

    protected DefaultAlphaWidget(WebElement element) {
        super(element);
    }

    @Override
    public DefaultAlphaWidget getSubWidget() {
        return singleWidget;
    }

    @Override
    public List<DefaultAlphaWidget> getSubWidgets() {
        return multipleWidgets;
    }
}
