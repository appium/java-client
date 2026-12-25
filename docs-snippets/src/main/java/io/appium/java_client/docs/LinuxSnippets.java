package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.drivers.linux.LinuxDriver;
import io.appium.java_client.drivers.linux.LinuxLocators;
import io.appium.java_client.drivers.linux.LinuxSetting;
import io.appium.java_client.drivers.linux.appmanagement.AppTarget;
import io.appium.java_client.drivers.linux.appmanagement.ApplicationState;
import io.appium.java_client.drivers.linux.input.ScrollOptions;
import io.appium.java_client.drivers.linux.options.LinuxOptions;
import io.appium.java_client.drivers.linux.pagefactory.LinuxFindBy;
import io.appium.java_client.drivers.linux.screenstream.ScreenStreamOptions;
import io.appium.java_client.drivers.linux.screenstream.StreamKind;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
class LinuxSnippets {
    void remoteSession() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new LinuxOptions()
                .setAppPath("gnome-calculator")
                .setLaunchTimeout(Duration.ofSeconds(30));
        var driver = new LinuxDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.findElement(AppiumBy.accessibilityId("calc_7_button")).click();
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
            var driver = new LinuxDriver(service, new LinuxOptions().setAppPath("gnome-text-editor"));
            try {
                System.out.println(driver.getPageSource());
            } finally {
                driver.quit();
            }
        } finally {
            service.stop();
        }
        // --8<-- [end:service]
    }

    void attach() {
        // --8<-- [start:attach]
        // Attach to a running process
        var process = new LinuxOptions().setProcessId(1234);
        // Electron apps expose their accessibility tree only with this argument
        var electron = new LinuxOptions()
                .setAppPath("/opt/app/app")
                .setArguments(List.of("--force-renderer-accessibility"))
                .setEnvironment(Map.of("LANG", "en_US.UTF-8"));
        // --8<-- [end:attach]
    }

    void locators(LinuxDriver driver) {
        // --8<-- [start:locators]
        driver.findElement(AppiumBy.accessibilityId("calc_7_button"));
        driver.findElement(AppiumBy.name("7"));
        driver.findElement(AppiumBy.className("button"));
        driver.findElement(LinuxLocators.linuxPredicateString("role == 'button' AND name BEGINSWITH 'Sub'"));
        driver.findElement(LinuxLocators.linuxClassChain("**/frame/panel[`name == \"Main\"`]/button[2]"));
        driver.findElement(AppiumBy.xpath("//button[@name='7']"));
        // --8<-- [end:locators]
    }

    // --8<-- [start:page-object]
    static class CalculatorPage {
        @LinuxFindBy(accessibility = "calc_7_button")
        WebElement seven;

        @LinuxFindBy(linuxPredicate = "role == 'button' AND name == '='")
        WebElement equals;
    }

    void pageObject(LinuxDriver driver) {
        var page = new CalculatorPage();
        PageFactory.initElements(new AppiumFieldDecorator(driver), page);
        page.seven.click();
        page.equals.click();
    }
    // --8<-- [end:page-object]

    void applications(LinuxDriver driver) {
        // --8<-- [start:applications]
        var editor = AppTarget.path("gnome-text-editor");
        List<String> windows = driver.launchApp(editor);
        driver.switchTo().window(windows.get(0));
        boolean isFocused = driver.queryAppState(editor).getState() == ApplicationState.RUNNING_IN_FOREGROUND;
        driver.activateApp(editor);
        driver.terminateApp(editor);
        // --8<-- [end:applications]
    }

    void input(LinuxDriver driver) {
        // --8<-- [start:input]
        var list = (AppiumWebElement) driver.findElement(AppiumBy.className("list"));
        driver.scroll(new ScrollOptions()
                .setElement(list)
                .setDelta(0, 200)
                .setDuration(Duration.ofMillis(300)));
        driver.setClipboardText("Hello");
        String text = driver.getClipboardText();
        // --8<-- [end:input]
    }

    void screenshots(LinuxDriver driver) {
        // --8<-- [start:screenshots]
        for (var display : driver.listDisplays()) {
            File picture = driver.takeDisplayScreenshot(display.getId()).getScreenshot(OutputType.FILE);
        }
        File window = driver.takeWindowScreenshot(OutputType.FILE);
        // --8<-- [end:screenshots]
    }

    void screenStream(LinuxDriver driver) {
        // --8<-- [start:stream]
        if (driver.getScreenStreamCapabilities().getKinds().contains(StreamKind.VIDEO)) {
            var stream = driver.startScreenStream(new ScreenStreamOptions()
                    .setKind(StreamKind.VIDEO)
                    .setScale(50));
            driver.stopScreenStream(stream.getStreamId());
        }
        // --8<-- [end:stream]
    }

    void webview() throws MalformedURLException {
        // --8<-- [start:webview]
        var options = new LinuxOptions()
                .setAppPath("/opt/app/app")
                .setArguments(List.of("--force-renderer-accessibility"))
                .enableWebview();
        var driver = new LinuxDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.getContextDetails(Duration.ofSeconds(10));
            for (var context : driver.getContextHandles()) {
                if (context.startsWith("WEBVIEW")) {
                    driver.context(context);
                }
            }
        } finally {
            driver.quit();
        }
        // --8<-- [end:webview]
    }

    void settings(LinuxDriver driver) {
        // --8<-- [start:settings]
        driver.setSetting(LinuxSetting.ELEMENTS_CACHE_OVERFLOW_POLICY, "truncate");
        // --8<-- [end:settings]
    }
}
