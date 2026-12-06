# Espresso Driver

Automates native and hybrid Android apps with the Espresso test framework (grey-box testing, so it needs to know how
the app was built) and Jetpack Compose UIs. It is the client of the [Appium Espresso driver](https://appium.github.io/appium-espresso-driver/);
the prerequisites (JDK, Android SDK, Appium server) are listed in its
[getting started guide](https://appium.github.io/appium-espresso-driver/latest/getting-started/) and in the
[Appium installation guide](https://appium.io/docs/en/latest/quickstart/install/).

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` |
| Packages | `io.appium.java_client.android` and its subpackages (`options`, `nativekey`, `appmanagement`, ...) |
| Driver class | [`AndroidDriver`](../api/io/appium/java_client/android/AndroidDriver.html), shared with the [UiAutomator2 driver](uiautomator2.md) |
| Options class | [`EspressoOptions`](../api/io/appium/java_client/android/options/EspressoOptions.html) |
| Locators | [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) |
| `automationName` | `Espresso` |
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

There is no separate Espresso driver class: `AndroidDriver` starts the Espresso server driver when the options are
`EspressoOptions`, which set `platformName` to `Android` and `automationName` to `Espresso`. Start the session with the
address of a running Appium server and always quit it. The server driver builds its own helper app, the Espresso
server, with the tools and dependencies of your app and installs it on the device, so the first session is slow; raise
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

`EspressoOptions` has a method for the capabilities of the driver, named after the capability (`setAppPackage`,
`setForceEspressoRebuild`, ...), and a getter that returns an `Optional`. What each capability does and the values it
takes are in the [capabilities reference](https://appium.github.io/appium-espresso-driver/latest/reference/capabilities/)
of the server driver, the methods are in the
[Javadoc of the options class](../api/io/appium/java_client/android/options/EspressoOptions.html). A capability without
a method goes through `setCapability(String, Object)`. See [Sessions and Options](../concepts/options.md) for the
options in general.

`EspressoBuildConfig` describes how the server is built.

```java
--8<-- "EspressoSnippets.java:build-config"
```

`IntentOptions` sets the intent that starts the app.

```java
--8<-- "EspressoSnippets.java:intent"
```

## Find Elements

`AndroidDriver` finds elements with the locators of [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html), the
standard `By` ones and the Espresso matchers.

```java
--8<-- "EspressoSnippets.java:locators"
```

| Locator | Strategy | Notes |
|---|---|---|
| `AppiumBy.id`, `accessibilityId`, `className` | `id`, `accessibility id`, `class name` | `id` without a package prefix gets the one of the app under test |
| `AppiumBy.androidViewTag` | `-android viewtag` | The tag of a view (`tag name` is an alias) |
| `AppiumBy.androidViewMatcher` | `-android viewmatcher` | A JSON description of a Hamcrest matcher, for the views on the screen |
| `AppiumBy.androidDataMatcher` | `-android datamatcher` | The same syntax for the items of an `AdapterView`, also those that are off the screen |
| `By.xpath` | `xpath` | Evaluated on the page source; the slowest |

The matcher syntax (`name`, `args`, `class`, `scope`) is described in the
[locator strategies reference](https://appium.github.io/appium-espresso-driver/latest/reference/locator-strategies/)
and the [DataMatcher guide](https://appium.github.io/appium-espresso-driver/latest/guides/datamatcher-selector/) of the
server driver. Without `class`, the name is looked up in `org.hamcrest.Matchers`; the matchers for views are in
`androidx.test.espresso.matcher.ViewMatchers`, as the examples show. The predicate string, class chain and
`UiSelector` strategies of [UiAutomator2](uiautomator2.md#find-elements) do not exist in this driver.

### Page Objects

The annotations of the Android platform are in `io.appium.java_client.pagefactory`: `@AndroidFindBy` (members `id`,
`accessibility`, `className`, `tagName`, `xpath`, `androidViewMatcher`, `androidDataMatcher`), `@AndroidFindBys`,
`@AndroidFindAll`, `@HowToUseLocators` and `@OverrideWidget`. `AppiumFieldDecorator` picks them up when `platformName`
of the session is `Android`, for Espresso as well as for UiAutomator2. The engine, widgets and cross-platform pages are
in [Page objects](../Page-objects.md).

```java
--8<-- "EspressoSnippets.java:page-object"
```

## Common Tasks

### Manage Apps

```java
--8<-- "EspressoSnippets.java:apps"
```

### Control the Device

```java
--8<-- "EspressoSnippets.java:device"
```

### Record the Screen

`stopRecordingScreen` returns the video Base64-encoded.

```java
--8<-- "EspressoSnippets.java:recording"
```

### Espresso Commands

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

### Interfaces of the Driver

`AndroidDriver` is the same class as for UiAutomator2, so it has the same interfaces, listed in
[UiAutomator2](uiautomator2.md#interfaces-of-the-driver). The Espresso server driver implements most of the commands
behind them (keys, keyboard, apps, files, location, clipboard, network, screen recording, emulator commands, ...) but not
all, see below.

## Settings

`AndroidDriver` gets `HasSettings` from `AppiumDriver`. `HasAndroidSettings` of the class is written for UiAutomator2:
its methods (`configuratorSetWaitForIdleTimeout`, `allowInvisibleElements`, ...) set settings of that driver, while the
Espresso driver documents the `driver` setting only. Pass the names of the settings listed in the
[settings reference](https://appium.github.io/appium-espresso-driver/latest/reference/settings/) to
`setSetting(String, Object)`, as the Compose example above does with `driver`.

## Deprecations

| API | Use instead |
|---|---|
| `setUiautomator2ServerInstallTimeout`, `getUiautomator2ServerInstallTimeout` of `EspressoOptions` | `setEspressoServerLaunchTimeout`, `getEspressoServerLaunchTimeout` (the same capability) |
| `setSkipLogCapture` of `EspressoOptions` | `setSkipLogcatCapture` |
| `setMjpegServerPort`, `setMjpegScreenshotUrl` of `EspressoOptions` | Nothing: the Espresso driver does not define these capabilities |
| `ListensToLogcatMessages`, `AndroidDriver.getLogcatClient()` (for removal) | BiDi `log.entryAdded`, see [Selenium interoperability](../selenium-bridge.md) |
| `AndroidServerFlag` | Not supported by Appium 4, see [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md) |

## Requirements and Known Limitations

- The host needs a JDK, the Android SDK and `ANDROID_HOME`, and the JDK also builds the Espresso server app; the device
  needs Android 8 (API level 26) or newer for the driver versions 6.0.0 and later. The versions of the server driver
  and of Appium that go together, and the JDK that the server build needs, are listed in its
  [getting started guide](https://appium.github.io/appium-espresso-driver/latest/getting-started/).
- The versions of the build tools and dependencies of the Espresso server must match the ones of the app, otherwise the
  session cannot be created. Set them with `setEspressoBuildConfig`. The driver caches the server and rebuilds it when it
  does not match the app, or with `setForceEspressoRebuild(true)`.
- `AndroidDriver` has `getBatteryInfo`, `openNotifications`, `replaceElementValue` and the typed settings of
  `HasAndroidSettings`, but the Espresso server driver does not offer these commands, so the calls fail on the server.
  Use the [UiAutomator2](uiautomator2.md) driver for them.
- `EspressoBuildConfig` has setters for the tool versions and the extra dependencies. For the other keys of the server
  config (for example `composeSupport`, `shadeServer`) build it from JSON with `new EspressoBuildConfig(String)`, or
  pass the path of a config file on the server host to `setEspressoBuildConfig(String)`.
- The `text` locator strategy of the server driver (and its Compose counterpart) is `AppiumBy.androidText`, or the
  `androidText` member of `@AndroidFindBy`. It was added after the release 11.1.0: with 11.1.0 use `accessibilityId`
  or a `withText` view matcher instead.
- `new AndroidDriver(URL, String)` with the address of a running session is for debugging only.

## See Also

- [UiAutomator2 driver](uiautomator2.md)
- [Page objects](../Page-objects.md), [Advanced `By` locators](../Advanced-By.md)
- [Selenium interoperability](../selenium-bridge.md), [Event listeners](../The-event_firing.md)
- [Espresso driver documentation](https://appium.github.io/appium-espresso-driver/)
