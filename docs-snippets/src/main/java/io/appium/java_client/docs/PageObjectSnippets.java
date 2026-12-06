package io.appium.java_client.docs;

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URI;
import java.util.List;

@SuppressWarnings("unused")
class PageObjectSnippets {
    // --8<-- [start:login-page]
    public class LoginPage {
        @UiAutomator2FindBy(id = "com.example.app:id/username")
        @XCUITestFindBy(accessibility = "username")
        private WebElement username;

        @UiAutomator2FindBy(id = "com.example.app:id/password")
        @XCUITestFindBy(accessibility = "password")
        private WebElement password;

        @UiAutomator2FindBy(accessibility = "Log in")
        @XCUITestFindBy(accessibility = "Log in")
        private WebElement loginButton;

        @UiAutomator2FindBy(id = "com.example.app:id/error")
        @XCUITestFindBy(accessibility = "error")
        private List<WebElement> errors;

        public LoginPage(WebDriver driver) {
            PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        }

        public void logIn(String user, String pass) {
            username.sendKeys(user);
            password.sendKeys(pass);
            loginButton.click();
        }

        public boolean hasError() {
            return !errors.isEmpty();
        }
    }
    // --8<-- [end:login-page]

    void androidTest() throws Exception {
        // --8<-- [start:android-test]
        var options = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .setApp("/path/to/app.apk");
        var driver = new UiAutomator2Driver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            var loginPage = new LoginPage(driver);
            loginPage.logIn("alice", "wrong-password");
            if (!loginPage.hasError()) {
                throw new AssertionError("The error message is expected");
            }
        } finally {
            driver.quit();
        }
        // --8<-- [end:android-test]
    }

    void iosTest() throws Exception {
        // --8<-- [start:ios-test]
        var options = new XCUITestOptions()
                .setDeviceName("iPhone 16")
                .setApp("/path/to/App.app");
        var driver = new XCUITestDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            var loginPage = new LoginPage(driver);
            loginPage.logIn("alice", "wrong-password");
            if (!loginPage.hasError()) {
                throw new AssertionError("The error message is expected");
            }
        } finally {
            driver.quit();
        }
        // --8<-- [end:ios-test]
    }
}
