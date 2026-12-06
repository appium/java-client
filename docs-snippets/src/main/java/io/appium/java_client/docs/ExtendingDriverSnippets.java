package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.docs.acme.AcmeDriver;
import io.appium.java_client.docs.acme.AcmeFindBy;
import io.appium.java_client.docs.acme.AcmeLocators;
import io.appium.java_client.docs.acme.AcmeOptions;
import io.appium.java_client.http.HttpMethod;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.service.local.flags.ServerArgument;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.net.URL;
import java.time.Duration;
import java.util.Map;

// The sample driver of "Writing a Driver Client" is in the acme package
@SuppressWarnings("unused")
class ExtendingDriverSnippets {
    // --8<-- [start:pageObject]
    static class LoginPage {
        @AcmeFindBy(label = "Sign in")
        WebElement signIn;

        @FindBy(id = "user")
        WebElement user;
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
            driver.addCommand(HttpMethod.GET, "/session/:sessionId/acme/volume", "acmeGetVolume");
            Object volume = driver.execute("acmeGetVolume").getValue();
            // An anonymous subclass reaches the protected constructor of AppiumBy
            By label = new AppiumBy("-acme label", "Sign in", "label") { };
            driver.findElement(label).click();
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
            driver.setPollInterval(Duration.ofMillis(250));
            driver.setVolume(7);
            driver.findElement(AcmeLocators.label("Sign in")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:usage]
    }

    // --8<-- [start:serverArgument]
    enum AcmeServerFlag implements ServerArgument {
        POLL_INTERVAL("--driver-acme-poll-interval");

        private final String argument;

        AcmeServerFlag(String argument) {
            this.argument = argument;
        }

        @Override
        public String getArgument() {
            return argument;
        }
    }
    // --8<-- [end:serverArgument]
}
