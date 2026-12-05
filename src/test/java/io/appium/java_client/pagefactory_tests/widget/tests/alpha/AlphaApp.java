package io.appium.java_client.pagefactory_tests.widget.tests.alpha;

import io.appium.java_client.pagefactory_tests.widget.tests.ExtendedApp;
import io.appium.java_client.teststubs.alpha.StubAlphaFindBy;

import java.util.List;

public class AlphaApp implements ExtendedApp {

    public static String ALPHA_DEFAULT_WIDGET_LOCATOR = "SOME_ALPHA_DEFAULT_LOCATOR";

    public static String ALPHA_EXTERNALLY_DEFINED_WIDGET_LOCATOR = "SOME_ALPHA_EXTERNALLY_DEFINED_LOCATOR";

    @StubAlphaFindBy(alphaQuery = "SOME_ALPHA_DEFAULT_LOCATOR")
    private DefaultAlphaWidget singleAlphaWidget;

    @StubAlphaFindBy(alphaQuery = "SOME_ALPHA_DEFAULT_LOCATOR")
    private List<DefaultAlphaWidget> multipleAlphaWidgets;

    /**
     * This class is annotated by {@link StubAlphaFindBy}
     * This field was added to check that locator is created correctly according to current platform
     * and current automation.
     */
    private AnnotatedAlphaWidget singleAnnotatedAlphaWidget;

    /**
     * This class is annotated by {@link StubAlphaFindBy}
     * This field was added to check that locator is created correctly according to current platform
     * and current automation.
     */
    private List<AnnotatedAlphaWidget> multipleAnnotatedAlphaWidgets;

    /**
     * This class is not annotated by {@link StubAlphaFindBy}
     * But the superclass is annotated by these annotations. This field was added to check that locator is
     * created correctly according to current platform and current automation.
     */
    private ExtendedAlphaWidget singleExtendedAlphaWidget;

    /**
     * This class is not annotated by {@link StubAlphaFindBy}
     * But the superclass is annotated by these annotations. This field was added to check that locator is
     * created correctly according to current platform and current automation.
     */
    private List<ExtendedAlphaWidget> multipleExtendedAlphaWidgets;

    /**
     * The superclass is annotated by {@link StubAlphaFindBy}
     * However there is the field which is annotated by this annotations.
     * This field was added to check that locator is
     * created correctly according to current platform and current automation and
     * annotations that mark the field.
     */
    @StubAlphaFindBy(alphaQuery = "SOME_ALPHA_EXTERNALLY_DEFINED_LOCATOR")
    private ExtendedAlphaWidget singleOverriddenAlphaWidget;

    /**
     * The superclass is annotated by {@link StubAlphaFindBy}
     * However there is the field which is annotated by this annotations.
     * This field was added to check that locator is
     * created correctly according to current platform and current automation and
     * annotations that mark the field.
     */
    @StubAlphaFindBy(alphaQuery = "SOME_ALPHA_EXTERNALLY_DEFINED_LOCATOR")
    private List<ExtendedAlphaWidget> multipleOverriddenAlphaWidgets;

    @Override
    public DefaultAlphaWidget getWidget() {
        return singleAlphaWidget;
    }

    @Override
    public List<DefaultAlphaWidget> getWidgets() {
        return multipleAlphaWidgets;
    }

    @Override
    public DefaultAlphaWidget getAnnotatedWidget() {
        return singleAnnotatedAlphaWidget;
    }

    @Override
    public List<AnnotatedAlphaWidget> getAnnotatedWidgets() {
        return multipleAnnotatedAlphaWidgets;
    }

    @Override
    public DefaultAlphaWidget getExtendedWidget() {
        return singleExtendedAlphaWidget;
    }

    @Override
    public List<ExtendedAlphaWidget> getExtendedWidgets() {
        return multipleExtendedAlphaWidgets;
    }

    @Override
    public DefaultAlphaWidget getExtendedWidgetWithOverriddenLocators() {
        return singleOverriddenAlphaWidget;
    }

    @Override
    public List<ExtendedAlphaWidget> getExtendedWidgetsWithOverriddenLocators() {
        return multipleOverriddenAlphaWidgets;
    }
}
