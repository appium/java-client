# Mac2 Driver

The Mac2 driver automates native macOS applications through XCTest. `Mac2Driver` is the Java client of the
[Appium Mac2 driver](https://appium.github.io/appium-mac2-driver); the server prerequisites are described in its
[getting started page](https://appium.github.io/appium-mac2-driver/latest/getting-started/) and in the
[Appium requirements](https://appium.io/docs/en/latest/quickstart/requirements/).

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` |
| Packages | `io.appium.java_client.mac` and `io.appium.java_client.mac.options` |
| Driver class | [`Mac2Driver`](../api/io/appium/java_client/mac/Mac2Driver.html) |
| Options class | [`Mac2Options`](../api/io/appium/java_client/mac/options/Mac2Options.html) |
| Appium driver (`automationName`) | `Mac2` |
| Platform (`platformName`) | `Mac` |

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

See [Installation](../getting-started/installation.md) for the Selenium dependencies.

## Start a Session

Without a bundle id the driver attaches to Finder. With `setBundleId` it starts (or activates) the application. The
first session on a Mac builds WebDriverAgentMac, which takes minutes, so give the server time with
`setServerStartupTimeout`.

```java
--8<-- "Mac2Snippets.java:session"
```

To let the client start a local Appium server, pass the service or the builder in place of the URL. See
[Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

```java
--8<-- "Mac2Snippets.java:service"
```

### Options

`Mac2Options` has a method for the capabilities of the driver, named after the capability (`setBundleId`,
`skipAppKill`, ...), and a getter that returns an `Optional`. What each capability does and the values it takes are in
the [capabilities reference](https://appium.github.io/appium-mac2-driver/latest/reference/capabilities/) of the server
driver, the methods are in the [Javadoc of the options
class](../api/io/appium/java_client/mac/options/Mac2Options.html). A capability without a method goes through
`setCapability(String, Object)`. See [Options](../concepts/options.md) for the common options.

`prerun` and `postrun` need the `apple_script` insecure feature on the server (see
[AppleScript](#applescript)).

```java
--8<-- "Mac2Snippets.java:prerun"
```

## Find Elements

`Mac2Driver` has no locator class of its own. Use [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) for the
shared strategies. The predicate string and the class chain have no Mac2 factory methods: the iOS ones send the
`-ios predicate string` and `-ios class chain` strategies, which the Mac2 driver accepts as aliases of
`predicate string` and `class chain`.

| Locator | Strategy | Example value |
|---|---|---|
| `AppiumBy.accessibilityId(String)` | `accessibility id` | `Save` (the `identifier` attribute) |
| `AppiumBy.id(String)`, `AppiumBy.name(String)` | `id`, `name` | Aliases of the accessibility id |
| `AppiumBy.className(String)` | `class name` | `XCUIElementTypeButton` |
| `AppiumBy.iOSNsPredicateString(String)` | `-ios predicate string` | ``label == 'Save' AND enabled == 1`` |
| `AppiumBy.iOSClassChain(String)` | `-ios class chain` | ``**/XCUIElementTypeWindow[1]/**/XCUIElementTypeButton`` |
| `By.xpath(String)` | `xpath` | `//XCUIElementTypeButton[@title='Save']` |

```java
--8<-- "Mac2Snippets.java:locators"
```

The [locator strategies](https://appium.github.io/appium-mac2-driver/latest/reference/locator-strategies/) page of the
server lists the speed of each strategy and the supported attributes. XPath is the slowest.

### Page Objects

`Mac2Driver` has no native page factory annotations. `AppiumFieldDecorator` works with the core annotations (`@FindBy`
with `xpath` or `className`, for example) or with a locator annotation that you define with `@PageFactoryFinder`.
See [Page objects](../Page-objects.md).

!!! note
    `@PageFactoryFinder` was added after the release 11.1.0 and comes with the next release of the client.

## Common Tasks

`Mac2Driver` has typed methods for the screen recording only. Everything else is a
[`macos:` extension](https://appium.github.io/appium-mac2-driver/latest/reference/execute-methods/) that you call with
`driver.executeScript(name, Map)`. Element arguments take the element id: cast the element to `AppiumWebElement` and
call `getId()`.

### Applications

The application that a command works on is the application under test (AUT). `macos: launchApp` and
`macos: activateApp` set it; `macos: terminateApp` clears it. The
[AUT guide](https://appium.github.io/appium-mac2-driver/latest/guides/app-under-test/) has the details.

```java
--8<-- "Mac2Snippets.java:apps"
```

### Mouse

`macos: click`, `rightClick`, `doubleClick`, `hover`, `scroll`, `swipe`, `clickAndDrag` and the others take either
`elementId` or the `x` and `y` coordinates, and an optional `keyModifierFlags`.

```java
--8<-- "Mac2Snippets.java:mouse"
```

### Keyboard

`sendKeys` types into an element. `macos: keys` sends keys, optionally with modifiers, to the element or to the
application. The modifier flags are bit masks: Caps Lock `1`, Shift `1 << 1`, Control `1 << 2`, Option `1 << 3`,
Command `1 << 4`, Function `1 << 5`; combine them with `|`.

```java
--8<-- "Mac2Snippets.java:keys"
```

### AppleScript

`macos: appleScript` runs an AppleScript command or script on the Appium host and returns its output. The server must
allow the insecure feature `apple_script`:

```java
--8<-- "Mac2Snippets.java:insecure"
```

```java
--8<-- "Mac2Snippets.java:applescript"
```

### Screen Recording

The recording needs `ffmpeg` in the `PATH` of the Appium process, and that process needs the Screen and System Audio
Recording permission in macOS Privacy and Security. `deviceId` is the id of the screen that ffmpeg lists with
`ffmpeg -f avfoundation -list_devices true -i ""`.

```java
--8<-- "Mac2Snippets.java:recording"
```

### Interfaces of the Driver

`Mac2Driver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html), which brings
[`HasSettings`](../api/io/appium/java_client/HasSettings.html), the
[image comparison](../plugins/images.md) and the [driver scripts](../plugins/execute-driver.md) interfaces. The driver
adds:

| Interface | What it gives |
|---|---|
| [`CanRecordScreen`](../api/io/appium/java_client/screenrecording/CanRecordScreen.html) | `startRecordingScreen`, `stopRecordingScreen` with `Mac2StartScreenRecordingOptions` and `Mac2StopScreenRecordingOptions` |

## Settings

`HasSettings` has the generic `setSetting(String, Object)`, `setSettings(Map)` and `getSettings()`; the driver has no
typed settings. The [settings](https://appium.github.io/appium-mac2-driver/latest/reference/settings/) of the server
driver are `boundElementsByIndex`, `fetchFullText`, `useDefaultUiInterruptionsHandling` and `useDomIdAsAccessibilityId`.

```java
--8<-- "Mac2Snippets.java:settings"
```

## Requirements and Known Limitations

- The Appium server runs on macOS 11.3 or later with Xcode 13 or later, and Xcode must use its bundled Command Line
  Tools. See the [getting started page](https://appium.github.io/appium-mac2-driver/latest/getting-started/) of the
  server driver.
- The Xcode Helper app must be allowed in System Settings, Privacy and Security, Accessibility (or Device Control and
  Data Access on newer macOS). Without it the tests cannot control the UI.
- Moving and resizing windows (`macos: adjustWindow`) needs the Accessibility permission for the
  `WebDriverAgentRunner-Runner.app` helper. Regular element lookups, clicks and typing do not. See the
  [Accessibility permission guide](https://appium.github.io/appium-mac2-driver/latest/guides/accessibility-permission/).
- macOS may show a system prompt to enable automation at the start of a session. The server docs describe how to turn
  it off (`automationmodetool enable-automationmode-without-authentication`).
- An application that was downloaded and is still quarantined cannot be launched: open it manually once and approve it.
- The client has no typed API for the BiDi events of the driver.

## See Also

- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Appium Mac2 driver documentation](https://appium.github.io/appium-mac2-driver)
