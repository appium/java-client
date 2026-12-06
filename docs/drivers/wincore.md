# Wincore and Windows Drivers

The Wincore driver automates Windows desktop applications (UWP, Win32, WinForms, WPF, and WebView2 or Chromium content)
through Microsoft UI Automation. `WincoreDriver` is the Java client of the
[Appium WinCore driver](https://appium.github.io/appium-wincore-driver); the server prerequisites are described in its
[getting started page](https://appium.github.io/appium-wincore-driver/latest/getting-started/) and in the
[Appium requirements](https://appium.io/docs/en/latest/quickstart/requirements/).

The client also has `WindowsDriver` for the older
[appium-windows-driver](https://github.com/appium/appium-windows-driver) (a proxy to WinAppDriver). That driver is
deprecated and **Appium 4 does not support it**; see [Windows Driver (Deprecated)](#windows-driver-deprecated).

## At a Glance

| | Wincore (use this) | Windows (deprecated) |
|---|---|---|
| Artifact | `io.appium:java-client` | `io.appium:java-client` |
| Packages | `io.appium.java_client.wincore` and `io.appium.java_client.wincore.options` | `io.appium.java_client.windows` and `io.appium.java_client.windows.options` |
| Driver class | [`WincoreDriver`](../api/io/appium/java_client/wincore/WincoreDriver.html) | [`WindowsDriver`](../api/io/appium/java_client/windows/WindowsDriver.html) |
| Options class | [`WincoreOptions`](../api/io/appium/java_client/wincore/options/WincoreOptions.html) | [`WindowsOptions`](../api/io/appium/java_client/windows/options/WindowsOptions.html) |
| Appium driver (`automationName`) | `Wincore` | `Windows` |
| Platform (`platformName`) | `Windows` | `Windows` |
| Appium server | 4 (server driver 4.x), or 3 (server driver 3.x) | 3 only |

## Installation

Both drivers are part of the core artifact: there is nothing else to add. It needs Java 11+, Selenium 4.50.0+ and an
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

See [Installation](../getting-started/installation.md) for the Selenium dependencies.

!!! note "Wincore replaces the Windows driver"
    `WincoreDriver` was added in 11.1.0. It needs no WinAppDriver and no Developer Mode on the host. To move a suite from
    `WindowsDriver`, switch the driver and options classes and drop the capabilities that no longer exist (see
    [Moving From the Windows Driver](#moving-from-the-windows-driver)). The
    [migration guide of the server driver](https://appium.github.io/appium-wincore-driver/latest/guides/migration-from-appium-windows-driver/)
    covers the locator and extension command changes.

## Start a Session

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

### Options

`WincoreOptions` has a method for the capabilities of the driver, named after the capability (`setApp`,
`setAppArguments`, ...), and a getter that returns an `Optional`. What each capability does and the values it takes
are in the [capabilities reference](https://appium.github.io/appium-wincore-driver/latest/reference/capabilities/) of
the server driver, the methods are in the [Javadoc of the options
class](../api/io/appium/java_client/wincore/options/WincoreOptions.html). A capability without a method goes
through `setCapability(String, Object)`. See [Options](../concepts/options.md) for the common options.

Pointer input and the PowerShell hooks are set like this. `PowerShellData` lives in the `windows.options` package and is
shared by both option classes.

```java
--8<-- "WincoreSnippets.java:input"
```

## Find Elements

Use [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) for the shared strategies and the Selenium `By` for the
rest. `WincoreDriver` has no locator class of its own.

| Locator | Strategy | Matches |
|---|---|---|
| `AppiumBy.accessibilityId(String)` | `accessibility id` | The `AutomationId` of the element (the fastest and the most stable) |
| `AppiumBy.name(String)` | `name` | The `Name` (the visible label) |
| `AppiumBy.className(String)` | `class name` | The `ClassName` |
| `AppiumBy.id(String)` | `id` | The `RuntimeId`, which changes between runs |
| `By.tagName(String)` | `tag name` | The control type: `Button` (PascalCase) is the programmatic type and the fastest |
| `By.cssSelector(String)` | `css selector` | `Button[name='OK']`: a condition that the driver converts to a UI Automation one |
| `By.xpath(String)` | `xpath` | XPath 2.0 over the page source (the slowest) |

```java
--8<-- "WincoreSnippets.java:locators"
```

`AppiumBy.windowsUIAutomation(String)` finds elements by a UI Automation condition (the `-windows uiautomation`
strategy of the server driver). It was added after the release 11.1.0 and comes with the next release. See the
[locator strategies](https://appium.github.io/appium-wincore-driver/latest/reference/locator-strategies/) page of the
server driver for the speed of each strategy and for the supported CSS attributes and UI Automation properties.

### Page Objects

`WincoreDriver` has no locator annotations of its own: use `@FindBy` of `io.appium.java_client.support` (`xpath`,
`css`, ...), or define a locator annotation with `@PageFactoryFinder`, which was added after the release 11.1.0 and
comes with the next release of the client. The example adds `@AutomationId`:

```java
--8<-- "WincoreSnippets.java:page-object"
```

The sessions of both drivers have the `Windows` platform name, so `@OverrideWidget(windowsAutomation = ...)` chooses the
widget class for them. See [Page objects](../Page-objects.md) for widgets, timeouts and custom locator annotations.

## Common Tasks

`WincoreDriver` has typed methods for the application, the files, the contexts and the screen recording. The other
commands are
[`windows:` extensions](https://appium.github.io/appium-wincore-driver/latest/reference/execute-methods/) that you call
with `driver.executeScript(name, args)`. The commands that work on one element take the element as the first argument.

### Mouse and Keyboard

`windows: click`, `hover`, `scroll`, `clickAndDrag` and `keys` send native input. The first four take an element id
(`elementId`, `startElementId`, `endElementId`) or coordinates. `windows: keys` takes a list of actions: a pause, a text,
or a Windows virtual-key code (with `down` to press or release).

```java
--8<-- "WincoreSnippets.java:input-commands"
```

### UI Automation Patterns

`windows: invoke`, `expand`, `collapse`, `toggle`, `select`, `setFocus`, `setValue`, `getValue` and the other pattern
commands act on an element without the mouse.

```java
--8<-- "WincoreSnippets.java:patterns"
```

### Windows and the Application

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

### Screen Recording

`windows: startRecordingScreen` needs `ffmpeg` (the driver downloads it on first use if it cannot find one). The
options class sets the arguments of the extension; `withFps` is sent as `videoFps`.

```java
--8<-- "WincoreSnippets.java:recording"
```

### Web Views

With `webviewEnabled`, the web content of a WebView2 or Chromium based application is available as a `WEBVIEW_*` context.
The [hybrid mode guide](https://appium.github.io/appium-wincore-driver/latest/guides/hybrid/) of the server describes how
the debugging port is set for each kind of application.

```java
--8<-- "WincoreSnippets.java:webview"
```

### Interfaces of the Driver

`WincoreDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html), which brings
[`HasSettings`](../api/io/appium/java_client/HasSettings.html), the [image comparison](../plugins/images.md) and the
[driver scripts](../plugins/execute-driver.md) interfaces. The driver adds:

| Interface | What it gives |
|---|---|
| [`PullsFiles`](../api/io/appium/java_client/PullsFiles.html) | `pullFile`; `pullFolder` throws `UnsupportedOperationException` |
| [`PushesFiles`](../api/io/appium/java_client/PushesFiles.html) | `pushFile` |
| [`SupportsContextSwitching`](../api/io/appium/java_client/remote/SupportsContextSwitching.html) | `context`, `getContextHandles`, `getContext` |
| [`CanRecordScreen`](../api/io/appium/java_client/screenrecording/CanRecordScreen.html) | `startRecordingScreen`, `stopRecordingScreen` with `WincoreStartScreenRecordingOptions` and `WincoreStopScreenRecordingOptions` |

The driver class adds `launchApp()` and `closeApp()`.

## Settings

The driver has no typed settings. `HasSettings` has the generic `setSetting(String, Object)`, `setSettings(Map)` and
`getSettings()`. The server driver defines no settings.

## Windows Driver (Deprecated)

`WindowsDriver`, `WindowsOptions` and the other classes of `io.appium.java_client.windows` are `@Deprecated` since 11.1.0.
The server driver they talk to, [appium-windows-driver](https://github.com/appium/appium-windows-driver), relies on
Microsoft's WinAppDriver and works with Appium 3 only: Appium 4 does not support it. The client keeps the classes so
that existing suites on Appium 3 still run; write new tests against `WincoreDriver`.

```java
--8<-- "WincoreSnippets.java:legacy"
```

The driver has the same `launchApp()` and `closeApp()`, `pushFile`, `pullFile` and screen recording
(`WindowsStartScreenRecordingOptions`) as `WincoreDriver`, and in addition `pullFolder`. The host needs WinAppDriver and
Developer Mode; see the README of the server driver.

### Moving From the Windows Driver

1. Install the Wincore driver on the server (`appium driver install wincore` on Appium 4).
2. Replace `WindowsDriver` with `WincoreDriver` and `WindowsOptions` with `WincoreOptions`. `platformName` stays
   `Windows`, `automationName` becomes `Wincore` (the options class sets it).
3. Drop the capabilities of the old driver that do not exist anymore. `setSystemPort`, `experimentalWebDriver` and
   `deviceName` are ignored by the server driver, `setCreateSessionTimeout` is removed. `setWaitForAppLaunch` stays but
   it is now an upper limit that the driver polls instead of a fixed wait.
4. `pullFolder` is not supported by `WincoreDriver`.
5. Check the `windows:` extensions that you call: some arguments were renamed (`remotePath` to `path` in
   `deleteFile` and `deleteFolder`), see the server migration guide. XPath is 2.0 now, which is stricter about types.

## Requirements and Known Limitations

- The Appium server and the application run on the same Windows machine (Windows 10 or 11, or Windows Server), in an
  interactive and unlocked desktop session. UI Automation and the input need a live desktop.
- Nothing else is installed on the host: the driver ships its own native UI Automation server (`WincoreServer.exe`),
  which it starts for each session. The server driver needs Node.js; see its
  [getting started page](https://appium.github.io/appium-wincore-driver/latest/getting-started/) for the supported versions.
- The driver sees only what the application exposes through UI Automation or MSAA. Java applications (Swing, AWT) and
  applications that draw all controls themselves are not supported out of the box.
- `pullFolder` is not supported. `pushFile`, `pullFile`, `windows: deleteFile` and `windows: deleteFolder` need the
  `modify_fs` insecure feature.

## See Also

- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Appium WinCore driver documentation](https://appium.github.io/appium-wincore-driver)
