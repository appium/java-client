# Flutter Plugin

The [Appium Flutter plugin](https://github.com/appium/appium-flutter-driver/tree/main/plugin) adds a `FLUTTER` context to
a normal UiAutomator2 or XCUITest session. In that context, `flutter:` scripts and Flutter finders are served by the Flutter
driver extension of the app, through the Dart VM service. Everything else goes to the host driver, so one session drives
the native and the Flutter parts of an app with the capabilities, settings and commands of the host driver.
`FlutterPlugin`, `FlutterOptions` and `FlutterFinder` are the Java side.

Install the plugin on the server and start the server with it:

```bash
appium driver install uiautomator2        # or xcuitest
appium plugin install --source=npm @appium/flutter-plugin
appium --use-plugins=flutter
```

The app under test is built with Flutter 3.10 or later, in debug or profile mode, and calls
`enableFlutterDriverExtension()` before `runApp()`. See the
[plugin documentation](https://github.com/appium/appium-flutter-driver/blob/main/plugin/README.md) for the support
matrix and how it works.

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:flutter-plugin` |
| Package | `io.appium.java_client.plugins.flutter` |
| Main class | [`FlutterPlugin`](../api/io/appium/java_client/plugins/flutter/FlutterPlugin.html), which implements [`ExecutesFlutterScripts`](../api/io/appium/java_client/plugins/flutter/ExecutesFlutterScripts.html) |
| Other classes | [`FlutterOptions`](../api/io/appium/java_client/plugins/flutter/FlutterOptions.html), [`FlutterFinder`](../api/io/appium/java_client/plugins/flutter/FlutterFinder.html), [`FlutterElement`](../api/io/appium/java_client/plugins/flutter/FlutterElement.html), [`ScrollUntilOptions`](../api/io/appium/java_client/plugins/flutter/ScrollUntilOptions.html), [`FlutterContext`](../api/io/appium/java_client/plugins/flutter/FlutterContext.html) |
| Server plugin name | `flutter` |
| Platforms | Android (UiAutomator2), iOS simulators and real devices (XCUITest) |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:flutter-plugin'
        implementation 'io.appium:uiautomator2-driver'  // or xcuitest-driver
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
        <artifactId>flutter-plugin</artifactId>
      </dependency>
      <dependency>
        <groupId>io.appium</groupId>
        <artifactId>uiautomator2-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The module brings the core `io.appium:java-client` with it. It does not depend on a driver module: it works with the
driver class of the host driver, which you add yourself ([UiAutomator2](../drivers/uiautomator2.md) or
[XCUITest](../drivers/xcuitest.md)).

## Start a Session

Opt in with the `appium:flutter` capability on the options of the host driver. `FlutterOptions.applyTo` sets it on any
options or capabilities object. Without the capability the plugin does nothing.

```java
--8<-- "FlutterPluginSnippets.java:android-session"
```

`FlutterPlugin` wraps the driver and keeps its class: `flutter.driver()` returns the driver as the exact type you gave.
The plugin has no routes of its own, so it registers nothing in the driver. The session starts in the `FLUTTER` context.

On iOS, use the options and the driver of XCUITest:

```java
--8<-- "FlutterPluginSnippets.java:ios-session"
```

A real iOS device needs a RemoteXPC tunnel and a profile build of the app, see
[real iOS devices](https://github.com/appium/appium-flutter-driver/blob/main/plugin/docs/capabilities.md#real-ios-devices)
in the plugin documentation.

### Options

`FlutterOptions.enabled()` turns the plugin on with its defaults. The builder sets the other options. Only the options
that are set are sent, and the builder checks them as the plugin does.

```java
--8<-- "FlutterPluginSnippets.java:options"
```

| Builder method | Option | Default |
|---|---|---|
| `vmServicePort(int)` | `vmServicePort`, the Dart VM service port to pin at launch | a free port per session |
| `vmServiceUrl(String)` | `vmServiceUrl`, attach to a running VM service; cannot be combined with the port | |
| `connectTimeout(Duration)` | `connectTimeout`, one deadline for discovery, connection and the choice of the isolate | 60 seconds |
| `isolateId(String)` | `isolateId`, the isolate to use | the one that has the driver extension |
| `appId(String)` | `appId`, the package or bundle id of the app | the one of the host driver |
| `initialContext(FlutterContext)` | `initialContext` | `FLUTTER` |
| `adbPort(int)`, `remoteAdbHost(String)` | `adbPort`, `remoteAdbHost`, Android only | the ones of the host driver |

With a `vmServiceUrl` the plugin does not touch the launch of the app, so use it when the app is started in a way that
does not carry the pinned port (for example `adb shell am start`) or when the adb server is remote:

```java
--8<-- "FlutterPluginSnippets.java:attach"
```

## Find Widgets

The plugin has no find command. A finder is the id of the element, so `FlutterFinder` is plain data that needs no driver,
and `FlutterPlugin.element(finder)` makes the `WebElement` without a request. The finders are the ones of the
`appium-flutter-finder` libraries.

```java
--8<-- "FlutterPluginSnippets.java:finders"
```

| Factory | Finds |
|---|---|
| `byValueKey(String)`, `byValueKey(int)` | The widget with this `ValueKey` |
| `byText(String)` | Widgets that show exactly this text |
| `byType(String)` | Widgets of this type (`ElevatedButton`, `Text`, ...) |
| `bySemanticsLabel(String)`, `bySemanticsLabel(Pattern)` | Widgets with this semantics label, or one that matches the pattern (only its source is sent) |
| `byTooltip(String)` | Widgets with this tooltip message |
| `pageBack()` | The back button of the page |
| `descendant(of, matching)`, `ancestor(of, matching)` | Widgets that match `matching` below, or above, those that match `of`; the variants with `matchRoot` and `firstMatchOnly` |

A `FlutterElement` supports `click()`, `getText()`, `sendKeys(...)` and `clear()`. The other element commands would reach
the host driver, which does not know the finder ids, so they throw `UnsupportedOperationException`: use the scripts below,
for example `getCenter` for the position. The screenshot of the Flutter view is the one of the session
(`driver.getScreenshotAs`). The page source of the `FLUTTER` context is not supported: `getRenderTree()` gives the render
tree.

## Scripts

`FlutterPlugin` implements `ExecutesFlutterScripts`, which has a method for each `flutter:` script. Finders are sent as
ids, and a `Duration` as milliseconds.

### Wait and Assert

```java
--8<-- "FlutterPluginSnippets.java:waiting"
```

| Method | Script |
|---|---|
| `waitFor`, `waitForAbsent`, `waitForTappable` | `waitFor`, `waitForAbsent`, `waitForTappable`: fail with a timeout error when the condition does not hold in time |
| `checkCondition(WaitCondition, finder[, timeout])` | `checkCondition`: `true`, or `false` instead of an error |
| `assertVisible`, `assertNotVisible`, `assertTappable` | The same assertions, with 5 seconds by default |
| `waitForCondition`, `waitUntilNoTransientCallbacks`, `waitForFirstFrame`, `setFrameSync` | Synchronization with the frames of the app |

### Gestures and Text

```java
--8<-- "FlutterPluginSnippets.java:gestures"
```

`clickElement`, `longTap`, `enterText`, `setTextEntryEmulation` and `sendTextInputAction(TextInputAction)`, which needs
Flutter 3.19. `enterText` types in the focused text field.

### Scroll

```java
--8<-- "FlutterPluginSnippets.java:scrolling"
```

`scrollUntilVisible` and `scrollUntilTapable` scroll one step at a time and fail with a timeout error after the
`waitTimeout` of the options (60 seconds by default). One of `dxScroll` and `dyScroll` must be nonzero. `scroll` and
`scrollIntoView` do one gesture, and the item of `scrollIntoView` must be built already.

### Geometry and Diagnostics

```java
--8<-- "FlutterPluginSnippets.java:geometry"
```

`getCenter`, `getTopLeft`, `getTopRight`, `getBottomLeft`, `getBottomRight` and `getOffset` return a `FlutterOffset` in
logical pixels. `getLayerTree`, `getRenderTree`, `getWidgetDiagnostics` and `getRenderObjectDiagnostics` need a debug
build of the app (they return nothing in a profile build). `setSemantics` and `getSemanticsId` work with the semantics
of the app.

### VM, Session and Extensions of the App

`checkHealth`, `getVmServiceUrl`, `getVmInfo`, `getIsolate`, `setIsolateId`, `clearTimeline`, `forceGc` and `reconnect`
work with the Dart VM service. The plugin reconnects by itself after a lost connection, so `reconnect` is rarely needed.
`requestData`, `getTextWithCommandExtension`, `dragAndDropWithCommandExtension` and `customCommandExtension` call the
command extensions that the app registered.

`requestData`, `getTextWithCommandExtension` and `dragAndDropWithCommandExtension` give the whole reply of the extension:
`isError` and `response`, also when the extension reports a failure. `customCommandExtension` is different: it returns the
`response` of the extension only, and a failure of the command is thrown as an exception. For a script that has no method, `executeFlutterScript(name, args...)` runs `flutter:<name>`:

```java
--8<-- "FlutterPluginSnippets.java:script"
```

## Switch the Context

`getContexts` lists `FLUTTER` after the contexts of the host driver. In `NATIVE_APP`, use the host driver as usual. In
`FLUTTER`, `flutter:` scripts and finder ids work and the commands of the host driver that need native elements do not.

```java
--8<-- "FlutterPluginSnippets.java:contexts"
```

`initialContext(FlutterContext.NATIVE_APP)` starts the session natively; the plugin then connects when you enter
`FLUTTER` for the first time.

## What the Server Needs

- The plugin installed and enabled (`--use-plugins=flutter`), and the host driver of the session.
- No insecure feature flag.
- Appium 4 or later. The optional dependencies of the plugin (`appium-adb`, `@appium/coresim`, `appium-ios-remotexpc`)
  are loaded when a session needs them, and a missing one fails the session creation with a message that names it.
- A local server started from Java gets the plugin through the builder:

```java
--8<-- "FlutterPluginSnippets.java:server"
```

## Limitations

- Flutter web, macOS and Windows desktop apps are not supported by the plugin: use the
  [Flutter Integration driver](../drivers/flutter-integration.md) for macOS.
- In another context than `FLUTTER`, the `flutter:` scripts and the finder ids fail with an error that names the
  context to switch to; the server reports it as an `unknown error`.
- This module has no end-to-end test yet. Its unit tests check, against a fake server, the capability, the finder ids,
  and the request of every script and element command.

## See Also

- [Flutter plugin documentation](https://github.com/appium/appium-flutter-driver/tree/main/plugin): the
  [commands](https://github.com/appium/appium-flutter-driver/blob/main/plugin/docs/commands.md), the
  [capabilities](https://github.com/appium/appium-flutter-driver/blob/main/plugin/docs/capabilities.md)
- [UiAutomator2 driver](../drivers/uiautomator2.md), [XCUITest driver](../drivers/xcuitest.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Storage plugin](storage.md), [Images plugin](images.md), [Execute driver plugin](execute-driver.md)
