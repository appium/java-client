package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

@SuppressWarnings("unused")
class LocatorSnippets {
    void core(AppiumDriver driver) {
        // --8<-- [start:core]
        WebElement login = driver.findElement(AppiumBy.accessibilityId("Login"));
        WebElement field = driver.findElement(AppiumBy.id("com.example:id/username"));
        List<WebElement> buttons = driver.findElements(AppiumBy.className("android.widget.Button"));
        // The standard Selenium locators work as well
        WebElement title = driver.findElement(By.xpath("//*[@text='Welcome']"));
        // --8<-- [end:core]
    }

    void android(AppiumDriver driver) {
        // --8<-- [start:uiautomator2]
        driver.findElement(AppiumBy.androidPredicateString(
                "class == 'android.widget.Button' AND enabled == true"));
        driver.findElement(AppiumBy.androidClassChain(
                "**/android.widget.ListView/android.widget.TextView[2]"));
        // --8<-- [end:uiautomator2]
    }

    void xcuitest(AppiumDriver driver) {
        // --8<-- [start:xcuitest]
        driver.findElement(AppiumBy.iOSNsPredicateString("name BEGINSWITH 'Log' AND enabled == 1"));
        driver.findElement(AppiumBy.iOSClassChain("**/XCUIElementTypeCell[`name == 'Foo'`][-1]"));
        // A predicate in dollar signs is matched against the descendants of the elements
        driver.findElement(AppiumBy.iOSClassChain("**/XCUIElementTypeCell[$label == 'here'$]"));
        // --8<-- [end:xcuitest]
    }

    void xcuitestQuotes(AppiumDriver driver) {
        // --8<-- [start:xcuitest-quotes]
        // The predicate is: name BEGINSWITH "it's not" (the quotes are escaped for Java)
        driver.findElement(AppiumBy.iOSClassChain("**/XCUIElementTypeCell[`name BEGINSWITH \"it's not\"`]"));
        // --8<-- [end:xcuitest-quotes]
    }

    void espresso(AppiumDriver driver) {
        // --8<-- [start:espresso]
        driver.findElement(AppiumBy.androidViewTag("title"));
        driver.findElement(AppiumBy.androidDataMatcher(
                "{\"name\": \"hasEntry\", \"args\": [\"title\", \"TextClock\"]}"));
        // --8<-- [end:espresso]
    }

    void flutter(AppiumDriver driver) {
        // --8<-- [start:flutter]
        driver.findElement(AppiumBy.flutterText("Login"));
        driver.findElement(AppiumBy.flutterKey("username"));
        driver.findElement(AppiumBy.flutterDescendant(
                AppiumBy.flutterType("ListTile"), AppiumBy.flutterText("Settings")));
        // --8<-- [end:flutter]
    }

    void image(AppiumDriver driver) throws IOException {
        // --8<-- [start:image]
        // The template is a base64-encoded image
        var template = Base64.getEncoder().encodeToString(Files.readAllBytes(Path.of("/path/to/template.png")));
        driver.findElement(AppiumBy.image(template)).click();
        // --8<-- [end:image]
    }

    @SuppressWarnings("deprecation")
    void deprecatedUiAutomator(AppiumDriver driver) {
        // --8<-- [start:ui-automator]
        driver.findElement(AppiumBy.androidUIAutomator("new UiSelector().text(\"Hello World\")"));
        // --8<-- [end:ui-automator]
    }

    // --8<-- [start:custom-by]
    /** The locators of a server driver; the strategy name is the one that the driver registers. */
    abstract static class WidgetBy extends AppiumBy {
        protected WidgetBy(String selector, String locatorString, String locatorName) {
            super(selector, locatorString, locatorName);
        }

        public static By widgetId(String id) {
            return new ByWidgetId(id);
        }

        public static class ByWidgetId extends WidgetBy implements Serializable {
            protected ByWidgetId(String id) {
                super("-widget id", id, "widgetId");
            }
        }
    }
    // --8<-- [end:custom-by]

    void useCustomBy(AppiumDriver driver) {
        // --8<-- [start:custom-by-use]
        WebElement widget = driver.findElement(WidgetBy.widgetId("main"));
        // --8<-- [end:custom-by-use]
    }
}
