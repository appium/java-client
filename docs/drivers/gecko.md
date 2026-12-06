# Gecko driver

`GeckoDriver` automates Firefox and other Gecko-based browsers, on the machine that runs Appium and on Android. It
talks to the [Appium Gecko driver](https://appium.github.io/appium-geckodriver) on the server, which wraps Mozilla's
`geckodriver`.

Install the driver on the server first, see the
[getting started guide](https://appium.github.io/appium-geckodriver/latest/getting-started/) of the server driver for
its requirements (Firefox and the `geckodriver` binary).

## At a glance

| | |
|---|---|
| Artifact | `io.appium:gecko-driver` |
| Package | `io.appium.java_client.drivers.gecko` |
| Driver class | [`GeckoDriver`](../api/io/appium/java_client/drivers/gecko/GeckoDriver.html) |
| Options class | [`GeckoOptions`](../api/io/appium/java_client/drivers/gecko/options/GeckoOptions.html) |
| Appium driver name | `gecko` (automation name `Gecko`, set by `GeckoOptions`) |
| Platform | Firefox on macOS, Windows and Linux; Firefox and Gecko-based webviews on Android |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:12.0.0-beta.1')
        implementation 'io.appium:gecko-driver'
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
        <artifactId>gecko-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The module brings the core `io.appium:java-client` with it. Install the driver on the server with
`appium driver install gecko`.

## Start a session

```java
--8<-- "GeckoSnippets.java:session"
```

`GeckoOptions` sets the automation name for you. The most used options:

| Method | Capability | Notes |
|---|---|---|
| `setPlatformName(String)` | `platformName` | The OS of the host that runs the browser: `mac`, `linux` or `windows`. Also when you test on Android. |
| `withBrowserName(String)` | `browserName` | The server driver changes any value to `firefox`. |
| `setMozFirefoxOptions(Map)` | `moz:firefoxOptions` | `binary`, `args`, `prefs`, and the Android options. See [MDN](https://developer.mozilla.org/en-US/docs/Web/WebDriver/Reference/Capabilities/firefoxOptions). |
| `setVerbosity(Verbosity)` | `appium:verbosity` | `DEBUG` or `TRACE`, the logging of `geckodriver`. |
| `setSystemPort(int)` | `appium:systemPort` | The port of `geckodriver`, unique for each session. Without it the server uses the first free port from 5200 to 5300. |
| `setNoReset(boolean)` | `appium:noReset` | `true` connects to a running browser instead of starting one. |
| `setMarionettePort(int)` | `appium:marionettePort` | The Marionette port of that browser, 2828 when `noReset` is set. |
| `setAndroidStorage(String)` | `appium:androidStorage` | `auto`, `app`, `internal` or `sdcard`. Deprecated by `geckodriver`. |

The options class also takes the W3C options `setAcceptInsecureCerts`, `setPageLoadStrategy`, `setProxy`,
`setWindowRect`, `setUnhandledPromptBehavior`, `setBrowserVersion` and
`setNewCommandTimeout`. The full list is in the
[capabilities reference](https://appium.github.io/appium-geckodriver/latest/reference/capabilities/) of the server driver.

A capability that the class has no method for goes through `options.setCapability(name, value)`; a name without a
vendor prefix gets `appium:` added. For example `options.setCapability("geckodriverExecutable", path)` sets
`appium:geckodriverExecutable`, which the server accepts only when it runs with
`--allow-insecure gecko:custom_geckodriver_executable`.

Options in one place:

```java
--8<-- "GeckoSnippets.java:options"
```

## Find elements

The locators are the ones of the W3C WebDriver: CSS selector, link text, partial link text, tag name and XPath. The
server driver defines no other strategies.

```java
--8<-- "GeckoSnippets.java:find"
```

!!! warning
    Use Selenium's `By.id` and `By.name`, not `AppiumBy.id` and `AppiumBy.name`. `By.id("main")` is sent to the server as
    the CSS selector `#main`. `AppiumBy.id` sends the `id` strategy itself. The server driver lets `id` and `name`
    reach `geckodriver`, which rejects them (a comment in the driver source says so), so the lookup fails.

## Common tasks

### Open a page and work with it

`GeckoDriver` is a Selenium `WebDriver`, so the page API is the one you know: navigation, forms, scripts, screenshots.

```java
--8<-- "GeckoSnippets.java:page"
```

### Test in Firefox on Android

Set the Android options in `moz:firefoxOptions`. The platform name stays the OS of the host.

```java
--8<-- "GeckoSnippets.java:android"
```

The device needs `adb` access, see the [Android guide](https://appium.github.io/appium-geckodriver/latest/guides/android/)
of the server driver. `geckodriver` rejects `noReset` together with `androidPackage`.

### Attach to a running Firefox

Start Firefox with the `-marionette` flag, then connect with `noReset`.

```java
--8<-- "GeckoSnippets.java:existing"
```

### Call the Firefox-specific endpoints

The server driver adds endpoints for the browsing context (`content` or `chrome`), for installing and uninstalling
add-ons and for a full-page screenshot. The client has no methods for them. Register the route and call it by name:

```java
--8<-- "GeckoSnippets.java:endpoints"
```

The routes and parameters are listed in the
[endpoints reference](https://appium.github.io/appium-geckodriver/latest/reference/endpoints/). They are not covered
by the tests of this module.

### Implemented interfaces

`GeckoDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) and adds one interface.

| Interface | What it gives |
|---|---|
| `WebDriver`, `JavascriptExecutor`, `TakesScreenshot`, `PrintsPage`, `Interactive`, `HasCapabilities` | The Selenium API of a session |
| [`ExecutesMethod`](../api/io/appium/java_client/ExecutesMethod.html) | `execute(name, parameters)` for any command the client knows |
| [`CanAddCommands`](../api/io/appium/java_client/CanAddCommands.html) | `addCommands`, the way to register routes of the server (plugins, extra endpoints) |
| [`HasSettings`](../api/io/appium/java_client/settings/HasSettings.html) | Appium settings of the session |
| [`LogsEvents`](../api/io/appium/java_client/serverevents/LogsEvents.html) | Server events |
| [`HasBrowserCheck`](../api/io/appium/java_client/contexts/HasBrowserCheck.html) | `isBrowser()` |
| [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html) | Returns `NativeLocators.NONE`: the driver has no native locator annotations for page objects |

The driver does not implement `SupportsContextSwitching`: there are no native app contexts, use the Firefox context
endpoints above.

## Requirements and limitations

- The server needs the Gecko driver (`appium driver install gecko`) and the `geckodriver` binary reachable from the
  host. The server driver ships the script `appium driver run gecko install-geckodriver`.
- `platformName` is the host OS (`mac`, `linux` or `windows`), also for Android.
- Other Gecko-based desktop browsers are possible through `moz:firefoxOptions.binary`; the server docs say only Firefox
  is tested.
- The module has no Java API for WebDriver BiDi and no DevTools API.
- Page objects: the driver registers no locator annotations, see [Page objects](../Page-objects.md).
- The end-to-end test of the module (`./gradlew e2eGeckoTest`) starts a local server, runs headless Firefox and checks
  a page title and an element text.

Coming from v11? The package moved from `io.appium.java_client.gecko` to `io.appium.java_client.drivers.gecko`, see the
[migration guide](../v11-to-v12-migration-guide.md).

## See also

- [Gecko driver documentation](https://appium.github.io/appium-geckodriver) (capabilities, endpoints, guides)
- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Chromium driver](chromium.md), [Safari driver](safari.md)
