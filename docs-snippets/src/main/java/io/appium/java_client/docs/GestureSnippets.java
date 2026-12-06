package io.appium.java_client.docs;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.CommandExecutionHelper;
import io.appium.java_client.ExecutesMethod;
import io.appium.java_client.drivers.flutterintegration.FlutterBy;
import io.appium.java_client.drivers.flutterintegration.FlutterIntegrationTestDriver;
import io.appium.java_client.drivers.flutterintegration.commands.DragAndDropParameter;
import io.appium.java_client.drivers.flutterintegration.commands.LongPressParameter;
import io.appium.java_client.drivers.flutterintegration.commands.ScrollParameter;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.nativekey.AndroidKey;
import io.appium.java_client.drivers.uiautomator2.nativekey.KeyEvent;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.remote.AppiumWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.net.URL;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static java.util.Collections.singletonList;

@SuppressWarnings("unused")
class GestureSnippets {
    void tap(AppiumDriver driver, int x, int y) {
        // --8<-- [start:tap]
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(50)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(singletonList(tap));
        // --8<-- [end:tap]
    }

    void swipe(AppiumDriver driver, WebElement list) {
        // --8<-- [start:swipe]
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Point center = new Point(
                list.getLocation().getX() + list.getSize().getWidth() / 2,
                list.getLocation().getY() + list.getSize().getHeight() / 2);
        Sequence swipeUp = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(),
                        center.getX(), center.getY() + 300))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(),
                        center.getX(), center.getY() - 300))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipeUp));
        // --8<-- [end:swipe]
    }

    void origins(AppiumDriver driver, WebElement element) {
        // --8<-- [start:origin]
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        // The offset is counted from the center of the element
        Sequence longPress = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.fromElement(element), 0, 0))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofSeconds(1)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(longPress));
        // Clears the pressed keys and buttons, so that the next sequence starts from a clean state
        driver.resetInputState();
        // --8<-- [end:origin]
    }

    void actionsBuilder(AppiumDriver driver, WebElement element) {
        // --8<-- [start:actions]
        new Actions(driver)
                .setActivePointer(PointerInput.Kind.TOUCH, "finger")
                .click(element)
                .perform();
        // --8<-- [end:actions]
    }

    void rawMobileCommand(AppiumDriver driver, WebElement list) {
        // --8<-- [start:raw]
        // The arguments of a mobile: command go as a single map
        driver.executeScript("mobile: swipeGesture", Map.of(
                "elementId", ((AppiumWebElement) list).getId(),
                "direction", "left",
                "percent", 0.75
        ));
        // --8<-- [end:raw]
    }

    void rawXcuitest(XCUITestDriver driver) {
        // --8<-- [start:raw-ios]
        driver.executeScript("mobile: scroll", Map.of("direction", "down"));
        // --8<-- [end:raw-ios]
    }

    void typedKey(UiAutomator2Driver driver) {
        // --8<-- [start:typed-key]
        driver.pressKey(new KeyEvent(AndroidKey.BACK));
        driver.hideKeyboard();
        // --8<-- [end:typed-key]
    }

    void typedShake(XCUITestDriver driver) {
        // --8<-- [start:typed-shake]
        driver.shake();
        // --8<-- [end:typed-shake]
    }

    // --8<-- [start:typed-wrapper]
    /** A typed method around a raw mobile: command, the way the drivers expose theirs. */
    interface SwipesGestures extends ExecutesMethod {
        default void swipeGesture(WebElement area, String direction, double percent) {
            CommandExecutionHelper.executeScript(this, "mobile: swipeGesture", Map.of(
                    "elementId", ((AppiumWebElement) area).getId(),
                    "direction", direction,
                    "percent", percent
            ));
        }
    }
    // --8<-- [end:typed-wrapper]

    // --8<-- [start:typed-driver]
    static class MyAndroidDriver extends UiAutomator2Driver implements SwipesGestures {
        MyAndroidDriver(URL serverUrl, UiAutomator2Options options) {
            super(serverUrl, options);
        }
    }
    // --8<-- [end:typed-driver]

    void useWrapper(MyAndroidDriver driver) {
        // --8<-- [start:typed-use]
        WebElement list = driver.findElement(By.id("android:id/list"));
        driver.swipeGesture(list, "up", 0.5);
        // --8<-- [end:typed-use]
    }

    void flutter(FlutterIntegrationTestDriver driver, WebElement from, WebElement to) {
        // --8<-- [start:flutter]
        WebElement item = driver.scrollTillVisible(new ScrollParameter(FlutterBy.flutterText("Protractor")));
        driver.performLongPress(new LongPressParameter().setElement(item));
        driver.performDragAndDrop(new DragAndDropParameter(from, to));
        // --8<-- [end:flutter]
    }
}
