# Gecko Driver

`GeckoDriver` automates Firefox and other Gecko-based browsers, on the machine that runs Appium and on Android. It
talks to the [Appium Gecko driver](https://appium.github.io/appium-geckodriver) on the server, which wraps Mozilla's
`geckodriver`.

Install the driver on the server first, see the
[getting started guide](https://appium.github.io/appium-geckodriver/latest/getting-started/) of the server driver for
its requirements (Firefox and the `geckodriver` binary).

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` |
| Packages | `io.appium.java_client.gecko` and `io.appium.java_client.gecko.options` |
| Driver class | [`GeckoDriver`](../api/io/appium/java_client/gecko/GeckoDriver.html) |
| Options class | [`GeckoOptions`](../api/io/appium/java_client/gecko/options/GeckoOptions.html) |
| Appium driver name | `gecko` (automation name `Gecko`, set by `GeckoOptions`) |
| Platform | Firefox on macOS, Windows and Linux; Firefox and Gecko-based webviews on Android |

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

See [Installation](../getting-started/installation.md) for the Selenium dependencies. Install the driver on the server
with `appium driver install gecko`.

## Start a Session

```java
--8<-- "GeckoSnippets.java:session"
```

`GeckoOptions` sets the automation name for you and has a method for the capabilities of the driver (`setSystemPort`,
`setMarionettePort`, `setMozFirefoxOptions`, ...), see the
[capabilities reference](https://appium.github.io/appium-geckodriver/latest/reference/capabilities/) of the server driver.
`setPlatformName` is the operating system of the host that runs the browser (`mac`, `linux` or `windows`), also when you test
on Android.

A capability that the class has no method for goes through `options.setCapability(name, value)`; a name without a
vendor prefix gets `appium:` added. For example `options.setCapability("geckodriverExecutable", path)` sets
`appium:geckodriverExecutable`, which the server accepts only when it runs with
`--allow-insecure gecko:custom_geckodriver_executable`. `noReset` has no method in `GeckoOptions` either and goes the same
way. See [Options](../concepts/options.md) for the common options.

Options in one place:

```java
--8<-- "GeckoSnippets.java:options"
```

## Find Elements

The locators are the ones of the W3C WebDriver: CSS selector, link text, partial link text, tag name and XPath. The
server driver defines no other strategies.

```java
--8<-- "GeckoSnippets.java:find"
```

!!! warning
    Use Selenium's `By.id` and `By.name`, not `AppiumBy.id` and `AppiumBy.name`. `By.id("main")` is sent to the server as
    the CSS selector `#main`. `AppiumBy.id` sends the `id` strategy itself. The server driver lets `id` and `name`
    reach `geckodriver`, which rejects them (a comment in the driver source says so), so the lookup fails.

## Common Tasks

### Open a Page and Work with It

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

### Attach to a Running Firefox

Start Firefox with the `-marionette` flag, then connect with `noReset` (set by name).

```java
--8<-- "GeckoSnippets.java:existing"
```

### Call the Firefox-Specific Endpoints

The server driver adds endpoints for the browsing context (`content` or `chrome`), for installing and uninstalling
add-ons and for a full-page screenshot. The client has no methods for them. Register the route with `addCommand` and call it by name with `execute`:

```java
--8<-- "GeckoSnippets.java:endpoints"
```

The routes and parameters are listed in the
[endpoints reference](https://appium.github.io/appium-geckodriver/latest/reference/endpoints/).

### Implemented Interfaces

`GeckoDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) and adds no interface of its own.

| Interface | What it gives |
|---|---|
| `WebDriver`, `JavascriptExecutor`, `TakesScreenshot`, `PrintsPage`, `Interactive`, `HasCapabilities` | The Selenium API of a session |
| [`ExecutesMethod`](../api/io/appium/java_client/ExecutesMethod.html) | `execute(name, parameters)` for any command the client knows |
| [`HasSettings`](../api/io/appium/java_client/HasSettings.html) | Appium settings of the session |
| [`LogsEvents`](../api/io/appium/java_client/LogsEvents.html) | Server events |
| [`HasBrowserCheck`](../api/io/appium/java_client/HasBrowserCheck.html) | `isBrowser()` |
| [`ComparesImages`](../api/io/appium/java_client/ComparesImages.html), [`ExecutesDriverScript`](../api/io/appium/java_client/ExecutesDriverScript.html) | The [images](../plugins/images.md) and [execute driver](../plugins/execute-driver.md) plugin commands |

`addCommand(HttpMethod, url, name)` of `AppiumDriver` registers the routes of the server that the client does not know
(plugins, extra endpoints). The driver does not implement `SupportsContextSwitching`: there are no native app contexts,
use the Firefox context endpoints above.

## Requirements and Limitations

- The server needs the Gecko driver (`appium driver install gecko`) and the `geckodriver` binary reachable from the
  host. The server driver ships the script `appium driver run gecko install-geckodriver`.
- `platformName` is the host OS (`mac`, `linux` or `windows`), also for Android.
- Other Gecko-based desktop browsers are possible through `moz:firefoxOptions.binary`; the server docs say only Firefox
  is tested.
- The client has no Java API for WebDriver BiDi and no DevTools API. For Selenium BiDi see
  [Selenium interoperability](../selenium-bridge.md).
- Page objects: the driver has no locator annotations, see [Page objects](../Page-objects.md).

## See Also

- [Gecko driver documentation](https://appium.github.io/appium-geckodriver) (capabilities, endpoints, guides)
- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Chromium driver](chromium.md), [Safari driver](safari.md)
