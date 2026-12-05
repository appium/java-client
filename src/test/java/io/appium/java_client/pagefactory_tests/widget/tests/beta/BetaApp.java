package io.appium.java_client.pagefactory_tests.widget.tests.beta;

import io.appium.java_client.pagefactory_tests.widget.tests.ExtendedApp;
import io.appium.java_client.pagefactory_tests.widget.tests.combined.DefaultBetaWidget;
import io.appium.java_client.teststubs.beta.StubBetaFindBy;

import java.util.List;

public class BetaApp implements ExtendedApp {

    public static String BETA_DEFAULT_WIDGET_LOCATOR = "SOME_BETA_DEFAULT_LOCATOR";
    public static String BETA_AUTOMATION_WIDGET_LOCATOR = "SOME_BETA_AUTOMATION_DEFAULT_LOCATOR";

    public static String BETA_EXTERNALLY_DEFINED_WIDGET_LOCATOR = "BETA_EXTERNALLY_DEFINED_WIDGET_LOCATOR";
    public static String BETA_AUTOMATION_EXTERNALLY_DEFINED_WIDGET_LOCATOR =
            "SOME_BETA_AUTOMATION_EXTERNALLY_DEFINED_LOCATOR";

    @StubBetaFindBy(betaPredicate = "SOME_BETA_AUTOMATION_DEFAULT_LOCATOR")
    private DefaultBetaWidget singleBetaWidget;

    @StubBetaFindBy(betaPredicate = "SOME_BETA_AUTOMATION_DEFAULT_LOCATOR")
    private List<DefaultBetaWidget> multipleBetaWidgets;

    /**
     * This class is annotated by {@link io.appium.java_client.teststubs.beta.StubBetaFindBy}.
     * This field was added to check that locator is created correctly according to current platform
     * and current automation.
     */
    private AnnotatedBetaWidget singleAnnotatedBetaWidget;

    /**
     * This class is annotated by {@link io.appium.java_client.teststubs.beta.StubBetaFindBy}.
     * This field was added to check that locator is created correctly according to current platform
     * and current automation.
     */
    private List<AnnotatedBetaWidget> multipleBetaBetaWidgets;

    /**
     * This class is not annotated by {@link io.appium.java_client.teststubs.beta.StubBetaFindBy}.
     * But the superclass is annotated by these annotations. This field was added to check that locator is
     * created correctly according to current platform and current automation.
     */
    private ExtendedBetaWidget singleExtendedBetaWidget;

    /**
     * This class is not annotated by {@link io.appium.java_client.teststubs.beta.StubBetaFindBy}.
     * But the superclass is annotated by these annotations. This field was added to check that locator is
     * created correctly according to current platform and current automation.
     */
    private List<ExtendedBetaWidget> multipleExtendedBetaWidgets;

    /**
     * The superclass is annotated by {@link io.appium.java_client.teststubs.beta.StubBetaFindBy}.
     * However there is the field which is annotated by this annotations.
     * This field was added to check that locator is
     * created correctly according to current platform and current automation and
     * annotations that mark the field.
     */
    @StubBetaFindBy(betaPredicate = "SOME_BETA_AUTOMATION_EXTERNALLY_DEFINED_LOCATOR")
    private ExtendedBetaWidget singleOverriddenBetaWidget;

    /**
     * The superclass is annotated by {@link io.appium.java_client.teststubs.beta.StubBetaFindBy}.
     * However there is the field which is annotated by this annotations.
     * This field was added to check that locator is
     * created correctly according to current platform and current automation and
     * annotations that mark the field.
     */
    @StubBetaFindBy(betaPredicate = "SOME_BETA_AUTOMATION_EXTERNALLY_DEFINED_LOCATOR")
    private List<ExtendedBetaWidget> multipleOverriddenBetaWidgets;

    @Override
    public DefaultBetaWidget getWidget() {
        return singleBetaWidget;
    }

    @Override
    public List<DefaultBetaWidget> getWidgets() {
        return multipleBetaWidgets;
    }

    @Override
    public DefaultBetaWidget getAnnotatedWidget() {
        return singleAnnotatedBetaWidget;
    }

    @Override
    public List<AnnotatedBetaWidget> getAnnotatedWidgets() {
        return multipleBetaBetaWidgets;
    }

    @Override
    public DefaultBetaWidget getExtendedWidget() {
        return singleExtendedBetaWidget;
    }

    @Override
    public List<ExtendedBetaWidget> getExtendedWidgets() {
        return multipleExtendedBetaWidgets;
    }

    @Override
    public DefaultBetaWidget getExtendedWidgetWithOverriddenLocators() {
        return singleOverriddenBetaWidget;
    }

    @Override
    public List<ExtendedBetaWidget> getExtendedWidgetsWithOverriddenLocators() {
        return multipleOverriddenBetaWidgets;
    }
}
