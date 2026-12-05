# Storage plugin

Client of the [Appium storage plugin](https://github.com/appium/appium/tree/master/packages/storage-plugin) that keeps files on the Appium server.

| | |
|---|---|
| Artifact | `io.appium:storage-plugin` |
| Packages | `io.appium.java_client.plugins.storage` and its subpackages |
| Java module name | `io.appium.java_client.plugins.storage` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/storage-plugin) |

The module has its own version line and its own releases (tags `storage-plugin-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=storage-plugin) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:storage-plugin:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the plugin.

## Usage

```java
var storage = new StorageClient(new URL("http://127.0.0.1:4723"));
storage.add(new File("/path/to/app.apk"));
storage.list().forEach(item -> System.out.println(item.getName()));
```

## Notes

- The plugin must be enabled on the server (`--use-plugins=storage`).
- It needs no session: `new StorageClient(url)`; `new StorageClient(driver)` talks to the server of the driver in the same way (address, client config) and stays usable after the driver is quit.
- The package did not change since version 11 (`io.appium.java_client.plugins.storage`).
