# Architecture

The client mirrors the Appium server. The server has a base driver, drivers that build on it and plugins that extend
them; the client has the generic `AppiumDriver`, platform drivers that build on it and plugin methods and clients that
extend a session. All of it is one artifact, `io.appium:java-client`.

```mermaid
graph TD
    T[Test code]
    subgraph "io.appium:java-client"
        DRV["Platform drivers<br/>AndroidDriver, IOSDriver, Mac2Driver, ..."]
        PL["Plugin clients<br/>ComparesImages, ExecutesDriverScript, StorageClient"]
        BASE[AppiumDriver]
        HTTP["AppiumRemoteWebDriver, command executor, HTTP client"]
    end
    BR[java-client-selenium-bridge]
    SEL[selenium-api]
    T --> DRV & PL & BR
    DRV --> BASE
    PL --> BASE
    BASE --> HTTP
    HTTP --> SEL
    BR --> BASE
```

## Packages

Everything is in `io.appium.java_client`. There is a package per platform, and the options of a platform are in its
`options` subpackage.

| Package | What is in it |
|---|---|
| `io.appium.java_client` | `AppiumDriver`, `AppiumBy`, `AppiumClientConfig`, `AppiumFluentWait`, the settings (`HasSettings`, `Setting`), the interfaces that every driver has |
| `...remote`, `...remote.options` | `AppiumRemoteWebDriver`, the command executor, codecs and error handling; `BaseOptions` and the options that every driver shares |
| `...http` | The HTTP client abstraction that the executor uses |
| `...android`, `...ios` | `AndroidDriver` (UiAutomator2 and Espresso), `IOSDriver` (XCUITest), the interfaces of their commands, and the `options` with `UiAutomator2Options`, `EspressoOptions` and `XCUITestOptions` |
| `...mac`, `...wincore`, `...windows`, `...safari`, `...gecko`, `...chromium` | `Mac2Driver`, `WincoreDriver`, `WindowsDriver` (deprecated), `SafariDriver`, `GeckoDriver`, `ChromiumDriver` with their options |
| `...flutter` | `FlutterAndroidDriver`, `FlutterIOSDriver`, `FlutterDriverOptions` |
| `...pagefactory`, `...support` | The [page factory](../Page-objects.md): `AppiumFieldDecorator`, `@AndroidFindBy`, `@iOSXCUITFindBy`, `Widget`, `@WithTimeout`, and the vendored Selenium page factory (`FindBy`, `PageFactory`) |
| `...service.local` | `AppiumDriverLocalService` and `AppiumServiceBuilder`, to start the server on your machine |
| `...plugins.storage` | `StorageClient`, the client of the Appium storage plugin |

The `io.appium:java-client-selenium-bridge` artifact has its own package, `io.appium.java_client.selenium`.

## The Generic Driver

`AppiumDriver` works with any Appium server driver. It extends `AppiumRemoteWebDriver`, which sends the W3C commands
through the client's own HTTP client. Since version 11 it is not a Selenium `RemoteWebDriver`, and the elements it finds
are `AppiumWebElement`s; the [Selenium bridge](../selenium-bridge.md) adapts a session for the code that needs the
Selenium classes. The core depends on `selenium-api` only.

It implements the interfaces that every Appium driver has: [settings](settings-and-contexts.md) (`HasSettings`), the
browser check (`HasBrowserCheck`), the server events (`LogsEvents`), and the methods of two server plugins (see below).
`AppiumBy` has the locator strategies (`accessibilityId`, `className`, `id`, `name`, `custom`, and those of the
platforms).

## Platform Drivers

A platform driver (`AndroidDriver`, `IOSDriver`, ...) extends `AppiumDriver`. Its features are small interfaces with
default methods, one per feature (`PressesKey`, `InteractsWithApps`, `PullsFiles`, `HasAndroidSettings`, ...). They
send the `mobile:` commands of the server driver, so the driver class itself has little logic.
Look at the interfaces in the Javadoc of the class to see what a driver can do.

`AndroidDriver` serves two server drivers, UiAutomator2 and Espresso. Which one the server starts depends on the
`automationName` capability, and the [options class](options.md) sets it. `IOSDriver` serves iOS and tvOS, the
`platformName` decides. `FlutterAndroidDriver` and `FlutterIOSDriver` extend them with the Flutter commands. There are
no platform-specific element classes (`AndroidElement`, `IOSElement`), every element is an `AppiumWebElement`.

## Options

The capabilities of a session come from an options class: `BaseOptions` for any driver, and a subclass with the
typed setters for each platform. A setter is a default method of a small `Supports<Capability>Option` interface
(a mixin), so the same capability has the same setter in every options class. See [options](options.md).

## Plugins

A server plugin adds routes to a driver. The client has two ways to reach them:

- The plugin methods live on the driver. `ComparesImages` (the Images plugin) and `ExecutesDriverScript` (the Execute
  driver plugin) are interfaces that `AppiumDriver` implements, so every driver has their methods.
- `StorageClient` is a class that you create with the address of the server (or an `AppiumClientConfig`), it does not
  need a session.

See the pages of the [plugins](../plugins/storage.md). A plugin that has no client yet is written against the
[extension API](../extending/plugin-client.md).

## Versions and Releases

The client has one version for everything and follows semantic versioning; the Selenium dependency has an open range
and the lowest compatible version is the preferred one, see [compatibility](../compatibility.md).

## What Changed in Version 12

Version 12 (in beta) splits this artifact into a core and one artifact per driver and plugin, with a BOM. Its
documentation is at <https://appium.github.io/java-client/beta/>.
