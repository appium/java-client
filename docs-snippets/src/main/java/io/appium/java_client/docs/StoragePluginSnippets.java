package io.appium.java_client.docs;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.drivers.uiautomator2.UiAutomator2Driver;
import io.appium.java_client.plugins.storage.StorageClient;
import org.openqa.selenium.UsernameAndPassword;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

@SuppressWarnings("unused")
class StoragePluginSnippets {
    void manage() throws MalformedURLException {
        // --8<-- [start:manage]
        var storage = new StorageClient(URI.create("http://127.0.0.1:4723").toURL());

        storage.add(new File("/path/to/app.apk"));                  // stored as "app.apk"
        storage.add(new File("/path/to/build-42.apk"), "app.apk");  // stored under another name, replaces the item

        for (var item : storage.list()) {
            System.out.printf("%s (%d bytes) at %s%n", item.getName(), item.getSize(), item.getPath());
        }

        var deleted = storage.delete("app.apk"); // false if there is no such item
        storage.reset();                         // removes all items
        // --8<-- [end:manage]
    }

    void clientConfig() throws MalformedURLException {
        // --8<-- [start:config]
        var config = AppiumClientConfig.defaultConfig()
                .baseUrl(URI.create("https://appium.example.com/wd/hub").toURL())
                .authenticateAs(new UsernameAndPassword("user", "secret"))
                .readTimeout(Duration.ofMinutes(5));
        var storage = new StorageClient(config);
        // --8<-- [end:config]
    }

    void ofADriver(UiAutomator2Driver driver) {
        // --8<-- [start:driver]
        var storage = new StorageClient(driver); // same server address, client config and HTTP client factory
        storage.add(new File("/path/to/data.zip"));
        // --8<-- [end:driver]
    }
}
