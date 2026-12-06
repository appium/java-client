# Mac2 driver

The Mac2 driver automates native macOS applications through XCTest. `Mac2Driver` is the Java client of the
[Appium Mac2 driver](https://appium.github.io/appium-mac2-driver); the server prerequisites are described in its
[getting started page](https://appium.github.io/appium-mac2-driver/latest/getting-started/) and in the
[Appium requirements](https://appium.io/docs/en/latest/quickstart/requirements/).

## At a glance

| | |
|---|---|
| Artifact | `io.appium:mac2-driver` |
| Packages | `io.appium.java_client.drivers.mac2` and its subpackages |
| Driver class | [`Mac2Driver`](../api/io/appium/java_client/drivers/mac2/Mac2Driver.html) |
| Options class | [`Mac2Options`](../api/io/appium/java_client/drivers/mac2/options/Mac2Options.html) |
| Appium driver (`automationName`) | `Mac2` |
| Platform (`platformName`) | `Mac` |

## Installation

Import the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:12.0.0-beta.1')
        implementation 'io.appium:mac2-driver'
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
        <artifactId>mac2-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The artifact brings the core `io.appium:java-client` (and with it `selenium-api`).

!!! note "Coming from v11"
    The Mac2 classes of v11 moved to this module. See the [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).

## Start a session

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

### The most used options

The values are documented in the
[capabilities reference](https://appium.github.io/appium-mac2-driver/latest/reference/capabilities/) of the server.

| Setter | Capability | Use |
|---|---|---|
| `setBundleId(String)` | `bundleId` | The application to start or attach to; `com.apple.finder` by default |
| `setArguments(List<String>)` | `arguments` | The command line arguments of the application |
| `setEnvironment(Map<String, String>)` | `environment` | The environment variables of the application |
| `skipAppKill()` | `skipAppKill` | Do not terminate the application when the session ends |
| `setServerStartupTimeout(Duration)` | `serverStartupTimeout` | How long to wait for WebDriverAgentMac to start |
| `setSystemPort(int)`, `setSystemHost(String)` | `systemPort`, `systemHost` | Where WebDriverAgentMac listens |
| `setWebDriverAgentMacUrl(URL)` | `webDriverAgentMacUrl` | Connect to a WebDriverAgentMac that already runs |
| `setBootstrapRoot(String)` | `bootstrapRoot` | The folder with the `WebDriverAgentMac.xcodeproj` project |
| `showServerLogs()` | `showServerLogs` | Add the `xcodebuild` output of WebDriverAgentMac to the server log |
| `noReset()` | `noReset` | Attach to the application in its current state instead of relaunching it |
| `setPrerun(AppleScriptData)`, `setPostrun(AppleScriptData)` | `prerun`, `postrun` | An AppleScript command or script before and after the session |
| `setNewCommandTimeout(Duration)` | `newCommandTimeout` | How long the server waits for the next command |

`prerun` and `postrun` need the `apple_script` insecure feature on the server (see
[AppleScript](#applescript)).

```java
--8<-- "Mac2Snippets.java:prerun"
```

## Find elements

`Mac2Driver` has no locator class of its own. Use [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) for the
shared strategies and `AppiumBy.of(strategy, value)` for the ones that the driver adds.

| Locator | Strategy | Example value |
|---|---|---|
| `AppiumBy.accessibilityId(String)` | `accessibility id` | `Save` (the `identifier` attribute) |
| `AppiumBy.id(String)`, `AppiumBy.name(String)` | `id`, `name` | Aliases of the accessibility id |
| `AppiumBy.className(String)` | `class name` | `XCUIElementTypeButton` |
| `AppiumBy.of("predicate string", String)` | `predicate string` | ``label == 'Save' AND enabled == 1`` |
| `AppiumBy.of("class chain", String)` | `class chain` | ``**/XCUIElementTypeWindow[1]/**/XCUIElementTypeButton`` |
| `By.xpath(String)` | `xpath` | `//XCUIElementTypeButton[@title='Save']` |

```java
--8<-- "Mac2Snippets.java:locators"
```

The [locator strategies](https://appium.github.io/appium-mac2-driver/latest/reference/locator-strategies/) page of the
server lists the speed of each strategy and the supported attributes. XPath is the slowest.

### Page objects

`Mac2Driver` has no native page factory annotations. `AppiumFieldDecorator` works with the core annotations (`@FindBy`
with `xpath` or `className`, for example) or with a locator annotation that you define with `@PageFactoryFinder`.
See [Page objects](../Page-objects.md).

## Common tasks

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

### Screen recording

The recording needs `ffmpeg` in the `PATH` of the Appium process, and that process needs the Screen and System Audio
Recording permission in macOS Privacy and Security. `deviceId` is the id of the screen that ffmpeg lists with
`ffmpeg -f avfoundation -list_devices true -i ""`.

```java
--8<-- "Mac2Snippets.java:recording"
```

### Interfaces of the driver

`Mac2Driver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) and implements:

| Interface | What it gives |
|---|---|
| [`CanRecordScreen`](../api/io/appium/java_client/drivers/mac2/screenrecording/CanRecordScreen.html) | `startRecordingScreen`, `stopRecordingScreen` with `Mac2StartScreenRecordingOptions` and `Mac2StopScreenRecordingOptions` |
| [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html) | The page factory registration (empty for this driver) |

## Settings

`AppiumDriver` has the generic `setSetting(String, Object)`, `setSettings(Map)` and `getSettings()`; the driver has no typed
settings. The [settings](https://appium.github.io/appium-mac2-driver/latest/reference/settings/) of the server driver are
`boundElementsByIndex`, `fetchFullText`, `useDefaultUiInterruptionsHandling` and `useDomIdAsAccessibilityId`.

```java
--8<-- "Mac2Snippets.java:settings"
```

## Requirements and known limitations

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
- The module has no typed API for the BiDi events of the driver.

## See also

- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Appium Mac2 driver documentation](https://appium.github.io/appium-mac2-driver)
- [v11 to v12 migration guide](../v11-to-v12-migration-guide.md)
