package io.appium.java_client.docs;

import io.appium.java_client.pagefactory.AndroidFindBy;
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

        // A custom default strategy for the groups of locators (11.1.0 and later)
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

    // --8<-- [start:with-timeout]
    public static class TimeoutPage {
        // Waits for 20 seconds, whatever the decorator says
        @WithTimeout(time = 20, chronoUnit = ChronoUnit.SECONDS)
        @AndroidFindBy(id = "com.example.app:id/slow")
        private WebElement slow;

        // Waits for as long as the decorator says
        @AndroidFindBy(id = "com.example.app:id/regular")
        private WebElement regular;
    }

    // All fields of the page wait for 5 seconds, except the ones with their own @WithTimeout
    @WithTimeout(time = 5, chronoUnit = ChronoUnit.SECONDS)
    public static class SlowPage {
        @AndroidFindBy(id = "com.example.app:id/a")
        private WebElement a;

        @WithTimeout(time = 500, chronoUnit = ChronoUnit.MILLIS)
        @AndroidFindBy(id = "com.example.app:id/b")
        private List<WebElement> b;
    }

    // The elements inside of the widget wait for 2 seconds
    @WithTimeout(time = 2, chronoUnit = ChronoUnit.SECONDS)
    public static class SlowWidget extends Widget {
        @AndroidFindBy(id = "com.example.app:id/c")
        private WebElement c;

        protected SlowWidget(WebElement root) {
            super(root);
        }
    }
    // --8<-- [end:with-timeout]

    // --8<-- [start:cache-lookup]
    public static class CachedPage {
        // Found once, the same element is used afterwards
        @CacheLookup
        @AndroidFindBy(id = "com.example.app:id/toolbar")
        private WebElement toolbar;

        // Found by every use
        @AndroidFindBy(id = "com.example.app:id/counter")
        private WebElement counter;
    }
    // --8<-- [end:cache-lookup]
}
