# Gecko driver

Client of the [Appium Gecko driver](https://appium.github.io/appium-geckodriver) for Firefox (geckodriver).

| | |
|---|---|
| Artifact | `io.appium:gecko-driver` |
| Packages | `io.appium.java_client.drivers.gecko` and its subpackages |
| Java module name | `io.appium.java_client.drivers.gecko` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/gecko-driver) |

The module has its own version line and its own releases (tags `gecko-driver-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=gecko-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:gecko-driver:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the driver.

## Usage

```java
var options = new GeckoOptions()
        .setVerbosity(Verbosity.DEBUG);
var driver = new GeckoDriver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.get("https://appium.io");
} finally {
    driver.quit();
}
```

## Notes

- Everything that was in `io.appium.java_client.gecko` in version 11 is here, in
  `io.appium.java_client.drivers.gecko`; see the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
- The driver has no native locator annotations for page objects.
- The end-to-end test of the driver (`./gradlew e2eGeckoTest`) opens a page in headless Firefox; it needs Firefox and
  `geckodriver` on the machine and `appium-geckodriver` installed in Appium.
