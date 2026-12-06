package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.espresso.AndroidStartScreenRecordingOptions;
import io.appium.java_client.drivers.espresso.AndroidStopScreenRecordingOptions;
import io.appium.java_client.drivers.espresso.EspressoDriver;
import io.appium.java_client.drivers.espresso.EspressoLocators;
import io.appium.java_client.drivers.espresso.appmanagement.AndroidInstallApplicationOptions;
import io.appium.java_client.drivers.espresso.appmanagement.ApplicationState;
import io.appium.java_client.drivers.espresso.geolocation.AndroidGeoLocation;
import io.appium.java_client.drivers.espresso.nativekey.AndroidKey;
import io.appium.java_client.drivers.espresso.nativekey.KeyEvent;
import io.appium.java_client.drivers.espresso.options.EspressoOptions;
import io.appium.java_client.drivers.espresso.options.app.IntentOptions;
import io.appium.java_client.drivers.espresso.options.server.EspressoBuildConfig;
import io.appium.java_client.drivers.espresso.pagefactory.EspressoFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
class EspressoSnippets {
    void remoteSession() throws MalformedURLException {
        // --8<-- [start:remote-session]
        var options = new EspressoOptions()
                .setDeviceName("Android Emulator")
                .setApp("/path/to/app.apk")
                .setEspressoServerLaunchTimeout(Duration.ofMinutes(3));
        var driver = new EspressoDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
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
        var options = new EspressoOptions()
                .setDeviceName("Android Emulator")
                .setApp("/path/to/app.apk");
        // the driver starts the server on the first command and stops it on quit()
        var driver = new EspressoDriver(builder, options);
        try {
            System.out.println(driver.getCurrentPackage());
        } finally {
            driver.quit();
        }
        // --8<-- [end:local-service]
    }

    void buildConfig() {
        // --8<-- [start:build-config]
        var options = new EspressoOptions()
                .setApp("/path/to/app.apk")
                .setForceEspressoRebuild(true)
                .showGradleLog()
                .setEspressoBuildConfig(new EspressoBuildConfig()
                        .withComposeVersion("1.7.0")
                        .withAdditionalAppDependencies(List.of("androidx.core:core-ktx:1.13.1")));
        // --8<-- [end:build-config]
    }

    void intent() {
        // --8<-- [start:intent]
        var options = new EspressoOptions()
                .setAppPackage("com.example")
                .setAppActivity(".MainActivity")
                .setIntentOptions(new IntentOptions()
                        .withAction("android.intent.action.VIEW")
                        .withData("myapp://open/settings")
                        .withEs(Map.of("source", "test")));
        // --8<-- [end:intent]
    }

    void locators(EspressoDriver driver) {
        // --8<-- [start:locators]
        WebElement byId = driver.findElement(AppiumBy.id("com.example:id/login"));
        WebElement byAccessibilityId = driver.findElement(AppiumBy.accessibilityId("Login"));
        List<WebElement> byClass = driver.findElements(AppiumBy.className("android.widget.EditText"));
        WebElement byText = driver.findElement(EspressoLocators.androidText("Login"));
        WebElement byTag = driver.findElement(EspressoLocators.androidViewTag("login_button"));
        WebElement byViewMatcher = driver.findElement(EspressoLocators.androidViewMatcher(
                "{\"name\": \"withText\", \"args\": \"Login\","
                        + " \"class\": \"androidx.test.espresso.matcher.ViewMatchers\"}"));
        WebElement byDataMatcher = driver.findElement(EspressoLocators.androidDataMatcher(
                "{\"name\": \"hasEntry\", \"args\": [\"title\", \"WebView3\"]}"));
        // --8<-- [end:locators]
    }

    // --8<-- [start:page-object]
    public static class LoginPage {
        @EspressoFindBy(accessibility = "User")
        private WebElement userField;

        @EspressoFindBy(androidViewMatcher = "{\"name\": \"withText\", \"args\": \"Sign in\","
                + " \"class\": \"androidx.test.espresso.matcher.ViewMatchers\"}")
        private WebElement signInButton;

        public LoginPage(EspressoDriver driver) {
            PageFactory.initElements(new AppiumFieldDecorator(driver), this);
        }

        public void login(String user) {
            userField.sendKeys(user);
            signInButton.click();
        }
    }
    // --8<-- [end:page-object]

    void apps(EspressoDriver driver) {
        // --8<-- [start:apps]
        String appId = "com.example";
        driver.installApp("/path/to/app.apk", new AndroidInstallApplicationOptions()
                .withReplaceEnabled()
                .withGrantPermissionsEnabled());
        if (driver.isAppInstalled(appId)) {
            driver.activateApp(appId);
            ApplicationState state = driver.queryAppState(appId);
            driver.terminateApp(appId);
            driver.removeApp(appId);
        }
        // --8<-- [end:apps]
    }

    void device(EspressoDriver driver) {
        // --8<-- [start:device]
        driver.pressKey(new KeyEvent(AndroidKey.BACK));
        driver.rotate(ScreenOrientation.LANDSCAPE);
        driver.lockDevice();
        driver.unlockDevice();
        driver.setLocation(new AndroidGeoLocation(48.8584, 2.2945));
        driver.setClipboardText("some text");
        driver.toggleWifi();
        // --8<-- [end:device]
    }

    void recording(EspressoDriver driver) throws IOException {
        // --8<-- [start:recording]
        driver.startRecordingScreen(new AndroidStartScreenRecordingOptions()
                .withTimeLimit(Duration.ofMinutes(3)));
        // ... the scenario ...
        String base64Video = driver.stopRecordingScreen(new AndroidStopScreenRecordingOptions());
        Files.write(Paths.get("scenario.mp4"), Base64.getDecoder().decode(base64Video));
        // --8<-- [end:recording]
    }

    void mobileCommands(EspressoDriver driver, WebElement list) {
        // --8<-- [start:mobile-commands]
        driver.executeScript("mobile: swipe", Map.of(
                "elementId", ((RemoteWebElement) list).getId(),
                "direction", "up"));
        Object visible = driver.executeScript("mobile: isToastVisible", Map.of("text", "Saved"));
        // --8<-- [end:mobile-commands]
    }

    void compose(EspressoDriver driver) {
        // --8<-- [start:compose]
        driver.setSetting("driver", "compose");
        driver.findElement(EspressoLocators.androidText("Login")).click();
        driver.setSetting("driver", "espresso");
        // --8<-- [end:compose]
    }
}
