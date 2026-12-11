# XCUITest Driver

The XCUITest driver automates native iOS, iPadOS and tvOS apps, web views and Safari on a simulator or a real device.
`IOSDriver` is the Java client of the [Appium XCUITest driver](https://appium.github.io/appium-xcuitest-driver);
the prerequisites of the server side (macOS, Xcode, WebDriverAgent) are described in its
[system requirements](https://appium.github.io/appium-xcuitest-driver/latest/getting-started/system-requirements/)
and in the [Appium requirements](https://appium.io/docs/en/latest/quickstart/requirements/).

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` |
| Packages | `io.appium.java_client.ios` and its subpackages (`options`) |
| Driver class | [`IOSDriver`](../api/io/appium/java_client/ios/IOSDriver.html) |
| Options class | [`XCUITestOptions`](../api/io/appium/java_client/ios/options/XCUITestOptions.html) |
| Locators | [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) |
| Appium driver (`automationName`) | `XCUITest` (the client sends `XCuiTest`, the server compares it case-insensitively) |
| Platform (`platformName`) | `iOS` by default; `tvOS` is set explicitly |

## Installation

The driver is part of the core artifact: there is nothing else to add. It needs Java 11+, Selenium 4.50.0+ and an
Appium 3 or 4 server on a Mac.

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

Create the options, pass them to the driver with the Appium server URL, and always quit the driver.
`XCUITestOptions` sets the automation name, and the platform name `iOS` unless you have set another one.

```java
--8<-- "XCUITestSnippets.java:session"
```

Let the client start a local Appium server for the test with `AppiumServiceBuilder`. The driver accepts the service
(or the builder) in place of the URL. See [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

```java
--8<-- "XCUITestSnippets.java:service"
```

The server flag of the driver (`--driver-xcuitest-webdriveragent-port`, Appium 4) has a typed name:

```java
--8<-- "XCUITestSnippets.java:server-flag"
```

### Options

`XCUITestOptions` has a method for the capabilities of the driver, named after the capability (`setBundleId`,
`autoAcceptAlerts`, ...), and a getter that returns an `Optional`. What each capability does and the values it takes
are in the [capabilities reference](https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/) of
the server driver, the methods are in the
[Javadoc of the options class](../api/io/appium/java_client/ios/options/XCUITestOptions.html). A capability without a
method goes through `setCapability(String, Object)`. The methods are grouped in the mixins of the `options.app`,
`options.wda`, `options.simulator`, `options.webview` and `options.other` packages. See
[Sessions and Options](../concepts/options.md) for the options in general.

A real device needs a signed WebDriverAgent, see [Requirements](#requirements-and-known-limitations):

```java
--8<-- "XCUITestSnippets.java:real-device"
```

Permissions of a simulator app can be set at the start:

```java
--8<-- "XCUITestSnippets.java:permissions"
```

### tvOS

The driver also automates tvOS. The client does not set it for you: the options default to `iOS`, so set the platform name.

```java
--8<-- "XCUITestSnippets.java:tvos"
```

The Apple TV remote buttons are pressed with `mobile: pressButton` (`up`, `down`, `select`, `menu`, `playpause`, ...).
The [tvOS guide](https://appium.github.io/appium-xcuitest-driver/latest/guides/tvos/) of the server describes the
setup of simulators and real devices.

### Safari on iOS

The browser name `Safari` starts a session in the web context of the mobile Safari. This is the XCUITest way to automate
Safari. The [Safari driver](safari.md) is the alternative that talks to Apple's `safaridriver`.

```java
--8<-- "XCUITestSnippets.java:safari"
```

## Find Elements

The locators of the driver are in [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html), next to the ones that
every driver shares.

| Locator | Strategy | Example value |
|---|---|---|
| `AppiumBy.accessibilityId(String)` | `accessibility id` | `Login` (the `name` attribute) |
| `AppiumBy.className(String)` | `class name` | `XCUIElementTypeButton` |
| `AppiumBy.iOSNsPredicateString(String)` | `-ios predicate string` | ``label == 'Login' AND visible == 1`` |
| `AppiumBy.iOSClassChain(String)` | `-ios class chain` | ``**/XCUIElementTypeCell[`label BEGINSWITH 'Item'`]`` |
| `By.xpath(String)` | `xpath` | `//XCUIElementTypeButton` |

```java
--8<-- "XCUITestSnippets.java:locators"
```

Prefer the accessibility id, the predicate and the class chain over XPath: they are evaluated by XCTest and are much
faster. The syntax is described in the server docs for the
[predicate](https://appium.github.io/appium-xcuitest-driver/latest/reference/ios-predicate/) and the
[class chain](https://appium.github.io/appium-xcuitest-driver/latest/reference/ios-class-chain/) strategies.
See also [Finding Elements](../guides/locators.md).

### Page Objects

`AppiumFieldDecorator` picks up the iOS annotations when `platformName` of the session is `iOS` or `tvOS`. They are in
`io.appium.java_client.pagefactory`:

| Annotation | Use |
|---|---|
| `@iOSXCUITFindBy` | One locator (`accessibility`, `iOSNsPredicate`, `iOSClassChain`, `id`, `className`, `tagName`, `xpath`); repeat it to chain locators |
| `@iOSXCUITFindBys` | Chained `@iOSXCUITBy` locators |
| `@iOSXCUITFindAll` | Any of the `@iOSXCUITBy` locators |
| `@HowToUseLocators` | How several annotations of a field combine (`iOSXCUITAutomation`) |
| `@OverrideWidget` | The widget class for the platform |

```java
--8<-- "XCUITestSnippets.java:page-object"
```

See [Page objects](../Page-objects.md) for widgets, timeouts and the other annotations.

## Common Tasks

`IOSDriver` has typed methods for the frequent commands. For the others, call a
[`mobile:` extension](https://appium.github.io/appium-xcuitest-driver/latest/reference/execute-methods/) with
`driver.executeScript(name, Map)`.

### Manage Apps

```java
--8<-- "XCUITestSnippets.java:apps"
```

`queryAppState` returns an [`ApplicationState`](../api/io/appium/java_client/appmanagement/ApplicationState.html).

### Alerts

`driver.switchTo().alert()` returns an alert that the driver implements with the WebDriver alert commands. To press a
named button, use `mobile: alert`. The `autoAcceptAlerts` and `autoDismissAlerts` capabilities handle the system alerts
without a command.

```java
--8<-- "XCUITestSnippets.java:alerts"
```

### Gestures and Buttons

The gestures are `mobile:` extensions that take the element id and the arguments of the server docs.
[Gestures](../guides/gestures.md) compares them with W3C actions.

```java
--8<-- "XCUITestSnippets.java:gestures"
```

### Device State, Biometrics and Permissions

```java
--8<-- "XCUITestSnippets.java:device"
```

`mobile: setPermission`, `shake` and the Touch ID methods work on simulators. Permissions other than the location ones
need [applesimutils](https://github.com/wix/AppleSimulatorUtils) on the Appium host.

### Clipboard and Battery

The clipboard holds text, an image (`setClipboardImage`, `getClipboardImage`) or a URL.

```java
--8<-- "XCUITestSnippets.java:clipboard"
```

```java
--8<-- "XCUITestSnippets.java:battery"
```

### Files

The remote path of a file inside an app container is `@<bundle id>:<container type>/<path>` (`documents` on a real device); see the
[file transfer guide](https://appium.github.io/appium-xcuitest-driver/latest/guides/file-transfer/).

```java
--8<-- "XCUITestSnippets.java:files"
```

### Screen Recording

`IOSStartScreenRecordingOptions` sets the time limit, the video type, quality, scale and frame rate;
`ScreenRecordingUploadOptions` uploads the video to a server instead of returning it.

```java
--8<-- "XCUITestSnippets.java:recording"
```

### Logs

`driver.manage().logs()` returns the logs of the session. The log types depend on the server driver, ask it with
`getAvailableLogTypes()`; the system log of the device is the `syslog` type.

```java
--8<-- "XCUITestSnippets.java:logs"
```

!!! warning "Deprecated: syslog broadcast"
    `ListensToSyslogMessages` (`startSyslogBroadcast`, `addSyslogMessagesListener`, `getSyslogClient`, ...) is deprecated
    for removal since 11.1.0. The logs broadcasting web socket of the Appium drivers is going away: subscribe to the BiDi
    `log.entryAdded` event instead, see [Selenium interoperability](../selenium-bridge.md).

### Interfaces of the Driver

`IOSDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) (W3C commands, settings, server
events, [image comparison](../plugins/images.md), [driver scripts](../plugins/execute-driver.md)) and implements:

| Interface | What it gives |
|---|---|
| [`InteractsWithApps`](../api/io/appium/java_client/InteractsWithApps.html) | `installApp`, `isAppInstalled`, `removeApp`, `activateApp`, `terminateApp`, `queryAppState`, `runAppInBackground` |
| [`SupportsContextSwitching`](../api/io/appium/java_client/remote/SupportsContextSwitching.html) | `context`, `getContextHandles`, `getContext` |
| [`SupportsRotation`](../api/io/appium/java_client/remote/SupportsRotation.html) | `rotate` and `rotation`, `getOrientation` |
| [`SupportsLocation`](../api/io/appium/java_client/remote/SupportsLocation.html) | `getLocation`, `setLocation` |
| [`HidesKeyboard`](../api/io/appium/java_client/HidesKeyboard.html), [`HidesKeyboardWithKeyName`](../api/io/appium/java_client/HidesKeyboardWithKeyName.html) | `hideKeyboard()`, `hideKeyboard(keyName)` |
| [`HasOnScreenKeyboard`](../api/io/appium/java_client/HasOnScreenKeyboard.html) | `isKeyboardShown` |
| [`HasDeviceTime`](../api/io/appium/java_client/HasDeviceTime.html) | `getDeviceTime` |
| [`HasAppStrings`](../api/io/appium/java_client/HasAppStrings.html) | `getAppStringMap` |
| [`LocksDevice`](../api/io/appium/java_client/LocksDevice.html) | `lockDevice`, `unlockDevice`, `isDeviceLocked` |
| [`ShakesDevice`](../api/io/appium/java_client/ios/ShakesDevice.html) | `shake` (simulator only) |
| [`PerformsTouchID`](../api/io/appium/java_client/ios/PerformsTouchID.html) | `performTouchID`, `toggleTouchIDEnrollment` (simulator only) |
| [`PullsFiles`](../api/io/appium/java_client/PullsFiles.html), [`PushesFiles`](../api/io/appium/java_client/PushesFiles.html) | `pullFile`, `pullFolder`, `pushFile` |
| [`HasIOSClipboard`](../api/io/appium/java_client/ios/HasIOSClipboard.html) | Clipboard as text, image or URL |
| [`HasBattery`](../api/io/appium/java_client/battery/HasBattery.html) | `getBatteryInfo` (`IOSBatteryInfo`: level and state) |
| [`CanRecordScreen`](../api/io/appium/java_client/screenrecording/CanRecordScreen.html) | `startRecordingScreen`, `stopRecordingScreen` |
| [`HasIOSSettings`](../api/io/appium/java_client/ios/HasIOSSettings.html) | Typed settings, see below |
| [`ListensToSyslogMessages`](../api/io/appium/java_client/ios/ListensToSyslogMessages.html) | Deprecated, see [Logs](#logs) |

## Settings

`HasIOSSettings` has typed methods for the most used
[settings](https://appium.github.io/appium-xcuitest-driver/latest/reference/settings/) of the driver
(`Setting` names them): `nativeWebTap`, `setShouldUseCompactResponses`, `setElementResponseAttributes`,
`setScreenshotQuality`, `setMjpegServerFramerate`, `setMjpegServerScreenshotQuality`, `setMjpegScalingFactor`,
`setKeyboardAutocorrection`, `setKeyboardPrediction`. They return `HasIOSSettings`, so they chain. Any other setting is
set by its name with `setSetting`. See [Settings and Contexts](../concepts/settings-and-contexts.md).

```java
--8<-- "XCUITestSnippets.java:settings"
```

## Deprecations

| API | Use instead |
|---|---|
| `ListensToSyslogMessages`, `IOSDriver.getSyslogClient()` (for removal) | BiDi `log.entryAdded`, see [Selenium interoperability](../selenium-bridge.md) |
| Capabilities that the XCUITest driver has removed: `appInstallStrategy`, `waitForQuiescence`, `simpleIsVisibleCheck`, `calendarAccessAuthorized`, `useSimpleBuildTest`, `launchWithIDB`, `includeDeviceCapsToSessionInfo` (no effect since XCUITest 5) | Nothing; for `waitForQuiescence` use `setWaitForIdleTimeout` |
| `webkitResponseTimeout` (both mixins) | `setWebviewConnectTimeout` |
| `IOSServerFlag` | `XCUITestServerFlag` (Appium 4) |
| `eventTimings` / `setEventTimings` | Nothing: Appium removed the capability, it has no effect |

## Requirements and Known Limitations

- The Appium server runs on macOS with Xcode. See the
  [system requirements](https://appium.github.io/appium-xcuitest-driver/latest/getting-started/system-requirements/)
  of the server driver for the supported Xcode and OS versions.
- The driver controls the device through WebDriverAgent. A simulator needs no signing. A real device needs a
  [provisioning profile](https://appium.github.io/appium-xcuitest-driver/latest/getting-started/provisioning-profile/)
  for WebDriverAgent (the `xcodeOrgId`, `xcodeSigningId` and `updatedWDABundleId` capabilities) or a prebuilt or
  preinstalled one.
- Web views are automated only if they are debuggable. On a real device turn on Settings, Safari, Advanced, Web Inspector.
- `shake`, the Touch ID methods and `mobile: setPermission` work on simulators only.
- `new IOSDriver(URL)` with the address of a running session is for debugging only.

## See Also

- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Safari driver](safari.md)
- [Flutter Integration driver](flutter-integration.md) for Flutter apps
- [Appium XCUITest driver documentation](https://appium.github.io/appium-xcuitest-driver)
