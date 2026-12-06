package io.appium.java_client.docs;

import io.appium.java_client.drivers.chromium.ChromiumDriver;
import io.appium.java_client.drivers.chromium.options.ChromiumOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
class ChromiumSnippets {
    void session() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new ChromiumOptions()
                .setPlatformName("mac") // the OS of the host that runs the browser: mac, linux or windows
                .withBrowserName("chrome");
        options.setCapability("goog:chromeOptions", Map.of("args", List.of("--headless=new")));
        var driver = new ChromiumDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.get("https://appium.io");
            System.out.println(driver.getTitle());
        } finally {
            driver.quit();
        }
        // --8<-- [end:session]
    }

    void findElements(ChromiumDriver driver) {
        // --8<-- [start:find]
        var heading = driver.findElement(By.cssSelector("h1"));
        var byId = driver.findElement(By.id("main"));
        var links = driver.findElements(By.tagName("a"));
        var docs = driver.findElement(By.linkText("Documentation"));
        var section = driver.findElement(By.xpath("//section[@id='intro']"));
        // --8<-- [end:find]
    }

    void page(ChromiumDriver driver) {
        // --8<-- [start:page]
        driver.get("https://appium.io");
        driver.findElement(By.cssSelector("input[name='q']")).sendKeys("chromium");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        var title = driver.getTitle();
        var url = driver.getCurrentUrl();
        var text = (String) driver.executeScript("return document.body.innerText;");
        var screenshot = driver.getScreenshotAs(OutputType.BYTES);
        // --8<-- [end:page]
    }

    void chromedriverOptions() {
        // --8<-- [start:options]
        var options = new ChromiumOptions()
                .setPlatformName("linux")
                .withBrowserName("chrome")
                .setExecutable("/opt/chromedriver/chromedriver")
                .setChromeDriverPort(9516)
                .setAutodownloadEnabled(false)
                .setVerbose(true)
                .setLogPath("/tmp/chromedriver.log");
        options.setCapability("goog:chromeOptions", Map.of("binary", "/opt/chrome/chrome"));
        // --8<-- [end:options]
    }

    void edge() {
        // --8<-- [start:edge]
        var options = new ChromiumOptions()
                .setPlatformName("windows")
                .withBrowserName("MicrosoftEdge"); // case-sensitive
        options.setCapability("ms:edgeOptions", Map.of("args", List.of("--headless=new")));
        // --8<-- [end:edge]
    }

    void parallel() throws MalformedURLException {
        // --8<-- [start:parallel]
        var server = URI.create("http://127.0.0.1:4723").toURL();
        var first = new ChromiumDriver(server, new ChromiumOptions()
                .setPlatformName("mac")
                .setChromeDriverPort(9515));
        var second = new ChromiumDriver(server, new ChromiumOptions()
                .setPlatformName("mac")
                .setChromeDriverPort(9516));
        // --8<-- [end:parallel]
    }
}
