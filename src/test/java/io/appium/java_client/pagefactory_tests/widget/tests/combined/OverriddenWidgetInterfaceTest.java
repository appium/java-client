package io.appium.java_client.pagefactory_tests.widget.tests.combined;

import io.appium.java_client.internal.pagefactory.WidgetInterceptor;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.OverrideWidget;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.pagefactory_tests.widget.tests.AbstractStubWebDriver;
import io.appium.java_client.proxy.HasMethodCallListeners;
import io.appium.java_client.proxy.MethodCallListener;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.teststubs.alpha.StubAlphaFindBy;
import io.appium.java_client.teststubs.alpha.StubAlphaOverrideWidget;
import io.appium.java_client.teststubs.beta.StubBetaFindBy;
import io.appium.java_client.teststubs.beta.StubBetaOverrideWidget;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

import static io.appium.java_client.support.PageFactory.initElements;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverriddenWidgetInterfaceTest {

    static Stream<Arguments> drivers() {
        return Stream.of(
                Arguments.of(new AbstractStubWebDriver.StubAlphaDriver(), "alpha"),
                Arguments.of(new AbstractStubWebDriver.StubBetaDriver(), "beta"),
                Arguments.of(new AbstractStubWebDriver.StubBrowserDriver(), "html"),
                Arguments.of(new AbstractStubWebDriver.StubAlphaBrowserOrWebViewDriver(), "html")
        );
    }

    @ParameterizedTest
    @MethodSource("drivers")
    void delegatesInterfaceMethodToPlatformWidget(WebDriver driver, String expected) {
        var page = new Page();
        initElements(new AppiumFieldDecorator(driver), page);

        assertEquals(expected, page.widget.platformAction());
        assertEquals(expected + "-title", page.widget.title());
        assertEquals(2, page.widgets.size());
        page.widgets.forEach(widget -> assertEquals(expected, widget.platformAction()));
    }

    @Test
    void defaultMethodNotOverriddenRunsOnTheRealWidgetForSingleAndList() {
        var page = new Page();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page);

        assertEquals("AlphaWidget:alpha", page.widget.described());
        assertEquals("AlphaWidget:alpha", page.widgets.get(0).described());
    }

    @Test
    void singleFieldObjectMethodsUseTheLocatorAndProxyIdentity() {
        var page = new Page();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page);

        assertTrue(page.widget.toString().contains("Located by"));
        assertTrue(page.widget.equals(page.widget));
        assertFalse(page.widget.equals(null));
        assertEquals(page.widget.hashCode(), page.widget.hashCode());
    }

    @Test
    void listItemObjectMethodsAreDispatchedToTheWidget() {
        var page = new IdentityPage();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page);
        IdentityContract item = page.widgets.get(0);

        assertEquals("id-widget", item.toString());
        assertEquals(17, item.hashCode());
        assertTrue(item.equals("token"));
        assertFalse(item.equals("other"));
    }

    @Test
    void listItemWorksAfterItsWeakElementReferenceIsCleared() throws Exception {
        var page = new Page();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page);
        ActionWidget item = page.widgets.get(0);
        clearWeakElementReference(item);

        assertEquals("alpha", item.platformAction());
    }

    @Test
    void nestedFindByOnTheConcreteWidgetIsInitialized() {
        var page = new NestedPage();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page);

        assertTrue(page.widget.labelText().contains("label"));
    }

    @Test
    void packagePrivateInterfaceFailsBeforeProxyGeneration() {
        var page = new HiddenPage();

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page)
        );
        assertTrue(error.getMessage().contains("public"));
        assertNull(error.getCause());
    }

    private static void clearWeakElementReference(Object proxy) throws Exception {
        MethodCallListener listener = ((HasMethodCallListeners) proxy).getMethodCallListeners()[0];
        Field reference = WidgetInterceptor.class.getDeclaredField("cachedElementReference");
        reference.setAccessible(true);
        reference.set(listener, new WeakReference<WebElement>(null));
    }

    @Test
    void usesLocatorDeclaredOnThePlatformWidgetClass() {
        var page = new ClassLocatedPage();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page);

        assertEquals("alpha", page.widget.platformAction());
        assertTrue(page.widget.toString().contains("alpha-root"));
        assertEquals(2, page.widgets.size());
        page.widgets.forEach(widget -> assertEquals("alpha", widget.platformAction()));
    }

    @Test
    void allowsPartialOverrideForTheCurrentContent() {
        var page = new BetaOnlyPage();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubBetaDriver()), page);

        assertEquals("beta", page.widget.platformAction());
    }

    @Test
    void missingContentOverrideFailsWhenThatContentIsUsed() {
        var page = new BetaOnlyPage();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page);

        InstantiationException error = assertThrows(InstantiationException.class, () -> page.widget.platformAction());
        assertTrue(error.getMessage().contains("NATIVE_SPECIFIC"));
    }

    @Test
    void rejectsOverrideClassThatDoesNotImplementTheInterface() {
        var page = new MismatchedPage();

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page)
        );
        assertTrue(error.getCause().getMessage().contains("is not assignable from"));
    }

    @Test
    void leavesUnannotatedInterfaceFieldUnset() {
        var page = new PlainPage();
        initElements(new AppiumFieldDecorator(new AbstractStubWebDriver.StubAlphaDriver()), page);

        assertNull(page.untouched);
    }

    static class Page {
        @OverrideWidget(html = HtmlWidget.class)
        @StubAlphaOverrideWidget(AlphaWidget.class)
        @StubBetaOverrideWidget(BetaWidget.class)
        @FindBy(id = "widget")
        private ActionWidget widget;

        @OverrideWidget(html = HtmlWidget.class)
        @StubAlphaOverrideWidget(AlphaWidget.class)
        @StubBetaOverrideWidget(BetaWidget.class)
        @FindBy(id = "widget")
        private List<ActionWidget> widgets;
    }

    static class ClassLocatedPage {
        @OverrideWidget(html = HtmlWidget.class)
        @StubAlphaOverrideWidget(AlphaWidget.class)
        @StubBetaOverrideWidget(BetaWidget.class)
        private ActionWidget widget;

        @OverrideWidget(html = HtmlWidget.class)
        @StubAlphaOverrideWidget(AlphaWidget.class)
        @StubBetaOverrideWidget(BetaWidget.class)
        private List<ActionWidget> widgets;
    }

    static class BetaOnlyPage {
        @StubBetaOverrideWidget(BetaWidget.class)
        @FindBy(id = "widget")
        private ActionWidget widget;
    }

    static class MismatchedPage {
        @OverrideWidget(html = HtmlWidget.class)
        @StubAlphaOverrideWidget(UnrelatedWidget.class)
        @StubBetaOverrideWidget(BetaWidget.class)
        @FindBy(id = "widget")
        private ActionWidget widget;
    }

    static class PlainPage {
        private ActionWidget untouched;
    }

    static class IdentityPage {
        @OverrideWidget(html = IdentityHtmlWidget.class)
        @StubAlphaOverrideWidget(IdentityAlphaWidget.class)
        @StubBetaOverrideWidget(IdentityBetaWidget.class)
        @FindBy(id = "widget")
        private List<IdentityContract> widgets;
    }

    static class NestedPage {
        @OverrideWidget(html = NestedHtmlWidget.class)
        @StubAlphaOverrideWidget(NestedAlphaWidget.class)
        @StubBetaOverrideWidget(NestedBetaWidget.class)
        private NestedContract widget;
    }

    static class HiddenPage {
        @OverrideWidget(html = HiddenWidget.class)
        @StubAlphaOverrideWidget(HiddenWidget.class)
        @StubBetaOverrideWidget(HiddenWidget.class)
        @FindBy(id = "widget")
        private PackagePrivateWidget widget;
    }

    public interface ActionWidget {
        String platformAction();

        default String title() {
            return "default";
        }

        /**
         * Not overridden by the platform widgets. {@code getClass} shows which instance ran it.
         */
        default String described() {
            return getClass().getSimpleName() + ":" + platformAction();
        }
    }

    public interface IdentityContract {
        String platformAction();
    }

    public interface NestedContract {
        String labelText();
    }

    @StubAlphaFindBy(alphaQuery = "alpha-root")
    public static class AlphaWidget extends Widget implements ActionWidget {
        protected AlphaWidget(WebElement element) {
            super(element);
        }

        @Override
        public String platformAction() {
            return "alpha";
        }

        @Override
        public String title() {
            return "alpha-title";
        }
    }

    @StubBetaFindBy(betaPredicate = "beta-root")
    public static class BetaWidget extends Widget implements ActionWidget {
        protected BetaWidget(WebElement element) {
            super(element);
        }

        @Override
        public String platformAction() {
            return "beta";
        }

        @Override
        public String title() {
            return "beta-title";
        }
    }

    public static class HtmlWidget extends Widget implements ActionWidget {
        protected HtmlWidget(WebElement element) {
            super(element);
        }

        @Override
        public String platformAction() {
            return "html";
        }

        @Override
        public String title() {
            return "html-title";
        }
    }

    public static class UnrelatedWidget extends Widget {
        protected UnrelatedWidget(WebElement element) {
            super(element);
        }
    }

    public static class IdentityAlphaWidget extends Widget implements IdentityContract {
        protected IdentityAlphaWidget(WebElement element) {
            super(element);
        }

        @Override
        public String platformAction() {
            return "alpha";
        }

        @Override
        public String toString() {
            return "id-widget";
        }

        @Override
        public int hashCode() {
            return 17;
        }

        @Override
        public boolean equals(Object obj) {
            return "token".equals(obj);
        }
    }

    public static class IdentityBetaWidget extends IdentityAlphaWidget {
        protected IdentityBetaWidget(WebElement element) {
            super(element);
        }
    }

    public static class IdentityHtmlWidget extends IdentityAlphaWidget {
        protected IdentityHtmlWidget(WebElement element) {
            super(element);
        }
    }

    @StubAlphaFindBy(alphaQuery = "alpha-root")
    public static class NestedAlphaWidget extends Widget implements NestedContract {
        @FindBy(id = "label")
        private WebElement label;

        protected NestedAlphaWidget(WebElement element) {
            super(element);
        }

        @Override
        public String labelText() {
            return label.toString();
        }
    }

    public static class NestedBetaWidget extends Widget implements NestedContract {
        protected NestedBetaWidget(WebElement element) {
            super(element);
        }

        @Override
        public String labelText() {
            return "beta";
        }
    }

    public static class NestedHtmlWidget extends Widget implements NestedContract {
        protected NestedHtmlWidget(WebElement element) {
            super(element);
        }

        @Override
        public String labelText() {
            return "html";
        }
    }

    public static class HiddenWidget extends Widget implements PackagePrivateWidget {
        protected HiddenWidget(WebElement element) {
            super(element);
        }

        @Override
        public String platformAction() {
            return "hidden";
        }
    }
}
