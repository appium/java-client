# XCUITest driver

Client of the [Appium XCUITest driver](https://appium.github.io/appium-xcuitest-driver) for native iOS and tvOS
applications, WebViews and Safari.

| | |
|---|---|
| Artifact | `io.appium:xcuitest-driver` |
| Packages | `io.appium.java_client.drivers.xcuitest` and its subpackages |
| Java module name | `io.appium.java_client.drivers.xcuitest` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/xcuitest-driver) |

The module has its own version line and its own releases (tags `xcuitest-driver-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=xcuitest-driver) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:xcuitest-driver:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the driver. The [Selenium bridge](../selenium-bridge.md) and the
[Flutter Integration driver](flutter-integration.md) work with this driver.

## Usage

```java
var options = new XCUITestOptions()
        .setDeviceName("iPhone 17")
        .setApp("/path/to/app.app");
var driver = new XCUITestDriver(new URL("http://127.0.0.1:4723"), options);
try {
    driver.findElement(XCUITestLocators.iOSClassChain("**/XCUIElementTypeButton")).click();
} finally {
    driver.quit();
}
```

## Notes

- Everything that was in `io.appium.java_client.ios` in version 11 is here, in `io.appium.java_client.drivers.xcuitest`;
  the names that contained "iOS" follow the driver (`XCUITestSetting`, `HasXCUITestSettings`, ...); see the
  [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).
- The locators are in `XCUITestLocators`; page objects use `@XCUITestFindBy` and the other annotations of
  `drivers.xcuitest.pagefactory` (see [Page objects](../Page-objects.md)).
- The end-to-end tests of the driver (and of the Selenium bridge with this driver) run with `./gradlew e2eXcuitestTest`.
