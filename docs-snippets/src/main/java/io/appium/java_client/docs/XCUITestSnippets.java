package io.appium.java_client.docs;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.Location;
import io.appium.java_client.appmanagement.ApplicationState;
import io.appium.java_client.ios.IOSBatteryInfo;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.IOSStartScreenRecordingOptions;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.ios.options.simulator.Permissions;
import io.appium.java_client.ios.options.wda.XcodeCertificate;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.appium.java_client.remote.AppiumWebElement;
import io.appium.java_client.remote.MobileBrowserType;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.appium.java_client.service.local.flags.XCUITestServerFlag;
import io.appium.java_client.support.PageFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.logging.LogEntry;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings("unused")
class XCUITestSnippets {
    void remoteSession() throws MalformedURLException {
        // --8<-- [start:session]
        var options = new XCUITestOptions()
                .setPlatformVersion("26.0")
                .setDeviceName("iPhone 17")
                .setApp("/path/to/MyApp.app")
                .setWdaLaunchTimeout(Duration.ofMinutes(3));
        var driver = new IOSDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.findElement(AppiumBy.accessibilityId("Login")).click();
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
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withTimeout(Duration.ofMinutes(3))
                .build();
        service.start();
        try {
            var options = new XCUITestOptions()
                    .setDeviceName("iPhone 17")
                    .setApp("/path/to/MyApp.app");
            var driver = new IOSDriver(service, options);
            try {
                driver.findElement(AppiumBy.accessibilityId("Login")).click();
            } finally {
                driver.quit();
            }
        } finally {
            service.stop();
        }
        // --8<-- [end:service]
    }

    void realDevice() {
        // --8<-- [start:real-device]
        var options = new XCUITestOptions()
                .setUdid("00008030-001234567890802E")
                .setBundleId("com.example.myapp")
                .setXcodeCertificate(new XcodeCertificate("ABCDE12345", "iPhone Developer"))
                .setUpdatedWdaBundleId("com.example.WebDriverAgentRunner")
                .setWdaLaunchTimeout(Duration.ofMinutes(4));
        // --8<-- [end:real-device]
    }

    void tvOs() throws MalformedURLException {
        // --8<-- [start:tvos]
        var options = new XCUITestOptions()
                .setDeviceName("Apple TV 4K (3rd generation)")
                .setPlatformVersion("26.0");
        options.setPlatformName("tvOS");
        var driver = new IOSDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        // --8<-- [end:tvos]
        driver.quit();
    }

    void safariOnIos() throws MalformedURLException {
        // --8<-- [start:safari]
        var options = new XCUITestOptions()
                .setDeviceName("iPhone 17")
                .withBrowserName(MobileBrowserType.SAFARI);
        var driver = new IOSDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.get("https://appium.io");
            driver.findElement(By.cssSelector("a[href*='docs']")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:safari]
    }

    void locators(IOSDriver driver) {
        // --8<-- [start:locators]
        driver.findElement(AppiumBy.accessibilityId("Login"));
        driver.findElement(AppiumBy.className("XCUIElementTypeButton"));
        driver.findElement(AppiumBy.iOSNsPredicateString("label == 'Login' AND visible == 1"));
        driver.findElement(AppiumBy.iOSClassChain("**/XCUIElementTypeCell[`label BEGINSWITH 'Item'`][2]"));
        List<WebElement> buttons = driver.findElements(By.xpath("//XCUIElementTypeButton"));
        // --8<-- [end:locators]
    }

    // --8<-- [start:page-object]
    static class LoginPage {
        @iOSXCUITFindBy(accessibility = "Username")
        WebElement username;

        @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeSecureTextField'")
        WebElement password;

        @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeButton[`label == 'Login'`]")
        WebElement login;
    }

    void pageObject(IOSDriver driver) {
        var page = new LoginPage();
        PageFactory.initElements(new AppiumFieldDecorator(driver), page);
        page.username.sendKeys("alice");
        page.password.sendKeys("secret");
        page.login.click();
    }
    // --8<-- [end:page-object]

    void apps(IOSDriver driver) {
        // --8<-- [start:apps]
        var bundleId = "com.apple.Preferences";
        driver.activateApp(bundleId);
        if (driver.queryAppState(bundleId) == ApplicationState.RUNNING_IN_FOREGROUND) {
            driver.runAppInBackground(Duration.ofSeconds(3));
        }
        driver.terminateApp(bundleId);

        driver.installApp("/path/to/MyApp.app");
        boolean installed = driver.isAppInstalled("com.example.myapp");
        driver.removeApp("com.example.myapp");
        // --8<-- [end:apps]
    }

    void alerts(IOSDriver driver) {
        // --8<-- [start:alerts]
        var alert = driver.switchTo().alert();
        System.out.println(alert.getText());
        alert.accept();

        // Press a particular button of the alert
        driver.executeScript("mobile: alert", Map.of("action", "accept", "buttonLabel", "Allow Once"));
        // --8<-- [end:alerts]
    }

    void gestures(IOSDriver driver) {
        // --8<-- [start:gestures]
        var list = (AppiumWebElement) driver.findElement(AppiumBy.accessibilityId("Items"));
        driver.executeScript("mobile: swipe", Map.of("elementId", list.getId(), "direction", "up"));
        driver.executeScript("mobile: scroll", Map.of("elementId", list.getId(), "direction", "down"));
        driver.executeScript("mobile: scrollToElement", Map.of(
                "elementId", ((AppiumWebElement) driver.findElement(AppiumBy.accessibilityId("Item 42"))).getId()));
        driver.executeScript("mobile: pressButton", Map.of("name", "home"));
        driver.executeScript("mobile: deepLink", Map.of("url", "myapp://settings", "bundleId", "com.example.myapp"));
        // --8<-- [end:gestures]
    }

    void device(IOSDriver driver) {
        // --8<-- [start:device]
        driver.rotate(ScreenOrientation.LANDSCAPE);
        driver.setLocation(new Location(52.5200, 13.4050));
        driver.lockDevice(Duration.ofSeconds(5));
        driver.setClipboardText("hello");
        driver.hideKeyboard();
        System.out.println(driver.getDeviceTime());

        // Simulator only
        driver.shake();
        driver.toggleTouchIDEnrollment(true);
        driver.performTouchID(true);
        driver.executeScript("mobile: setPermission", Map.of(
                "bundleId", "com.example.myapp",
                "access", Map.of("location", "yes")));
        // --8<-- [end:device]
    }

    void clipboard(IOSDriver driver) throws Exception {
        // --8<-- [start:clipboard]
        driver.setClipboardText("hello");
        driver.setClipboardUrl(URI.create("https://appium.io").toURL());
        String text = driver.getClipboardText();
        // --8<-- [end:clipboard]
    }

    void battery(IOSDriver driver) {
        // --8<-- [start:battery]
        IOSBatteryInfo info = driver.getBatteryInfo();
        System.out.println(info.getLevel() + " " + info.getState());
        // --8<-- [end:battery]
    }

    void files(IOSDriver driver) throws Exception {
        // --8<-- [start:files]
        var remote = "@com.example.myapp:documents/report.txt";
        driver.pushFile(remote, new File("report.txt"));
        byte[] content = driver.pullFile(remote);
        // --8<-- [end:files]
    }

    void recording(IOSDriver driver) {
        // --8<-- [start:recording]
        driver.startRecordingScreen(IOSStartScreenRecordingOptions.startScreenRecordingOptions()
                .withTimeLimit(Duration.ofMinutes(3)));
        // ... the test steps ...
        String base64Video = driver.stopRecordingScreen();
        // --8<-- [end:recording]
    }

    void logs(IOSDriver driver) {
        // --8<-- [start:logs]
        Set<String> types = driver.manage().logs().getAvailableLogTypes();
        for (LogEntry entry : driver.manage().logs().get("syslog")) {
            System.out.println(entry.getMessage());
        }
        // --8<-- [end:logs]
    }

    void permissionsCapability() {
        // --8<-- [start:permissions]
        var options = new XCUITestOptions()
                .setBundleId("com.example.myapp")
                .setPermissions(new Permissions()
                        .withAppPermissions("com.example.myapp", Map.of("photos", "yes", "location", "yes")));
        // --8<-- [end:permissions]
    }

    void settings(IOSDriver driver) {
        // --8<-- [start:settings]
        driver.setShouldUseCompactResponses(false)
                .setElementResponseAttributes("type,label,name")
                .setMjpegServerFramerate(20);
        driver.setSetting("snapshotMaxDepth", 30);
        System.out.println(driver.getSettings());
        // --8<-- [end:settings]
    }

    void serverFlag() {
        // --8<-- [start:server-flag]
        var service = new AppiumServiceBuilder()
                .withArgument(XCUITestServerFlag.WEBDRIVERAGENT_PORT, "8200")
                .build();
        // --8<-- [end:server-flag]
    }
}
