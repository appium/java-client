package io.appium.java_client.docs;

import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.drivers.uiautomator2.options.UiAutomator2Options;
import io.appium.java_client.drivers.xcuitest.XCUITestServerFlag;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;

@SuppressWarnings("unused")
class LocalServiceSnippets {
    void defaultService() {
        // --8<-- [start:default]
        try (AppiumDriverLocalService service = AppiumDriverLocalService.buildDefaultService()) {
            service.start();
            System.out.println("Appium is listening at " + service.getUrl());
        } // close() stops the server
        // --8<-- [end:default]
    }

    void builder() {
        // --8<-- [start:builder]
        var service = new AppiumServiceBuilder()
                .usingAnyFreePort()
                .withIPAddress("127.0.0.1")
                .withLogFile(new File("build/appium.log"))
                .withArgument(GeneralServerFlag.LOG_LEVEL, "debug")
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withTimeout(Duration.ofSeconds(60))
                .build();
        // --8<-- [end:builder]
    }

    void scopedArguments() {
        // --8<-- [start:scoped-arguments]
        var builder = new AppiumServiceBuilder()
                .withArgument(XCUITestServerFlag.WEBDRIVERAGENT_PORT, "8200")
                // the same flag by name: --driver-xcuitest-webdriveragent-port 8200
                .withDriverArgument("xcuitest", "webdriveragent-port", "8200")
                // --plugin-images-<flag> <value>
                .withPluginArgument("images", "some-flag", "value");
        // --8<-- [end:scoped-arguments]
    }

    void pluginsAndInsecureFeatures() {
        // --8<-- [start:plugins]
        var service = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.USE_PLUGINS, "images")
                .withArgument(GeneralServerFlag.USE_DRIVERS, "uiautomator2")
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "uiautomator2:adb_shell")
                .build();
        // --8<-- [end:plugins]
    }

    void withDriver() {
        // --8<-- [start:with-driver]
        var builder = new AppiumServiceBuilder().usingAnyFreePort();
        var driver = new UiAutomator2Driver(builder, new UiAutomator2Options().setApp("/path/to/app.apk"));
        try {
            // ... the test
        } finally {
            driver.quit(); // ends the session and stops the server
        }
        // --8<-- [end:with-driver]
    }

    void serviceOutlivesDriver() {
        // --8<-- [start:service-outlives-driver]
        try (var service = new AppiumServiceBuilder().usingAnyFreePort().build()) {
            service.start();
            // A driver that gets the URL does not own the server, quit() leaves it running
            var driver = new UiAutomator2Driver(service.getUrl(), new UiAutomator2Options());
            driver.quit();
        }
        // --8<-- [end:service-outlives-driver]
    }

    void serverDefaultCapabilities() {
        // --8<-- [start:default-capabilities]
        var serverOptions = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .setNewCommandTimeout(Duration.ofMinutes(3));
        var builder = new AppiumServiceBuilder()
                .withCapabilities(serverOptions); // passed as --default-capabilities
        var driver = new UiAutomator2Driver(builder, new UiAutomator2Options().setApp("/path/to/app.apk"));
        // --8<-- [end:default-capabilities]
        driver.quit();
    }

    void explicitPaths() {
        // --8<-- [start:paths]
        var service = new AppiumServiceBuilder()
                .usingDriverExecutable(new File("/usr/local/bin/node"))
                .withAppiumJS(new File("/opt/appium/node_modules/appium/build/lib/main.js"))
                .build();
        // --8<-- [end:paths]
    }

    void environment() {
        // --8<-- [start:environment]
        var env = new HashMap<>(System.getenv());
        env.put("ANDROID_HOME", "/path/to/android-sdk");
        var service = new AppiumServiceBuilder()
                .withEnvironment(env)
                .build();
        // --8<-- [end:environment]
    }

    void basePath() {
        // --8<-- [start:base-path]
        var service = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.BASEPATH, "/wd/hub")
                .build();
        System.out.println(service.getUrl()); // ends with /wd/hub/
        // --8<-- [end:base-path]
    }

    void logs(AppiumDriverLocalService service) throws IOException {
        // --8<-- [start:logs]
        service.clearOutPutStreams(); // the server output goes to System.out by default
        service.addOutPutStream(new FileOutputStream("build/appium-console.log"));
        service.addLogMessageConsumer(line -> {
            if (line.contains("ERROR")) {
                System.err.print(line);
            }
        });
        service.start();
        String tail = service.getStdOut(); // the last part of the output
        // --8<-- [end:logs]
    }

    void slf4jLogs(AppiumDriverLocalService service) {
        // --8<-- [start:slf4j]
        service.clearOutPutStreams();
        service.enableDefaultSlf4jLoggingOfOutputData();
        service.start();
        // --8<-- [end:slf4j]
    }
}
