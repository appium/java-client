package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.uiautomator2.AndroidSetting;
import io.appium.java_client.drivers.uiautomator2.AndroidStartScreenRecordingOptions;
import io.appium.java_client.drivers.uiautomator2.AndroidStopScreenRecordingOptions;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Locators;
import io.appium.java_client.drivers.uiautomator2.appmanagement.AndroidInstallApplicationOptions;
import io.appium.java_client.drivers.uiautomator2.appmanagement.ApplicationState;
import io.appium.java_client.drivers.uiautomator2.geolocation.AndroidGeoLocation;
import io.appium.java_client.drivers.uiautomator2.nativekey.AndroidKey;
import io.appium.java_client.drivers.uiautomator2.nativekey.KeyEvent;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2FindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"unused", "deprecation"})
class UiAutomator2Snippets {
    void remoteSession() throws MalformedURLException {
        // --8<-- [start:remote-session]
        var options = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .setApp("/path/to/app.apk")
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(Duration.ofSeconds(120));
        var driver = new UiAutomator2Driver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            System.out.println(driver.getCurrentPackage());
        } finally {
            driver.quit();
        }
        // --8<-- [end:remote-session]
    }

    void localService() {
        // --8<-- [start:local-service]
        var builder = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingPort(4723)
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE);
        var options = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .setApp("/path/to/app.apk");
        // the driver starts the server on the first command and stops it on quit()
        var driver = new UiAutomator2Driver(builder, options);
        try {
            System.out.println(driver.getCurrentPackage());
        } finally {
            driver.quit();
        }
        // --8<-- [end:local-service]
    }

    void ownService(UiAutomator2Options options) {
        // --8<-- [start:own-service]
        AppiumDriverLocalService service = new AppiumServiceBuilder().usingAnyFreePort().build();
        service.start();
        try {
            var driver = new UiAutomator2Driver(service.getUrl(), options);
            try {
                System.out.println(driver.getCurrentPackage());
            } finally {
                driver.quit();
            }
        } finally {
            service.stop();
        }
        // --8<-- [end:own-service]
    }

    void browserSession() {
        // --8<-- [start:browser-options]
        var options = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .withBrowserName(UiAutomator2Options.BROWSER_CHROME)
                .setChromedriverExecutable("/path/to/chromedriver");
        // --8<-- [end:browser-options]
    }

    void locators(UiAutomator2Driver driver) {
        // --8<-- [start:locators]
        WebElement byId = driver.findElement(AppiumBy.id("com.example:id/login"));
        WebElement byAccessibilityId = driver.findElement(AppiumBy.accessibilityId("Login"));
        List<WebElement> byClass = driver.findElements(AppiumBy.className("android.widget.EditText"));
        WebElement byPredicate = driver.findElement(
                UiAutomator2Locators.androidPredicateString("text == 'Login' AND clickable == true"));
        WebElement byClassChain = driver.findElement(
                UiAutomator2Locators.androidClassChain("**/android.widget.TextView[`text == 'Login'`]"));
        WebElement byXPath = driver.findElement(
                AppiumBy.xpath("//android.widget.Button[@text='Login']"));
        // --8<-- [end:locators]
    }

    void legacyUiSelector(UiAutomator2Driver driver) {
        // --8<-- [start:ui-selector]
        // deprecated: Google is going to remove UiSelector from UiAutomator
        driver.findElement(UiAutomator2Locators.androidUIAutomator("new UiSelector().text(\"Login\")"));
        // --8<-- [end:ui-selector]
    }

    // --8<-- [start:page-object]
    public static class LoginPage {
        @UiAutomator2FindBy(accessibility = "Login")
        private WebElement loginButton;

        @UiAutomator2FindBy(androidClassChain = "**/android.widget.EditText[`text == 'User'`]")
        private WebElement userField;

        public LoginPage(UiAutomator2Driver driver) {
            PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        }

        public void login(String user) {
            userField.sendKeys(user);
            loginButton.click();
        }
    }
    // --8<-- [end:page-object]

    void apps(UiAutomator2Driver driver) {
        // --8<-- [start:apps]
        String appId = "io.appium.android.apis";
        driver.installApp("/path/to/app.apk", new AndroidInstallApplicationOptions()
                .withReplaceEnabled()
                .withGrantPermissionsEnabled());
        if (driver.isAppInstalled(appId)) {
            driver.activateApp(appId);
            ApplicationState state = driver.queryAppState(appId);
            driver.runAppInBackground(Duration.ofSeconds(5));
            driver.terminateApp(appId);
            driver.removeApp(appId);
        }
        // --8<-- [end:apps]
    }

    void files(UiAutomator2Driver driver) throws IOException {
        // --8<-- [start:files]
        driver.pushFile("/sdcard/Download/data.txt", new File("data.txt"));
        byte[] content = driver.pullFile("/sdcard/Download/data.txt");
        byte[] folder = driver.pullFolder("/sdcard/Download");
        // --8<-- [end:files]
    }

    void device(UiAutomator2Driver driver) {
        // --8<-- [start:device]
        driver.pressKey(new KeyEvent(AndroidKey.BACK));
        driver.rotate(ScreenOrientation.LANDSCAPE);
        driver.lockDevice();
        driver.unlockDevice();
        driver.setLocation(new AndroidGeoLocation(48.8584, 2.2945).withAltitude(35));
        driver.setClipboardText("some text");
        driver.openNotifications();
        System.out.println(driver.getBatteryInfo().getLevel());
        // --8<-- [end:device]
    }

    void keyboard(UiAutomator2Driver driver) {
        // --8<-- [start:keyboard]
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
        driver.pressKey(new KeyEvent(AndroidKey.ENTER));
        // --8<-- [end:keyboard]
    }

    void recording(UiAutomator2Driver driver) throws IOException {
        // --8<-- [start:recording]
        driver.startRecordingScreen(new AndroidStartScreenRecordingOptions()
                .withTimeLimit(Duration.ofMinutes(3)));
        // ... the scenario ...
        String base64Video = driver.stopRecordingScreen(new AndroidStopScreenRecordingOptions());
        Files.write(new File("scenario.mp4").toPath(), Base64.getDecoder().decode(base64Video));
        // --8<-- [end:recording]
    }

    void emulator(UiAutomator2Driver driver) {
        // --8<-- [start:emulator]
        driver.sendSMS("+15551234567", "Hello");
        driver.setPowerCapacity(15);
        driver.toggleWifi();
        // --8<-- [end:emulator]
    }

    void mobileCommands(UiAutomator2Driver driver, WebElement list) {
        // --8<-- [start:mobile-commands]
        driver.executeScript("mobile: scrollGesture", Map.of(
                "elementId", ((RemoteWebElement) list).getId(),
                "direction", "down",
                "percent", 1.0));
        driver.executeScript("mobile: deepLink", Map.of(
                "url", "myapp://open/settings",
                "package", "com.example"));
        // --8<-- [end:mobile-commands]
    }

    void contexts(UiAutomator2Driver driver) {
        // --8<-- [start:contexts]
        for (String context : driver.getContextHandles()) {
            if (context.startsWith("WEBVIEW")) {
                driver.context(context);
                break;
            }
        }
        driver.context("NATIVE_APP");
        // --8<-- [end:contexts]
    }

    void settings(UiAutomator2Driver driver) {
        // --8<-- [start:settings]
        driver.configuratorSetWaitForIdleTimeout(Duration.ZERO)
                .allowInvisibleElements(true);
        driver.setSetting(AndroidSetting.WAIT_FOR_SELECTOR_TIMEOUT, 1000);
        driver.setSetting("currentDisplayId", 1);
        Map<String, Object> current = driver.getSettings();
        // --8<-- [end:settings]
    }
}
