package io.appium.java_client.docs;

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import org.openqa.selenium.By;

import java.net.MalformedURLException;
import java.net.URL;

@SuppressWarnings("unused")
class FirstSessionSnippets {
    void androidSession() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .setApp("/path/to/app.apk");
        var driver = new UiAutomator2Driver(new URL("http://127.0.0.1:4723"), options);
        try {
            driver.findElement(By.id("com.example:id/login")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:session]
    }
}
