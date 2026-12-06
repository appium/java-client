package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import org.openqa.selenium.WebElement;

import java.net.URI;

@SuppressWarnings("unused")
class FirstSessionSnippets {
    void androidSession() throws Exception {
        // --8<-- [start:android]
        var options = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .setApp("/path/to/app.apk");
        var driver = new UiAutomator2Driver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            WebElement login = driver.findElement(AppiumBy.accessibilityId("login"));
            login.click();
            System.out.println(driver.getPageSource());
        } finally {
            driver.quit();
        }
        // --8<-- [end:android]
    }

    void iosSession() throws Exception {
        // --8<-- [start:ios]
        var options = new XCUITestOptions()
                .setDeviceName("iPhone 16")
                .setApp("/path/to/app.app");
        var driver = new XCUITestDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            WebElement login = driver.findElement(AppiumBy.accessibilityId("login"));
            login.click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:ios]
    }

    void localServer() {
        // --8<-- [start:local-server]
        var service = AppiumDriverLocalService.buildDefaultService();
        service.start();
        var options = new UiAutomator2Options().setApp("/path/to/app.apk");
        var driver = new UiAutomator2Driver(service, options);
        try {
            driver.findElement(AppiumBy.accessibilityId("login")).click();
        } finally {
            driver.quit();
            service.stop();
        }
        // --8<-- [end:local-server]
    }

    void genericDriver() throws Exception {
        // --8<-- [start:generic]
        var options = new BaseOptions<>()
                .setPlatformName("myplatform")
                .setAutomationName("mydriver")
                .amend("mycapability", "value");
        var driver = new AppiumDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.findElement(AppiumBy.className("myClass")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:generic]
    }
}
