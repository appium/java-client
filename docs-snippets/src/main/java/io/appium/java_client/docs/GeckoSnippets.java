package io.appium.java_client.docs;

import io.appium.java_client.AppiumCommand;
import io.appium.java_client.drivers.gecko.GeckoDriver;
import io.appium.java_client.drivers.gecko.options.GeckoOptions;
import io.appium.java_client.drivers.gecko.options.Verbosity;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
class GeckoSnippets {
    void session() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new GeckoOptions()
                .setPlatformName("mac") // the OS of the host that runs Firefox: mac, linux or windows
                .withBrowserName("firefox")
                .setMozFirefoxOptions(Map.of("args", List.of("-headless")));
        var driver = new GeckoDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.get("https://appium.io");
            System.out.println(driver.getTitle());
        } finally {
            driver.quit();
        }
        // --8<-- [end:session]
    }

    void findElements(GeckoDriver driver) {
        // --8<-- [start:find]
        var heading = driver.findElement(By.cssSelector("h1"));
        var byId = driver.findElement(By.id("main"));
        var links = driver.findElements(By.tagName("a"));
        var docs = driver.findElement(By.linkText("Documentation"));
        var section = driver.findElement(By.xpath("//section[@id='intro']"));
        // --8<-- [end:find]
    }

    void page(GeckoDriver driver) {
        // --8<-- [start:page]
        driver.get("https://appium.io");
        driver.findElement(By.cssSelector("input[name='q']")).sendKeys("gecko");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        var title = driver.getTitle();
        var url = driver.getCurrentUrl();
        var text = (String) driver.executeScript("return document.body.innerText;");
        var screenshot = driver.getScreenshotAs(OutputType.BYTES);
        // --8<-- [end:page]
    }

    void firefoxOptions() {
        // --8<-- [start:options]
        var options = new GeckoOptions()
                .setPlatformName("linux")
                .withBrowserName("firefox")
                .setVerbosity(Verbosity.DEBUG)
                .setSystemPort(5201)
                .setMozFirefoxOptions(Map.of(
                        "binary", "/opt/firefox/firefox",
                        "args", List.of("-headless"),
                        "prefs", Map.of("intl.accept_languages", "de")));
        // --8<-- [end:options]
    }

    void android() {
        // --8<-- [start:android]
        var options = new GeckoOptions()
                .setPlatformName("mac") // still the host OS, not Android
                .withBrowserName("firefox")
                .setMozFirefoxOptions(Map.of(
                        "androidPackage", "org.mozilla.firefox",
                        "androidDeviceSerial", "emulator-5554"));
        // --8<-- [end:android]
    }

    void existingBrowser() {
        // --8<-- [start:existing]
        var options = new GeckoOptions()
                .setPlatformName("mac")
                .withBrowserName("firefox")
                .setNoReset(true) // connect to a running Firefox that was started with -marionette
                .setMarionettePort(2828);
        // --8<-- [end:existing]
    }

    void serverEndpoints(GeckoDriver driver) {
        // --8<-- [start:endpoints]
        driver.addCommands(Map.of(
                "mozGetContext", AppiumCommand.getC("/session/:sessionId/moz/context"),
                "mozSetContext", AppiumCommand.postC("/session/:sessionId/moz/context"),
                "mozInstallAddon", AppiumCommand.postC("/session/:sessionId/moz/addon/install")));

        var context = driver.execute("mozGetContext").getValue();
        driver.execute("mozSetContext", Map.of("context", "chrome"));
        var addonId = driver.execute("mozInstallAddon", Map.of("path", "/path/to/addon.xpi", "temporary", true))
                .getValue();
        // --8<-- [end:endpoints]
    }
}
