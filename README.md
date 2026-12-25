# java-client

[![Maven Central Version](https://img.shields.io/maven-central/v/io.appium/java-client)](https://central.sonatype.com/artifact/io.appium/java-client)
[![Javadocs](https://www.javadoc.io/badge/io.appium/java-client.svg)](https://www.javadoc.io/doc/io.appium/java-client)
[![Docs](https://img.shields.io/badge/docs-appium.github.io%2Fjava--client-blue)](https://appium.github.io/java-client/)
[![Appium Java Client CI](https://github.com/appium/java-client/actions/workflows/ci.yml/badge.svg)](https://github.com/appium/java-client/actions/workflows/ci.yml)

This is the Java language bindings for writing Appium Tests that conform to [WebDriver Protocol](https://w3c.github.io/webdriver/)

Documentation: <https://appium.github.io/java-client/>

> **Version 12 (beta).** This branch is the next major version: the client is split into a core and one artifact per
> Appium driver and plugin. Coming from version 11? See the [migration guide](docs/v11-to-v12-migration-guide.md).

## Add Appium Java Client to Your Test Framework

Every Appium driver has its own artifact and its own version. The `io.appium:bom` platform keeps them together: add it once,
then name the drivers you use without a version. The artifact of a driver brings the core, `io.appium:java-client`, with it.

Use the version of the latest BOM (see [Maven Central](https://central.sonatype.com/artifact/io.appium/bom)) as `X.Y.Z`.

### Gradle

```groovy
dependencies {
    testImplementation platform('io.appium:bom:X.Y.Z')
    testImplementation 'io.appium:uiautomator2-driver'
}
```

### Maven

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.appium</groupId>
            <artifactId>bom</artifactId>
            <version>X.Y.Z</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>io.appium</groupId>
        <artifactId>uiautomator2-driver</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

See [Installation](docs/getting-started/installation.md) for the list of artifacts, the builds without the BOM and
JitPack, and [Compatibility](docs/compatibility.md) for the supported Java, Selenium and Appium server versions.

## Drivers and Plugins

| Platform | Driver | Artifact |
|---|---|---|
| Android | [UiAutomator2](docs/drivers/uiautomator2.md) (`UiAutomator2Driver`) | `io.appium:uiautomator2-driver` |
| Android | [Espresso](docs/drivers/espresso.md) (`EspressoDriver`) | `io.appium:espresso-driver` |
| iOS, tvOS | [XCUITest](docs/drivers/xcuitest.md) (`XCUITestDriver`) | `io.appium:xcuitest-driver` |
| macOS | [Mac2](docs/drivers/mac2.md) (`Mac2Driver`) | `io.appium:mac2-driver` |
| Windows | [Wincore](docs/drivers/wincore.md) (`WincoreDriver`) | `io.appium:wincore-driver` |
| Linux | [Linux](docs/drivers/linux.md) (`LinuxDriver`) | `io.appium:linux-driver` |
| Safari | [Safari](docs/drivers/safari.md) (`SafariDriver`) | `io.appium:safari-driver` |
| Firefox | [Gecko](docs/drivers/gecko.md) (`GeckoDriver`) | `io.appium:gecko-driver` |
| Chrome, Edge | [Chromium](docs/drivers/chromium.md) (`ChromiumDriver`) | `io.appium:chromium-driver` |
| Flutter apps | [Flutter Integration](docs/drivers/flutter-integration.md) (`FlutterIntegrationDriver`) | `io.appium:flutter-integration-driver` |

The clients of the Appium server plugins are artifacts too: [Storage](docs/plugins/storage.md) (`io.appium:storage-plugin`),
[Images](docs/plugins/images.md) (`io.appium:images-plugin`), [Execute driver](docs/plugins/execute-driver.md)
(`io.appium:execute-driver-plugin`), [Flutter](docs/plugins/flutter.md) (`io.appium:flutter-plugin`) and
[Detox XCUITest](docs/plugins/detox-xcuitest.md) (`io.appium:detox-xcuitest-plugin`). For a driver that has no module, use `AppiumDriver` from the core.
A client for a driver or plugin that has no module is described in [Extending the client](docs/extending/index.md). Code that needs Selenium's `RemoteWebDriver` (the `Augmenter`, BiDi) can use [`io.appium:java-client-selenium-bridge`](docs/selenium-bridge.md).

## Usage Example

```java
var options = new UiAutomator2Options()
    .setDeviceName("Android Emulator")
    .setApp("/path/to/app.apk");
var driver = new UiAutomator2Driver(URI.create("http://127.0.0.1:4723").toURL(), options);
try {
    driver.findElement(AppiumBy.accessibilityId("login")).click();
    System.out.println(driver.getPageSource());
} finally {
    driver.quit();
}
```

The [first session](docs/getting-started/first-session.md) guide has the iOS variant, the local server, and what to do
when a session does not start. The unit and integration tests of the modules have many more examples.

## Migration Guides

- [v11 to v12](docs/v11-to-v12-migration-guide.md): the drivers and plugins are artifacts and packages of their own;
  includes an [OpenRewrite](https://docs.openrewrite.org) recipe that moves most of the types
- [v10 to v11](docs/v10-to-v11-migration-guide.md): `selenium-api` only, Selenium 4.50.0, Appium server 3
- [v9 to v10](docs/v9-to-v10-migration-guide.md), [v8 to v9](docs/v8-to-v9-migration-guide.md) (Java 11),
  [v7 to v8](docs/v7-to-v8-migration-guide.md)

## Changelog

Visit [CHANGELOG.md](CHANGELOG.md) to see the full list of changes between versions.

## Contributing

See the [development notes](docs/Note-for-developers.md) for the build, the modules, the end-to-end tests and the
documentation, and [how to propose a PR](docs/How-to-propose-a-PR.md).
