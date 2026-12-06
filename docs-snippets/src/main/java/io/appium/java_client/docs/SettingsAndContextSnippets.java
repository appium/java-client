package io.appium.java_client.docs;

import io.appium.java_client.AppiumFluentWait;
import io.appium.java_client.contexts.HasBrowserCheck;
import io.appium.java_client.contexts.NoSuchContextException;
import io.appium.java_client.drivers.uiautomator2.AndroidSetting;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.XCUITestSetting;
import io.appium.java_client.plugins.images.ImagesSetting;
import io.appium.java_client.settings.Setting;
import org.openqa.selenium.By;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@SuppressWarnings("unused")
class SettingsAndContextSnippets {
    void readAndSetSettings(UiAutomator2Driver driver) {
        // --8<-- [start:settings]
        Map<String, Object> current = driver.getSettings();

        driver.setSetting(AndroidSetting.ALLOW_INVISIBLE_ELEMENTS, true); // an enum constant
        driver.setSetting("shouldUseCompactResponses", false);            // a name
        driver.ignoreUnimportantViews(true);                              // a convenience method
        // --8<-- [end:settings]
    }

    void severalSettings(UiAutomator2Driver driver) {
        // --8<-- [start:several-settings]
        Map<String, Object> settings = new LinkedHashMap<>();
        settings.put(AndroidSetting.WAIT_FOR_IDLE_TIMEOUT.getName(), 0);
        settings.put(AndroidSetting.ALLOW_INVISIBLE_ELEMENTS.getName(), true);
        driver.setSettings(settings); // one request
        // --8<-- [end:several-settings]
    }

    void settingsOfDifferentOwners(UiAutomator2Driver driver) {
        // --8<-- [start:owners]
        // The keys may belong to the driver, to a plugin or be only names
        driver.applySettings(Map.of(
                AndroidSetting.ALLOW_INVISIBLE_ELEMENTS, true,
                ImagesSetting.IMAGE_MATCH_THRESHOLD, 0.5,
                Setting.of("someCustomSetting"), "value"));
        // --8<-- [end:owners]
    }

    void iosSettings(XCUITestDriver driver) {
        // --8<-- [start:ios-settings]
        driver.setSetting(XCUITestSetting.SCREENSHOT_QUALITY, 1);
        driver.setKeyboardAutocorrection(false);
        // --8<-- [end:ios-settings]
    }

    void switchToWebView(UiAutomator2Driver driver) {
        // --8<-- [start:webview]
        String webView = new AppiumFluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(30))
                .pollingEvery(Duration.ofSeconds(1))
                .until(d -> d.getContextHandles().stream()
                        .filter(handle -> handle.startsWith("WEBVIEW"))
                        .findFirst()
                        .orElse(null));
        driver.context(webView);
        driver.findElement(By.cssSelector("button.login")).click();
        driver.context(HasBrowserCheck.NATIVE_CONTEXT);
        // --8<-- [end:webview]
    }

    void contextInfo(UiAutomator2Driver driver) {
        // --8<-- [start:context-info]
        String current = driver.getContext();      // e.g. NATIVE_APP; null if it is unknown
        boolean inWeb = driver.isBrowser();        // true in a web context
        try {
            driver.context("WEBVIEW_missing");
        } catch (NoSuchContextException e) {
            System.out.println("Available: " + driver.getContextHandles());
        }
        // --8<-- [end:context-info]
    }

    void autoWebView() {
        // --8<-- [start:auto-webview]
        var options = new UiAutomator2Options()
                .setApp("/path/to/hybrid.apk")
                .autoWebview(); // switch to the WebView context at the start
        // --8<-- [end:auto-webview]
    }
}
