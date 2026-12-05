# Execute-driver plugin

Client of the [Appium execute-driver plugin](https://github.com/appium/appium/tree/master/packages/execute-driver-plugin) that runs a WebDriver script on the server.

| | |
|---|---|
| Artifact | `io.appium:execute-driver-plugin` |
| Packages | `io.appium.java_client.plugins.executedriver` and its subpackages |
| Java module name | `io.appium.java_client.plugins.executedriver` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/execute-driver-plugin) |

The module has its own version line and its own releases (tags `execute-driver-plugin-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=execute-driver-plugin) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:execute-driver-plugin:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the plugin.

## Usage

```java
var plugin = new ExecuteDriverPlugin<>(driver);
var value = plugin.executeDriverScript("return await driver.getPageSource();");
System.out.println(value.getResult());
```

## Notes

- The plugin must be enabled on the server (`--use-plugins=execute-driver`), with
  `--allow-insecure=<driver>:execute_driver_script`.
- `AppiumDriver` does not implement `executeDriverScript` any more: wrap the driver with `ExecuteDriverPlugin`, or
  implement `ExecutesDriverScript` on your own driver class and register `ExecuteDriverCommands.COMMANDS` in its
  constructor; see the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md#the-plugins).
