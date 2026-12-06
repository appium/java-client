# Appium Java Client

Java language bindings for writing [Appium](https://appium.io) tests that conform to the
[WebDriver protocol](https://w3c.github.io/webdriver/). Write the test once in Java, run it against Android, iOS, macOS,
Windows, browsers and anything else that has an Appium driver.

!!! note "Version 12 is in beta"
    This is the documentation of the stable `11` line. Version 12 is in beta and has its own documentation at
    <https://appium.github.io/java-client/beta/>. Planning to move? Read the
    [v11 to v12 migration guide](https://appium.github.io/java-client/beta/v11-to-v12-migration-guide/).

<div class="grid cards" markdown>

- :material-rocket-launch: **[Installation](getting-started/installation.md)**

    Add the one artifact to Gradle or Maven.

- :material-play-circle: **[First session](getting-started/first-session.md)**

    Start a session, find an element, click it, quit. For Android and iOS, with a local or a remote server.

- :material-puzzle: **[Architecture](concepts/architecture.md)**

    How the client is built: one artifact, a package per platform and the generic `AppiumDriver` under all of them.

- :material-swap-horizontal: **[Migrating from v10](v10-to-v11-migration-guide.md)**

    What changed in version 11, with an OpenRewrite recipe that fixes most of the imports.

</div>

## What You Need

| | |
|---|---|
| Java | 11 or newer |
| Selenium | `selenium-api` 4.50.0 or newer, see the [compatibility](compatibility.md) |
| Appium server | 3 or 4, with the driver of your platform installed (`appium driver install ...`) |

## Choose the Driver Class

All the drivers are in the one artifact `io.appium:java-client`. Pick the driver class of your platform and the options
class that goes with it.

| Platform | Driver class | Options class | |
|---|---|---|---|
| Android | `AndroidDriver` | `UiAutomator2Options` | [UiAutomator2](drivers/uiautomator2.md) |
| Android (instrumentation) | `AndroidDriver` | `EspressoOptions` | [Espresso](drivers/espresso.md) |
| iOS, tvOS | `IOSDriver` | `XCUITestOptions` | [XCUITest](drivers/xcuitest.md) |
| macOS | `Mac2Driver` | `Mac2Options` | [Mac2](drivers/mac2.md) |
| Windows | `WincoreDriver` | `WincoreOptions` | [Wincore](drivers/wincore.md) |
| Safari | `SafariDriver` | `SafariOptions` | [Safari](drivers/safari.md) |
| Firefox | `GeckoDriver` | `GeckoOptions` | [Gecko](drivers/gecko.md) |
| Chrome, Edge | `ChromiumDriver` | `ChromiumOptions` | [Chromium](drivers/chromium.md) |
| Flutter apps | `FlutterAndroidDriver`, `FlutterIOSDriver` | `FlutterDriverOptions` | [Flutter Integration](drivers/flutter-integration.md) |
| Any other driver | `AppiumDriver` | `BaseOptions` | [Architecture](concepts/architecture.md) |

`AndroidDriver` serves both Android drivers: the `automationName` that the options class sets decides which one the
server starts. `WindowsDriver` (the old Windows driver) is deprecated and not supported since Appium 4, use Wincore.

The plugins of the Appium server have clients too: [Storage](plugins/storage.md), [Images](plugins/images.md) and
[Execute driver](plugins/execute-driver.md). The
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
- To write a client for a driver or a plugin that has no class, see [Extending the client](extending/index.md).
- To contribute, read the [development notes](Note-for-developers.md) and how to [propose a PR](How-to-propose-a-PR.md).
- The [API reference](api/index.html) (Javadoc) lists everything else, and
  [CHANGELOG](https://github.com/appium/java-client/blob/master/CHANGELOG.md) has the changes between versions.
- Upgrading from an older major version? See the **Migration** section of the guides.
