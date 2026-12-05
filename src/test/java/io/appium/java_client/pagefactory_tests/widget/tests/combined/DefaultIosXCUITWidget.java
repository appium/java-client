package io.appium.java_client.pagefactory_tests.widget.tests.combined;

import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestFindBy;
import io.appium.java_client.pagefactory_tests.widget.tests.DefaultStubWidget;
import org.openqa.selenium.WebElement;

import java.util.List;

public class DefaultIosXCUITWidget extends DefaultStubWidget {

    public static String XCUIT_SUB_WIDGET_LOCATOR = "XCUIT_SOME_SUB_LOCATOR";

    @XCUITestFindBy(iOSNsPredicate = "XCUIT_SOME_SUB_LOCATOR")
    private DefaultIosXCUITWidget singleWidget;

    @XCUITestFindBy(iOSNsPredicate = "XCUIT_SOME_SUB_LOCATOR")
    private List<DefaultIosXCUITWidget> multipleWidgets;

    protected DefaultIosXCUITWidget(WebElement element) {
        super(element);
    }

    @Override
    public DefaultIosXCUITWidget getSubWidget() {
        return singleWidget;
    }

    @Override
    public List<DefaultIosXCUITWidget> getSubWidgets() {
        return multipleWidgets;
    }
}
