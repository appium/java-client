# Chromium driver

Client of the [Appium Chromium driver](https://appium.github.io/appium-chromium-driver) for Chromium based browsers.

| | |
|---|---|
| Artifact | `io.appium:chromium-driver` |
| Packages | `io.appium.java_client.drivers.chromium` and its subpackages |
| Java module name | `io.appium.java_client.drivers.chromium` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/chromium-driver) |

The module has its own version line and its own releases (tags `chromium-driver-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=chromium-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:chromium-driver:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the driver.

## Usage

```java
var options = new ChromiumOptions()
        .withBrowserName("chrome");
var driver = new ChromiumDriver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.get("https://appium.io");
} finally {
    driver.quit();
}
```

## Notes

- Everything that was in `io.appium.java_client.chromium` in version 11 is here, in
  `io.appium.java_client.drivers.chromium`; see the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
- The driver has no native locator annotations for page objects.
- The end-to-end test of the driver (`./gradlew e2eChromiumTest`) opens a page in headless Chrome; it needs Chrome on the
  machine and `appium-chromium-driver` installed in Appium.
- The browser name is matched by `chromedriver` as it is, so use the lowercase `chrome` (or `MicrosoftEdge`).
