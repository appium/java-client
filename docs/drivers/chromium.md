# Chromium Driver

`ChromiumDriver` automates Chrome, Microsoft Edge and other Chromium-based desktop browsers. It talks to the
[Appium Chromium driver](https://appium.github.io/appium-chromium-driver) on the server, which starts `chromedriver`
(or `msedgedriver` for Edge).

Install the driver on the server first, see the
[getting started guide](https://appium.github.io/appium-chromium-driver/latest/getting-started/) of the server driver
for its requirements.

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` |
| Packages | `io.appium.java_client.chromium` and `io.appium.java_client.chromium.options` |
| Driver class | [`ChromiumDriver`](../api/io/appium/java_client/chromium/ChromiumDriver.html) |
| Options class | [`ChromiumOptions`](../api/io/appium/java_client/chromium/options/ChromiumOptions.html) |
| Appium driver name | `chromium` (automation name `Chromium`, set by `ChromiumOptions`) |
| Platform | Chrome, Microsoft Edge and other Chromium-based desktop browsers on macOS, Windows and Linux |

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
with `appium driver install chromium`.

## Start a Session

```java
--8<-- "ChromiumSnippets.java:session"
```

`ChromiumOptions` sets the automation name for you and has a method for the capabilities of the driver
(`setChromeDriverPort`, `setExecutable`, `setAutodownloadEnabled`, ...), see the
[capabilities reference](https://appium.github.io/appium-chromium-driver/latest/reference/capabilities/) of the server driver.
`setPlatformName` is the operating system of the host that runs the browser (`mac`, `linux` or `windows`), and
`withBrowserName("MicrosoftEdge")` (case-sensitive) selects Edge.

`goog:chromeOptions` and `ms:edgeOptions` (browser binary, arguments, extensions) have no method in the class. Set them
with `options.setCapability(name, map)`; a name with a vendor prefix is kept as it is. See
[Options](../concepts/options.md) for the common options.

The server verifies each custom binary (`executable`, `executableDir`) against known checksums. A binary with an unknown
checksum needs the server flag `--allow-insecure chromium:chromedriver_allow_any_executable`.

Driver binary and log options together:

```java
--8<-- "ChromiumSnippets.java:options"
```

## Find Elements

The locators are the ones of the W3C WebDriver: CSS selector, link text, partial link text, tag name and XPath. The
server driver defines no other strategies.

```java
--8<-- "ChromiumSnippets.java:find"
```

!!! warning
    Use Selenium's `By.id` and `By.name`, not `AppiumBy.id` and `AppiumBy.name`. `By.id("main")` is sent to the server as
    the CSS selector `#main`. `AppiumBy.id` sends the `id` strategy itself, which is not in the list of strategies of the
    server driver.

## Common Tasks

### Open a Page and Work with It

`ChromiumDriver` is a Selenium `WebDriver`, so the page API is the one you know: navigation, forms, scripts,
screenshots.

```java
--8<-- "ChromiumSnippets.java:page"
```

### Automate Microsoft Edge

Set the browser name to `MicrosoftEdge`. The server downloads a compatible `msedgedriver` when the session starts.

```java
--8<-- "ChromiumSnippets.java:edge"
```

### Run Sessions in Parallel

One server can run several sessions. Give each session its own `chromedriverPort`, otherwise a new session ends the
`chromedriver` process that listens on the same port.

```java
--8<-- "ChromiumSnippets.java:parallel"
```

### Implemented Interfaces

`ChromiumDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) and adds no interface of its
own.

| Interface | What it gives |
|---|---|
| `WebDriver`, `JavascriptExecutor`, `TakesScreenshot`, `PrintsPage`, `Interactive`, `HasCapabilities` | The Selenium API of a session |
| [`ExecutesMethod`](../api/io/appium/java_client/ExecutesMethod.html) | `execute(name, parameters)` for any command the client knows |
| [`HasSettings`](../api/io/appium/java_client/HasSettings.html) | Appium settings of the session |
| [`LogsEvents`](../api/io/appium/java_client/LogsEvents.html) | Server events |
| [`HasBrowserCheck`](../api/io/appium/java_client/HasBrowserCheck.html) | `isBrowser()` |
| [`ComparesImages`](../api/io/appium/java_client/ComparesImages.html), [`ExecutesDriverScript`](../api/io/appium/java_client/ExecutesDriverScript.html) | The [images](../plugins/images.md) and [execute driver](../plugins/execute-driver.md) plugin commands |

`addCommand(HttpMethod, url, name)` of `AppiumDriver` registers the routes of the server that the client does not know
(plugins). The server driver defines no endpoints of its own, so there is no browser-specific API in the client. The
client has no Java API for DevTools (CDP) or WebDriver BiDi: `ExecuteCDPCommand` is the Android Chrome extension and
does not apply to this driver. The [execute-driver plugin](../plugins/execute-driver.md) works with this driver.

## Requirements and Limitations

- The server needs the Chromium driver (`appium driver install chromium`) and a Chromium-based browser on the host.
  `chromedriver` or `msedgedriver` is downloaded at session start unless you turn that off. The script
  `appium driver run chromium install-chromedriver` prepares `chromedriver` in advance.
- `platformName` is the host OS (`mac`, `linux` or `windows`).
- The server driver targets desktop browsers, see its system requirements.
- The client has no DevTools or BiDi API. For Selenium BiDi see [Selenium interoperability](../selenium-bridge.md).
- Page objects: the driver has no locator annotations, see [Page objects](../Page-objects.md).

## See Also

- [Chromium driver documentation](https://appium.github.io/appium-chromium-driver) (capabilities, guides, scripts)
- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Gecko driver](gecko.md), [Safari driver](safari.md), [Execute driver plugin](../plugins/execute-driver.md)
