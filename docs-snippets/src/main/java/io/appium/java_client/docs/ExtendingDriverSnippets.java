package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.docs.acme.AcmeDriver;
import io.appium.java_client.docs.acme.AcmeFindBy;
import io.appium.java_client.docs.acme.AcmeLocators;
import io.appium.java_client.docs.acme.AcmeOptions;
import io.appium.java_client.docs.acme.AcmeSetting;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.WebElement;

import java.net.URL;
import java.time.Duration;
import java.util.Map;

// The sample driver of "Writing a driver client" is in the acme package
@SuppressWarnings("unused")
class ExtendingDriverSnippets {
    // --8<-- [start:pageObject]
    static class LoginPage {
        @AcmeFindBy(label = "Sign in")
        WebElement signIn;
    }
    // --8<-- [end:pageObject]

    void pageObject(AcmeDriver driver) {
        // --8<-- [start:initPage]
        var page = new LoginPage();
        PageFactory.initElements(new AppiumFieldDecorator(driver), page);
        page.signIn.click();
        // --8<-- [end:initPage]
    }

    void withoutModule(URL serverUrl) {
        // --8<-- [start:withoutModule]
        var options = new BaseOptions<>()
                .setPlatformName("Acme")
                .setAutomationName("Acme")
                .amend("deviceIp", "192.168.0.20");
        var driver = new AppiumDriver(serverUrl, options);
        try {
            driver.executeScript("acme: pressKey", Map.of("key", "home"));
            driver.findElement(AppiumBy.of("-acme label", "Sign in")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:withoutModule]
    }

    void usage(URL serverUrl) {
        // --8<-- [start:usage]
        var options = new AcmeOptions()
                .setApp("/path/to/app")
                .setDeviceIp("192.168.0.20")
                .setNewCommandTimeout(Duration.ofMinutes(2));
        var driver = new AcmeDriver(serverUrl, options);
        try {
            driver.setSetting(AcmeSetting.POLL_INTERVAL, 250);
            driver.setVolume(7);
            driver.findElement(AcmeLocators.label("Sign in")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:usage]
    }
}
