package io.appium.java_client.drivers.uiautomator2;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.flutterintegration.FlutterBy;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


class FinderTests extends BaseFlutterTest {

    @Test
    void testFlutterByKey() {
        WebElement userNameField = driver.findElement(FlutterBy.flutterKey("username_text_field"));
        assertEquals("admin", userNameField.getText());
        userNameField.clear();
        driver.findElement(FlutterBy.flutterKey("username_text_field")).sendKeys("admin123");
        assertEquals("admin123", userNameField.getText());
    }

    @Test
    void testFlutterByType() {
        WebElement loginButton = driver.findElement(FlutterBy.flutterType("ElevatedButton"));
        assertEquals(loginButton.findElement(FlutterBy.flutterType("Text")).getText(), "Login");
    }

    @Test
    void testFlutterText() {
        WebElement loginButton = driver.findElement(FlutterBy.flutterText("Login"));
        assertEquals(loginButton.getText(), "Login");
        loginButton.click();

        assertEquals(1, driver.findElements(FlutterBy.flutterText("Slider")).size());
    }

    @Test
    void testFlutterTextContaining() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        assertEquals(driver.findElement(FlutterBy.flutterTextContaining("Vertical")).getText(),
                "Vertical Swiping");
    }

    @Test
    void testFlutterSemanticsLabel() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        openScreen("Lazy Loading");

        WebElement messageField = driver.findElement(FlutterBy.flutterSemanticsLabel("message_field"));
        assertEquals(messageField.getText(),
                "Hello world");
    }

    @Test
    void testFlutterDescendant() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        openScreen("Nested Scroll");

        AppiumBy descendantBy = FlutterBy.flutterDescendant(
                FlutterBy.flutterKey("parent_card_1"),
                FlutterBy.flutterText("Child 2")
        );
        WebElement childElement = driver.findElement(descendantBy);
        assertEquals("Child 2",
                childElement.getText());
    }

    @Test
    void testFlutterAncestor() {
        WebElement loginButton = driver.findElement(BaseFlutterTest.LOGIN_BUTTON);
        loginButton.click();
        openScreen("Nested Scroll");

        AppiumBy ancestorBy = FlutterBy.flutterAncestor(
                FlutterBy.flutterText("Child 2"),
                FlutterBy.flutterKey("parent_card_1")
        );
        WebElement parentElement = driver.findElement(ancestorBy);
        assertTrue(parentElement.isDisplayed());
    }
}
