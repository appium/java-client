# Safari driver

Client of the [Appium Safari driver](https://appium.github.io/appium-safari-driver) for Safari on iOS and macOS.

| | |
|---|---|
| Artifact | `io.appium:safari-driver` |
| Packages | `io.appium.java_client.drivers.safari` and its subpackages |
| Java module name | `io.appium.java_client.drivers.safari` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/safari-driver) |

The module has its own version line and its own releases (tags `safari-driver-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=safari-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:safari-driver:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the driver.

## Usage

```java
var options = new SafariOptions()
        .safariUseSimulator();
var driver = new SafariDriver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.get("https://appium.io");
} finally {
    driver.quit();
}
```

## Notes

- Everything that was in `io.appium.java_client.safari` in version 11 is here, in
  `io.appium.java_client.drivers.safari`; see the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
- The driver has no native locator annotations for page objects.
