# UiAutomator2 driver

Automates native Android apps, WebViews and mobile browsers on emulators and real devices. It is the client of the
[Appium UiAutomator2 driver](https://appium.github.io/appium-uiautomator2-driver/); the prerequisites (JDK, Android
SDK, Appium server) are listed in its
[getting started guide](https://appium.github.io/appium-uiautomator2-driver/latest/getting-started/) and in the
[Appium installation guide](https://appium.io/docs/en/latest/quickstart/install/).

## At a glance

| | |
|---|---|
| Artifact | `io.appium:uiautomator2-driver` |
| Packages | `io.appium.java_client.drivers.uiautomator2` and its subpackages (`options`, `pagefactory`, `nativekey`, ...) |
| Driver class | [`UiAutomator2Driver`](../api/io/appium/java_client/drivers/uiautomator2/UiAutomator2Driver.html) |
| Options class | [`UiAutomator2Options`](../api/io/appium/java_client/drivers/uiautomator2/options/UiAutomator2Options.html) |
| Locators | [`UiAutomator2Locators`](../api/io/appium/java_client/drivers/uiautomator2/UiAutomator2Locators.html), `AppiumBy` |
| `automationName` | `UiAutomator2` |
| Platform | Android (`platformName` is `Android`) |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:12.0.0-beta.1')
        implementation 'io.appium:uiautomator2-driver'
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
        <artifactId>uiautomator2-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The artifact brings the core `io.appium:java-client` with it. To keep the dependency tree under control, see
[Transitive dependencies](../transitive-dependencies-management.md).

## Start a session

The driver sets `platformName` and `automationName` when the options do not have them. Start the session with the
address of a running Appium server and always quit it.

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

`UiAutomator2Options` has a typed setter for the capabilities of the driver, each one with a getter returning an
`Optional`. The server driver documents them in its
[capabilities reference](https://appium.github.io/appium-uiautomator2-driver/latest/reference/capabilities/). The most
used ones:

| Setter | Capability | Purpose |
|---|---|---|
| `setApp(String)` | `app` | Path or URL of the app to install and start |
| `setAppPackage(String)`, `setAppActivity(String)` | `appPackage`, `appActivity` | Start an installed app (or a given activity) |
| `setAppWaitActivity(String)` | `appWaitActivity` | Activity to wait for after the launch |
| `setDeviceName(String)` | `deviceName` | Not used to select the device: use `udid` (real device) or `avd` (emulator) |
| `setUdid(String)` | `udid` | Serial of the device or emulator to use |
| `setAvd(String)`, `setAvdLaunchTimeout(Duration)` | `avd`, `avdLaunchTimeout` | Start an emulator by AVD name |
| `setAutoGrantPermissions(boolean)` | `autoGrantPermissions` | Grant the runtime permissions of the app on install |
| `setNoReset(boolean)`, `setFullReset(boolean)` | `noReset`, `fullReset` | Control the app state between sessions |
| `setNewCommandTimeout(Duration)` | `newCommandTimeout` | Idle time after which the server ends the session |
| `setSystemPort(int)` | `systemPort` | Host port that forwards to the UiAutomator2 server; unique per parallel session |
| `setSkipServerInstallation(boolean)` | `skipServerInstallation` | Do not install the UiAutomator2 server apps again |
| `setChromedriverExecutable(String)` | `chromedriverExecutable` | Chromedriver for WebView and browser sessions |
| `setAutoWebview(boolean)` | `autoWebview` | Switch to the first WebView context on start |
| `setOrientation(ScreenOrientation)` | `orientation` | Initial screen orientation |
| `setLocale(String)`, `setLanguage(String)` | `locale`, `language` | Locale of the device |

Options of one group live in the subpackages of `...uiautomator2.options` (`adb`, `app`, `avd`, `context`, `locking`,
`server`, `signing`, ...). A capability without a setter goes through `setCapability(String, Object)`.

To automate a browser, set the browser name (`UiAutomator2Options.BROWSER_CHROME`, `BROWSER_CHROMIUM` or
`BROWSER_DEFAULT`) and leave `app` out.

```java
--8<-- "UiAutomator2Snippets.java:browser-options"
```

## Find elements

`UiAutomator2Driver` finds elements with the locators of [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html)
(`id`, `accessibilityId`, `className`, ...), the standard `By` ones and the strategies that only this driver has, which
are in `UiAutomator2Locators`.

```java
--8<-- "UiAutomator2Snippets.java:locators"
```

| Locator | Strategy | Notes |
|---|---|---|
| `AppiumBy.id`, `accessibilityId`, `className` | `id`, `accessibility id`, `class name` | Fastest ones. An `id` without a package prefix gets the one of the app under test |
| `UiAutomator2Locators.androidPredicateString` | `-android predicate string` | Conditions on the attributes of one element |
| `UiAutomator2Locators.androidClassChain` | `-android class chain` | Steps through parents, children and siblings, with predicates |
| `By.xpath` | `xpath` | Slowest; use when nothing else fits |
| `UiAutomator2Locators.androidUIAutomator` | `-android uiautomator` | Deprecated: Google is going to remove `UiSelector` |

The strategies are described in the
[locator strategies reference](https://appium.github.io/appium-uiautomator2-driver/latest/reference/locator-strategies/)
of the server driver. Prefer the predicate string and the class chain over `UiSelector`.

```java
--8<-- "UiAutomator2Snippets.java:ui-selector"
```

### Page objects

The annotations of the driver are in `io.appium.java_client.drivers.uiautomator2.pagefactory`:
`@UiAutomator2FindBy` (members `id`, `accessibility`, `className`, `tagName`, `xpath`, `androidClassChain`,
`androidPredicate` and the deprecated `uiAutomator`), `@UiAutomator2FindBys`, `@UiAutomator2FindAll`,
`@UiAutomator2HowToUseLocators` and `@UiAutomator2OverrideWidget`. `UiAutomator2Driver` registers them, so
`AppiumFieldDecorator` picks them up. The engine, widgets and cross-platform pages are in [Page objects](../Page-objects.md).

```java
--8<-- "UiAutomator2Snippets.java:page-object"
```

## Common tasks

### Manage apps

```java
--8<-- "UiAutomator2Snippets.java:apps"
```

[`ApplicationState`](../api/io/appium/java_client/drivers/uiautomator2/appmanagement/ApplicationState.html) is one of
`NOT_INSTALLED`, `NOT_RUNNING`, `RUNNING_IN_BACKGROUND_SUSPENDED`, `RUNNING_IN_BACKGROUND` and `RUNNING_IN_FOREGROUND`.
`getCurrentPackage()` and `currentActivity()` return what is on the screen.

### Push and pull files

```java
--8<-- "UiAutomator2Snippets.java:files"
```

### Press keys and handle the keyboard

```java
--8<-- "UiAutomator2Snippets.java:keyboard"
```

### Control the device

```java
--8<-- "UiAutomator2Snippets.java:device"
```

### Record the screen

`stopRecordingScreen` returns the video Base64-encoded. `ScreenRecordingUploadOptions` (in `withUploadOptions` of the
start options) uploads it to a server instead.

```java
--8<-- "UiAutomator2Snippets.java:recording"
```

### Emulator commands

These work on emulators only.

```java
--8<-- "UiAutomator2Snippets.java:emulator"
```

### Switch contexts

```java
--8<-- "UiAutomator2Snippets.java:contexts"
```

### Gestures and other `mobile:` commands

Gestures and the commands that have no method in the client go through `executeScript`. Their names and parameters are
in the [execute methods reference](https://appium.github.io/appium-uiautomator2-driver/latest/reference/execute-methods/)
of the server driver.

```java
--8<-- "UiAutomator2Snippets.java:mobile-commands"
```

### Interfaces of the driver

`UiAutomator2Driver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) (W3C commands, settings,
server events) and implements:

| Interface | What it gives |
|---|---|
| [`PressesKey`](../api/io/appium/java_client/drivers/uiautomator2/nativekey/PressesKey.html) | `pressKey` and `longPressKey` with an Android `KeyEvent` |
| [`HidesKeyboard`](../api/io/appium/java_client/drivers/uiautomator2/HidesKeyboard.html), [`HasOnScreenKeyboard`](../api/io/appium/java_client/drivers/uiautomator2/HasOnScreenKeyboard.html) | Hide the keyboard, check whether it is shown |
| [`CanReplaceElementValue`](../api/io/appium/java_client/drivers/uiautomator2/CanReplaceElementValue.html) | Replace the value of an element without typing |
| [`SupportsRotation`](../api/io/appium/java_client/drivers/uiautomator2/SupportsRotation.html) | Read and set the rotation and the orientation |
| [`SupportsContextSwitching`](../api/io/appium/java_client/contexts/SupportsContextSwitching.html) | `context`, `getContext`, `getContextHandles` |
| [`SupportsLocation`](../api/io/appium/java_client/drivers/uiautomator2/SupportsLocation.html), [`SupportsExtendedGeolocationCommands`](../api/io/appium/java_client/drivers/uiautomator2/geolocation/SupportsExtendedGeolocationCommands.html) | Read and mock the location, with altitude, satellites and speed |
| [`SupportsGpsStateManagement`](../api/io/appium/java_client/drivers/uiautomator2/SupportsGpsStateManagement.html) | Toggle and check the location services |
| [`InteractsWithApps`](../api/io/appium/java_client/drivers/uiautomator2/InteractsWithApps.html) | Install, activate, terminate, remove, query the state of an app |
| [`StartsActivity`](../api/io/appium/java_client/drivers/uiautomator2/StartsActivity.html) | Current package and activity |
| [`HasAppStrings`](../api/io/appium/java_client/drivers/uiautomator2/HasAppStrings.html) | The strings of the app in a language |
| [`PushesFiles`](../api/io/appium/java_client/drivers/uiautomator2/PushesFiles.html), [`PullsFiles`](../api/io/appium/java_client/drivers/uiautomator2/PullsFiles.html) | Copy files and folders to and from the device |
| [`LocksDevice`](../api/io/appium/java_client/drivers/uiautomator2/LocksDevice.html) | Lock, unlock, check the lock |
| [`HasNotifications`](../api/io/appium/java_client/drivers/uiautomator2/HasNotifications.html) | Open the notification shade |
| [`HasAndroidClipboard`](../api/io/appium/java_client/drivers/uiautomator2/HasAndroidClipboard.html) | Read and write the clipboard (with a label) |
| [`HasNetworkConnection`](../api/io/appium/java_client/drivers/uiautomator2/connection/HasNetworkConnection.html), [`SupportsNetworkStateManagement`](../api/io/appium/java_client/drivers/uiautomator2/SupportsNetworkStateManagement.html) | Read and set the connection state; toggle Wi-Fi, data, airplane mode |
| [`HasBattery`](../api/io/appium/java_client/drivers/uiautomator2/battery/HasBattery.html) | Battery level and state (`AndroidBatteryInfo`) |
| [`HasDeviceTime`](../api/io/appium/java_client/drivers/uiautomator2/HasDeviceTime.html) | The time of the device |
| [`HasAndroidDeviceDetails`](../api/io/appium/java_client/drivers/uiautomator2/HasAndroidDeviceDetails.html) | Display density and system bars |
| [`HasSupportedPerformanceDataType`](../api/io/appium/java_client/drivers/uiautomator2/HasSupportedPerformanceDataType.html) | Performance data of an app |
| [`AuthenticatesByFinger`](../api/io/appium/java_client/drivers/uiautomator2/AuthenticatesByFinger.html) | Emulate a fingerprint scan |
| [`CanRecordScreen`](../api/io/appium/java_client/drivers/uiautomator2/screenrecording/CanRecordScreen.html) | Start and stop the screen recording |
| [`SupportsSpecialEmulatorCommands`](../api/io/appium/java_client/drivers/uiautomator2/SupportsSpecialEmulatorCommands.html) | SMS, GSM calls, signal, network speed, power (emulators) |
| [`ExecuteCDPCommand`](../api/io/appium/java_client/drivers/uiautomator2/ExecuteCDPCommand.html) | Chrome DevTools Protocol commands against the Chrome of the device |
| [`HasAndroidSettings`](../api/io/appium/java_client/drivers/uiautomator2/HasAndroidSettings.html) | Typed shortcuts for the settings of the driver |
| [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html) | The page-factory registration of the driver |

## Settings

Settings change the behaviour of a running session. `UiAutomator2Driver` has
[`HasAndroidSettings`](../api/io/appium/java_client/drivers/uiautomator2/HasAndroidSettings.html) with a method for
the most used ones (`configuratorSetWaitForIdleTimeout`, `allowInvisibleElements`, `normalizeTagNames`, ...) and
[`AndroidSetting`](../api/io/appium/java_client/drivers/uiautomator2/AndroidSetting.html) for the others. Any setting of
the [settings reference](https://appium.github.io/appium-uiautomator2-driver/latest/reference/settings/) can be
passed by its name.

```java
--8<-- "UiAutomator2Snippets.java:settings"
```

## Requirements and known limitations

- The host needs a JDK, the Android SDK and `ANDROID_HOME`; the device needs Android 8 (API level 26) or newer for the
  driver versions 6.0.0 and later. The versions of the server driver and of Appium that go together are listed in its
  [getting started guide](https://appium.github.io/appium-uiautomator2-driver/latest/getting-started/).
- `UiSelector` (`androidUIAutomator`, `uiAutomator` of `@UiAutomator2FindBy`) is deprecated in the client. Google is
  going to remove it from UiAutomator, so locators that use it will stop working.
- `HasAndroidSettings` covers some of the settings; the others need `setSetting(String, Object)`.
- A page-object field with `@UiAutomator2FindBy` is resolved for `UiAutomator2Driver` (and the drivers that extend it).
  On a plain `AppiumDriver` the annotation is ignored with a warning.
- `new UiAutomator2Driver(URL)` with the address of a running session is for debugging only.

!!! note "Coming from v11"
    `UiAutomator2Driver` replaces `AndroidDriver` for this server driver, and the types of
    `io.appium.java_client.android` are in `io.appium.java_client.drivers.uiautomator2`. See the
    [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).

## See also

- [Espresso driver](espresso.md), [Flutter Integration driver](flutter-integration.md), which builds on this driver
- [Page objects](../Page-objects.md), [Advanced `By` locators](../Advanced-By.md)
- [Selenium interoperability](../selenium-bridge.md), [Event listeners](../The-event_firing.md)
- [UiAutomator2 driver documentation](https://appium.github.io/appium-uiautomator2-driver/)
