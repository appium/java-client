package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.mac.Mac2Driver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.support.AbstractFindByBuilder;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.support.PageFactoryFinder;
import io.appium.java_client.support.pagefactory.ByChained;
import io.appium.java_client.support.pagefactory.FieldDecorator;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
class PageObjectCustomSnippets {
    // --8<-- [start:custom-annotation]
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    @PageFactoryFinder(DataTestIdBuilder.class)
    public @interface DataTestId {
        String value() default "";
    }

    public static class DataTestIdBuilder extends AbstractFindByBuilder<DataTestId> {
        @Override
        public By buildIt(DataTestId annotation, @Nullable Field field) {
            var id = annotation.value().isEmpty() && field != null
                    ? field.getName()
                    : annotation.value();
            return By.cssSelector("[data-testid='" + id.replace("'", "\\'") + "']");
        }
    }
    // --8<-- [end:custom-annotation]

    // --8<-- [start:custom-annotation-usage]
    public static class CheckoutPage {
        @DataTestId("pay")
        private WebElement payButton;

        // The name of the field is the test id
        @DataTestId
        private List<WebElement> items;

        // The WebView gets the custom locator, the native app the one of the driver
        @DataTestId("promo")
        @AndroidFindBy(accessibility = "Promo code")
        private WebElement promo;
    }

    @DataTestId("card")
    public static class CardWidget extends Widget {
        protected CardWidget(WebElement root) {
            super(root);
        }
    }
    // --8<-- [end:custom-annotation-usage]

    // --8<-- [start:accessibility-annotation]
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    @PageFactoryFinder(AccessibilityIdBuilder.class)
    public @interface AccessibilityId {
        String value();
    }

    public static class AccessibilityIdBuilder extends AbstractFindByBuilder<AccessibilityId> {
        @Override
        public By buildIt(AccessibilityId annotation, @Nullable Field field) {
            return AppiumBy.accessibilityId(annotation.value());
        }
    }
    // --8<-- [end:accessibility-annotation]

    // --8<-- [start:accessibility-usage]
    public static class MacPage {
        @AccessibilityId("Save")
        private WebElement save;

        @AccessibilityId("Row")
        private List<WebElement> rows;

        public MacPage(Mac2Driver driver) {
            PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        }
    }
    // --8<-- [end:accessibility-usage]

    // --8<-- [start:repeatable]
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    @Repeatable(AccessibilityPath.class)
    @PageFactoryFinder(AccessibilityStepBuilder.class)
    public @interface AccessibilityStep {
        String value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    @PageFactoryFinder(AccessibilityPathBuilder.class)
    public @interface AccessibilityPath {
        AccessibilityStep[] value();
    }

    public static class AccessibilityStepBuilder extends AbstractFindByBuilder<AccessibilityStep> {
        @Override
        public By buildIt(AccessibilityStep annotation, @Nullable Field field) {
            return AppiumBy.accessibilityId(annotation.value());
        }
    }

    // The repeated annotations arrive here as a container: search each step inside the previous one
    public static class AccessibilityPathBuilder extends AbstractFindByBuilder<AccessibilityPath> {
        @Override
        public By buildIt(AccessibilityPath annotation, @Nullable Field field) {
            var steps = annotation.value();
            var bys = new By[steps.length];
            for (var i = 0; i < steps.length; i++) {
                bys[i] = AppiumBy.accessibilityId(steps[i].value());
            }
            return new ByChained(bys);
        }
    }

    public static class MenuPage {
        @AccessibilityStep("Menu")
        @AccessibilityStep("Settings")
        private WebElement settings;
    }
    // --8<-- [end:repeatable]

    // --8<-- [start:custom-decorator]
    /** Records the fields that get a value, and lets the decorator of the client do the work. */
    public static class RecordingDecorator implements FieldDecorator {
        private final FieldDecorator delegate;
        private final List<String> decorated = new ArrayList<>();

        public RecordingDecorator(FieldDecorator delegate) {
            this.delegate = delegate;
        }

        @Override
        public @Nullable Object decorate(ClassLoader loader, Field field) {
            var value = delegate.decorate(loader, field);
            if (value != null) {
                decorated.add(field.getName());
            }
            return value;
        }

        public List<String> decorated() {
            return decorated;
        }
    }
    // --8<-- [end:custom-decorator]

    void useDecorator(WebDriver driver, Object page) {
        // --8<-- [start:custom-decorator-use]
        var decorator = new RecordingDecorator(new AppiumFieldDecorator(driver));
        PageFactory.initElements(decorator, page);
        // --8<-- [end:custom-decorator-use]
    }
}
