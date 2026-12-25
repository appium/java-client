# Settings and Contexts

Two session-level features that every test with a hybrid app meets sooner or later: the settings of the session and
the switching between native and web contexts. The examples use the UiAutomator2 and XCUITest drivers; the
mechanism is the same in the other drivers.

## Settings

A setting changes the behavior of the running session, for example how fast the page source is built or which
element attributes are returned. Unlike a capability, it can be changed at any time. The settings that exist depend on
the driver, see the settings of the
[Appium documentation](https://appium.io/docs/en/latest/guides/settings/) and the documentation of your driver.

All drivers have the methods of
[`HasSettings`](../api/io/appium/java_client/settings/HasSettings.html) in the package
`io.appium.java_client.settings`. `AppiumDriver` implements it.

```java
--8<-- "SettingsAndContextSnippets.java:settings"
```

| Method | Meaning |
|---|---|
| `getSettings()` | All the settings of the session as a map |
| `setSetting(Setting, Object)` | One setting by its constant |
| `setSetting(String, Object)` | One setting by its name |
| `setSettings(Map<String, Object>)` | Several settings in one request, by name |
| `setSettings(EnumMap)` | Several settings of one enum in one request |
| `applySettings(Map<? extends Setting, ?>)` | Several settings of different owners in one request |

The methods return the driver, so they chain.

### Setting Constants

A [`Setting`](../api/io/appium/java_client/settings/Setting.html) is a name of a setting. The drivers and the plugins
that have settings provide an enum that implements it:

| Module | Enum | Methods with ready-made names |
|---|---|---|
| `uiautomator2-driver` | `AndroidSetting` in `io.appium.java_client.drivers.uiautomator2` | `HasAndroidSettings` |
| `xcuitest-driver` | `XCUITestSetting` in `io.appium.java_client.drivers.xcuitest` | `HasXCUITestSettings` |
| `images-plugin` | `ImagesSetting` in `io.appium.java_client.plugins.images` | |

`HasAndroidSettings` and `HasXCUITestSettings` add methods for the common settings, such as
`ignoreUnimportantViews(boolean)` or `setKeyboardAutocorrection(boolean)`.

```java
--8<-- "SettingsAndContextSnippets.java:ios-settings"
```

Several settings in one request:

```java
--8<-- "SettingsAndContextSnippets.java:several-settings"
```

A setting that has no constant, for example the one of a third-party driver, is set by its name, or with
`Setting.of("name")` where a `Setting` is needed. `applySettings` takes the constants of several owners together. The
same setting must not be given twice.

```java
--8<-- "SettingsAndContextSnippets.java:owners"
```

!!! note
    The server rejects a setting that the driver does not know. The values have the type that the server expects: a
    boolean, a number, a string.

## Contexts

A hybrid app has a native part and one or more web views. Appium represents each of them as a context. The native
one is called `NATIVE_APP`, the names of the web views start with `WEBVIEW`. Commands go to the current context: the
native locators in the native one, the web ones (CSS selectors, XPath, `By.cssSelector`) in a web view.

The drivers that have contexts implement
[`SupportsContextSwitching`](../api/io/appium/java_client/contexts/SupportsContextSwitching.html) in the package
`io.appium.java_client.contexts`: the UiAutomator2, Espresso, XCUITest, Wincore and Linux drivers.

| Method | Meaning |
|---|---|
| `getContextHandles()` | The names of the available contexts |
| `getContext()` | The name of the current context, or `null` if the server returns none |
| `context(String)` | Switches to the context and returns the driver |

`context(...)` throws `NoSuchContextException` if the switch fails.
`HasBrowserCheck.NATIVE_CONTEXT` is the constant for `NATIVE_APP`.

### Switch to a Web View

A web view may need a moment to appear after the app opens a page. Wait for it, switch, work with the web content, and
switch back.

```java
--8<-- "SettingsAndContextSnippets.java:webview"
```

`AppiumFluentWait` is the Appium variant of Selenium's `FluentWait` and lives in the core module.

If the session should start in a web view, set the option; the driver switches at the session start.

```java
--8<-- "SettingsAndContextSnippets.java:auto-webview"
```

A web view in Android needs a Chromedriver that fits the web view version. Chromedriver capabilities are in the
options class of the driver (`setChromedriverExecutable`, `setChromedriverExecutableDir`, and others) and
in the driver documentation.

### Check the Current Context

```java
--8<-- "SettingsAndContextSnippets.java:context-info"
```

`isBrowser()` comes from `HasBrowserCheck`, which `AppiumDriver` implements. It is true for a driver of a mobile
browser session (a `browserName` capability is set and the page answers a script) and in a web context. The
[page factory](../Page-objects.md) uses the same check to choose between the native and the web locators.

## See Also

- [Sessions, options and capabilities](options.md)
- [Page objects](../Page-objects.md) for the locators that depend on the context
- [`HasSettings`](../api/io/appium/java_client/settings/HasSettings.html) and
  [`SupportsContextSwitching`](../api/io/appium/java_client/contexts/SupportsContextSwitching.html) in the API reference
