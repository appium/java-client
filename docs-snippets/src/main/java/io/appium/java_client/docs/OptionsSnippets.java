package io.appium.java_client.docs;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.EspressoOptions;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.http.Filter;
import io.appium.java_client.http.HttpClient;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.remote.AppiumCommandExecutor;
import io.appium.java_client.remote.options.BaseOptions;
import org.openqa.selenium.Capabilities;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Map;

@SuppressWarnings("unused")
class OptionsSnippets {
    void typedOptions() throws MalformedURLException {
        // --8<-- [start:typed]
        var options = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .setApp("/path/to/app.apk")
                .setNewCommandTimeout(Duration.ofMinutes(3))
                .autoGrantPermissions()
                .noReset();
        var driver = new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        // --8<-- [end:typed]
        driver.quit();
    }

    void espressoOptions() throws MalformedURLException {
        // --8<-- [start:espresso]
        // The same AndroidDriver class, the options class selects the Espresso driver
        var options = new EspressoOptions().setApp("/path/to/app.apk");
        var driver = new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        // --8<-- [end:espresso]
        driver.quit();
    }

    void iosOptions() {
        // --8<-- [start:ios]
        var options = new XCUITestOptions()
                .setPlatformVersion("18.0")
                .setDeviceName("iPhone 16")
                .setBundleId("com.example.app");
        // --8<-- [end:ios]
    }

    void customCapabilities() {
        // --8<-- [start:custom]
        var options = new UiAutomator2Options()
                .amend("myCapability", "value")        // sent as appium:myCapability
                .amend("vendor:build", "42");          // has a vendor prefix already, sent as is
        options.setCapability("anotherCapability", 5); // the same as amend, without chaining

        Object value = options.getCapability("myCapability"); // the prefix is optional on reads
        // --8<-- [end:custom]
    }

    void fromMap() {
        // --8<-- [start:from-map]
        // The map is what your JSON parser returns for a capabilities file
        Map<String, Object> parsed = Map.of(
                "platformName", "Android",
                "appium:deviceName", "Android Emulator",
                "appium:app", "/path/to/app.apk");
        var options = new UiAutomator2Options(parsed);
        // --8<-- [end:from-map]
    }

    void mergeOptions() {
        // --8<-- [start:merge]
        var common = new UiAutomator2Options()
                .setNewCommandTimeout(Duration.ofMinutes(3))
                .noReset();
        var perTest = new UiAutomator2Options()
                .setApp("/path/to/app.apk");
        var merged = common.merge(perTest); // a new instance, the sources stay as they are
        var copy = merged.clone();
        // --8<-- [end:merge]
    }

    // --8<-- [start:custom-options]
    public static class MyDriverOptions extends BaseOptions<MyDriverOptions> {
        public MyDriverOptions() {
            setPlatformName("Android");
            setAutomationName("MyDriver");
        }

        // BaseOptions.clone() and merge() look this public constructor up
        public MyDriverOptions(Capabilities source) {
            super(source);
        }

        public MyDriverOptions setServerPort(int port) {
            return amend("serverPort", port);
        }
    }
    // --8<-- [end:custom-options]

    void genericOptions() {
        // --8<-- [start:generic]
        var options = new BaseOptions<>()
                .setPlatformName("Android")
                .setAutomationName("UiAutomator2");
        // --8<-- [end:generic]
    }

    void clientConfig() {
        // --8<-- [start:client-config]
        var config = AppiumClientConfig.defaultConfig()
                .baseUri(URI.create("http://127.0.0.1:4723"))
                .connectionTimeout(Duration.ofSeconds(30))
                .readTimeout(Duration.ofMinutes(5));
        var driver = new AndroidDriver(config, new UiAutomator2Options().setApp("/path/to/app.apk"));
        // --8<-- [end:client-config]
        driver.quit();
    }

    void clientConfigFilterAndRetries() {
        // --8<-- [start:client-config-filter]
        Filter addHeader = next -> request -> {
            request.addHeader("X-Build", "42");
            return next.execute(request);
        };
        var config = AppiumClientConfig.defaultConfig()
                .baseUri(URI.create("http://127.0.0.1:4723"))
                .withFilter(addHeader) // replaces the filters set before, so call it first
                .withRetries();
        // --8<-- [end:client-config-filter]
    }

    void directConnect() {
        // --8<-- [start:direct-connect]
        var config = AppiumClientConfig.defaultConfig()
                .baseUri(URI.create("https://grid.example.com/wd/hub"))
                .directConnect(true);
        var driver = new AndroidDriver(config, new UiAutomator2Options());
        URL actual = driver.getRemoteAddress(); // the direct connect address after the session is created
        // --8<-- [end:direct-connect]
        driver.quit();
    }

    void httpClientFactory() throws MalformedURLException {
        // --8<-- [start:http-factory]
        HttpClient.Factory factory = HttpClient.Factory.createDefault();
        var driver = new AndroidDriver(
                URI.create("http://127.0.0.1:4723").toURL(), factory, new UiAutomator2Options());

        // What the driver uses, for example to create a client of a plugin for the same server
        var executor = (AppiumCommandExecutor) driver.getCommandExecutor();
        AppiumClientConfig usedConfig = executor.getAppiumClientConfig();
        HttpClient.Factory usedFactory = executor.getHttpClientFactory();
        // --8<-- [end:http-factory]
        driver.quit();
    }

    void sessionReuse(AndroidDriver driver) throws MalformedURLException {
        // --8<-- [start:reuse]
        // The address of a session that is running already
        URL sessionAddress = URI.create(driver.getRemoteAddress() + "/session/" + driver.getSessionId()).toURL();
        var attached = new AndroidDriver(sessionAddress, "UiAutomator2");
        // --8<-- [end:reuse]
    }

    void quit() throws MalformedURLException {
        // --8<-- [start:quit]
        var driver = new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), new UiAutomator2Options());
        try {
            // ... the test
        } finally {
            driver.quit(); // closes the session; stops the local service if the driver has started it
        }
        // --8<-- [end:quit]
    }
}
