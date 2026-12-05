# UiAutomator2 driver

Client of the [Appium UiAutomator2 driver](https://appium.github.io/appium-uiautomator2-driver) for native Android
applications, WebViews and mobile browsers.

| | |
|---|---|
| Artifact | `io.appium:uiautomator2-driver` |
| Packages | `io.appium.java_client.drivers.uiautomator2` and its subpackages |
| Java module name | `io.appium.java_client.drivers.uiautomator2` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/uiautomator2-driver) |

The module has its own version line and its own releases (tags `uiautomator2-driver-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=uiautomator2-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:uiautomator2-driver:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the driver. The [Selenium bridge](../selenium-bridge.md) and the
[Flutter Integration driver](flutter-integration.md) work with this driver.

## Usage

```java
var options = new UiAutomator2Options()
        .setDeviceName("Android Emulator")
        .setApp("/path/to/app.apk");
var driver = new UiAutomator2Driver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.findElement(UiAutomator2Locators.androidUIAutomator("new UiSelector().clickable(true)")).click();
} finally {
    driver.quit();
}
```

## Notes

- Everything that was in `io.appium.java_client.android` in version 11 is here, in
  `io.appium.java_client.drivers.uiautomator2`; see the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
- The locators are in `UiAutomator2Locators`; page objects use `@UiAutomator2FindBy` and the other annotations of
  `drivers.uiautomator2.pagefactory` (see [Page objects](../Page-objects.md)).
- The end-to-end tests of the driver (and of the Selenium bridge with this driver) run with `./gradlew e2eUiAutomator2Test`.
