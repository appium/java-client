# Flutter Integration driver

Automates [Flutter](https://flutter.dev) apps on Android and iOS: it finds widgets by their key, type, text or
semantics label, and performs Flutter gestures, scrolling and waits on them. It is the client of the
[Appium Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver); the
driver, its prerequisites and the preparation of the app are described there, and the Appium server in the
[Appium installation guide](https://appium.io/docs/en/latest/quickstart/install/).

The Flutter Integration driver is not the older [Appium Flutter driver](https://github.com/appium/appium-flutter-driver)
(`automationName` `Flutter`), which this module does not support.

## At a glance

| | |
|---|---|
| Artifact | `io.appium:flutter-integration-driver` |
| Packages | `io.appium.java_client.drivers.flutterintegration` and its subpackages (`android`, `ios`, `commands`, `options`) |
| Driver classes | [`FlutterAndroidDriver`](../api/io/appium/java_client/drivers/flutterintegration/android/FlutterAndroidDriver.html), [`FlutterIOSDriver`](../api/io/appium/java_client/drivers/flutterintegration/ios/FlutterIOSDriver.html), both implement [`FlutterIntegrationTestDriver`](../api/io/appium/java_client/drivers/flutterintegration/FlutterIntegrationTestDriver.html) |
| Options class | [`FlutterDriverOptions`](../api/io/appium/java_client/drivers/flutterintegration/FlutterDriverOptions.html) |
| Locators | [`FlutterBy`](../api/io/appium/java_client/drivers/flutterintegration/FlutterBy.html) |
| `automationName` | `FlutterIntegration` |
| Platform | Android and iOS |

## How it relates to the platform drivers

The Flutter Integration driver sits on top of a platform driver: UiAutomator2 on Android, XCUITest on iOS. The client
mirrors that.

- `FlutterAndroidDriver` extends [`UiAutomator2Driver`](uiautomator2.md), so everything that driver does (apps, keys,
  files, screen recording, ...) works on it.
- `FlutterIOSDriver` extends `XCUITestDriver` (see [XCUITest driver](xcuitest.md)), with the same effect on iOS.
- The options of the platform go into `FlutterDriverOptions`: `setUiAutomator2Options(UiAutomator2Options)` or
  `setXCUITestOptions(XCUITestOptions)` merge them in and set the `FlutterIntegration` automation name.

The Flutter commands (gestures, scrolling, waits, camera mocking) are the same on both, and are in
`FlutterIntegrationTestDriver`. Write the tests against this interface to run them on both platforms.

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:12.0.0-beta.1')
        implementation 'io.appium:flutter-integration-driver'
    }
    ```

=== "Maven"

    ```xml
    <dependencyManagement>
      <dependencies>
        <dependency>
          <groupId>io.appium</groupId>
          <artifactId>bom</artifactId>
          <version>12.0.0-beta.1</version>
          <type>pom</type>
          <scope>import</scope>
        </dependency>
      </dependencies>
    </dependencyManagement>

    <dependencies>
      <dependency>
        <groupId>io.appium</groupId>
        <artifactId>flutter-integration-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The artifact brings the core `io.appium:java-client`, `io.appium:uiautomator2-driver` and `io.appium:xcuitest-driver`
with it, as the two driver classes extend theirs. To keep the dependency tree under control, see
[Transitive dependencies](../transitive-dependencies-management.md).

## Start a session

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

`FlutterDriverOptions` has the setters of the Flutter driver below, each one with a getter returning an `Optional`,
plus the options that every driver has (`setNoReset`, `setNewCommandTimeout`, ...; it extends `BaseOptions`). The
options of the platform (app, device, permissions, ...) are set on `UiAutomator2Options` or `XCUITestOptions`; see
their pages.

| Setter | Capability | Purpose |
|---|---|---|
| `setUiAutomator2Options(UiAutomator2Options)` | | Merge the Android options; use with `FlutterAndroidDriver` |
| `setXCUITestOptions(XCUITestOptions)` | | Merge the iOS options; use with `FlutterIOSDriver` |
| `setFlutterServerLaunchTimeout(Duration)` | `flutterServerLaunchTimeout` | Time to wait until the Flutter server in the app answers |
| `setFlutterSystemPort(int)` | `flutterSystemPort` | Port of the Flutter server; set a different one per parallel session |
| `setFlutterElementWaitTimeout(Duration)` | `flutterElementWaitTimeout` | How long to wait for an element to be found |
| `setFlutterEnableMockCamera(boolean)` | `flutterEnableMockCamera` | Enable the camera mocking commands |

The two `set...Options` methods return the merged options, so continue the chain with the returned object.

## Find elements

Widgets are found with the locators of [`FlutterBy`](../api/io/appium/java_client/drivers/flutterintegration/FlutterBy.html).
They are normal `By` locators, so they work with `findElement`, `findElements` and in `WebElement.findElement`.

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

The two hierarchical locators take other `FlutterBy` locators and have a variant with `matchRoot` (include the root
widget) and, for the descendant, `skipOffstage`.

```java
--8<-- "FlutterIntegrationSnippets.java:hierarchy"
```

### Page objects

There are no Flutter annotations: `FlutterBy` locators are used in code. The page-factory annotations of the platform
driver are resolved because the driver classes extend `UiAutomator2Driver` and `XCUITestDriver`; see
[Page objects](../Page-objects.md).

## Common tasks

### Gestures

Each gesture takes a parameter object that names the element, or an offset, to act on.

```java
--8<-- "FlutterIntegrationSnippets.java:gestures"
```

### Scroll until a widget is visible

`scrollTillVisible` scrolls until the widget of the `ScrollParameter` is visible and returns its element.
`setScrollView` names the scrollable widget to use.

```java
--8<-- "FlutterIntegrationSnippets.java:scrolling"
```

`ScrollParameter` has `setDelta`, `setMaxScrolls`, `setSettleBetweenScrollsTimeout` and `setDragDuration` too, and a
`ScrollDirection` (`UP`, `RIGHT`, `DOWN`, `LEFT`).

### Wait for a widget

`WaitParameter` takes an element or a `FlutterBy` locator and an optional timeout.

```java
--8<-- "FlutterIntegrationSnippets.java:waiting"
```

### Mock the camera

Enable `flutterEnableMockCamera`, then inject PNG images and activate one.

```java
--8<-- "FlutterIntegrationSnippets.java:camera"
```

Any other Flutter command can be sent with `executeFlutterCommand(name, parameters)`, which runs the script
`flutter: <name>`.

### Interfaces of the driver

`FlutterIntegrationTestDriver` is a `WebDriver` plus:

| Interface | What it gives |
|---|---|
| [`SupportsGestureOnFlutterElements`](../api/io/appium/java_client/drivers/flutterintegration/SupportsGestureOnFlutterElements.html) | `performDoubleClick`, `performLongPress`, `performDragAndDrop` |
| [`SupportsScrollingOfFlutterElements`](../api/io/appium/java_client/drivers/flutterintegration/SupportsScrollingOfFlutterElements.html) | `scrollTillVisible` |
| [`SupportsWaitingForFlutterElements`](../api/io/appium/java_client/drivers/flutterintegration/SupportsWaitingForFlutterElements.html) | `waitForVisible`, `waitForInVisible` |
| [`SupportsFlutterCameraMocking`](../api/io/appium/java_client/drivers/flutterintegration/SupportsFlutterCameraMocking.html) | `injectMockImage`, `activateInjectedImage` |
| [`CanExecuteFlutterScripts`](../api/io/appium/java_client/drivers/flutterintegration/CanExecuteFlutterScripts.html) | `executeFlutterCommand`; the base of the four above |

`FlutterAndroidDriver` and `FlutterIOSDriver` add the interfaces of [`UiAutomator2Driver`](uiautomator2.md#interfaces-of-the-driver)
and `XCUITestDriver`.

## Requirements and known limitations

- The module needs both `uiautomator2-driver` and `xcuitest-driver` on the classpath (the artifact declares them), even
  if you automate one platform only.
- The app under test has to be prepared for the driver (it runs a server inside the app). Follow the instructions of the
  [Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver).
- The end-to-end tests of the client start the Appium server with `*:adb_shell` allowed (`GeneralServerFlag.ALLOW_INSECURE`)
  for the camera mocking on Android.
- The prerequisites of the platform driver apply as well; see [UiAutomator2](uiautomator2.md#requirements-and-known-limitations)
  and [XCUITest](xcuitest.md).
- `new FlutterAndroidDriver(URL, String)` and `new FlutterIOSDriver(URL)` with the address of a running session are for
  debugging only.

!!! note "Coming from v11"
    The types of `io.appium.java_client.flutter` are in `io.appium.java_client.drivers.flutterintegration`;
    `FlutterAndroidDriver` and `FlutterIOSDriver` keep their names, `FlutterBy` replaces the Flutter locators of
    `AppiumBy`. See the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).

## See also

- [UiAutomator2 driver](uiautomator2.md), [XCUITest driver](xcuitest.md)
- [Page objects](../Page-objects.md)
- [Appium Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver)
