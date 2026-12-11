# Settings and Contexts

Two session-level features that every test with a hybrid app meets sooner or later: the settings of the session and
the switching between native and web contexts. The examples use `AndroidDriver` and `IOSDriver`; the mechanism is the
same in the other drivers.

## Settings

A setting changes the behavior of the running session, for example how fast the page source is built or which
element attributes are returned. Unlike a capability, it can be changed at any time. The settings that exist depend on
the driver, see the settings of the
[Appium documentation](https://appium.io/docs/en/latest/guides/settings/) and the documentation of your driver.

All drivers have the methods of
[`HasSettings`](../api/io/appium/java_client/HasSettings.html). `AppiumDriver` implements it.

```java
--8<-- "SettingsAndContextSnippets.java:settings"
```

| Method | Meaning |
|---|---|
| `getSettings()` | All the settings of the session as a map |
| `setSetting(Setting, Object)` | One setting by its constant |
| `setSetting(String, Object)` | One setting by its name |
| `setSettings(Map<String, Object>)` | Several settings in one request, by name |
| `setSettings(EnumMap<Setting, Object>)` | Several settings in one request, by constant |

The methods return `HasSettings`, not the driver, so they chain only with each other.

### Setting Constants

[`Setting`](../api/io/appium/java_client/Setting.html) is an enum with the names of the common settings. It has one
list for every platform:

| Platform | Constants |
|---|---|
| Android | `IGNORE_UNIMPORTANT_VIEWS`, `WAIT_FOR_IDLE_TIMEOUT`, `WAIT_FOR_SELECTOR_TIMEOUT`, `WAIT_SCROLL_ACKNOWLEDGMENT_TIMEOUT`, `WAIT_ACTION_ACKNOWLEDGMENT_TIMEOUT`, `ALLOW_INVISIBLE_ELEMENTS`, `ENABLE_NOTIFICATION_LISTENER`, `NORMALIZE_TAG_NAMES`, `KEY_INJECTION_DELAY`, `SHUTDOWN_ON_POWER_DISCONNECT`, `TRACK_SCROLL_EVENTS` |
| iOS | `MJPEG_SERVER_SCREENSHOT_QUALITY`, `MJPEG_SERVER_FRAMERATE`, `SCREENSHOT_QUALITY`, `NATIVE_WEB_TAP`, `MJPEG_SCALING_FACTOR`, `KEYBOARD_AUTOCORRECTION`, `KEYBOARD_PREDICTION`, `BOUND_ELEMENTS_BY_INDEX` |
| Android and iOS | `SHOULD_USE_COMPACT_RESPONSES`, `ELEMENT_RESPONSE_ATTRIBUTES` |
| All platforms | The settings of the image features (`IMAGE_MATCH_THRESHOLD`, `IMAGE_ELEMENT_TAP_STRATEGY`, `FIX_IMAGE_TEMPLATE_SCALE`, ...), see [Images](../plugins/images.md) |

`HasAndroidSettings` (`AndroidDriver`) and `HasIOSSettings` (`IOSDriver`) add methods for the common settings, such as
`ignoreUnimportantViews(boolean)` or `setKeyboardAutocorrection(boolean)`.

```java
--8<-- "SettingsAndContextSnippets.java:ios-settings"
```

Several settings in one request. A setting that has no constant, for example the one of a third-party driver, is set by
its name.

```java
--8<-- "SettingsAndContextSnippets.java:several-settings"
```

!!! note
    The server rejects a setting that the driver does not know. The values have the type that the server expects: a
    boolean, a number, a string. Durations are numbers of milliseconds, the convenience methods that take a
    `Duration` convert it.

## Contexts

A hybrid app has a native part and one or more web views. Appium represents each of them as a context. The native
one is called `NATIVE_APP`, the names of the web views start with `WEBVIEW`. Commands go to the current context: the
native locators in the native one, the web ones (CSS selectors, XPath, `By.cssSelector`) in a web view.

The drivers that have contexts implement
[`SupportsContextSwitching`](../api/io/appium/java_client/remote/SupportsContextSwitching.html): `AndroidDriver`
(UiAutomator2 and Espresso), `IOSDriver` and `WincoreDriver`.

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

[`AppiumFluentWait`](../api/io/appium/java_client/AppiumFluentWait.html) is the Appium variant of Selenium's
`FluentWait`.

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

`isBrowser()` comes from [`HasBrowserCheck`](../api/io/appium/java_client/HasBrowserCheck.html), which `AppiumDriver`
implements. It is true for a driver of a mobile browser session (a `browserName` capability is set and the page answers
a script) and in a web context. The [page factory](../Page-objects.md) uses the same check to choose between the native
and the web locators.

## See Also

- [Sessions, options and capabilities](options.md)
- [Page objects](../Page-objects.md) for the locators that depend on the context
- [`HasSettings`](../api/io/appium/java_client/HasSettings.html) and
  [`SupportsContextSwitching`](../api/io/appium/java_client/remote/SupportsContextSwitching.html) in the API reference
