# java-client

[![Maven Central Version](https://img.shields.io/maven-central/v/io.appium/java-client)](https://central.sonatype.com/artifact/io.appium/java-client)
[![Javadocs](https://www.javadoc.io/badge/io.appium/java-client.svg)](https://www.javadoc.io/doc/io.appium/java-client)
[![Docs](https://img.shields.io/badge/docs-appium.github.io%2Fjava--client-blue)](https://appium.github.io/java-client/)
[![Appium Java Client CI](https://github.com/appium/java-client/actions/workflows/ci.yml/badge.svg)](https://github.com/appium/java-client/actions/workflows/ci.yml)

This is the Java language bindings for writing Appium Tests that conform to [WebDriver Protocol](https://w3c.github.io/webdriver/)

Documentation: <https://appium.github.io/java-client/>

## Add Appium Java Client to Your Test Framework

The client is one artifact, `io.appium:java-client`, with the classes of every driver and plugin inside. It needs Java 11
or newer and `selenium-api` 4.50.0 or newer (it brings it in). The Appium server 3 or 4 is supported.

Use the version of the latest release (the Maven Central badge above) as `X.Y.Z`.

### Gradle

```groovy
dependencies {
    testImplementation 'io.appium:java-client:X.Y.Z'
}
```

### Maven

```xml
<dependency>
    <groupId>io.appium</groupId>
    <artifactId>java-client</artifactId>
    <version>X.Y.Z</version>
    <scope>test</scope>
</dependency>
```

See [Installation](docs/getting-started/installation.md) for the Selenium bridge artifact and the builds from
[JitPack](https://jitpack.io/#appium/java-client), [Compatibility](docs/compatibility.md) for the supported Selenium and
Appium server versions of every release, and [Transitive Dependencies](docs/transitive-dependencies-management.md) to
pin the Selenium version.

## Drivers and Plugins

| Platform | Appium driver | Class |
|---|---|---|
| Android | [UiAutomator2](docs/drivers/uiautomator2.md), [Espresso](docs/drivers/espresso.md) | `AndroidDriver` |
| iOS, tvOS | [XCUITest](docs/drivers/xcuitest.md) | `IOSDriver` |
| macOS | [Mac2](docs/drivers/mac2.md) | `Mac2Driver` |
| Windows | [Wincore](docs/drivers/wincore.md) | `WincoreDriver` (`WindowsDriver` is deprecated, the Windows driver is not supported since Appium 4) |
| Safari | [Safari](docs/drivers/safari.md) | `SafariDriver` |
| Firefox | [Gecko](docs/drivers/gecko.md) | `GeckoDriver` |
| Chrome, Edge | [Chromium](docs/drivers/chromium.md) | `ChromiumDriver` |
| Flutter apps | [Flutter Integration](docs/drivers/flutter-integration.md) | `FlutterAndroidDriver`, `FlutterIOSDriver` |

The clients of the Appium server plugins are in the same artifact: [Storage](docs/plugins/storage.md) (`StorageClient`),
[Images](docs/plugins/images.md) (`ComparesImages`) and [Execute Driver](docs/plugins/execute-driver.md)
(`ExecutesDriverScript`). For a driver that has no class, use `AppiumDriver`, or write a client for it, see
[Extending the Client](docs/extending/index.md). Code that needs Selenium's `RemoteWebDriver` (the `Augmenter`, BiDi) can
use [`io.appium:java-client-selenium-bridge`](docs/selenium-bridge.md). The client can also start an Appium server on
the local machine, see [Local Appium Server](docs/The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

## Usage Example

```java
var options = new UiAutomator2Options()
    .setDeviceName("Android Emulator")
    .setApp("/path/to/app.apk");
var driver = new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
try {
    driver.findElement(AppiumBy.accessibilityId("login")).click();
    System.out.println(driver.getPageSource());
} finally {
    driver.quit();
}
```

The [first session](docs/getting-started/first-session.md) guide has the iOS variant, the local server, and what to do
when a session does not start. The unit and integration tests in [`src`](src) have many more examples.

## Compatibility

Every client release is verified against particular Selenium versions. The matrix, and the supported Java and Appium
server versions, are in [Compatibility](docs/compatibility.md).

## Migration Guides

- [v10 to v11](docs/v10-to-v11-migration-guide.md): `selenium-api` only, Selenium 4.50.0, Appium server 3; includes an
  [OpenRewrite](https://docs.openrewrite.org) recipe that fixes most of the imports
- [v9 to v10](docs/v9-to-v10-migration-guide.md), [v8 to v9](docs/v8-to-v9-migration-guide.md) (Java 11),
  [v7 to v8](docs/v7-to-v8-migration-guide.md)

## Changelog

Visit [CHANGELOG.md](CHANGELOG.md) to see the full list of changes between versions.

## Contributing

See the [development notes](docs/Note-for-developers.md) for the build, the end-to-end tests and the documentation, and
[how to propose a PR](docs/How-to-propose-a-PR.md).
