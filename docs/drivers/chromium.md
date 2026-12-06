# Chromium driver

`ChromiumDriver` automates Chrome, Microsoft Edge and other Chromium-based desktop browsers. It talks to the
[Appium Chromium driver](https://appium.github.io/appium-chromium-driver) on the server, which starts `chromedriver`
(or `msedgedriver` for Edge).

Install the driver on the server first, see the
[getting started guide](https://appium.github.io/appium-chromium-driver/latest/getting-started/) of the server driver
for its requirements.

## At a glance

| | |
|---|---|
| Artifact | `io.appium:chromium-driver` |
| Package | `io.appium.java_client.drivers.chromium` |
| Driver class | [`ChromiumDriver`](../api/io/appium/java_client/drivers/chromium/ChromiumDriver.html) |
| Options class | [`ChromiumOptions`](../api/io/appium/java_client/drivers/chromium/options/ChromiumOptions.html) |
| Appium driver name | `chromium` (automation name `Chromium`, set by `ChromiumOptions`) |
| Platform | Chromium-based desktop browsers on macOS, Windows and Linux |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:12.0.0-beta.1')
        implementation 'io.appium:chromium-driver'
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
        <artifactId>chromium-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The module brings the core `io.appium:java-client` with it. Install the driver on the server with
`appium driver install chromium`.

## Start a session

```java
--8<-- "ChromiumSnippets.java:session"
```

`ChromiumOptions` sets the automation name for you. The most used options:

| Method | Capability | Notes |
|---|---|---|
| `setPlatformName(String)` | `platformName` | The OS of the host that runs the browser: `mac`, `linux` or `windows`. |
| `withBrowserName(String)` | `browserName` | `MicrosoftEdge` (case-sensitive) for Edge. Can be left unset for the other Chromium-based browsers. |
| `setChromeDriverPort(int)` | `appium:chromedriverPort` | The port of `chromedriver`/`msedgedriver`, 9515 by default. Unique for each parallel session. |
| `setExecutable(String)` | `appium:executable` | A custom `chromedriver`/`msedgedriver` binary. |
| `setExecutableDir(String)` | `appium:executableDir` | A directory with such binaries. |
| `setAutodownloadEnabled(boolean)` | `appium:autodownloadEnabled` | Download a compatible driver binary when the session starts, `true` by default. |
| `setBuildCheckDisabled(boolean)` | `appium:disableBuildCheck` | Skip the check that the driver binary and the browser versions match. |
| `setVerbose(boolean)` | `appium:verbose` | Forward the output of the binary to the server debug log. |
| `setLogPath(String)` | `appium:logPath` | Write the log of the binary to a file. |
| `setUseSystemExecutable(boolean)` | `appium:useSystemExecutable` | Use the `chromedriver` bundled with the server driver. Relevant for old server driver versions. |

`goog:chromeOptions` and `ms:edgeOptions` (browser binary, arguments, extensions) have no method in the class. Set them
with `options.setCapability(name, map)`; a name with a vendor prefix is kept as it is. The
[capabilities reference](https://appium.github.io/appium-chromium-driver/latest/reference/capabilities/) of the server
driver lists everything.

The server verifies each custom binary (`executable`, `executableDir`) against known checksums. A binary with an unknown
checksum needs the server flag `--allow-insecure chromium:chromedriver_allow_any_executable`.

Driver binary and log options together:

```java
--8<-- "ChromiumSnippets.java:options"
```

## Find elements

The locators are the ones of the W3C WebDriver: CSS selector, link text, partial link text, tag name and XPath. The
server driver defines no other strategies.

```java
--8<-- "ChromiumSnippets.java:find"
```

!!! warning
    Use Selenium's `By.id` and `By.name`, not `AppiumBy.id` and `AppiumBy.name`. `By.id("main")` is sent to the server as
    the CSS selector `#main`. `AppiumBy.id` sends the `id` strategy itself, which is not in the list of strategies of the
    server driver.

## Common tasks

### Open a page and work with it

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

### Run sessions in parallel

One server can run several sessions. Give each session its own `chromedriverPort`, otherwise a new session ends the
`chromedriver` process that listens on the same port.

```java
--8<-- "ChromiumSnippets.java:parallel"
```

### Implemented interfaces

`ChromiumDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) and adds one interface.

| Interface | What it gives |
|---|---|
| `WebDriver`, `JavascriptExecutor`, `TakesScreenshot`, `PrintsPage`, `Interactive`, `HasCapabilities` | The Selenium API of a session |
| [`ExecutesMethod`](../api/io/appium/java_client/ExecutesMethod.html) | `execute(name, parameters)` for any command the client knows |
| [`CanAddCommands`](../api/io/appium/java_client/CanAddCommands.html) | `addCommands`, the way to register routes of the server (plugins) |
| [`HasSettings`](../api/io/appium/java_client/settings/HasSettings.html) | Appium settings of the session |
| [`LogsEvents`](../api/io/appium/java_client/serverevents/LogsEvents.html) | Server events |
| [`HasBrowserCheck`](../api/io/appium/java_client/contexts/HasBrowserCheck.html) | `isBrowser()` |
| [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html) | Returns `NativeLocators.NONE`: the driver has no native locator annotations for page objects |

The server driver defines no endpoints of its own, so there is no browser-specific API in the client. The module has
no Java API for DevTools (CDP) or WebDriver BiDi. The [execute-driver plugin](../plugins/execute-driver.md) works with
this driver; its end-to-end test runs against it.

## Requirements and limitations

- The server needs the Chromium driver (`appium driver install chromium`) and a Chromium-based browser on the host.
  `chromedriver` or `msedgedriver` is downloaded at session start unless you turn that off. The script
  `appium driver run chromium install-chromedriver` prepares `chromedriver` in advance.
- `platformName` is the host OS (`mac`, `linux` or `windows`).
- The server driver targets desktop browsers, see its system requirements.
- The module has no DevTools or BiDi API.
- Page objects: the driver registers no locator annotations, see [Page objects](../Page-objects.md).
- The end-to-end test of the module (`./gradlew e2eChromiumTest`) starts a local server, runs headless Chrome and
  checks a page title and an element text.

Coming from v11? The package moved from `io.appium.java_client.chromium` to `io.appium.java_client.drivers.chromium`,
see the [migration guide](../v11-to-v12-migration-guide.md).

## See also

- [Chromium driver documentation](https://appium.github.io/appium-chromium-driver) (capabilities, guides, scripts)
- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Gecko driver](gecko.md), [Safari driver](safari.md), [Execute driver plugin](../plugins/execute-driver.md)
