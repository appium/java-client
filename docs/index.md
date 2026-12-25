# Appium Java Client

Java language bindings for writing [Appium](https://appium.io) tests that conform to the
[WebDriver protocol](https://w3c.github.io/webdriver/). Write the test once in Java, run it against Android, iOS, macOS,
Windows, browsers and anything else that has an Appium driver.

!!! warning "Version 12 is in beta"
    This is the documentation of the `12` line, which is not released yet. The stable version is 11, see its
    [documentation](https://github.com/appium/java-client/tree/master/docs). Coming from version 11?
    Start with the [migration guide](v11-to-v12-migration-guide.md).

<div class="grid cards" markdown>

- :material-rocket-launch: **[Installation](getting-started/installation.md)**

    Add the BOM and the driver of your platform to Gradle or Maven.

- :material-play-circle: **[First session](getting-started/first-session.md)**

    Start a session, find an element, click it, quit. For Android and iOS, with a local or a remote server.

- :material-puzzle: **[Architecture](concepts/architecture.md)**

    How the client is split in a core, drivers and plugins, and why each of them has its own version.

- :material-swap-horizontal: **[Migrating from v11](v11-to-v12-migration-guide.md)**

    What moved where, with an OpenRewrite recipe that does most of it.

</div>

## What You Need

| | |
|---|---|
| Java | 11 or newer |
| Selenium | `selenium-api` 4.50.0 or newer, see the [compatibility](compatibility.md) |
| Appium server | 3 or 4, with the driver of your platform installed (`appium driver install ...`) |

## Choose the Artifacts

Every Appium driver has a module of its own, with its own version. Add the [BOM](getting-started/installation.md#bom)
once, and name the drivers (and plugins) you use without a version.

| Platform | Driver class | Artifact | |
|---|---|---|---|
| Android | `UiAutomator2Driver` | `io.appium:uiautomator2-driver` | [UiAutomator2](drivers/uiautomator2.md) |
| Android (instrumentation) | `EspressoDriver` | `io.appium:espresso-driver` | [Espresso](drivers/espresso.md) |
| iOS, tvOS | `XCUITestDriver` | `io.appium:xcuitest-driver` | [XCUITest](drivers/xcuitest.md) |
| macOS | `Mac2Driver` | `io.appium:mac2-driver` | [Mac2](drivers/mac2.md) |
| Windows | `WincoreDriver` | `io.appium:wincore-driver` | [Wincore](drivers/wincore.md) |
| Linux | `LinuxDriver` | `io.appium:linux-driver` | [Linux](drivers/linux.md) |
| Safari | `SafariDriver` | `io.appium:safari-driver` | [Safari](drivers/safari.md) |
| Firefox | `GeckoDriver` | `io.appium:gecko-driver` | [Gecko](drivers/gecko.md) |
| Chrome, Edge | `ChromiumDriver` | `io.appium:chromium-driver` | [Chromium](drivers/chromium.md) |
| Flutter apps | `FlutterIntegrationDriver` | `io.appium:flutter-integration-driver` | [Flutter Integration](drivers/flutter-integration.md) |
| Any other driver | `AppiumDriver` | `io.appium:java-client` | [Architecture](concepts/architecture.md) |

The plugins of the Appium server have clients too: [Storage](plugins/storage.md), [Images](plugins/images.md),
[Execute driver](plugins/execute-driver.md), [Flutter](plugins/flutter.md) and
[Detox XCUITest](plugins/detox-xcuitest.md). The
[Selenium bridge](selenium-bridge.md) (`io.appium:java-client-selenium-bridge`) lets code that needs Selenium's
`RemoteWebDriver` (the `Augmenter`, BiDi modules) work with an Appium session.

## A Taste

=== "Android"

    ```java
    --8<-- "FirstSessionSnippets.java:android"
    ```

=== "iOS"

    ```java
    --8<-- "FirstSessionSnippets.java:ios"
    ```

## Where to Go Next

- [Locators](guides/locators.md), [page objects](Page-objects.md) and [gestures](guides/gestures.md) cover writing the tests.
- [Options and capabilities](concepts/options.md) and [starting a local server](The-starting-of-an-app-using-Appium-node-server-started-programmatically.md) cover the setup.
- [Troubleshooting](environment.md) helps when a session does not start.
- To write a client for a driver or a plugin that has no module, see [Extending the client](extending/index.md).
- To contribute, read the [development notes](Note-for-developers.md) and how to [propose a PR](How-to-propose-a-PR.md).
- The [API reference](api/index.html) (Javadoc of every module) lists everything else, and
  [CHANGELOG](https://github.com/appium/java-client/blob/beta/CHANGELOG.md) has the changes between versions.
