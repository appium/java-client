# Espresso driver

Automates native and hybrid Android apps with the Espresso test framework (grey-box testing, so it needs to know how
the app was built) and Jetpack Compose UIs. It is the client of the [Appium Espresso driver](https://appium.github.io/appium-espresso-driver/);
the prerequisites (JDK, Android SDK, Appium server) are listed in its
[getting started guide](https://appium.github.io/appium-espresso-driver/latest/getting-started/) and in the
[Appium installation guide](https://appium.io/docs/en/latest/quickstart/install/).

## At a glance

| | |
|---|---|
| Artifact | `io.appium:espresso-driver` |
| Packages | `io.appium.java_client.drivers.espresso` and its subpackages (`options`, `pagefactory`, `nativekey`, ...) |
| Driver class | [`EspressoDriver`](../api/io/appium/java_client/drivers/espresso/EspressoDriver.html) |
| Options class | [`EspressoOptions`](../api/io/appium/java_client/drivers/espresso/options/EspressoOptions.html) |
| Locators | [`EspressoLocators`](../api/io/appium/java_client/drivers/espresso/EspressoLocators.html), `AppiumBy` |
| `automationName` | `Espresso` |
| Platform | Android (`platformName` is `Android`) |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:12.0.0-beta.1')
        implementation 'io.appium:espresso-driver'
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
        <artifactId>espresso-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The artifact brings the core `io.appium:java-client` with it. To keep the dependency tree under control, see
[Transitive dependencies](../transitive-dependencies-management.md).

## Start a session

The driver sets `platformName` and `automationName` when the options do not have them. Start the session with the
address of a running Appium server and always quit it. The driver builds its own helper app, the Espresso server, with the
tools and dependencies of your app and installs it on the device, so the first session is slow; raise
`espressoServerLaunchTimeout` if needed.

```java
--8<-- "EspressoSnippets.java:remote-session"
```

Let the client start the Appium server for the session with
[`AppiumServiceBuilder`](../api/io/appium/java_client/service/local/AppiumServiceBuilder.html). The server stops
when the driver quits.

```java
--8<-- "EspressoSnippets.java:local-service"
```

To keep the server after `quit()` or to share it between sessions, build the
[`AppiumDriverLocalService`](../api/io/appium/java_client/service/local/AppiumDriverLocalService.html) yourself and
pass its URL to the driver. See
[Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

### Options

`EspressoOptions` has a typed setter for the capabilities of the driver, each one with a getter returning an
`Optional`. The server driver documents them in its
[capabilities reference](https://appium.github.io/appium-espresso-driver/latest/reference/capabilities/). The most
used ones:

| Setter | Capability | Purpose |
|---|---|---|
| `setApp(String)` | `app` | Path or URL of the `.apk` to install and start |
| `setAppPackage(String)`, `setAppActivity(String)` | `appPackage`, `appActivity` | Start an installed app (or a given activity) |
| `setAppWaitActivity(String)` | `appWaitActivity` | Activity to wait for after the launch |
| `setIntentOptions(IntentOptions)` | `intentOptions` | The intent that starts the main activity |
| `setActivityOptions(ActivityOptions)` | `activityOptions` | Options of the launched activity, such as the display |
| `setUdid(String)` | `udid` | Serial of the device or emulator to use |
| `setDeviceName(String)` | `deviceName` | Not used to select the device: use `udid` or `avd` |
| `setAutoGrantPermissions(boolean)` | `autoGrantPermissions` | Grant the runtime permissions of the app on install |
| `setNoReset(boolean)`, `setFullReset(boolean)` | `noReset`, `fullReset` | Control the app state between sessions |
| `setNewCommandTimeout(Duration)` | `newCommandTimeout` | Idle time after which the server ends the session |
| `setSystemPort(int)` | `systemPort` | Host port that forwards to the Espresso server; unique per parallel session |
| `setEspressoServerLaunchTimeout(Duration)` | `espressoServerLaunchTimeout` | Time to wait for the Espresso server to start |
| `setForceEspressoRebuild(boolean)` | `forceEspressoRebuild` | Rebuild the server even if a matching one exists |
| `setShowGradleLog(boolean)` | `showGradleLog` | Show the output of the server build |
| `setEspressoBuildConfig(EspressoBuildConfig)` | `espressoBuildConfig` | Versions of the build tools, extra dependencies |
| `setSkipServerInstallation(boolean)` | `skipServerInstallation` | Do not install the Espresso server again |
| `setAppLocale(AppLocale)` | `appLocale` | Locale of the app under test |

The groups of the other options live in the subpackages of `...espresso.options` (`adb`, `app`, `avd`, `context`,
`locking`, `server`, `signing`, ...). A capability without a setter goes through `setCapability(String, Object)`.

`EspressoBuildConfig` describes how the server is built.

```java
--8<-- "EspressoSnippets.java:build-config"
```

`IntentOptions` sets the intent that starts the app.

```java
--8<-- "EspressoSnippets.java:intent"
```

## Find elements

`EspressoDriver` finds elements with the locators of [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html), the
standard `By` ones and the Espresso matchers of `EspressoLocators`.

```java
--8<-- "EspressoSnippets.java:locators"
```

| Locator | Strategy | Notes |
|---|---|---|
| `AppiumBy.id`, `accessibilityId`, `className` | `id`, `accessibility id`, `class name` | `id` without a package prefix gets the one of the app under test |
| `AppiumBy.of("text", value)` | `text` | Elements with exactly this text |
| `EspressoLocators.androidViewTag` | `-android viewtag` | The tag of a view (`tag name` is an alias) |
| `EspressoLocators.androidViewMatcher` | `-android viewmatcher` | A JSON description of a Hamcrest matcher, for the views on the screen |
| `EspressoLocators.androidDataMatcher` | `-android datamatcher` | The same syntax for the items of an `AdapterView`, also those that are off the screen |
| `By.xpath` | `xpath` | Evaluated on the page source; the slowest |

The matcher syntax (`name`, `args`, `class`, `scope`) is described in the
[locator strategies reference](https://appium.github.io/appium-espresso-driver/latest/reference/locator-strategies/)
and the [DataMatcher guide](https://appium.github.io/appium-espresso-driver/latest/guides/datamatcher-selector/) of the
server driver. Without `class`, the name is looked up in `org.hamcrest.Matchers`; the matchers for views are in
`androidx.test.espresso.matcher.ViewMatchers`, as the examples show.

### Page objects

The annotations of the driver are in `io.appium.java_client.drivers.espresso.pagefactory`: `@EspressoFindBy` (members
`id`, `accessibility`, `className`, `tagName`, `xpath`, `androidViewMatcher`, `androidDataMatcher`), `@EspressoFindBys`,
`@EspressoFindAll`, `@EspressoHowToUseLocators` and `@EspressoOverrideWidget`. `EspressoDriver` registers them, so
`AppiumFieldDecorator` picks them up. The engine, widgets and cross-platform pages are in
[Page objects](../Page-objects.md).

```java
--8<-- "EspressoSnippets.java:page-object"
```

## Common tasks

### Manage apps

```java
--8<-- "EspressoSnippets.java:apps"
```

### Control the device

```java
--8<-- "EspressoSnippets.java:device"
```

### Record the screen

`stopRecordingScreen` returns the video Base64-encoded.

```java
--8<-- "EspressoSnippets.java:recording"
```

### Espresso commands

The commands that have no method in the client go through `executeScript`. The ones of Espresso (`mobile: swipe`,
`mobile: isToastVisible`, `mobile: backdoor`, idling resources, ...) are in the
[execute methods reference](https://appium.github.io/appium-espresso-driver/latest/reference/execute-methods/)
of the server driver.

```java
--8<-- "EspressoSnippets.java:mobile-commands"
```

### Jetpack Compose

Compose elements are found after the `driver` setting is switched to `compose`. In this mode only the Compose locators
(`accessibility id`, `-android viewtag` for the test tag, `text`, `xpath`) work, and the elements of the other
mode cannot be mixed in. See the
[Jetpack Compose guide](https://appium.github.io/appium-espresso-driver/latest/guides/compose/).

```java
--8<-- "EspressoSnippets.java:compose"
```

### Interfaces of the driver

`EspressoDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) (W3C commands, settings,
server events) and implements:

| Interface | What it gives |
|---|---|
| [`PressesKey`](../api/io/appium/java_client/drivers/espresso/nativekey/PressesKey.html) | `pressKey` and `longPressKey` with an Android `KeyEvent` |
| [`HidesKeyboard`](../api/io/appium/java_client/drivers/espresso/HidesKeyboard.html), [`HasOnScreenKeyboard`](../api/io/appium/java_client/drivers/espresso/HasOnScreenKeyboard.html) | Hide the keyboard, check whether it is shown |
| [`SupportsRotation`](../api/io/appium/java_client/drivers/espresso/SupportsRotation.html) | Read and set the rotation and the orientation |
| [`SupportsContextSwitching`](../api/io/appium/java_client/contexts/SupportsContextSwitching.html) | `context`, `getContext`, `getContextHandles` |
| [`SupportsLocation`](../api/io/appium/java_client/drivers/espresso/SupportsLocation.html), [`SupportsExtendedGeolocationCommands`](../api/io/appium/java_client/drivers/espresso/geolocation/SupportsExtendedGeolocationCommands.html) | Read and mock the location, with altitude, satellites and speed |
| [`SupportsGpsStateManagement`](../api/io/appium/java_client/drivers/espresso/SupportsGpsStateManagement.html) | Toggle and check the location services |
| [`InteractsWithApps`](../api/io/appium/java_client/drivers/espresso/InteractsWithApps.html) | Install, activate, terminate, remove, query the state of an app |
| [`StartsActivity`](../api/io/appium/java_client/drivers/espresso/StartsActivity.html) | Current package and activity |
| [`HasAppStrings`](../api/io/appium/java_client/drivers/espresso/HasAppStrings.html) | The strings of the app in a language |
| [`PushesFiles`](../api/io/appium/java_client/drivers/espresso/PushesFiles.html), [`PullsFiles`](../api/io/appium/java_client/drivers/espresso/PullsFiles.html) | Copy files and folders to and from the device |
| [`LocksDevice`](../api/io/appium/java_client/drivers/espresso/LocksDevice.html) | Lock, unlock, check the lock |
| [`HasAndroidClipboard`](../api/io/appium/java_client/drivers/espresso/HasAndroidClipboard.html) | Read and write the clipboard (with a label) |
| [`HasNetworkConnection`](../api/io/appium/java_client/drivers/espresso/connection/HasNetworkConnection.html), [`SupportsNetworkStateManagement`](../api/io/appium/java_client/drivers/espresso/SupportsNetworkStateManagement.html) | Read and set the connection state; toggle Wi-Fi, data, airplane mode |
| [`HasDeviceTime`](../api/io/appium/java_client/drivers/espresso/HasDeviceTime.html) | The time of the device |
| [`HasAndroidDeviceDetails`](../api/io/appium/java_client/drivers/espresso/HasAndroidDeviceDetails.html) | Display density and system bars |
| [`HasSupportedPerformanceDataType`](../api/io/appium/java_client/drivers/espresso/HasSupportedPerformanceDataType.html) | Performance data of an app |
| [`AuthenticatesByFinger`](../api/io/appium/java_client/drivers/espresso/AuthenticatesByFinger.html) | Emulate a fingerprint scan |
| [`CanRecordScreen`](../api/io/appium/java_client/drivers/espresso/screenrecording/CanRecordScreen.html) | Start and stop the screen recording |
| [`SupportsSpecialEmulatorCommands`](../api/io/appium/java_client/drivers/espresso/SupportsSpecialEmulatorCommands.html) | SMS, GSM calls, signal, network speed, power (emulators) |
| [`ExecuteCDPCommand`](../api/io/appium/java_client/drivers/espresso/ExecuteCDPCommand.html) | Chrome DevTools Protocol commands against the Chrome of the device |
| [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html) | The page-factory registration of the driver |

## Settings

`EspressoDriver` gets `HasSettings` from `AppiumDriver`. There is no typed `AndroidSetting` or `HasAndroidSettings`
for this driver: pass the names of the settings listed in the
[settings reference](https://appium.github.io/appium-espresso-driver/latest/reference/settings/) to
`setSetting(String, Object)`, as the Compose example above does with `driver`.

## Requirements and known limitations

- The host needs a JDK, the Android SDK and `ANDROID_HOME`, and the JDK also builds the Espresso server app; the device
  needs Android 8 (API level 26) or newer for the driver versions 6.0.0 and later. The versions of the server driver
  and of Appium that go together, and the JDK that the server build needs, are listed in its
  [getting started guide](https://appium.github.io/appium-espresso-driver/latest/getting-started/).
- The versions of the build tools and dependencies of the Espresso server must match the ones of the app, otherwise the
  session cannot be created. Set them with `setEspressoBuildConfig`. The driver caches the server and rebuilds it when it
  does not match the app, or with `setForceEspressoRebuild(true)`.
- `EspressoDriver` does not implement `HasAndroidSettings`, `HasBattery`, `CanReplaceElementValue` and
  `HasNotifications`: the server driver does not offer these. Use `UiAutomator2Driver` for them.
- `EspressoBuildConfig` has setters for the tool versions and the extra dependencies; for the other keys of the server
  config (for example `composeSupport`, `shadeServer`) pass a JSON string or a path to a file to `setEspressoBuildConfig`.
- A page-object field with `@EspressoFindBy` is resolved for `EspressoDriver`. On a plain `AppiumDriver` the annotation
  is ignored with a warning.
- `new EspressoDriver(URL)` with the address of a running session is for debugging only.

!!! note "Coming from v11"
    `EspressoDriver` and `EspressoOptions` replace `AndroidDriver` with the Espresso automation name. The types are in
    `io.appium.java_client.drivers.espresso`. See the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).

## See also

- [UiAutomator2 driver](uiautomator2.md)
- [Page objects](../Page-objects.md), [Advanced `By` locators](../Advanced-By.md)
- [Selenium interoperability](../selenium-bridge.md), [Event listeners](../The-event_firing.md)
- [Espresso driver documentation](https://appium.github.io/appium-espresso-driver/)
