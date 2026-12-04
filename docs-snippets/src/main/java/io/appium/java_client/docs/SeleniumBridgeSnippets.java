package io.appium.java_client.docs;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.selenium.SeleniumBridge;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.LogInspector;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;

class SeleniumBridgeSnippets {
    static void remoteWebDriver(URL serverUrl, UiAutomator2Options options) {
        // --8<-- [start:remote-web-driver]
        var driver = new AndroidDriver(serverUrl, options);
        RemoteWebDriver selenium = SeleniumBridge.asRemoteWebDriver(driver);
        WebDriver augmented = new Augmenter().augment(selenium);
        // --8<-- [end:remote-web-driver]
    }

    static void bidiLogs(URL serverUrl, UiAutomator2Options options) {
        // --8<-- [start:bidi-logs]
        var driver = new AndroidDriver(serverUrl, options.enableBiDi());
        var selenium = SeleniumBridge.asRemoteWebDriver(driver);
        try (var logInspector = new LogInspector(selenium)) {
            logInspector.onGenericLog(entry -> System.out.println(entry.getText()));
            driver.getPageSource();
        } finally {
            selenium.closeBiDi();
        }
        // --8<-- [end:bidi-logs]
    }

    static void migrateFromLogsBroadcast(URL serverUrl, UiAutomator2Options options) {
        // --8<-- [start:syslog-listener]
        var driver = new AndroidDriver(serverUrl, options.enableBiDi());
        var selenium = SeleniumBridge.asRemoteWebDriver(driver);
        try (var logInspector = new LogInspector(selenium)) {
            logInspector.onGenericLog(entry -> {
                if ("syslog".equals(entry.getType())) {
                    System.out.println(entry.getText());
                }
            });
            // ...
        } finally {
            selenium.closeBiDi();
        }
        // --8<-- [end:syslog-listener]
    }
}
