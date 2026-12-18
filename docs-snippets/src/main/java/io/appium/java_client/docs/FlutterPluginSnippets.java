package io.appium.java_client.docs;

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.xcuitest.XCUITestDriver;
import io.appium.java_client.drivers.xcuitest.options.XCUITestOptions;
import io.appium.java_client.plugins.flutter.FlutterContext;
import io.appium.java_client.plugins.flutter.FlutterFinder;
import io.appium.java_client.plugins.flutter.FlutterOptions;
import io.appium.java_client.plugins.flutter.FlutterPlugin;
import io.appium.java_client.plugins.flutter.OffsetType;
import io.appium.java_client.plugins.flutter.ScrollUntilOptions;
import io.appium.java_client.plugins.flutter.TextInputAction;
import io.appium.java_client.plugins.flutter.WaitCondition;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
class FlutterPluginSnippets {
    void androidSession() throws MalformedURLException {
        // --8<-- [start:android-session]
        var options = new UiAutomator2Options().setApp("/path/to/app-debug.apk");
        FlutterOptions.enabled().applyTo(options);  // appium:flutter = true

        var driver = new UiAutomator2Driver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            var flutter = new FlutterPlugin<>(driver);
            var increment = FlutterFinder.byValueKey("increment");

            flutter.waitFor(increment, Duration.ofSeconds(10));
            flutter.element(increment).click();
            System.out.println(flutter.element(FlutterFinder.byValueKey("count")).getText());
        } finally {
            driver.quit();
        }
        // --8<-- [end:android-session]
    }

    void iosSession() throws MalformedURLException {
        // --8<-- [start:ios-session]
        var options = new XCUITestOptions()
                .setApp("/path/to/Runner.app")
                .setDeviceName("iPhone 17");
        FlutterOptions.enabled().applyTo(options);

        var driver = new XCUITestDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            new FlutterPlugin<>(driver).assertVisible(FlutterFinder.byText("Counter"));
        } finally {
            driver.quit();
        }
        // --8<-- [end:ios-session]
    }

    void options(UiAutomator2Options platformOptions) {
        // --8<-- [start:options]
        FlutterOptions.builder()
                .vmServicePort(8283)
                .connectTimeout(Duration.ofSeconds(90))
                .initialContext(FlutterContext.NATIVE_APP)
                .build()
                .applyTo(platformOptions);
        // --8<-- [end:options]
    }

    void attach(UiAutomator2Options platformOptions) {
        // --8<-- [start:attach]
        FlutterOptions.builder()
                .vmServiceUrl("ws://127.0.0.1:8283/ws")  // a port that you forwarded yourself
                .appId("com.example.counter")
                .build()
                .applyTo(platformOptions);
        // --8<-- [end:attach]
    }

    void finders() {
        // --8<-- [start:finders]
        var byKey = FlutterFinder.byValueKey("increment");
        var byIntKey = FlutterFinder.byValueKey(42);
        var byText = FlutterFinder.byText("Login");
        var byType = FlutterFinder.byType("ElevatedButton");
        var byTooltip = FlutterFinder.byTooltip("Increment");
        var byLabel = FlutterFinder.bySemanticsLabel("counter_semantic");
        var byPattern = FlutterFinder.bySemanticsLabel(Pattern.compile("counter_.*"));
        var back = FlutterFinder.pageBack();

        var title = FlutterFinder.descendant(FlutterFinder.byValueKey("settings_card"), FlutterFinder.byText("Title"));
        var card = FlutterFinder.ancestor(FlutterFinder.byText("Title"), FlutterFinder.byType("Card"));
        // --8<-- [end:finders]
    }

    void waiting(FlutterPlugin<UiAutomator2Driver> flutter) {
        // --8<-- [start:waiting]
        var message = FlutterFinder.byValueKey("message");

        flutter.waitFor(message);                                      // visible, 5 seconds by default
        flutter.waitForAbsent(message, Duration.ofSeconds(10));
        flutter.waitForTappable(message, Duration.ofSeconds(10));

        boolean gone = flutter.checkCondition(WaitCondition.ABSENT, message, Duration.ofSeconds(2));  // no exception
        flutter.assertVisible(message);                                // fails with a timeout error
        flutter.waitUntilNoTransientCallbacks();                       // let the animations end
        // --8<-- [end:waiting]
    }

    void gesturesAndText(FlutterPlugin<UiAutomator2Driver> flutter) {
        // --8<-- [start:gestures]
        var field = FlutterFinder.byValueKey("message_field");

        flutter.clickElement(field);
        flutter.longTap(field, Duration.ofSeconds(2));
        flutter.enterText("hello");
        flutter.sendTextInputAction(TextInputAction.DONE);
        // --8<-- [end:gestures]
    }

    void scrolling(FlutterPlugin<UiAutomator2Driver> flutter) {
        // --8<-- [start:scrolling]
        var list = FlutterFinder.byValueKey("list");

        flutter.scrollUntilVisible(list, ScrollUntilOptions.builder(FlutterFinder.byText("Item 15"))
                .dyScroll(-200)
                .duration(Duration.ofMillis(200))
                .waitTimeout(Duration.ofSeconds(20))
                .build());

        flutter.scroll(list, 0, -300, Duration.ofMillis(300));
        flutter.scrollIntoView(FlutterFinder.byText("Item 3"));
        // --8<-- [end:scrolling]
    }

    void geometry(FlutterPlugin<UiAutomator2Driver> flutter) {
        // --8<-- [start:geometry]
        var button = FlutterFinder.byValueKey("increment");

        var center = flutter.getCenter(button);
        var corner = flutter.getOffset(button, OffsetType.BOTTOM_RIGHT);
        System.out.println(center.getDx() + ", " + center.getDy());
        // --8<-- [end:geometry]
    }

    void contexts(UiAutomator2Driver driver, FlutterPlugin<UiAutomator2Driver> flutter) {
        // --8<-- [start:contexts]
        driver.context(FlutterContext.NATIVE_APP.getName());  // native commands of UiAutomator2
        driver.getPageSource();
        driver.context(FlutterContext.FLUTTER.getName());     // back to the Flutter view
        flutter.waitFor(FlutterFinder.byText("Counter"));
        // --8<-- [end:contexts]
    }

    void anyScript(FlutterPlugin<UiAutomator2Driver> flutter) {
        // --8<-- [start:script]
        String status = flutter.checkHealth();
        Map<String, Object> reply = flutter.customCommandExtension("myCommand", Map.of("arg", "value"));
        Object result = flutter.executeFlutterScript("someNewScript", FlutterFinder.byText("Login"), 1000);
        // --8<-- [end:script]
    }

    void localServer() {
        // --8<-- [start:server]
        AppiumDriverLocalService service = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.USE_PLUGINS, "flutter")
                .build();
        service.start();
        // --8<-- [end:server]
    }
}
