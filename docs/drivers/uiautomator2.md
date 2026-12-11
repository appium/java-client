# UiAutomator2 Driver

Automates native Android apps, WebViews and mobile browsers on emulators and real devices. It is the client of the
[Appium UiAutomator2 driver](https://appium.github.io/appium-uiautomator2-driver/); the prerequisites (JDK, Android
SDK, Appium server) are listed in its
[getting started guide](https://appium.github.io/appium-uiautomator2-driver/latest/getting-started/) and in the
[Appium installation guide](https://appium.io/docs/en/latest/quickstart/install/).

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` |
| Packages | `io.appium.java_client.android` and its subpackages (`options`, `nativekey`, `appmanagement`, `connection`, `geolocation`, ...) |
| Driver class | [`AndroidDriver`](../api/io/appium/java_client/android/AndroidDriver.html), shared with the [Espresso driver](espresso.md) |
| Options class | [`UiAutomator2Options`](../api/io/appium/java_client/android/options/UiAutomator2Options.html) |
| Locators | [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) |
| `automationName` | `UiAutomator2` |
| Platform | Android (`platformName` is `Android`) |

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

See [Installation](../getting-started/installation.md) for the Selenium dependencies and
[Transitive dependencies](../transitive-dependencies-management.md) to keep the dependency tree under control.

## Start a Session

`AndroidDriver` serves both Android server drivers; the options class decides which one starts.
`UiAutomator2Options` sets `platformName` to `Android` and `automationName` to `UiAutomator2`. Start the session with
the address of a running Appium server and always quit it.

```java
--8<-- "UiAutomator2Snippets.java:remote-session"
```

Let the client start the Appium server for the session with
[`AppiumServiceBuilder`](../api/io/appium/java_client/service/local/AppiumServiceBuilder.html). The server stops
when the driver quits.

```java
--8<-- "UiAutomator2Snippets.java:local-service"
```

To run several sessions on one server, or to keep it after `quit()`, build the
[`AppiumDriverLocalService`](../api/io/appium/java_client/service/local/AppiumDriverLocalService.html) yourself and
pass its URL. See [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

```java
--8<-- "UiAutomator2Snippets.java:own-service"
```

### Options

`UiAutomator2Options` has a method for the capabilities of the driver, named after the capability (`setAppPackage`,
`setAutoGrantPermissions`, ...), and a getter that returns an `Optional`. What each capability does and the values it
takes are in the [capabilities reference](https://appium.github.io/appium-uiautomator2-driver/latest/reference/capabilities/)
of the server driver, the methods are in the
[Javadoc of the options class](../api/io/appium/java_client/android/options/UiAutomator2Options.html). A capability
without a method goes through `setCapability(String, Object)`. See [Sessions and Options](../concepts/options.md)
for the options in general.

To automate a browser, set the browser name (`MobileBrowserType.CHROME`, `CHROMIUM` and so on) and leave `app` out.

```java
--8<-- "UiAutomator2Snippets.java:browser-options"
```

## Find Elements

`AndroidDriver` finds elements with the locators of [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html)
(`id`, `accessibilityId`, `className`, ...), the standard `By` ones and the strategies that only this driver has.

```java
--8<-- "UiAutomator2Snippets.java:locators"
```

| Locator | Strategy | Notes |
|---|---|---|
| `AppiumBy.id`, `accessibilityId`, `className` | `id`, `accessibility id`, `class name` | Fastest ones. An `id` without a package prefix gets the one of the app under test |
| `AppiumBy.androidPredicateString` | `-android predicate string` | Conditions on the attributes of one element. Needs the server driver 10.2.0+ |
| `AppiumBy.androidClassChain` | `-android class chain` | Steps through parents, children and siblings, with predicates. Needs the server driver 10.1.0+ |
| `By.xpath` | `xpath` | Slowest; use when nothing else fits |
| `AppiumBy.androidUIAutomator` | `-android uiautomator` | Deprecated: Google is going to remove `UiSelector` |

The predicate string and the class chain share one syntax of conditions, ``text == 'Login' AND clickable == true``.
A class chain is a `/`-separated list of steps (`**/` for any depth, ``[`predicate`]`` to filter, `[2]` for a position,
`..` and `^type` for the parent and the ancestors). Both strategies are described in the
[class chain guide](https://appium.github.io/appium-uiautomator2-driver/latest/guides/android-class-chain/) and the
[locator strategies reference](https://appium.github.io/appium-uiautomator2-driver/latest/reference/locator-strategies/)
of the server driver. See also [Finding Elements](../guides/locators.md).

### Replace UiSelector

Google is going to remove `UiSelector` and `UiScrollable` from the UiAutomator framework, after which the
`-android uiautomator` strategy stops working. The client has deprecated `AppiumBy.androidUIAutomator`,
`AppiumBy.ByAndroidUIAutomator` and the `uiAutomator` member of `@AndroidFindBy` and `@AndroidBy` since 11.1.0.
Find elements with the predicate string or the class chain, and scroll with `mobile: scroll` or
`mobile: scrollGesture` (see [below](#gestures-and-other-mobile-commands)). The server driver has a
[migration guide](https://appium.github.io/appium-uiautomator2-driver/latest/guides/migrating-from-uiscrollable/) with
the equivalent of every `UiSelector` method.

```java
--8<-- "UiAutomator2Snippets.java:ui-selector"
```

### Page Objects

The annotations of the Android platform are in `io.appium.java_client.pagefactory`: `@AndroidFindBy` (members `id`,
`accessibility`, `className`, `tagName`, `xpath`, `androidClassChain`, `androidPredicate` and the deprecated
`uiAutomator`), `@AndroidFindBys`, `@AndroidFindAll`, `@HowToUseLocators` and `@OverrideWidget`. `AppiumFieldDecorator`
picks them up when `platformName` of the session is `Android`. The engine, widgets and cross-platform pages are in
[Page objects](../Page-objects.md).

```java
--8<-- "UiAutomator2Snippets.java:page-object"
```

## Common Tasks

### Manage Apps

```java
--8<-- "UiAutomator2Snippets.java:apps"
```

[`ApplicationState`](../api/io/appium/java_client/appmanagement/ApplicationState.html) is one of `NOT_INSTALLED`,
`NOT_RUNNING`, `RUNNING_IN_BACKGROUND_SUSPENDED`, `RUNNING_IN_BACKGROUND` and `RUNNING_IN_FOREGROUND`.
`AndroidRemoveApplicationOptions` and `AndroidTerminateApplicationOptions` (in `appmanagement`) set the timeout and
whether to keep the data.

### Activities and the Current App

`getCurrentPackage()` and `currentActivity()` return what is on the screen. The client has no method that starts an
activity: use the `mobile: startActivity` command of the server driver.

```java
--8<-- "UiAutomator2Snippets.java:activities"
```

### Push and Pull Files

```java
--8<-- "UiAutomator2Snippets.java:files"
```

### Press Keys and Handle the Keyboard

```java
--8<-- "UiAutomator2Snippets.java:keyboard"
```

`KeyEvent` also takes a meta modifier (`withMetaModifier`) and flags (`withFlag`).

### Control the Device

```java
--8<-- "UiAutomator2Snippets.java:device"
```

`setLocation` takes an `AndroidGeoLocation` (altitude, satellites and speed on top of the coordinates) or a plain
`Location`. `toggleLocationServices`, `toggleWifi`, `toggleData` and `toggleAirplaneMode` flip the state;
`fingerPrint(id)` emulates a fingerprint scan with an enrolled id of an emulator.

### Clipboard and Battery

```java
--8<-- "UiAutomator2Snippets.java:clipboard"
```

```java
--8<-- "UiAutomator2Snippets.java:battery"
```

### Record the Screen

`stopRecordingScreen` returns the video Base64-encoded. `ScreenRecordingUploadOptions` (in `withUploadOptions` of the
start options) uploads it to a server instead.

```java
--8<-- "UiAutomator2Snippets.java:recording"
```

### Logs

`driver.manage().logs()` returns the logs of the session. The log types depend on the server driver, ask it with
`getAvailableLogTypes()`; the logcat of the device is the `logcat` type. Set the capabilities
`logcatFormat` and `logcatFilterSpecs` to shape it.

```java
--8<-- "UiAutomator2Snippets.java:logs"
```

!!! warning "Deprecated: logcat broadcast"
    `ListensToLogcatMessages` (`startLogcatBroadcast`, `addLogcatMessagesListener`, `getLogcatClient`, ...) is deprecated
    for removal since 11.1.0. The logs broadcasting web socket of the Appium drivers is going away: subscribe to the BiDi
    `log.entryAdded` event instead, see [Selenium interoperability](../selenium-bridge.md).

### Emulator Commands

These work on emulators only.

```java
--8<-- "UiAutomator2Snippets.java:emulator"
```

`makeGsmCall`, `setGsmSignalStrength`, `setGsmVoice`, `setNetworkSpeed` and `setPowerAC` complete the set.

### Switch Contexts

```java
--8<-- "UiAutomator2Snippets.java:contexts"
```

See [Settings and Contexts](../concepts/settings-and-contexts.md).

### Gestures and Other `mobile:` Commands

Gestures and the commands that have no method in the client go through `executeScript`. Their names and parameters are
in the [execute methods reference](https://appium.github.io/appium-uiautomator2-driver/latest/reference/execute-methods/)
of the server driver. [Gestures](../guides/gestures.md) compares them with W3C actions.

```java
--8<-- "UiAutomator2Snippets.java:mobile-commands"
```

### Interfaces of the Driver

`AndroidDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) (W3C commands, settings,
server events, [image comparison](../plugins/images.md), [driver scripts](../plugins/execute-driver.md)) and implements:

| Interface | What it gives |
|---|---|
| [`PressesKey`](../api/io/appium/java_client/android/nativekey/PressesKey.html) | `pressKey` and `longPressKey` with an Android `KeyEvent` |
| [`HidesKeyboard`](../api/io/appium/java_client/HidesKeyboard.html), [`HasOnScreenKeyboard`](../api/io/appium/java_client/HasOnScreenKeyboard.html) | Hide the keyboard, check whether it is shown |
| [`CanReplaceElementValue`](../api/io/appium/java_client/android/CanReplaceElementValue.html) | Replace the value of an element without typing |
| [`SupportsRotation`](../api/io/appium/java_client/remote/SupportsRotation.html) | Read and set the rotation and the orientation |
| [`SupportsContextSwitching`](../api/io/appium/java_client/remote/SupportsContextSwitching.html) | `context`, `getContext`, `getContextHandles` |
| [`SupportsLocation`](../api/io/appium/java_client/remote/SupportsLocation.html), [`SupportsExtendedGeolocationCommands`](../api/io/appium/java_client/android/geolocation/SupportsExtendedGeolocationCommands.html) | Read and mock the location, with altitude, satellites and speed |
| [`SupportsGpsStateManagement`](../api/io/appium/java_client/android/SupportsGpsStateManagement.html) | Toggle and check the location services |
| [`InteractsWithApps`](../api/io/appium/java_client/InteractsWithApps.html) | Install, activate, terminate, remove, query the state of an app |
| [`StartsActivity`](../api/io/appium/java_client/android/StartsActivity.html) | Current package and activity |
| [`HasAppStrings`](../api/io/appium/java_client/HasAppStrings.html) | The strings of the app in a language |
| [`PushesFiles`](../api/io/appium/java_client/PushesFiles.html), [`PullsFiles`](../api/io/appium/java_client/PullsFiles.html) | Copy files and folders to and from the device |
| [`LocksDevice`](../api/io/appium/java_client/LocksDevice.html) | Lock, unlock, check the lock |
| [`HasNotifications`](../api/io/appium/java_client/android/HasNotifications.html) | Open the notification shade |
| [`HasAndroidClipboard`](../api/io/appium/java_client/android/HasAndroidClipboard.html) | Read and write the clipboard (with a label) |
| [`HasNetworkConnection`](../api/io/appium/java_client/android/connection/HasNetworkConnection.html), [`SupportsNetworkStateManagement`](../api/io/appium/java_client/android/SupportsNetworkStateManagement.html) | Read and set the connection state; toggle Wi-Fi, data, airplane mode |
| [`HasBattery`](../api/io/appium/java_client/battery/HasBattery.html) | Battery level and state (`AndroidBatteryInfo`) |
| [`HasDeviceTime`](../api/io/appium/java_client/HasDeviceTime.html) | The time of the device |
| [`HasAndroidDeviceDetails`](../api/io/appium/java_client/android/HasAndroidDeviceDetails.html) | Display density and system bars |
| [`HasSupportedPerformanceDataType`](../api/io/appium/java_client/android/HasSupportedPerformanceDataType.html) | Performance data of an app |
| [`AuthenticatesByFinger`](../api/io/appium/java_client/android/AuthenticatesByFinger.html) | Emulate a fingerprint scan |
| [`CanRecordScreen`](../api/io/appium/java_client/screenrecording/CanRecordScreen.html) | Start and stop the screen recording |
| [`SupportsSpecialEmulatorCommands`](../api/io/appium/java_client/android/SupportsSpecialEmulatorCommands.html) | SMS, GSM calls, signal, network speed, power (emulators) |
| [`ExecuteCDPCommand`](../api/io/appium/java_client/ExecuteCDPCommand.html) | Chrome DevTools Protocol commands against the Chrome of the device |
| [`HasAndroidSettings`](../api/io/appium/java_client/android/HasAndroidSettings.html) | Typed shortcuts for the settings of the driver |
| [`ListensToLogcatMessages`](../api/io/appium/java_client/android/ListensToLogcatMessages.html) | Deprecated, see [Logs](#logs) |

## Settings

Settings change the behaviour of a running session. `AndroidDriver` has
[`HasAndroidSettings`](../api/io/appium/java_client/android/HasAndroidSettings.html) with a method for the most used
ones (`configuratorSetWaitForIdleTimeout`, `allowInvisibleElements`, `normalizeTagNames`, `setTrackScrollEvents`, ...)
and the [`Setting`](../api/io/appium/java_client/Setting.html) enum names more. Any setting of the
[settings reference](https://appium.github.io/appium-uiautomator2-driver/latest/reference/settings/) can be
passed by its name. The typed methods return `HasAndroidSettings`, so they chain.

```java
--8<-- "UiAutomator2Snippets.java:settings"
```

## Deprecations

| API | Use instead |
|---|---|
| `AppiumBy.androidUIAutomator`, `AppiumBy.ByAndroidUIAutomator`, `uiAutomator` of `@AndroidFindBy` and `@AndroidBy` | `AppiumBy.androidPredicateString` or `androidClassChain` (`androidPredicate`, `androidClassChain` of the annotations) |
| `ListensToLogcatMessages`, `AndroidDriver.getLogcatClient()` (for removal) | BiDi `log.entryAdded`, see [Selenium interoperability](../selenium-bridge.md) |
| `setSkipLogCapture`, `setClearSystemFiles`, `setEnablePerformanceLogging` of `UiAutomator2Options` | `setSkipLogcatCapture`; the Android driver never reads `clearSystemFiles`; `chromeLoggingPrefs` with `performance: ALL` |
| `AndroidServerFlag` | Not supported by Appium 4, see [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md) |
| `eventTimings` / `setEventTimings` | Nothing: Appium removed the capability, it has no effect |

## Requirements and Known Limitations

- The host needs a JDK, the Android SDK and `ANDROID_HOME`; the device needs Android 8 (API level 26) or newer for the
  driver versions 6.0.0 and later. The versions of the server driver and of Appium that go together are listed in its
  [getting started guide](https://appium.github.io/appium-uiautomator2-driver/latest/getting-started/).
- The class chain and predicate string locators need the server driver 10.1.0 and 10.2.0 or newer.
- `AndroidDriver` is not tied to one server driver: the types that the Espresso driver does not support (notifications,
  battery, `replaceElementValue`, `HasAndroidSettings`) exist on it too, see [Espresso](espresso.md#requirements-and-known-limitations).
- `HasAndroidSettings` covers some of the settings; the others need `setSetting(String, Object)`.
- `new AndroidDriver(URL, String)` with the address of a running session is for debugging only.

## See Also

- [Espresso driver](espresso.md), [Flutter Integration driver](flutter-integration.md), which builds on this driver
- [Page objects](../Page-objects.md), [Advanced `By` locators](../Advanced-By.md)
- [Selenium interoperability](../selenium-bridge.md), [Event listeners](../The-event_firing.md)
- [UiAutomator2 driver documentation](https://appium.github.io/appium-uiautomator2-driver/)
