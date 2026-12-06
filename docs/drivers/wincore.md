# Wincore driver

The Wincore driver automates Windows desktop applications (UWP, Win32, WinForms, WPF, and WebView2 or Chromium content)
through Microsoft UI Automation. `WincoreDriver` is the Java client of the
[Appium WinCore driver](https://appium.github.io/appium-wincore-driver); the server prerequisites are described in its
[getting started page](https://appium.github.io/appium-wincore-driver/latest/getting-started/) and in the
[Appium requirements](https://appium.io/docs/en/latest/quickstart/requirements/).

## At a glance

| | |
|---|---|
| Artifact | `io.appium:wincore-driver` |
| Packages | `io.appium.java_client.drivers.wincore` and its subpackages |
| Driver class | [`WincoreDriver`](../api/io/appium/java_client/drivers/wincore/WincoreDriver.html) |
| Options class | [`WincoreOptions`](../api/io/appium/java_client/drivers/wincore/options/WincoreOptions.html) |
| Appium driver (`automationName`) | `Wincore` |
| Platform (`platformName`) | `Windows` |

## Installation

Import the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:12.0.0-beta.1')
        implementation 'io.appium:wincore-driver'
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
        <artifactId>wincore-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The artifact brings the core `io.appium:java-client` (and with it `selenium-api`).

!!! note "Coming from v11"
    `WincoreDriver` replaces the Windows driver of v11, which Appium 4 does not support. See the
    [v11 to v12 migration guide](../v11-to-v12-migration-guide.md) and the
    [migration guide of the server driver](https://appium.github.io/appium-wincore-driver/latest/guides/migration-from-appium-windows-driver/).

## Start a session

`setApp` takes the path of an executable, the user model id of a UWP application, or `Root` for the whole desktop. The
test below starts Windows Calculator.

```java
--8<-- "WincoreSnippets.java:session"
```

To let the client start a local Appium server, pass the service or the builder in place of the URL. The server must run
on the Windows machine that hosts the application. See
[Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

```java
--8<-- "WincoreSnippets.java:service"
```

An application that is already running is attached by its window handle, and `Root` attaches to the desktop:

```java
--8<-- "WincoreSnippets.java:attach"
```

### The most used options

The values are documented in the
[capabilities reference](https://appium.github.io/appium-wincore-driver/latest/reference/capabilities/) of the server.

| Setter | Capability | Use |
|---|---|---|
| `setApp(String)` | `app` | An `.exe` path, a UWP application user model id, or `Root` |
| `setAppTopLevelWindow(String)` | `appTopLevelWindow` | The handle of an open window to attach to (instead of `app`) |
| `setAppArguments(String)` | `appArguments` | The command line arguments of the application |
| `setAppWorkingDir(String)` | `appWorkingDir` | The working directory of the application |
| `setWaitForAppLaunch(Duration)` | `ms:waitForAppLaunch` | How long to wait for the application window |
| `setShouldCloseApp(boolean)` | `shouldCloseApp` | Close the application when the session ends (default `true`) |
| `setForceQuit(boolean)` | `ms:forcequit` | Kill the application process instead of closing its window |
| `setSmoothPointerMove(String)` | `smoothPointerMove` | The easing of the mouse moves, for example `ease-in-out` |
| `setDelayBeforeClick(Duration)`, `setDelayAfterClick(Duration)` | `delayBeforeClick`, `delayAfterClick` | The pointer move time before a click and the wait after it |
| `setPrerun(PowerShellData)`, `setPostrun(PowerShellData)` | `prerun`, `postrun` | A PowerShell command or script before the start and after the end |
| `setIsolatedScriptExecution(boolean)` | `isolatedScriptExecution` | Run the PowerShell scripts without the user profile |
| `setWebviewEnabled(boolean)` | `webviewEnabled` | Enable the automation of WebView2, Chrome and Edge content |
| `setWebviewDevtoolsPort(int)` | `webviewDevtoolsPort` | The remote debugging port of an application that already exposes one |
| `setChromedriverExecutablePath(String)`, `setEdgedriverExecutablePath(String)` | `chromedriverExecutablePath`, `edgedriverExecutablePath` | The web view driver executables |
| `setFfmpegExecutablePath(String)` | `ffmpegExecutablePath` | The `ffmpeg` of the screen recording |
| `setPerfMetrics(boolean)`, `setLogFile(String)` | `perfMetrics`, `logFile` | Diagnostics of the driver |
| `setNewCommandTimeout(Duration)` | `newCommandTimeout` | How long the server waits for the next command |

```java
--8<-- "WincoreSnippets.java:input"
```

## Find elements

Use [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) for the shared strategies and `AppiumBy.of(strategy, value)`
for the one that the driver adds. `WincoreDriver` has no locator class of its own.

| Locator | Strategy | Matches |
|---|---|---|
| `AppiumBy.accessibilityId(String)` | `accessibility id` | The `AutomationId` of the element (the fastest and the most stable) |
| `AppiumBy.name(String)` | `name` | The `Name` (the visible label) |
| `AppiumBy.className(String)` | `class name` | The `ClassName` |
| `AppiumBy.id(String)` | `id` | The `RuntimeId`, which changes between runs |
| `By.tagName(String)` | `tag name` | The control type: `Button` (PascalCase) is the programmatic type and the fastest |
| `By.cssSelector(String)` | `css selector` | `Button[name='OK']`: a condition that the driver converts to a UI Automation one |
| `AppiumBy.of("-windows uiautomation", String)` | `-windows uiautomation` | A `PropertyCondition`, `AndCondition`, `OrCondition` or `NotCondition` expression |
| `By.xpath(String)` | `xpath` | XPath 2.0 over the page source (the slowest) |

```java
--8<-- "WincoreSnippets.java:locators"
```

See the [locator strategies](https://appium.github.io/appium-wincore-driver/latest/reference/locator-strategies/) page of the
server driver for the speed of each strategy and for the supported CSS attributes and UI Automation properties.

### Page objects

`WincoreDriver` registers one annotation, `@WincoreOverrideWidget`, which chooses the widget class for the platform.
It has no locator annotations of its own: use `@FindBy` of `io.appium.java_client.support` (`xpath`, `css`, ...), or
define a locator annotation with `@PageFactoryFinder`. The example adds `@AutomationId`:

```java
--8<-- "WincoreSnippets.java:page-object"
```

See [Page objects](../Page-objects.md) for widgets, timeouts and custom locator annotations.

## Common tasks

`WincoreDriver` has typed methods for the application, the files and the contexts. The other commands are
[`windows:` extensions](https://appium.github.io/appium-wincore-driver/latest/reference/execute-methods/) that you call
with `driver.executeScript(name, args)`. The commands that work on one element take the element as the first argument.

### Mouse and keyboard

`windows: click`, `hover`, `scroll`, `clickAndDrag` and `keys` send native input. The first four take an element id
(`elementId`, `startElementId`, `endElementId`) or coordinates. `windows: keys` takes a list of actions: a pause, a text,
or a Windows virtual-key code (with `down` to press or release).

```java
--8<-- "WincoreSnippets.java:input-commands"
```

### UI Automation patterns

`windows: invoke`, `expand`, `collapse`, `toggle`, `select`, `setFocus`, `setValue`, `getValue` and the other pattern
commands act on an element without the mouse.

```java
--8<-- "WincoreSnippets.java:patterns"
```

### Windows and the application

`launchApp()` starts the application of `appium:app` again and `closeApp()` closes the current root window. To work with
more windows, `windows: getWindows` lists all visible windows (including the ones without a title),
`windows: switchToWindowByTitle` switches by title, and `switchTo().window("root")` returns to the desktop.

```java
--8<-- "WincoreSnippets.java:windows"
```

### PowerShell

The script is the only argument. Each call starts a new `powershell.exe`, so put everything a step needs into one script.

```java
--8<-- "WincoreSnippets.java:powershell"
```

### Files

`pushFile` and `pullFile` work with the files of the machine that runs Appium. They need the insecure feature
`modify_fs` on the server, as do `windows: deleteFile` and `windows: deleteFolder`.

```java
--8<-- "WincoreSnippets.java:insecure"
```

```java
--8<-- "WincoreSnippets.java:files"
```

### Web views

With `webviewEnabled`, the web content of a WebView2 or Chromium based application is available as a `WEBVIEW_*` context.
The [hybrid mode guide](https://appium.github.io/appium-wincore-driver/latest/guides/hybrid/) of the server describes how
the debugging port is set for each kind of application.

```java
--8<-- "WincoreSnippets.java:webview"
```

### Interfaces of the driver

`WincoreDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) and implements:

| Interface | What it gives |
|---|---|
| [`PullsFiles`](../api/io/appium/java_client/drivers/wincore/PullsFiles.html) | `pullFile`; `pullFolder` throws `UnsupportedOperationException` |
| [`PushesFiles`](../api/io/appium/java_client/drivers/wincore/PushesFiles.html) | `pushFile` |
| [`SupportsContextSwitching`](../api/io/appium/java_client/contexts/SupportsContextSwitching.html) | `context`, `getContextHandles`, `getContext` |
| [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html) | The page factory registration (`@WincoreOverrideWidget`) |

The driver class adds `launchApp()` and `closeApp()`.

## Settings

The driver has no typed settings. `AppiumDriver` has the generic `setSetting(String, Object)`, `setSettings(Map)` and
`getSettings()`. The server driver defines no settings.

## Requirements and known limitations

- The Appium server and the application run on the same Windows machine (Windows 10 or 11, or Windows Server), in an
  interactive and unlocked desktop session. UI Automation and the input need a live desktop.
- Nothing else is installed on the host: the driver ships its own native UI Automation server (`WincoreServer.exe`),
  which it starts for each session. The server driver needs Node.js; see its
  [getting started page](https://appium.github.io/appium-wincore-driver/latest/getting-started/) for the supported versions.
- The driver sees only what the application exposes through UI Automation or MSAA. Java applications (Swing, AWT) and
  applications that draw all controls themselves are not supported out of the box.
- `pullFolder` is not supported. `pushFile`, `pullFile`, `windows: deleteFile` and `windows: deleteFolder` need the
  `modify_fs` insecure feature.
- `windows: startRecordingScreen` needs `ffmpeg` (the driver downloads it on first use if it cannot find one). The module
  has no typed screen recording API: call the extension.

## See also

- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Appium WinCore driver documentation](https://appium.github.io/appium-wincore-driver)
- [v11 to v12 migration guide](../v11-to-v12-migration-guide.md)
