package io.appium.java_client.pagefactory_tests.widget.tests.beta;

import io.appium.java_client.pagefactory_tests.widget.tests.AbstractStubWebDriver;
import io.appium.java_client.pagefactory_tests.widget.tests.ExtendedApp;
import io.appium.java_client.pagefactory_tests.widget.tests.WidgetTest;
import org.junit.jupiter.api.Test;

import static io.appium.java_client.pagefactory_tests.widget.tests.beta.AnnotatedBetaWidget.BETA_AUTOMATION_ROOT_WIDGET_LOCATOR;
import static io.appium.java_client.pagefactory_tests.widget.tests.beta.BetaApp.BETA_AUTOMATION_EXTERNALLY_DEFINED_WIDGET_LOCATOR;
import static io.appium.java_client.pagefactory_tests.widget.tests.beta.BetaApp.BETA_AUTOMATION_WIDGET_LOCATOR;
import static io.appium.java_client.pagefactory_tests.widget.tests.combined.DefaultBetaWidget.BETA_AUTOMATION_SUB_WIDGET_LOCATOR;
import static io.appium.java_client.teststubs.StubLocators.betaPredicate;

public class BetaWidgetTest extends WidgetTest {

    public BetaWidgetTest() {
        super(new BetaApp(), new AbstractStubWebDriver.StubBetaDriver());
    }

    @Test
    @Override
    public void checkThatWidgetsAreCreatedCorrectly() {
        checkThatLocatorsAreCreatedCorrectly(app.getWidget(), app.getWidgets(),
                betaPredicate(BETA_AUTOMATION_WIDGET_LOCATOR), betaPredicate(BETA_AUTOMATION_SUB_WIDGET_LOCATOR));
    }

    @Test
    @Override
    public void checkCaseWhenWidgetClassHasDeclaredLocatorAnnotation() {
        checkThatLocatorsAreCreatedCorrectly(((ExtendedApp) app).getAnnotatedWidget(),
                ((ExtendedApp) app).getAnnotatedWidgets(),
                betaPredicate(BETA_AUTOMATION_ROOT_WIDGET_LOCATOR), betaPredicate(BETA_AUTOMATION_SUB_WIDGET_LOCATOR));
    }

    @Test
    @Override
    public void checkCaseWhenWidgetClassHasNoDeclaredAnnotationButItHasSuperclass() {
        checkThatLocatorsAreCreatedCorrectly(((ExtendedApp) app).getExtendedWidget(),
                ((ExtendedApp) app).getExtendedWidgets(),
                betaPredicate(BETA_AUTOMATION_ROOT_WIDGET_LOCATOR), betaPredicate(BETA_AUTOMATION_SUB_WIDGET_LOCATOR));
    }

    @Test
    @Override
    public void checkCaseWhenBothWidgetFieldAndClassHaveDeclaredAnnotations() {
        checkThatLocatorsAreCreatedCorrectly(((ExtendedApp) app).getExtendedWidgetWithOverriddenLocators(),
                ((ExtendedApp) app).getExtendedWidgetsWithOverriddenLocators(),
                betaPredicate(BETA_AUTOMATION_EXTERNALLY_DEFINED_WIDGET_LOCATOR),
                betaPredicate(BETA_AUTOMATION_SUB_WIDGET_LOCATOR));
    }
}
