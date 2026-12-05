# Espresso driver

Client of the [Appium Espresso driver](https://appium.github.io/appium-espresso-driver) for native Android applications.

| | |
|---|---|
| Artifact | `io.appium:espresso-driver` |
| Packages | `io.appium.java_client.drivers.espresso` and its subpackages |
| Java module name | `io.appium.java_client.drivers.espresso` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/espresso-driver) |

The module has its own version line and its own releases (tags `espresso-driver-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=espresso-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:espresso-driver:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the driver.

## Usage

```java
var options = new EspressoOptions()
        .setDeviceName("Android Emulator")
        .setApp("/path/to/app.apk");
var driver = new EspressoDriver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.findElement(EspressoLocators.androidViewTag("title")).click();
} finally {
    driver.quit();
}
```

## Notes

- Everything that was in `io.appium.java_client.android` in version 11 and is specific to this driver is here, in
  `io.appium.java_client.drivers.espresso`; see the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
- The data and view matchers are in `EspressoLocators`; page objects use `@EspressoFindBy` and the other annotations
  of `drivers.espresso.pagefactory`.
- The driver does not implement `HasAndroidSettings`, `HasBattery`, `CanReplaceElementValue` and `HasNotifications`:
  the Espresso driver does not have these features.
