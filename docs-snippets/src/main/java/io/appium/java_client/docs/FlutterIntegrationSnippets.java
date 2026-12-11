package io.appium.java_client.docs;

import io.appium.java_client.drivers.flutterintegration.FlutterBy;
import io.appium.java_client.drivers.flutterintegration.FlutterDriverOptions;
import io.appium.java_client.drivers.flutterintegration.FlutterIntegrationDriver;
import io.appium.java_client.drivers.flutterintegration.commands.DoubleClickParameter;
import io.appium.java_client.drivers.flutterintegration.commands.DragAndDropParameter;
import io.appium.java_client.drivers.flutterintegration.commands.LongPressParameter;
import io.appium.java_client.drivers.flutterintegration.commands.ScrollParameter;
import io.appium.java_client.drivers.flutterintegration.commands.WaitParameter;
import io.appium.java_client.drivers.mac2.Mac2Driver;
import io.appium.java_client.drivers.mac2.options.Mac2Options;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

@SuppressWarnings("unused")
class FlutterIntegrationSnippets {
    void androidSession() throws MalformedURLException {
        // --8<-- [start:android-session]
        var options = new FlutterDriverOptions()
                .setFlutterElementWaitTimeout(Duration.ofSeconds(10))
                .merge(new UiAutomator2Options()
                        .setApp("/path/to/app-debug.apk")
                        .setAutoGrantPermissions(true));
        var driver = new FlutterIntegrationDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.findElement(FlutterBy.flutterText("Login")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:android-session]
    }

    void iosSession() throws MalformedURLException {
        // --8<-- [start:ios-session]
        var options = new FlutterDriverOptions()
                .merge(new XCUITestOptions()
                        .setApp("/path/to/Runner.app")
                        .setDeviceName("iPhone 15")
                        .setPlatformVersion("17.5"));
        var driver = new FlutterIntegrationDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            driver.findElement(FlutterBy.flutterText("Login")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:ios-session]
    }

    FlutterIntegrationDriver macSession(URL server) {
        // --8<-- [start:mac-session]
        var options = new FlutterDriverOptions()
                .merge(new Mac2Options().setBundleId("com.example.myFlutterApp"));
        return new FlutterIntegrationDriver(server, options);
        // --8<-- [end:mac-session]
    }

    void localService(FlutterDriverOptions options) {
        // --8<-- [start:local-service]
        var builder = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingPort(4723)
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "*:adb_shell");
        // the driver starts the server on the first command and stops it on quit()
        var driver = new FlutterIntegrationDriver(builder, options);
        try {
            driver.findElement(FlutterBy.flutterText("Login")).click();
        } finally {
            driver.quit();
        }
        // --8<-- [end:local-service]
    }

    void locators(FlutterIntegrationDriver driver) {
        // --8<-- [start:locators]
        WebElement byText = driver.findElement(FlutterBy.flutterText("Login"));
        WebElement byPartialText = driver.findElement(FlutterBy.flutterTextContaining("Success"));
        WebElement byKey = driver.findElement(FlutterBy.flutterKey("message_field"));
        WebElement byType = driver.findElement(FlutterBy.flutterType("ElevatedButton"));
        WebElement byLabel = driver.findElement(FlutterBy.flutterSemanticsLabel("Submit"));
        // --8<-- [end:locators]
    }

    void hierarchy(FlutterIntegrationDriver driver) {
        // --8<-- [start:hierarchy]
        WebElement title = driver.findElement(FlutterBy.flutterDescendant(
                FlutterBy.flutterKey("settings_card"),
                FlutterBy.flutterText("Title")));
        WebElement card = driver.findElement(FlutterBy.flutterAncestor(
                FlutterBy.flutterText("Title"),
                FlutterBy.flutterType("Card")));
        // --8<-- [end:hierarchy]
    }

    void gestures(FlutterIntegrationDriver driver) {
        // --8<-- [start:gestures]
        WebElement button = driver.findElement(FlutterBy.flutterKey("double_tap_button"));
        driver.performDoubleClick(new DoubleClickParameter().setElement(button).setOffset(new Point(10, 2)));
        driver.performLongPress(new LongPressParameter().setElement(button));
        driver.performDragAndDrop(new DragAndDropParameter(
                driver.findElement(FlutterBy.flutterKey("drag_me")),
                driver.findElement(FlutterBy.flutterKey("drop_zone"))));
        // --8<-- [end:gestures]
    }

    void scrolling(FlutterIntegrationDriver driver) {
        // --8<-- [start:scrolling]
        WebElement item = driver.scrollTillVisible(new ScrollParameter(
                FlutterBy.flutterText("Playwright"), ScrollParameter.ScrollDirection.DOWN)
                .setScrollView(FlutterBy.flutterType("Scrollable"))
                .setMaxScrolls(30));
        item.click();
        // --8<-- [end:scrolling]
    }

    void waiting(FlutterIntegrationDriver driver) {
        // --8<-- [start:waiting]
        var message = new WaitParameter()
                .setLocator(FlutterBy.flutterKey("message_field"))
                .setTimeout(Duration.ofSeconds(15));
        driver.waitForInVisible(message);
        driver.waitForVisible(message);
        // --8<-- [end:waiting]
    }

    void camera(FlutterDriverOptions options, FlutterIntegrationDriver driver) throws IOException {
        // --8<-- [start:camera]
        options.setFlutterEnableMockCamera(true);
        // ... start the session, then:
        String imageId = driver.injectMockImage(new File("qr-code.png"));
        driver.activateInjectedImage(imageId);
        // --8<-- [end:camera]
    }

    void platformDriver(FlutterIntegrationDriver driver) {
        // --8<-- [start:native-driver]
        // the same session, with the commands of the platform driver
        UiAutomator2Driver android = driver.makeNativeDriver(UiAutomator2Driver.class);
        android.installApp("/path/to/other.apk");

        XCUITestDriver ios = driver.makeNativeDriver(XCUITestDriver.class);
        Mac2Driver mac = driver.makeNativeDriver(Mac2Driver.class);
        // --8<-- [end:native-driver]
    }
}
