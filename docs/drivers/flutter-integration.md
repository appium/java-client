# Flutter Integration Driver

Automates [Flutter](https://flutter.dev) apps on Android and iOS: it finds widgets by their key, type, text or
semantics label, and performs Flutter gestures, scrolling and waits on them. It is the client of the
[Appium Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver); the
driver, its prerequisites and the preparation of the app are described there, and the Appium server in the
[Appium installation guide](https://appium.io/docs/en/latest/quickstart/install/).

The Flutter Integration driver is not the older [Appium Flutter driver](https://github.com/appium/appium-flutter-driver)
(`automationName` `Flutter`), which this client does not support.

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` |
| Packages | `io.appium.java_client.flutter` and its subpackages (`android`, `ios`, `commands`, `options`) |
| Driver classes | [`FlutterAndroidDriver`](../api/io/appium/java_client/flutter/android/FlutterAndroidDriver.html), [`FlutterIOSDriver`](../api/io/appium/java_client/flutter/ios/FlutterIOSDriver.html), both implement [`FlutterIntegrationTestDriver`](../api/io/appium/java_client/flutter/FlutterIntegrationTestDriver.html) |
| Options class | [`FlutterDriverOptions`](../api/io/appium/java_client/flutter/FlutterDriverOptions.html) |
| Locators | `AppiumBy.flutter...`, of the type [`AppiumBy.FlutterBy`](../api/io/appium/java_client/AppiumBy.FlutterBy.html) |
| `automationName` | `FlutterIntegration` |
| Platform | Android and iOS |

## How It Relates to the Platform Drivers

The Flutter Integration driver sits on top of a platform driver: UiAutomator2 on Android, XCUITest on iOS. The client
mirrors that.

- `FlutterAndroidDriver` extends [`AndroidDriver`](uiautomator2.md), so everything that driver does (apps, keys,
  files, screen recording, ...) works on it.
- `FlutterIOSDriver` extends `IOSDriver` (see [XCUITest driver](xcuitest.md)), with the same effect on iOS.
- The options of the platform go into `FlutterDriverOptions`: `setUiAutomator2Options(UiAutomator2Options)` or
  `setXCUITestOptions(XCUITestOptions)` merge them in and set the `FlutterIntegration` automation name.

The Flutter commands (gestures, scrolling, waits, camera mocking) are the same on both, and are in
`FlutterIntegrationTestDriver`. Write the tests against this interface to run them on both platforms.

## Installation

The driver is part of the core artifact: there is nothing else to add. It needs Java 11+, Selenium 4.50.0+ and an
Appium 3 or 4 server.

=== "Gradle"

    ```gradle
    dependencies {
        implementation 'io.appium:java-client:{{ client_version }}'
    }
    ```

=== "Maven"

    ```xml
    <dependency>
      <groupId>io.appium</groupId>
      <artifactId>java-client</artifactId>
      <version>{{ client_version }}</version>
    </dependency>
    ```

See [Installation](../getting-started/installation.md) for the Selenium dependencies.

## Start a Session

On Android, put the options of UiAutomator2 into `setUiAutomator2Options` and start a `FlutterAndroidDriver`.

```java
--8<-- "FlutterIntegrationSnippets.java:android-session"
```

On iOS, use `setXCUITestOptions` and `FlutterIOSDriver`.

```java
--8<-- "FlutterIntegrationSnippets.java:ios-session"
```

A test that runs on both platforms picks the class and keeps the interface.

```java
--8<-- "FlutterIntegrationSnippets.java:cross-platform"
```

Let the client start the Appium server for the session with
[`AppiumServiceBuilder`](../api/io/appium/java_client/service/local/AppiumServiceBuilder.html). The server stops
when the driver quits. The example enables `adb_shell`, as the end-to-end tests of the client do for the camera mocking,
which sets permissions of the app.

```java
--8<-- "FlutterIntegrationSnippets.java:local-service"
```

To keep the server after `quit()` or to share it between sessions, build the
[`AppiumDriverLocalService`](../api/io/appium/java_client/service/local/AppiumDriverLocalService.html) yourself and
pass its URL to the driver. See
[Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

### Options

`FlutterDriverOptions` extends `BaseOptions` and has the setters of the Flutter driver (`setFlutterServerLaunchTimeout`,
`setFlutterSystemPort`, `setFlutterElementWaitTimeout`, `setFlutterEnableMockCamera`), each one with a getter that returns an
`Optional`; the capabilities are described in the documentation of the
[Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver). The options of the
platform (app, device, permissions, ...) are set on `UiAutomator2Options` or `XCUITestOptions`, see their pages, and merged in:

* `setUiAutomator2Options(UiAutomator2Options)` for `FlutterAndroidDriver`
* `setXCUITestOptions(XCUITestOptions)` for `FlutterIOSDriver`

The two `set...Options` methods return the merged options, so continue the chain with the returned object. See
[Sessions and Options](../concepts/options.md) for the options in general.

## Find Elements

Widgets are found with the `AppiumBy.flutter...` locators. They are normal `By` locators, so they work with
`findElement`, `findElements` and in `WebElement.findElement`.

```java
--8<-- "FlutterIntegrationSnippets.java:locators"
```

| Locator | Strategy | Finds |
|---|---|---|
| `flutterKey(String)` | `-flutter key` | The widget with this `Key` value |
| `flutterType(String)` | `-flutter type` | Widgets of this type (`ElevatedButton`, `Text`, ...) |
| `flutterText(String)` | `-flutter text` | Widgets with exactly this text |
| `flutterTextContaining(String)` | `-flutter text containing` | Widgets whose text contains this value |
| `flutterSemanticsLabel(String)` | `-flutter semantics label` | Widgets with this semantics label |
| `flutterDescendant(of, matching)` | `-flutter descendant` | Widgets that match `matching` below those that match `of` |
| `flutterAncestor(of, matching)` | `-flutter ancestor` | Widgets that match `matching` above those that match `of` |

The two hierarchical locators (they need the server driver 1.4.0 or newer) take other `AppiumBy.FlutterBy` locators and
have a variant with `matchRoot` (include the root widget) and, for the descendant, `skipOffstage`.

```java
--8<-- "FlutterIntegrationSnippets.java:hierarchy"
```

### Page Objects

There are no Flutter annotations. The page-factory annotations of the platform (`@AndroidFindBy`, `@iOSXCUITFindBy`) are
resolved because the driver classes extend `AndroidDriver` and `IOSDriver`, but they cannot express a Flutter locator.
Use the `AppiumBy.flutter...` locators in code, or define a locator annotation that builds them with
`@PageFactoryFinder` (added after the release 11.1.0, it comes with the next release of the client), see
[Custom locators](../page-objects/custom.md) and [Page objects](../Page-objects.md).

## Common Tasks

### Gestures

Each gesture takes a parameter object that names the element, or an offset, to act on.

```java
--8<-- "FlutterIntegrationSnippets.java:gestures"
```

### Scroll Until a Widget Is Visible

`scrollTillVisible` scrolls until the widget of the `ScrollParameter` is visible and returns its element.
`setScrollView` names the scrollable widget to use.

```java
--8<-- "FlutterIntegrationSnippets.java:scrolling"
```

`ScrollParameter` has `setDelta`, `setMaxScrolls`, `setSettleBetweenScrollsTimeout` and `setDragDuration` too, and a
`ScrollDirection` (`UP`, `RIGHT`, `DOWN`, `LEFT`; `DOWN` if you do not pass one).

### Wait for a Widget

`WaitParameter` takes an element or an `AppiumBy.FlutterBy` locator and an optional timeout.

```java
--8<-- "FlutterIntegrationSnippets.java:waiting"
```

### Mock the Camera

Enable `flutterEnableMockCamera`, then inject PNG images and activate one.

```java
--8<-- "FlutterIntegrationSnippets.java:camera"
```

Any other Flutter command can be sent with `executeFlutterCommand(name, parameters)`, which runs the script
`flutter: <name>`, for example `driver.executeFlutterCommand("doubleClick", Map.of("element", element))`.

### Interfaces of the Driver

`FlutterIntegrationTestDriver` is a `WebDriver` plus:

| Interface | What it gives |
|---|---|
| [`SupportsGestureOnFlutterElements`](../api/io/appium/java_client/flutter/SupportsGestureOnFlutterElements.html) | `performDoubleClick`, `performLongPress`, `performDragAndDrop` |
| [`SupportsScrollingOfFlutterElements`](../api/io/appium/java_client/flutter/SupportsScrollingOfFlutterElements.html) | `scrollTillVisible` |
| [`SupportsWaitingForFlutterElements`](../api/io/appium/java_client/flutter/SupportsWaitingForFlutterElements.html) | `waitForVisible`, `waitForInVisible` |
| [`SupportsFlutterCameraMocking`](../api/io/appium/java_client/flutter/SupportsFlutterCameraMocking.html) | `injectMockImage`, `activateInjectedImage` |
| [`CanExecuteFlutterScripts`](../api/io/appium/java_client/flutter/CanExecuteFlutterScripts.html) | `executeFlutterCommand`; the base of the four above |

`FlutterAndroidDriver` and `FlutterIOSDriver` add the interfaces of [`AndroidDriver`](uiautomator2.md#interfaces-of-the-driver)
and [`IOSDriver`](xcuitest.md#interfaces-of-the-driver).

## Requirements and Known Limitations

- The app under test has to be prepared for the driver (it runs a server inside the app). Follow the instructions of the
  [Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver).
- The end-to-end tests of the client start the Appium server with `*:adb_shell` allowed (`GeneralServerFlag.ALLOW_INSECURE`)
  for the camera mocking on Android. Appium 3 and 4 need the scope prefix, see
  [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).
- The prerequisites of the platform driver apply as well; see [UiAutomator2](uiautomator2.md#requirements-and-known-limitations)
  and [XCUITest](xcuitest.md#requirements-and-known-limitations).
- `new FlutterAndroidDriver(URL, String)` and `new FlutterIOSDriver(URL)` with the address of a running session are for
  debugging only.

## See Also

- [UiAutomator2 driver](uiautomator2.md), [XCUITest driver](xcuitest.md)
- [Page objects](../Page-objects.md)
- [Appium Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver)
