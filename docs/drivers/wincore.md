# Wincore driver

Client of the [Appium Wincore driver](https://appium.github.io/appium-wincore-driver) for Windows applications.

| | |
|---|---|
| Artifact | `io.appium:wincore-driver` |
| Packages | `io.appium.java_client.drivers.wincore` and its subpackages |
| Java module name | `io.appium.java_client.drivers.wincore` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/wincore-driver) |

The module has its own version line and its own releases (tags `wincore-driver-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=wincore-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:wincore-driver:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the driver.

## Usage

```java
var options = new WincoreOptions()
        .setApp("Microsoft.WindowsCalculator_8wekyb3d8bbwe!App");
var driver = new WincoreDriver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.findElement(AppiumBy.accessibilityId("num1Button")).click();
} finally {
    driver.quit();
}
```

## Notes

- `WincoreDriver` replaces the `WindowsDriver` of `appium-windows-driver`, which Appium 4 does not support. The option
  types they shared are in `io.appium.java_client.drivers.wincore.options`; see the
  [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
- File transfer (`pullFile`, `pushFile`) is supported; `pullFolder` is not and throws `UnsupportedOperationException`.
- Page objects: the driver registers a widget override annotation (`WincoreOverrideWidget`) and no native locator
  annotations.
