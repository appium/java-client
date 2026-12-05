package io.appium.java_client.drivers.uiautomator2;

import io.appium.java_client.drivers.flutterintegration.FlutterBy;
import io.appium.java_client.drivers.flutterintegration.commands.DoubleClickParameter;
import io.appium.java_client.drivers.flutterintegration.commands.DragAndDropParameter;
import io.appium.java_client.drivers.flutterintegration.commands.LongPressParameter;
import io.appium.java_client.drivers.flutterintegration.commands.ScrollParameter;
import io.appium.java_client.drivers.flutterintegration.commands.WaitParameter;
import io.appium.java_client.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.time.Duration;

import static java.lang.Boolean.parseBoolean;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandTest extends BaseFlutterTest {

    private static final FlutterBy MESSAGE_FIELD = FlutterBy.flutterKey("message_field");
    private static final FlutterBy TOGGLE_BUTTON = FlutterBy.flutterKey("toggle_button");

    @Test
    void testWaitCommand() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        openScreen("Lazy Loading");

        WebElement messageField = driver.findElement(MESSAGE_FIELD);
        WebElement toggleButton = driver.findElement(TOGGLE_BUTTON);

        assertEquals(messageField.getText(), "Hello world");
        toggleButton.click();
        assertEquals(messageField.getText(), "Hello world");

        WaitParameter waitParameter = new WaitParameter().setLocator(MESSAGE_FIELD);

        driver.waitForInVisible(waitParameter);
        assertEquals(0, driver.findElements(MESSAGE_FIELD).size());
        toggleButton.click();
        driver.waitForVisible(waitParameter);
        assertEquals(1, driver.findElements(MESSAGE_FIELD).size());
        assertEquals(messageField.getText(), "Hello world");
    }

    @Test
    void testScrollTillVisibleCommand() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        openScreen("Vertical Swiping");

        WebElement firstElement = driver.scrollTillVisible(new ScrollParameter(FlutterBy.flutterText("Java")));
        assertTrue(parseBoolean(firstElement.getAttribute("displayed")));

        WebElement lastElement = driver.scrollTillVisible(new ScrollParameter(FlutterBy.flutterText("Protractor")));
        assertTrue(parseBoolean(lastElement.getAttribute("displayed")));
        assertFalse(parseBoolean(firstElement.getAttribute("displayed")));

        firstElement = driver.scrollTillVisible(
                new ScrollParameter(FlutterBy.flutterText("Java"),
                        ScrollParameter.ScrollDirection.UP)
        );
        assertTrue(parseBoolean(firstElement.getAttribute("displayed")));
        assertFalse(parseBoolean(lastElement.getAttribute("displayed")));
    }

    @Test
    void testScrollTillVisibleWithScrollParametersCommand() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        openScreen("Vertical Swiping");

        ScrollParameter scrollParameter = new ScrollParameter(FlutterBy.flutterText("Playwright"));
        scrollParameter
                .setScrollView(FlutterBy.flutterType("Scrollable"))
                .setMaxScrolls(30)
                .setDelta(30)
                // Drag duration currently works when the value is greater than 33 secs
                .setDragDuration(Duration.ofMillis(35000))
                .setSettleBetweenScrollsTimeout(5000);

        WebElement element = driver.scrollTillVisible(scrollParameter);
        assertTrue(parseBoolean(element.getAttribute("displayed")));
    }

    @Test
    void testDoubleClickCommand() {
        driver.findElement(BaseFlutterTest.LOGIN_BUTTON).click();
        openScreen("Double Tap");

        WebElement doubleTapButton = driver
                .findElement(FlutterBy.flutterKey("double_tap_button"))
                .findElement(FlutterBy.flutterText("Double Tap"));
        assertEquals("Double Tap", doubleTapButton.getText());

        FlutterBy okButton = FlutterBy.flutterText("Ok");
        FlutterBy successPopup = FlutterBy.flutterTextContaining("Successful");

        driver.performDoubleClick(new DoubleClickParameter().setElement(doubleTapButton));
        assertEquals(driver.findElement(successPopup).getText(), "Double Tap Successful");
        driver.findElement(okButton).click();

        driver.performDoubleClick(new DoubleClickParameter()
                .setElement(doubleTapButton)
                .setOffset(new Point(10, 2))
        );
        assertEquals(driver.findElement(successPopup).getText(), "Double Tap Successful");
        driver.findElement(okButton).click();
    }

    @Test
    void testLongPressCommand() {
        driver.findElement(BaseFlutterTest.LOGIN_BUTTON).click();
        openScreen("Long Press");

        FlutterBy successPopup = FlutterBy.flutterText("It was a long press");
        WebElement longPressButton = driver
                .findElement(FlutterBy.flutterKey("long_press_button"));

        driver.performLongPress(new LongPressParameter().setElement(longPressButton));
        assertEquals(driver.findElement(successPopup).getText(), "It was a long press");
        assertTrue(driver.findElement(successPopup).isDisplayed());
    }

    @Test
    void testDragAndDropCommand() {
        driver.findElement(BaseFlutterTest.LOGIN_BUTTON).click();
        openScreen("Drag & Drop");

        driver.performDragAndDrop(new DragAndDropParameter(
                driver.findElement(FlutterBy.flutterKey("drag_me")),
                driver.findElement(FlutterBy.flutterKey("drop_zone"))
        ));
        assertTrue(driver.findElement(FlutterBy.flutterText("The box is dropped")).isDisplayed());
        assertEquals(driver.findElement(FlutterBy.flutterText("The box is dropped")).getText(), "The box is dropped");

    }

    @Test
    void testCameraMocking() throws IOException {
        driver.findElement(BaseFlutterTest.LOGIN_BUTTON).click();
        openScreen("Image Picker");

        final String successQr = driver.injectMockImage(
                TestUtils.resourcePathToAbsolutePath("success_qr.png").toFile());
        driver.injectMockImage(
                TestUtils.resourcePathToAbsolutePath("second_qr.png").toFile());

        driver.findElement(FlutterBy.flutterKey("capture_image")).click();
        driver.findElement(FlutterBy.flutterText("PICK")).click();
        assertTrue(driver.findElement(FlutterBy.flutterText("SecondInjectedImage")).isDisplayed());

        driver.activateInjectedImage(successQr);

        driver.findElement(FlutterBy.flutterKey("capture_image")).click();
        driver.findElement(FlutterBy.flutterText("PICK")).click();
        assertTrue(driver.findElement(FlutterBy.flutterText("Success!")).isDisplayed());
    }

    @Test
    void testScrollTillVisibleForAncestor() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        openScreen("Nested Scroll");

        FlutterBy ancestorBy = FlutterBy.flutterAncestor(
                FlutterBy.flutterText("Child 2"),
                FlutterBy.flutterKey("parent_card_4")
        );

        assertEquals(0, driver.findElements(ancestorBy).size());
        driver.scrollTillVisible(new ScrollParameter(ancestorBy));
        assertEquals(1, driver.findElements(ancestorBy).size());
    }

    @Test
    void testScrollTillVisibleForDescendant() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        openScreen("Nested Scroll");

        FlutterBy descendantBy = FlutterBy.flutterDescendant(
                FlutterBy.flutterKey("parent_card_4"),
                FlutterBy.flutterText("Child 2")
        );

        assertEquals(0, driver.findElements(descendantBy).size());
        driver.scrollTillVisible(new ScrollParameter(descendantBy));
        // Make sure the card is visible after scrolling
        assertEquals(1, driver.findElements(descendantBy).size());
    }
}
