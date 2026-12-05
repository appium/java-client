# Flutter Integration driver

Client of the [Appium Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver)
for Flutter applications. It drives the application through the UiAutomator2 driver on Android and the XCUITest driver
on iOS, so the options of the platform driver go into `FlutterDriverOptions`.

| | |
|---|---|
| Artifact | `io.appium:flutter-integration-driver` |
| Packages | `io.appium.java_client.drivers.flutterintegration` and its subpackages |
| Java module name | `io.appium.java_client.drivers.flutterintegration` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/flutter-integration-driver) |

The module has its own version line and its own releases (tags `flutter-integration-driver-v<version>`), independent
of `java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=flutter-integration-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:flutter-integration-driver:X.Y.Z')
}
```

The artifact brings `java-client` and `io.appium:uiautomator2-driver` with it (the XCUITest driver it builds on is part
of `java-client` for now). To pick the core version yourself, add the dependency on it, as long as it is inside the
range of the driver.

## Usage

```java
var options = new FlutterDriverOptions()
        .setUiAutomator2Options(new UiAutomator2Options().setApp("/path/to/app-debug.apk"));
var driver = new FlutterAndroidDriver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.findElement(FlutterBy.flutterText("Login")).click();
} finally {
    driver.quit();
}
```

Use `FlutterIOSDriver` and `setXCUITestOptions(...)` for iOS.

## Notes

- Everything that was in `io.appium.java_client.flutter` in version 11 is here, in
  `io.appium.java_client.drivers.flutterintegration`; see the
  [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
