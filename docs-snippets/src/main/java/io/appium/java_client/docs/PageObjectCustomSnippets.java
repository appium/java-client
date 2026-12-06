package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.HasNativeLocators;
import io.appium.java_client.pagefactory.LocatorGroupStrategy;
import io.appium.java_client.pagefactory.NativeLocator;
import io.appium.java_client.pagefactory.NativeLocators;
import io.appium.java_client.pagefactory.NativeWidgetOverride;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.support.AbstractFindByBuilder;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.support.PageFactoryFinder;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.net.URL;
import java.time.Duration;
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

    // --8<-- [start:custom-annotation-usage]
    public class CheckoutPage {
        @DataTestId("pay")
        private WebElement payButton;

        // The name of the field is the test id
        @DataTestId
        private List<WebElement> items;

        // The WebView gets the custom locator, the native app the one of the driver
        @DataTestId("promo")
        @UiAutomator2FindBy(accessibility = "Promo code")
        private WebElement promo;
    }

    @DataTestId("card")
    public class CardWidget extends Widget {
        protected CardWidget(WebElement root) {
            super(root);
        }
    }
    // --8<-- [end:custom-annotation-usage]

    // --8<-- [start:native-annotations]
    @NativeLocator
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    public @interface AcmeFindBy {
        String accessibility() default "";

        String id() default "";

        String acmeQuery() default "";

        int priority() default 0;
    }

    @Retention(RetentionPolicy.RUNTIME)
    public @interface AcmeBy {
        String accessibility() default "";

        String id() default "";

        String acmeQuery() default "";

        int priority() default 0;
    }

    @NativeLocator
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    public @interface AcmeFindBys {
        AcmeBy[] value();

        int priority() default 0;
    }

    @NativeLocator
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    public @interface AcmeFindAll {
        AcmeBy[] value();

        int priority() default 0;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    public @interface AcmeHowToUseLocators {
        LocatorGroupStrategy value() default LocatorGroupStrategy.CHAIN;
    }

    @NativeWidgetOverride
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface AcmeOverrideWidget {
        Class<? extends Widget> value();
    }
    // --8<-- [end:native-annotations]

    // --8<-- [start:native-locators]
    public static final NativeLocators ACME_LOCATORS = NativeLocators.builder()
            .locators(AcmeFindBy.class, AcmeFindBys.class, AcmeFindAll.class)
            .strategy("acmeQuery", query -> AppiumBy.of("-acme query", query, "acmeQuery"))
            .groupStrategy(AcmeHowToUseLocators.class, AcmeHowToUseLocators::value)
            .widgetOverride(AcmeOverrideWidget.class, AcmeOverrideWidget::value)
            .build();

    public static class AcmeDriver extends AppiumDriver implements HasNativeLocators {
        public AcmeDriver(URL remoteAddress, Capabilities capabilities) {
            super(remoteAddress, capabilities);
        }

        @Override
        public NativeLocators nativeLocators() {
            return ACME_LOCATORS;
        }
    }
    // --8<-- [end:native-locators]

    void explicitRegistration(WebDriver driver, Object page) {
        // --8<-- [start:explicit-registration]
        PageFactory.initElements(
                new AppiumFieldDecorator(driver, Duration.ofSeconds(1), LocatorGroupStrategy.CHAIN, ACME_LOCATORS),
                page);
        // --8<-- [end:explicit-registration]
    }
}
