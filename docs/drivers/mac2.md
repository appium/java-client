# Mac2 driver

Client of the [Appium Mac2 driver](https://appium.github.io/appium-mac2-driver) for macOS applications.

| | |
|---|---|
| Artifact | `io.appium:mac2-driver` |
| Packages | `io.appium.java_client.drivers.mac2` and its subpackages |
| Java module name | `io.appium.java_client.drivers.mac2` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/mac2-driver) |

The module has its own version line and its own releases (tags `mac2-driver-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=mac2-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:mac2-driver:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the driver.

## Usage

```java
var options = new Mac2Options()
        .setBundleId("com.apple.TextEdit");
var driver = new Mac2Driver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.findElement(AppiumBy.accessibilityId("Save")).click();
} finally {
    driver.quit();
}
```

## Notes

- Everything that was in `io.appium.java_client.mac` in version 11 is here, in
  `io.appium.java_client.drivers.mac2`; see the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
- The driver has no native locator annotations for page objects.
