package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.mac2.Mac2Driver;
import io.appium.java_client.drivers.mac2.Mac2StartScreenRecordingOptions;
import io.appium.java_client.drivers.mac2.options.AppleScriptData;
import io.appium.java_client.drivers.mac2.options.Mac2Options;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.openqa.selenium.By;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
class Mac2Snippets {
    void remoteSession() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new Mac2Options()
                .setBundleId("com.apple.TextEdit")
                .setServerStartupTimeout(Duration.ofMinutes(5));
        var driver = new Mac2Driver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.findElement(AppiumBy.accessibilityId("Save")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:session]
    }

    void localService() {
        // --8<-- [start:service]
        var service = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withTimeout(Duration.ofMinutes(2))
                .build();
        service.start();
        try {
            var options = new Mac2Options().setBundleId("com.apple.TextEdit");
            var driver = new Mac2Driver(service, options);
            try {
                System.out.println(driver.getPageSource());
            } finally {
                driver.quit();
            }
        } finally {
            service.stop();
        }
        // --8<-- [end:service]
    }

    void prerun() {
        // --8<-- [start:prerun]
        var options = new Mac2Options()
                .setBundleId("com.apple.TextEdit")
                .setArguments(List.of("-NSShowAllViews", "NO"))
                .setEnvironment(Map.of("LANG", "en_US.UTF-8"))
                .setPrerun(new AppleScriptData().withCommand("tell application \"TextEdit\" to quit"))
                .skipAppKill();
        // --8<-- [end:prerun]
    }

    void locators(Mac2Driver driver) {
        // --8<-- [start:locators]
        driver.findElement(AppiumBy.accessibilityId("Save"));
        driver.findElement(AppiumBy.className("XCUIElementTypeButton"));
        driver.findElement(AppiumBy.of("predicate string", "label == 'Save' AND enabled == 1"));
        driver.findElement(AppiumBy.of("class chain", "**/XCUIElementTypeWindow[1]/**/XCUIElementTypeButton"));
        driver.findElement(By.xpath("//XCUIElementTypeButton[@title='Save']"));
        // --8<-- [end:locators]
    }

    void apps(Mac2Driver driver) {
        // --8<-- [start:apps]
        driver.executeScript("macos: launchApp", Map.of("bundleId", "com.apple.TextEdit"));
        driver.executeScript("macos: activateApp", Map.of("bundleId", "com.apple.Finder"));
        var state = driver.executeScript("macos: queryAppState", Map.of("bundleId", "com.apple.TextEdit"));
        driver.executeScript("macos: terminateApp", Map.of("bundleId", "com.apple.TextEdit"));
        // --8<-- [end:apps]
    }

    void mouse(Mac2Driver driver) {
        // --8<-- [start:mouse]
        var button = (AppiumWebElement) driver.findElement(AppiumBy.accessibilityId("Save"));
        driver.executeScript("macos: click", Map.of("elementId", button.getId()));
        driver.executeScript("macos: rightClick", Map.of("x", 120, "y", 80));
        driver.executeScript("macos: doubleClick", Map.of("elementId", button.getId()));
        driver.executeScript("macos: scroll", Map.of("elementId", button.getId(), "deltaX", 0, "deltaY", -200));
        // --8<-- [end:mouse]
    }

    void keys(Mac2Driver driver) {
        // --8<-- [start:keys]
        var field = driver.findElement(AppiumBy.className("XCUIElementTypeTextView"));
        field.sendKeys("Hello");
        // Command (1 << 4) + A
        driver.executeScript("macos: keys", Map.of(
                "keys", List.of(Map.of("key", "a", "modifierFlags", 1 << 4))));
        driver.executeScript("macos: keys", Map.of("keys", List.of("XCUIKeyboardKeyDelete")));
        // --8<-- [end:keys]
    }

    void appleScript(Mac2Driver driver) {
        // --8<-- [start:applescript]
        var title = driver.executeScript("macos: appleScript", Map.of(
                "command", "tell application \"Finder\" to get name of front window"));
        // --8<-- [end:applescript]
    }

    void allowAppleScript() {
        // --8<-- [start:insecure]
        var service = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "mac2:apple_script")
                .build();
        // --8<-- [end:insecure]
    }

    void recording(Mac2Driver driver) {
        // --8<-- [start:recording]
        driver.startRecordingScreen(Mac2StartScreenRecordingOptions.startScreenRecordingOptions()
                .withDeviceId(1)
                .withFps(15)
                .withTimeLimit(Duration.ofMinutes(2)));
        // ... the test steps ...
        String base64Video = driver.stopRecordingScreen();
        // --8<-- [end:recording]
    }

    void settings(Mac2Driver driver) {
        // --8<-- [start:settings]
        driver.setSetting("fetchFullText", true);
        driver.setSetting("boundElementsByIndex", true);
        System.out.println(driver.getSettings());
        // --8<-- [end:settings]
    }
}
