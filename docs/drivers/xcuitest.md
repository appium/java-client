# XCUITest Driver

The XCUITest driver automates native iOS, iPadOS and tvOS apps, web views and Safari on a simulator or a real device.
`XCUITestDriver` is the Java client of the [Appium XCUITest driver](https://appium.github.io/appium-xcuitest-driver);
the prerequisites of the server side (macOS, Xcode, WebDriverAgent) are described in its
[system requirements](https://appium.github.io/appium-xcuitest-driver/latest/getting-started/system-requirements/)
and in the [Appium requirements](https://appium.io/docs/en/latest/quickstart/requirements/).

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:xcuitest-driver` |
| Packages | `io.appium.java_client.drivers.xcuitest` and its subpackages |
| Driver class | [`XCUITestDriver`](../api/io/appium/java_client/drivers/xcuitest/XCUITestDriver.html) |
| Options class | [`XCUITestOptions`](../api/io/appium/java_client/drivers/xcuitest/options/XCUITestOptions.html) |
| Appium driver (`automationName`) | `XCUITest` (the client sends `XCuiTest`, the server compares it case-insensitively) |
| Platform (`platformName`) | `iOS` by default; `tvOS` is set explicitly |

## Installation

Import the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:xcuitest-driver'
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
        <artifactId>xcuitest-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The artifact brings the core `io.appium:java-client` (and with it `selenium-api`). Nothing else is needed for the
examples on this page.

!!! note "Coming from v11"
    The iOS classes of v11 are in this module under new names. See the
    [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).

## Start a Session

Create the options, pass them to the driver with the Appium server URL, and always quit the driver.

```java
--8<-- "XCUITestSnippets.java:session"
```

Let the client start a local Appium server for the test with `AppiumServiceBuilder`. The driver accepts the service
(or the builder) in place of the URL. See [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

```java
--8<-- "XCUITestSnippets.java:service"
```

The server flag of the driver (`--driver-xcuitest-webdriveragent-port`) has a typed name:

```java
--8<-- "XCUITestSnippets.java:server-flag"
```

### Options

`XCUITestOptions` has a method for the capabilities of the driver, named after the capability (`setBundleId`,
`autoAcceptAlerts`, ...), and a getter that returns an `Optional`. What each capability does and the values it takes
are in the [capabilities reference](https://appium.github.io/appium-xcuitest-driver/latest/reference/capabilities/) of
the server driver, the methods are in the [Javadoc of the options
class](../api/io/appium/java_client/drivers/xcuitest/options/XCUITestOptions.html). A capability without a method goes
through `setCapability(String, Object)`. The methods are grouped in the mixins of the
[`options`](../api/io/appium/java_client/drivers/xcuitest/options/package-summary.html) packages.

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

The locators of the driver are in
[`XCUITestLocators`](../api/io/appium/java_client/drivers/xcuitest/XCUITestLocators.html), which extends `AppiumBy`.
The strategies that every driver shares (`accessibilityId`, `className`, `id`, `name`) are in
[`AppiumBy`](../api/io/appium/java_client/AppiumBy.html).

| Locator | Strategy | Example value |
|---|---|---|
| `AppiumBy.accessibilityId(String)` | `accessibility id` | `Login` (the `name` attribute) |
| `AppiumBy.className(String)` | `class name` | `XCUIElementTypeButton` |
| `XCUITestLocators.iOSNsPredicateString(String)` | `-ios predicate string` | ``label == 'Login' AND visible == 1`` |
| `XCUITestLocators.iOSClassChain(String)` | `-ios class chain` | ``**/XCUIElementTypeCell[`label BEGINSWITH 'Item'`]`` |
| `By.xpath(String)` | `xpath` | `//XCUIElementTypeButton` |

```java
--8<-- "XCUITestSnippets.java:locators"
```

Prefer the accessibility id, the predicate and the class chain over XPath: they are evaluated by XCTest and are much
faster. The syntax is described in the server docs for the
[predicate](https://appium.github.io/appium-xcuitest-driver/latest/reference/ios-predicate/) and the
[class chain](https://appium.github.io/appium-xcuitest-driver/latest/reference/ios-class-chain/) strategies.

### Page Objects

`XCUITestDriver` registers its annotations for `AppiumFieldDecorator`. The annotations are in
`io.appium.java_client.drivers.xcuitest.pagefactory`:

| Annotation | Use |
|---|---|
| `@XCUITestFindBy` | One locator (`accessibility`, `iOSNsPredicate`, `iOSClassChain`, `id`, `className`, `tagName`, `xpath`); repeat it to chain locators |
| `@XCUITestFindBys` | Chained `@XCUITestBy` locators |
| `@XCUITestFindAll` | Any of the `@XCUITestBy` locators |
| `@XCUITestHowToUseLocators` | How several `@XCUITestFindBy` annotations of a field combine |
| `@XCUITestOverrideWidget` | The widget class for the platform |

```java
--8<-- "XCUITestSnippets.java:page-object"
```

See [Page objects](../Page-objects.md) for widgets, timeouts and the other annotations.

## Common Tasks

`XCUITestDriver` has typed methods for the frequent commands. For the others, call a
[`mobile:` extension](https://appium.github.io/appium-xcuitest-driver/latest/reference/execute-methods/) with
`driver.executeScript(name, Map)`.

### Manage Apps

```java
--8<-- "XCUITestSnippets.java:apps"
```

`queryAppState` returns an [`ApplicationState`](../api/io/appium/java_client/drivers/xcuitest/appmanagement/ApplicationState.html).

### Alerts

`driver.switchTo().alert()` returns an alert that the driver implements with the WebDriver alert commands. To press a
named button, use `mobile: alert`.

```java
--8<-- "XCUITestSnippets.java:alerts"
```

### Gestures and Buttons

The gestures are `mobile:` extensions that take the element id and the arguments of the server docs.

```java
--8<-- "XCUITestSnippets.java:gestures"
```

### Device State, Biometrics and Permissions

```java
--8<-- "XCUITestSnippets.java:device"
```

`mobile: setPermission` and the Touch ID methods work on simulators. Permissions other than the location ones need
[applesimutils](https://github.com/wix/AppleSimulatorUtils) on the Appium host.

### Files

The remote path of a file inside an app container is `@<bundle id>:<container type>/<path>` (`documents` on a real device); see the
[file transfer guide](https://appium.github.io/appium-xcuitest-driver/latest/guides/file-transfer/).

```java
--8<-- "XCUITestSnippets.java:files"
```

### Screen Recording

```java
--8<-- "XCUITestSnippets.java:recording"
```

### Interfaces of the Driver

`XCUITestDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) and implements:

| Interface | What it gives |
|---|---|
| [`InteractsWithApps`](../api/io/appium/java_client/drivers/xcuitest/InteractsWithApps.html) | `installApp`, `isAppInstalled`, `removeApp`, `activateApp`, `terminateApp`, `queryAppState`, `runAppInBackground` |
| [`SupportsContextSwitching`](../api/io/appium/java_client/contexts/SupportsContextSwitching.html) | `context`, `getContextHandles`, `getContext` |
| [`SupportsRotation`](../api/io/appium/java_client/drivers/xcuitest/SupportsRotation.html) | `rotate` and `rotation`, `getOrientation` |
| [`SupportsLocation`](../api/io/appium/java_client/drivers/xcuitest/SupportsLocation.html) | `getLocation`, `setLocation` |
| [`HidesKeyboard`](../api/io/appium/java_client/drivers/xcuitest/HidesKeyboard.html), [`HidesKeyboardWithKeyName`](../api/io/appium/java_client/drivers/xcuitest/HidesKeyboardWithKeyName.html) | `hideKeyboard()`, `hideKeyboard(keyName)` |
| [`HasOnScreenKeyboard`](../api/io/appium/java_client/drivers/xcuitest/HasOnScreenKeyboard.html) | `isKeyboardShown` |
| [`HasDeviceTime`](../api/io/appium/java_client/drivers/xcuitest/HasDeviceTime.html) | `getDeviceTime` |
| [`HasAppStrings`](../api/io/appium/java_client/drivers/xcuitest/HasAppStrings.html) | `getAppStringMap` |
| [`LocksDevice`](../api/io/appium/java_client/drivers/xcuitest/LocksDevice.html) | `lockDevice`, `unlockDevice`, `isDeviceLocked` |
| [`ShakesDevice`](../api/io/appium/java_client/drivers/xcuitest/ShakesDevice.html) | `shake` (simulator only) |
| [`PerformsTouchID`](../api/io/appium/java_client/drivers/xcuitest/PerformsTouchID.html) | `performTouchID`, `toggleTouchIDEnrollment` (simulator only) |
| [`PullsFiles`](../api/io/appium/java_client/drivers/xcuitest/PullsFiles.html), [`PushesFiles`](../api/io/appium/java_client/drivers/xcuitest/PushesFiles.html) | `pullFile`, `pullFolder`, `pushFile` |
| [`HasXCUITestClipboard`](../api/io/appium/java_client/drivers/xcuitest/HasXCUITestClipboard.html) | Clipboard as text, image or URL |
| [`HasBattery`](../api/io/appium/java_client/drivers/xcuitest/battery/HasBattery.html) | `getBatteryInfo` (level and state) |
| [`CanRecordScreen`](../api/io/appium/java_client/drivers/xcuitest/screenrecording/CanRecordScreen.html) | `startRecordingScreen`, `stopRecordingScreen` |
| [`HasXCUITestSettings`](../api/io/appium/java_client/drivers/xcuitest/HasXCUITestSettings.html) | Typed settings, see below |
| [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html) | The page factory annotations of the driver |

## Settings

`HasXCUITestSettings` has typed methods for the most used
[settings](https://appium.github.io/appium-xcuitest-driver/latest/reference/settings/) of the driver
(`XCUITestSetting` names them): `nativeWebTap`, `setShouldUseCompactResponses`, `setElementResponseAttributes`,
`setScreenshotQuality`, `setMjpegServerFramerate`, `setMjpegServerScreenshotQuality`, `setMjpegScalingFactor`,
`setKeyboardAutocorrection`, `setKeyboardPrediction`. Any other setting is set by its name with `setSetting`.

```java
--8<-- "XCUITestSnippets.java:settings"
```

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
- The overloads of `installApp`, `removeApp`, `activateApp` and `terminateApp` that take an options object accept
  [`BaseInstallApplicationOptions`](../api/io/appium/java_client/drivers/xcuitest/appmanagement/BaseInstallApplicationOptions.html)
  and its siblings, which are abstract and have no ready implementation in the module. Use the overloads without
  options, or call the `mobile:` extension.
- The module has no typed API for the BiDi events of the driver.

## See Also

- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Safari driver](safari.md)
- [Flutter Integration driver](flutter-integration.md) for Flutter apps
- [Appium XCUITest driver documentation](https://appium.github.io/appium-xcuitest-driver)
- [v11 to v12 migration guide](../v11-to-v12-migration-guide.md)
