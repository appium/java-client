# Flutter Integration Driver

Automates [Flutter](https://flutter.dev) apps on Android, iOS and macOS: it finds widgets by their key, type, text or
semantics label, and performs Flutter gestures, scrolling and waits on them. It is the client of the
[Appium Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver); the
driver, its prerequisites and the preparation of the app are described there, and the Appium server in the
[Appium installation guide](https://appium.io/docs/en/latest/quickstart/install/).

The Flutter Integration driver is not the older [Appium Flutter driver](https://github.com/appium/appium-flutter-driver)
(`automationName` `Flutter`), which this module does not support. The
[Appium Flutter plugin](https://github.com/appium/appium-flutter-driver/tree/main/plugin) is a different thing again: it
extends a UiAutomator2 or XCUITest session, which keeps its own capabilities. Its client is the
[Flutter plugin](../plugins/flutter.md) module.

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:flutter-integration-driver` |
| Packages | `io.appium.java_client.drivers.flutterintegration` and its subpackages (`commands`, `options`) |
| Driver class | [`FlutterIntegrationDriver`](../api/io/appium/java_client/drivers/flutterintegration/FlutterIntegrationDriver.html), which implements [`FlutterIntegrationTestDriver`](../api/io/appium/java_client/drivers/flutterintegration/FlutterIntegrationTestDriver.html) |
| Options class | [`FlutterDriverOptions`](../api/io/appium/java_client/drivers/flutterintegration/FlutterDriverOptions.html) |
| Locators | [`FlutterBy`](../api/io/appium/java_client/drivers/flutterintegration/FlutterBy.html) |
| `automationName` | `FlutterIntegration` |
| Platform | Android, iOS and macOS |

## How It Relates to the Platform Drivers

The Flutter Integration driver is one Appium driver for all the platforms. The server starts an embedded UiAutomator2,
XCUITest or Mac2 session, depending on `platformName`, and passes the capabilities of that driver through. The client
mirrors that.

- `FlutterIntegrationDriver` is a single class on top of the core `AppiumDriver`. It does not depend on the platform
  driver modules, so the artifact brings the core only.
- The options of the platform go through `FlutterDriverOptions.merge(...)`: build them with `UiAutomator2Options`,
  `XCUITestOptions` or `Mac2Options` (see [UiAutomator2](uiautomator2.md), [XCUITest](xcuitest.md) and
  [Mac2](mac2.md); add that module to your build) and merge them in. The `FlutterIntegration` automation name stays.
- The Flutter commands (gestures, scrolling, waits, camera mocking) are the same on every platform.
- The native locators of the platform (`xpath`, `id`, `accessibility id`, `-android uiautomator`, the iOS strategies)
  are accepted by the server, and work with the standard `By` and `AppiumBy` locators of the core.

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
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
          <version>{{ bom_version }}</version>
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

The artifact brings the core `io.appium:java-client` with it. Add the module of the platform driver
(`io.appium:uiautomator2-driver`, `io.appium:xcuitest-driver` or `io.appium:mac2-driver`) only if you use its options
class. To keep the dependency tree under control, see
[Transitive dependencies](../transitive-dependencies-management.md).

## Start a Session

The `platformName` is required and selects the platform driver: the client does not default it. Merging the options of
UiAutomator2, XCUITest or Mac2 into `FlutterDriverOptions` sets it. On Android, these are the options of UiAutomator2.

```java
--8<-- "FlutterIntegrationSnippets.java:android-session"
```

On iOS, merge the options of XCUITest.

```java
--8<-- "FlutterIntegrationSnippets.java:ios-session"
```

On macOS, merge the options of Mac2.

```java
--8<-- "FlutterIntegrationSnippets.java:mac-session"
```

The session class is the same everywhere, so a test that runs on several platforms only picks the options.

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
platform (app, device, permissions, ...) are set on `UiAutomator2Options`, `XCUITestOptions` or `Mac2Options`, see their
pages, and merged in with `merge(Capabilities)`. It returns the merged options, so continue the chain with the returned
object. Raw `Capabilities` (for example `ImmutableCapabilities`) merge the same way, so the platform driver module is
optional.

## Find Elements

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

### Page Objects

There are no Flutter annotations: `FlutterBy` locators are used in code. The driver has no annotations of its own,
as the platform is chosen by the session; the generic `@FindBy`, `@FindBys` and `@FindAll` work. See
[Page objects](../Page-objects.md).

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
`ScrollDirection` (`UP`, `RIGHT`, `DOWN`, `LEFT`).

### Wait for a Widget

`WaitParameter` takes an element or a `FlutterBy` locator and an optional timeout.

```java
--8<-- "FlutterIntegrationSnippets.java:waiting"
```

### Mock the Camera

Enable `flutterEnableMockCamera`, then inject PNG images and activate one.

```java
--8<-- "FlutterIntegrationSnippets.java:camera"
```

Any other Flutter command can be sent with `executeFlutterCommand(name, parameters)`, which runs the script
`flutter: <name>`.

### Call the Platform Driver

To use the commands of UiAutomator2, XCUITest or Mac2 that `FlutterIntegrationDriver` does not have, create the platform
driver for the same session with `unwrap(Class)`. It calls the `(AppiumDriver)` constructor of the driver class
(so `new UiAutomator2Driver(driver)` does the same), which shares the session and the command executor of the Flutter driver. The platform driver module has to be on your classpath.

```java
--8<-- "FlutterIntegrationSnippets.java:native-driver"
```

The returned driver does not own the session: its `quit()` throws `UnsupportedOperationException`, quit the
`FlutterIntegrationDriver` instead. It shares the
HTTP client and its configuration with the Flutter driver. Each call creates a new instance.

### Interfaces of the Driver

`FlutterIntegrationDriver` is a `WebDriver` (through `AppiumDriver`) and implements `FlutterIntegrationTestDriver`, which is a `WebDriver` plus:

| Interface | What it gives |
|---|---|
| [`SupportsGestureOnFlutterElements`](../api/io/appium/java_client/drivers/flutterintegration/SupportsGestureOnFlutterElements.html) | `performDoubleClick`, `performLongPress`, `performDragAndDrop` |
| [`SupportsScrollingOfFlutterElements`](../api/io/appium/java_client/drivers/flutterintegration/SupportsScrollingOfFlutterElements.html) | `scrollTillVisible` |
| [`SupportsWaitingForFlutterElements`](../api/io/appium/java_client/drivers/flutterintegration/SupportsWaitingForFlutterElements.html) | `waitForVisible`, `waitForInVisible` |
| [`SupportsFlutterCameraMocking`](../api/io/appium/java_client/drivers/flutterintegration/SupportsFlutterCameraMocking.html) | `injectMockImage`, `activateInjectedImage` |
| [`CanExecuteFlutterScripts`](../api/io/appium/java_client/drivers/flutterintegration/CanExecuteFlutterScripts.html) | `executeFlutterCommand`; the base of the four above |

The driver does not add the interfaces of the platform drivers (apps, keys, files, ...), as they depend on the platform.
Get them with [`unwrap`](#call-the-platform-driver), or call the `mobile:` scripts with `executeScript`.

## Requirements and Known Limitations

- The app under test has to be prepared for the driver (it runs a server inside the app). Follow the instructions of the
  [Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver).
- The end-to-end tests of the client start the Appium server with `*:adb_shell` allowed (`GeneralServerFlag.ALLOW_INSECURE`)
  for the camera mocking on Android.
- The prerequisites of the platform driver apply as well; see [UiAutomator2](uiautomator2.md#requirements-and-known-limitations),
  [XCUITest](xcuitest.md) and [Mac2](mac2.md).
- `new FlutterIntegrationDriver(URL, String platformName)` with the address of a running session is for debugging only.

!!! note "Coming from v11"
    The types of `io.appium.java_client.flutter` are in `io.appium.java_client.drivers.flutterintegration`;
    `FlutterAndroidDriver` and `FlutterIOSDriver` are replaced by the single `FlutterIntegrationDriver`, and
    `setUiAutomator2Options`/`setXCUITestOptions` by `merge`. `FlutterBy` replaces the Flutter locators of `AppiumBy`. See the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).

## See Also

- [UiAutomator2 driver](uiautomator2.md), [XCUITest driver](xcuitest.md), [Mac2 driver](mac2.md)
- [Page objects](../Page-objects.md)
- [Appium Flutter Integration driver](https://github.com/AppiumTestDistribution/appium-flutter-integration-driver)
