package io.appium.java_client.docs;

import io.appium.java_client.AppiumFluentWait;
import io.appium.java_client.HasBrowserCheck;
import io.appium.java_client.NoSuchContextException;
import io.appium.java_client.Setting;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;

import java.time.Duration;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

@SuppressWarnings("unused")
class SettingsAndContextSnippets {
    void readAndSetSettings(AndroidDriver driver) {
        // --8<-- [start:settings]
        Map<String, Object> current = driver.getSettings();

        driver.setSetting(Setting.ALLOW_INVISIBLE_ELEMENTS, true); // an enum constant
        driver.setSetting("shouldUseCompactResponses", false);     // a name
        driver.ignoreUnimportantViews(true);                       // a convenience method
        // --8<-- [end:settings]
    }

    void severalSettings(AndroidDriver driver) {
        // --8<-- [start:several-settings]
        var settings = new EnumMap<Setting, Object>(Setting.class);
        settings.put(Setting.WAIT_FOR_IDLE_TIMEOUT, 0);
        settings.put(Setting.ALLOW_INVISIBLE_ELEMENTS, true);
        driver.setSettings(settings); // one request

        Map<String, Object> byName = new LinkedHashMap<>();
        byName.put("someCustomSetting", "value"); // a setting that has no constant
        byName.put(Setting.TRACK_SCROLL_EVENTS.toString(), false);
        driver.setSettings(byName);
        // --8<-- [end:several-settings]
    }

    void iosSettings(IOSDriver driver) {
        // --8<-- [start:ios-settings]
        driver.setSetting(Setting.SCREENSHOT_QUALITY, 1);
        driver.setKeyboardAutocorrection(false);
        // --8<-- [end:ios-settings]
    }

    void switchToWebView(AndroidDriver driver) {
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

    void contextInfo(AndroidDriver driver) {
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
