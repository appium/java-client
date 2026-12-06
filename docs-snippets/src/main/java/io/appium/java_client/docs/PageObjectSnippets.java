package io.appium.java_client.docs;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URI;
import java.util.List;

@SuppressWarnings("unused")
class PageObjectSnippets {
    // --8<-- [start:login-page]
    public class LoginPage {
        @AndroidFindBy(id = "com.example.app:id/username")
        @iOSXCUITFindBy(accessibility = "username")
        private WebElement username;

        @AndroidFindBy(id = "com.example.app:id/password")
        @iOSXCUITFindBy(accessibility = "password")
        private WebElement password;

        @AndroidFindBy(accessibility = "Log in")
        @iOSXCUITFindBy(accessibility = "Log in")
        private WebElement loginButton;

        @AndroidFindBy(id = "com.example.app:id/error")
        @iOSXCUITFindBy(accessibility = "error")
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
        var driver = new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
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
        var driver = new IOSDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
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
