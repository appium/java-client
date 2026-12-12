package io.appium.java_client.pagefactory;

import io.appium.java_client.pagefactory_tests.widget.tests.DefaultStubWidget;
import io.appium.java_client.remote.AppiumWebElement;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WidgetConstructorUtilTest {
    @Test
    void prefersTheRootConstructorToACopyConstructor() {
        assertEquals(WebElement.class, WidgetConstructorUtil.findConvenientConstructor(CopyWidget.class)
                .getParameterTypes()[0]);
    }

    @Test
    void rejectsACopyConstructorWithoutARootConstructor() {
        assertThrows(NoSuchMethodError.class,
                () -> WidgetConstructorUtil.findConvenientConstructor(CopyOnlyWidget.class));
    }

    @Test
    void acceptsASpecializedElementRootConstructor() {
        assertEquals(AppiumWebElement.class, WidgetConstructorUtil.findConvenientConstructor(SpecializedWidget.class)
                .getParameterTypes()[0]);
    }

    @Test
    void keepsExistingWidgetTypedRootConstructorSelection() {
        assertEquals(DefaultStubWidget.class, WidgetConstructorUtil.findConvenientConstructor(LegacyRootWidget.class)
                .getParameterTypes()[0]);
    }

    public static class LegacyRootWidget extends Widget {
        protected LegacyRootWidget(DefaultStubWidget root) {
            super(root);
        }
    }

    public static class CopyWidget extends WebElementWidget {
        protected CopyWidget(CopyWidget copy) {
            super(copy.getWrappedElement());
        }

        protected CopyWidget(WebElement root) {
            super(root);
        }
    }

    public static class CopyOnlyWidget extends WebElementWidget {
        protected CopyOnlyWidget(CopyOnlyWidget copy) {
            super(copy.getWrappedElement());
        }
    }

    public static class SpecializedWidget extends Widget {
        protected SpecializedWidget(AppiumWebElement root) {
            super(root);
        }
    }
}
