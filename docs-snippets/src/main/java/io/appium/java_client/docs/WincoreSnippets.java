package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.appium.java_client.support.AbstractFindByBuilder;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.PageFactory;
import io.appium.java_client.support.PageFactoryFinder;
import io.appium.java_client.wincore.WincoreDriver;
import io.appium.java_client.wincore.WincoreStartScreenRecordingOptions;
import io.appium.java_client.wincore.options.WincoreOptions;
import io.appium.java_client.windows.WindowsDriver;
import io.appium.java_client.windows.options.PowerShellData;
import io.appium.java_client.windows.options.WindowsOptions;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
class WincoreSnippets {
    void remoteSession() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new WincoreOptions()
                .setApp("Microsoft.WindowsCalculator_8wekyb3d8bbwe!App")
                .setWaitForAppLaunch(Duration.ofSeconds(10));
        var driver = new WincoreDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.findElement(AppiumBy.accessibilityId("num5Button")).click();
            driver.findElement(AppiumBy.accessibilityId("plusButton")).click();
            driver.findElement(AppiumBy.accessibilityId("num3Button")).click();
            driver.findElement(AppiumBy.accessibilityId("equalButton")).click();
            System.out.println(driver.findElement(AppiumBy.accessibilityId("CalculatorResults")).getText());
        } finally {
            driver.quit();
        }
        // --8<-- [end:session]
    }

    @SuppressWarnings("deprecation")
    void legacySession() throws MalformedURLException {
        // --8<-- [start:legacy]
        // Deprecated: WindowsDriver and WindowsOptions need appium-windows-driver and Appium 3
        var options = new WindowsOptions()
                .setApp("Microsoft.WindowsCalculator_8wekyb3d8bbwe!App")
                .setWaitForAppLaunch(Duration.ofSeconds(5));
        var driver = new WindowsDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.findElement(AppiumBy.accessibilityId("num5Button")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:legacy]
    }

    void localService() {
        // --8<-- [start:service]
        var service = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withTimeout(Duration.ofMinutes(2))
                .build();
        service.start();
        try {
            var options = new WincoreOptions().setApp("C:\\Windows\\System32\\notepad.exe");
            var driver = new WincoreDriver(service, options);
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
        // Attach to a running window by its handle
        var window = new WincoreOptions().setAppTopLevelWindow("0x001A0B2C");
        // Automate the whole desktop
        var desktop = new WincoreOptions().setApp("Root");
        // --8<-- [end:attach]
    }

    void inputOptions() {
        // --8<-- [start:input]
        var options = new WincoreOptions()
                .setApp("C:\\Windows\\System32\\notepad.exe")
                .setAppArguments("C:\\Temp\\notes.txt")
                .setAppWorkingDir("C:\\Temp")
                .setSmoothPointerMove("ease-in-out")
                .setDelayBeforeClick(Duration.ofMillis(300))
                .setPrerun(new PowerShellData().withCommand("Remove-Item C:\\Temp\\notes.txt -ErrorAction Ignore"));
        // --8<-- [end:input]
    }

    void locators(WincoreDriver driver) {
        // --8<-- [start:locators]
        driver.findElement(AppiumBy.accessibilityId("SubmitButton"));
        driver.findElement(AppiumBy.name("OK"));
        driver.findElement(AppiumBy.className("TextBlock"));
        driver.findElement(By.tagName("Button"));
        driver.findElement(By.cssSelector("Button[name='OK']"));
        driver.findElement(By.xpath("//Button[@Name='OK']"));
        // --8<-- [end:locators]
    }

    // --8<-- [start:page-object]
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE})
    @PageFactoryFinder(AutomationIdBuilder.class)
    @interface AutomationId {
        String value();
    }

    static class AutomationIdBuilder extends AbstractFindByBuilder<AutomationId> {
        @Override
        public By buildIt(AutomationId annotation, @Nullable Field field) {
            return AppiumBy.accessibilityId(annotation.value());
        }
    }

    static class CalculatorPage {
        @AutomationId("num5Button")
        WebElement five;

        @FindBy(xpath = "//Button[@Name='Plus']")
        WebElement plus;
    }

    void pageObject(WincoreDriver driver) {
        var page = new CalculatorPage();
        PageFactory.initElements(new AppiumFieldDecorator(driver), page);
        page.five.click();
        page.plus.click();
    }
    // --8<-- [end:page-object]

    void clickAndKeys(WincoreDriver driver) {
        // --8<-- [start:input-commands]
        var button = (AppiumWebElement) driver.findElement(AppiumBy.accessibilityId("SubmitButton"));
        driver.executeScript("windows: click", Map.of("elementId", button.getId(), "button", "right"));
        driver.executeScript("windows: hover", Map.of("endElementId", button.getId(), "durationMs", 300));
        driver.executeScript("windows: scroll", Map.of("elementId", button.getId(), "deltaY", -3));
        // Ctrl+A, then type a text
        driver.executeScript("windows: keys", Map.of("actions", List.of(
                Map.of("virtualKeyCode", 0x11, "down", true),
                Map.of("virtualKeyCode", 0x41),
                Map.of("virtualKeyCode", 0x11, "down", false),
                Map.of("text", "Hello"))));
        // --8<-- [end:input-commands]
    }

    void patterns(WincoreDriver driver) {
        // --8<-- [start:patterns]
        var field = driver.findElement(AppiumBy.accessibilityId("NameField"));
        driver.executeScript("windows: setValue", field, "Alice");
        Object value = driver.executeScript("windows: getValue", field);
        driver.executeScript("windows: setFocus", field);
        driver.executeScript("windows: invoke", driver.findElement(AppiumBy.name("OK")));
        // --8<-- [end:patterns]
    }

    void windows(WincoreDriver driver) {
        // --8<-- [start:windows]
        driver.executeScript("windows: switchToWindowByTitle", Map.of("title", "Notepad"));
        Object all = driver.executeScript("windows: getWindows");
        driver.launchApp();
        driver.closeApp();
        driver.switchTo().window("root");
        // --8<-- [end:windows]
    }

    void powerShell(WincoreDriver driver) {
        // --8<-- [start:powershell]
        var output = driver.executeScript("powerShell", "Get-Process notepad -ErrorAction SilentlyContinue");
        // --8<-- [end:powershell]
    }

    void files(WincoreDriver driver) throws Exception {
        // --8<-- [start:files]
        driver.pushFile("C:\\Temp\\notes.txt", new File("notes.txt"));
        byte[] content = driver.pullFile("C:\\Temp\\notes.txt");
        // --8<-- [end:files]
    }

    void allowFiles() {
        // --8<-- [start:insecure]
        var service = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "wincore:modify_fs")
                .build();
        // --8<-- [end:insecure]
    }

    void recording(WincoreDriver driver) {
        // --8<-- [start:recording]
        driver.startRecordingScreen(WincoreStartScreenRecordingOptions.startScreenRecordingOptions()
                .withFps(15)
                .enableCursorCapture()
                .withTimeLimit(Duration.ofMinutes(2)));
        // ... the test steps ...
        String base64Video = driver.stopRecordingScreen();
        // --8<-- [end:recording]
    }

    void webview() throws MalformedURLException {
        // --8<-- [start:webview]
        var options = new WincoreOptions()
                .setApp("C:\\Path\\To\\YourApp.exe")
                .setWebviewEnabled(true);
        var driver = new WincoreDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            for (var context : driver.getContextHandles()) {
                if (context.startsWith("WEBVIEW")) {
                    driver.context(context);
                }
            }
            System.out.println(driver.getTitle());
        } finally {
            driver.quit();
        }
        // --8<-- [end:webview]
    }
}
