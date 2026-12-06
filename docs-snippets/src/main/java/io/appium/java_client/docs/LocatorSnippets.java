package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.drivers.espresso.EspressoLocators;
import io.appium.java_client.drivers.flutterintegration.FlutterBy;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Locators;
import io.appium.java_client.drivers.xcuitest.XCUITestLocators;
import io.appium.java_client.plugins.images.ImagesBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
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

    void uiAutomator2(AppiumDriver driver) {
        // --8<-- [start:uiautomator2]
        driver.findElement(UiAutomator2Locators.androidPredicateString(
                "class == 'android.widget.Button' AND enabled == true"));
        driver.findElement(UiAutomator2Locators.androidClassChain(
                "**/android.widget.ListView/android.widget.TextView[2]"));
        // The class extends AppiumBy, so its factories are reachable with the same import
        driver.findElement(UiAutomator2Locators.accessibilityId("Login"));
        // --8<-- [end:uiautomator2]
    }

    void xcuitest(AppiumDriver driver) {
        // --8<-- [start:xcuitest]
        driver.findElement(XCUITestLocators.iOSNsPredicateString("name BEGINSWITH 'Log' AND enabled == 1"));
        driver.findElement(XCUITestLocators.iOSClassChain("**/XCUIElementTypeCell[`name == 'Foo'`][-1]"));
        // A predicate in dollar signs is matched against the descendants of the elements
        driver.findElement(XCUITestLocators.iOSClassChain("**/XCUIElementTypeCell[$label == 'here'$]"));
        // --8<-- [end:xcuitest]
    }

    void xcuitestQuotes(AppiumDriver driver) {
        // --8<-- [start:xcuitest-quotes]
        // The predicate is: name BEGINSWITH "it's not" (the quotes are escaped for Java)
        driver.findElement(XCUITestLocators.iOSClassChain("**/XCUIElementTypeCell[`name BEGINSWITH \"it's not\"`]"));
        // --8<-- [end:xcuitest-quotes]
    }

    void espresso(AppiumDriver driver) {
        // --8<-- [start:espresso]
        driver.findElement(EspressoLocators.androidViewTag("title"));
        driver.findElement(EspressoLocators.androidDataMatcher(
                "{\"name\": \"hasEntry\", \"args\": [\"title\", \"TextClock\"]}"));
        // --8<-- [end:espresso]
    }

    void flutter(AppiumDriver driver) {
        // --8<-- [start:flutter]
        driver.findElement(FlutterBy.flutterText("Login"));
        driver.findElement(FlutterBy.flutterKey("username"));
        driver.findElement(FlutterBy.flutterDescendant(
                FlutterBy.flutterType("ListTile"), FlutterBy.flutterText("Settings")));
        // --8<-- [end:flutter]
    }

    void images(AppiumDriver driver) throws IOException {
        // --8<-- [start:images]
        driver.findElement(ImagesBy.image(new File("/path/to/template.png"))).click();
        // --8<-- [end:images]
    }

    void strategyByName(AppiumDriver driver) {
        // --8<-- [start:of]
        // A strategy that the server driver supports and the client has no factory for
        By by = AppiumBy.of("-my-strategy", "some value");
        driver.findElement(by);
        // --8<-- [end:of]
    }
}

// --8<-- [start:custom-by]
/** The locators of a driver; the strategy name is the one that the server driver registers. */
abstract class WidgetBy extends AppiumBy {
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
