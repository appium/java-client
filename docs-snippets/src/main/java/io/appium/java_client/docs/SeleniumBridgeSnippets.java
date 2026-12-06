package io.appium.java_client.docs;

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.selenium.SeleniumBridge;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.log.LogEntry;
import org.openqa.selenium.bidi.module.LogInspector;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static io.appium.java_client.contexts.HasBrowserCheck.NATIVE_CONTEXT;

@SuppressWarnings("unused")
class SeleniumBridgeSnippets {
    void remoteWebDriver(URL serverUrl, UiAutomator2Options options) {
        // --8<-- [start:remote-web-driver]
        var driver = new UiAutomator2Driver(serverUrl, options);
        RemoteWebDriver selenium = SeleniumBridge.asRemoteWebDriver(driver);
        WebDriver augmented = new Augmenter().augment(selenium);
        // --8<-- [end:remote-web-driver]
    }

    void bidiLogs(URL serverUrl, UiAutomator2Options options) {
        // --8<-- [start:bidi-logs]
        var driver = new UiAutomator2Driver(serverUrl, options.enableBiDi());
        var selenium = SeleniumBridge.asRemoteWebDriver(driver);
        var logs = new CopyOnWriteArrayList<LogEntry>();
        try (var logInspector = new LogInspector(selenium)) {
            logInspector.onLog(logs::add);
            driver.getPageSource();
        } finally {
            selenium.closeBiDi();
        }
        // --8<-- [end:bidi-logs]
    }

    void bidiNativeLogs(URL serverUrl, XCUITestOptions options) {
        // --8<-- [start:bidi-native-logs]
        var driver = new XCUITestDriver(serverUrl, options.enableBiDi());
        var selenium = SeleniumBridge.asRemoteWebDriver(driver);
        // Only the logs of the native context
        try (var logInspector = new LogInspector(NATIVE_CONTEXT, selenium)) {
            logInspector.onGenericLog(entry -> System.out.println(entry.getText()));
            // ...
        } finally {
            selenium.closeBiDi();
        }
        // --8<-- [end:bidi-native-logs]
    }

    void deviceLog(URL serverUrl, UiAutomator2Options options) {
        // --8<-- [start:device-log]
        var driver = new UiAutomator2Driver(serverUrl, options.enableBiDi());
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
        // --8<-- [end:device-log]
    }

    void wrappedDriver(UiAutomator2Driver driver) {
        // --8<-- [start:wrapped]
        var selenium = SeleniumBridge.asRemoteWebDriver(driver);
        // The same instance for the same driver while the BiDi connection is open
        boolean same = selenium == SeleniumBridge.asRemoteWebDriver(driver);
        WebDriver appium = selenium.getWrappedDriver();
        // --8<-- [end:wrapped]
    }
}
