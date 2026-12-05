package io.appium.java_client.pagefactory_tests.widget.tests.alpha;

import io.appium.java_client.pagefactory_tests.widget.tests.AbstractStubWebDriver;
import io.appium.java_client.pagefactory_tests.widget.tests.ExtendedApp;
import io.appium.java_client.pagefactory_tests.widget.tests.WidgetTest;
import org.junit.jupiter.api.Test;

import static io.appium.java_client.pagefactory_tests.widget.tests.alpha.AlphaApp.ALPHA_DEFAULT_WIDGET_LOCATOR;
import static io.appium.java_client.pagefactory_tests.widget.tests.alpha.AlphaApp.ALPHA_EXTERNALLY_DEFINED_WIDGET_LOCATOR;
import static io.appium.java_client.pagefactory_tests.widget.tests.alpha.AnnotatedAlphaWidget.ALPHA_ROOT_WIDGET_LOCATOR;
import static io.appium.java_client.pagefactory_tests.widget.tests.alpha.DefaultAlphaWidget.ALPHA_SUB_WIDGET_LOCATOR;
import static io.appium.java_client.teststubs.StubLocators.alphaQuery;

public class AlphaWidgetTest extends WidgetTest {

    public AlphaWidgetTest() {
        super(new AlphaApp(), new AbstractStubWebDriver.StubAlphaDriver());
    }

    @Test
    @Override
    public void checkThatWidgetsAreCreatedCorrectly() {
        checkThatLocatorsAreCreatedCorrectly(app.getWidget(), app.getWidgets(),
                alphaQuery(ALPHA_DEFAULT_WIDGET_LOCATOR), alphaQuery(ALPHA_SUB_WIDGET_LOCATOR));
    }

    @Test
    @Override
    public void checkCaseWhenWidgetClassHasDeclaredLocatorAnnotation() {
        checkThatLocatorsAreCreatedCorrectly(((ExtendedApp) app).getAnnotatedWidget(),
                ((ExtendedApp) app).getAnnotatedWidgets(),
                alphaQuery(ALPHA_ROOT_WIDGET_LOCATOR), alphaQuery(ALPHA_SUB_WIDGET_LOCATOR));
    }

    @Test
    @Override
    public void checkCaseWhenWidgetClassHasNoDeclaredAnnotationButItHasSuperclass() {
        checkThatLocatorsAreCreatedCorrectly(((ExtendedApp) app).getExtendedWidget(),
                ((ExtendedApp) app).getExtendedWidgets(),
                alphaQuery(ALPHA_ROOT_WIDGET_LOCATOR), alphaQuery(ALPHA_SUB_WIDGET_LOCATOR));
    }

    @Test
    @Override
    public void checkCaseWhenBothWidgetFieldAndClassHaveDeclaredAnnotations() {
        checkThatLocatorsAreCreatedCorrectly(((ExtendedApp) app).getExtendedWidgetWithOverriddenLocators(),
                ((ExtendedApp) app).getExtendedWidgetsWithOverriddenLocators(),
                alphaQuery(ALPHA_EXTERNALLY_DEFINED_WIDGET_LOCATOR),
                alphaQuery(ALPHA_SUB_WIDGET_LOCATOR));
    }
}
