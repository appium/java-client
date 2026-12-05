package io.appium.java_client.pagefactory_tests.widget.tests.combined;

import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.OverrideWidget;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.pagefactory_tests.widget.tests.AbstractStubWebDriver;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.teststubs.alpha.StubAlphaFindBy;
import io.appium.java_client.teststubs.alpha.StubAlphaOverrideWidget;
import io.appium.java_client.teststubs.beta.StubBetaFindBy;
import io.appium.java_client.teststubs.beta.StubBetaOverrideWidget;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Stream;

import static io.appium.java_client.support.PageFactory.initElements;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AbstractWidgetMethodTest {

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
    void delegatesAbstractMethodToPlatformSpecificWidget(WebDriver driver, String expected) {
        var page = new Page();
        initElements(new AppiumFieldDecorator(driver), page);

        assertEquals(expected, page.widget.platformAction());
        assertEquals(2, page.widgets.size());
        page.widgets.forEach(widget -> assertEquals(expected, widget.platformAction()));
    }

    static class Page {
        @OverrideWidget(html = HtmlWidget.class)
        @StubAlphaOverrideWidget(AlphaWidget.class)
        @StubBetaOverrideWidget(BetaWidget.class)
        @FindBy(id = "widget")
        private AbstractActionWidget widget;

        @OverrideWidget(html = HtmlWidget.class)
        @StubAlphaOverrideWidget(AlphaWidget.class)
        @StubBetaOverrideWidget(BetaWidget.class)
        @FindBy(id = "widget")
        private List<AbstractActionWidget> widgets;
    }

    public abstract static class AbstractActionWidget extends Widget {
        protected AbstractActionWidget(WebElement element) {
            super(element);
        }

        public abstract String platformAction();
    }

    @StubAlphaFindBy(alphaQuery = "widget")
    public static class AlphaWidget extends AbstractActionWidget {
        protected AlphaWidget(WebElement element) {
            super(element);
        }

        @Override
        public String platformAction() {
            return "alpha";
        }
    }

    @StubBetaFindBy(betaPredicate = "widget")
    public static class BetaWidget extends AbstractActionWidget {
        protected BetaWidget(WebElement element) {
            super(element);
        }

        @Override
        public String platformAction() {
            return "beta";
        }
    }

    public static class HtmlWidget extends AbstractActionWidget {
        protected HtmlWidget(WebElement element) {
            super(element);
        }

        @Override
        public String platformAction() {
            return "html";
        }
    }
}
