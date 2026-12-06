package io.appium.java_client.docs;

import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2PageFactory;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.LocatorGroupStrategy;
import io.appium.java_client.pagefactory.Widget;
import io.appium.java_client.pagefactory.WithTimeout;
import io.appium.java_client.support.CacheLookup;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;

@SuppressWarnings("unused")
class PageObjectConfigSnippets {
    void decorators(WebDriver driver, WebElement container, Object page) {
        // --8<-- [start:decorators]
        // 1 second to wait for an element
        PageFactory.initElements(new AppiumFieldDecorator(driver), page);

        // A custom time to wait
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(15)), page);

        // A custom default strategy for the groups of locators
        PageFactory.initElements(new AppiumFieldDecorator(driver, LocatorGroupStrategy.ALL_POSSIBLE), page);
        PageFactory.initElements(
                new AppiumFieldDecorator(driver, Duration.ofSeconds(15), LocatorGroupStrategy.ALL_POSSIBLE),
                page);

        // The elements of the page are searched inside of a container
        PageFactory.initElements(new AppiumFieldDecorator(container), page);
        // --8<-- [end:decorators]
    }

    void noWaiting(WebDriver driver, Object page) {
        // --8<-- [start:no-waiting]
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ZERO), page);
        // --8<-- [end:no-waiting]
    }

    void explicitLocators(WebDriver driver, Object page) {
        // --8<-- [start:explicit-locators]
        PageFactory.initElements(
                new AppiumFieldDecorator(
                        driver,
                        Duration.ofSeconds(5),
                        LocatorGroupStrategy.CHAIN,
                        UiAutomator2PageFactory.LOCATORS),
                page);
        // --8<-- [end:explicit-locators]
    }

    // --8<-- [start:with-timeout]
    public class TimeoutPage {
        // Waits for 20 seconds, whatever the decorator says
        @WithTimeout(time = 20, chronoUnit = ChronoUnit.SECONDS)
        @UiAutomator2FindBy(id = "com.example.app:id/slow")
        private WebElement slow;

        // Waits for as long as the decorator says
        @UiAutomator2FindBy(id = "com.example.app:id/regular")
        private WebElement regular;
    }

    // All fields of the page wait for 5 seconds, except the ones with their own @WithTimeout
    @WithTimeout(time = 5, chronoUnit = ChronoUnit.SECONDS)
    public class SlowPage {
        @UiAutomator2FindBy(id = "com.example.app:id/a")
        private WebElement a;

        @WithTimeout(time = 500, chronoUnit = ChronoUnit.MILLIS)
        @UiAutomator2FindBy(id = "com.example.app:id/b")
        private List<WebElement> b;
    }

    // The elements inside of the widget wait for 2 seconds
    @WithTimeout(time = 2, chronoUnit = ChronoUnit.SECONDS)
    public class SlowWidget extends Widget {
        @UiAutomator2FindBy(id = "com.example.app:id/c")
        private WebElement c;

        protected SlowWidget(WebElement root) {
            super(root);
        }
    }
    // --8<-- [end:with-timeout]

    // --8<-- [start:cache-lookup]
    public class CachedPage {
        // Found once, the same element is used afterwards
        @CacheLookup
        @UiAutomator2FindBy(id = "com.example.app:id/toolbar")
        private WebElement toolbar;

        // Found by every use
        @UiAutomator2FindBy(id = "com.example.app:id/counter")
        private WebElement counter;
    }
    // --8<-- [end:cache-lookup]
}
