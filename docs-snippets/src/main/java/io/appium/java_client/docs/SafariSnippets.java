package io.appium.java_client.docs;

import io.appium.java_client.drivers.safari.SafariDriver;
import io.appium.java_client.drivers.safari.options.SafariOptions;
import io.appium.java_client.drivers.safari.options.WebrtcData;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Map;

@SuppressWarnings("unused")
class SafariSnippets {
    void macSession() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new SafariOptions();
        options.setPlatformName("mac");
        var driver = new SafariDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.get("https://appium.io");
            System.out.println(driver.getTitle());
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
                .build();
        service.start();
        try {
            var options = new SafariOptions();
            options.setPlatformName("mac");
            var driver = new SafariDriver(service, options);
            try {
                driver.get("https://appium.io");
            } finally {
                driver.quit();
            }
        } finally {
            service.stop();
        }
        // --8<-- [end:service]
    }

    void iosSimulator() throws MalformedURLException {
        // --8<-- [start:ios-simulator]
        var options = new SafariOptions()
                .safariUseSimulator()
                .setSafariDeviceName("iPhone 17")
                .setSafariPlatformVersion("26");
        var driver = new SafariDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        // --8<-- [end:ios-simulator]
        driver.quit();
    }

    void iosDevice() {
        // --8<-- [start:ios-device]
        var options = new SafariOptions()
                .setSafariDeviceUdid("00008030-001234567890802E")
                .setSafariDeviceType("iPhone");
        // --8<-- [end:ios-device]
    }

    void webrtc() {
        // --8<-- [start:webrtc]
        var options = new SafariOptions()
                .setWebkitWebrtc(new WebrtcData()
                        .withDisableInsecureMediaCapture(true)
                        .withDisableIceCandidateFiltering(true))
                .setAcceptInsecureCerts(true)
                .safariAutomaticInspection();
        // --8<-- [end:webrtc]
    }

    void untypedCapabilities() {
        // --8<-- [start:untyped]
        var options = new SafariOptions()
                .safariUseSimulator()
                .setSafariDeviceName("iPhone 17");
        options.setCapability("appium:permissions", Map.of("location", "yes"));
        options.setCapability("webkit:alwaysAllowAutoplay", true);
        // --8<-- [end:untyped]
    }

    void tasks(SafariDriver driver) {
        // --8<-- [start:tasks]
        driver.get("https://appium.io");
        WebElement heading = driver.findElement(By.cssSelector("h1"));
        System.out.println(heading.getText());

        driver.manage().addCookie(new Cookie("session", "42"));
        Object userAgent = driver.executeScript("return navigator.userAgent");
        String screenshot = driver.getScreenshotAs(OutputType.BASE64);
        // --8<-- [end:tasks]
    }
}
