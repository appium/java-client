# Linux Driver

The Linux driver automates native and hybrid Linux desktop applications (GTK, Qt, Electron) through the AT-SPI2
accessibility bus, on GNOME and KDE, on Wayland and X11. `LinuxDriver` is the Java client of the
[Appium Linux driver](https://appium.github.io/appium-linux-driver); the server prerequisites are described in its
[getting started page](https://appium.github.io/appium-linux-driver/latest/getting-started/).

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:linux-driver` |
| Packages | `io.appium.java_client.drivers.linux` and its subpackages |
| Driver class | [`LinuxDriver`](../api/io/appium/java_client/drivers/linux/LinuxDriver.html) |
| Options class | [`LinuxOptions`](../api/io/appium/java_client/drivers/linux/options/LinuxOptions.html) |
| Appium driver (`automationName`) | `Linux` |
| Platform (`platformName`) | `Linux` |

## Installation

Import the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:linux-driver'
    }
    ```

=== "Maven"

    ```xml
    <dependencyManagement>
      <dependencies>
        <dependency>
          <groupId>io.appium</groupId>
          <artifactId>bom</artifactId>
          <version>{{ bom_version }}</version>
          <type>pom</type>
          <scope>import</scope>
        </dependency>
      </dependencies>
    </dependencyManagement>

    <dependencies>
      <dependency>
        <groupId>io.appium</groupId>
        <artifactId>linux-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The artifact brings the core `io.appium:java-client` (and with it `selenium-api`).

On the server, install the driver from npm: `appium driver install --source=npm @appium/linux-driver`. It needs
Appium 4.1 or newer, and `appium driver doctor linux` checks the host.

## Start a Session

`setAppPath` takes an absolute path, or a name that is found through `PATH`. Without it and `setProcessId` the session
starts without an application, and `launchApp` starts one later.

```java
--8<-- "LinuxSnippets.java:session"
```

To let the client start a local Appium server, pass the service or the builder in place of the URL. The server must run
inside the desktop session that owns the application. See
[Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

```java
--8<-- "LinuxSnippets.java:service"
```

A running process is attached by its id:

```java
--8<-- "LinuxSnippets.java:attach"
```

### Options

`LinuxOptions` has a method for the capabilities of the driver, named after the capability, and a getter that returns
an `Optional`. What each capability does is in the [capabilities reference](https://appium.github.io/appium-linux-driver/latest/reference/capabilities/) of the server
driver.

## Find Elements

Use [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) for the shared strategies and
[`LinuxLocators`](../api/io/appium/java_client/drivers/linux/LinuxLocators.html) for the ones that the driver adds.

| Locator | Strategy | Matches |
|---|---|---|
| `AppiumBy.accessibilityId(String)` | `accessibility id` | The accessible id, or the name of an element without one |
| `AppiumBy.id(String)` | `id` | The accessible id |
| `AppiumBy.name(String)` | `name` | The accessible name |
| `AppiumBy.className(String)` | `class name` | The role name, e.g. `button` |
| `LinuxLocators.linuxPredicateString(String)` | `-linux predicate string` | A predicate over the properties |
| `LinuxLocators.linuxClassChain(String)` | `-linux class chain` | A chain of role names with predicates and indexes |
| `AppiumBy.xpath(String)` | `xpath` | XPath over the page source (needs the whole tree) |

```java
--8<-- "LinuxSnippets.java:locators"
```

!!! warning
    Selenium's `By.id`, `By.className`, `By.name`, `By.tagName` and `By.cssSelector` send CSS selectors, which the
    driver does not support in the native context. Use `AppiumBy`.

### Page Objects

`LinuxDriver` registers `@LinuxFindBy`, `@LinuxFindBys`, `@LinuxFindAll`, `@LinuxHowToUseLocators` and
`@LinuxOverrideWidget`.

```java
--8<-- "LinuxSnippets.java:page-object"
```

See [Page objects](../Page-objects.md) for widgets, timeouts and custom locator annotations.

## Common Tasks

The typed methods call the [`linux:` execute methods](https://appium.github.io/appium-linux-driver/latest/reference/execute-methods/) of the driver.

### Applications

```java
--8<-- "LinuxSnippets.java:applications"
```

### Scrolling and Clipboard

Both need the [native helper](https://appium.github.io/appium-linux-driver/latest/getting-started/#native-helper) of the driver,
and on GNOME also its [Shell extension](https://appium.github.io/appium-linux-driver/latest/guides/compositor-setup/#gnome-shell-extension).

```java
--8<-- "LinuxSnippets.java:input"
```

### Screenshots

`getScreenshotAs` takes the whole screen or an element. Displays and the current window have their own methods. On
GNOME these need the [Shell extension](https://appium.github.io/appium-linux-driver/latest/guides/compositor-setup/#gnome-shell-extension) of the driver.

```java
--8<-- "LinuxSnippets.java:screenshots"
```

### Screen Stream

The pictures arrive in `appium:mediaStream.*` [BiDi events](https://appium.github.io/appium-linux-driver/latest/guides/screencast/). Start the session with
`webSocketUrl` and subscribe before `startScreenStream`; see [BiDi](../selenium-bridge.md#bidi) for the connection.

```java
--8<-- "LinuxSnippets.java:stream"
```

### Web Views

With `enableWebview`, the web content of an Electron, Chrome or CEF application is available as a `WEBVIEW_*` context,
see the [hybrid guide](https://appium.github.io/appium-linux-driver/latest/guides/hybrid/).

```java
--8<-- "LinuxSnippets.java:webview"
```

## Settings

[`LinuxSetting`](../api/io/appium/java_client/drivers/linux/LinuxSetting.html) names the [settings](https://appium.github.io/appium-linux-driver/latest/reference/settings/) of the driver.

```java
--8<-- "LinuxSnippets.java:settings"
```

## Requirements and Known Limitations

- The Appium server runs on the Linux machine of the application, inside its desktop session. For CI see
  [headless sessions](https://appium.github.io/appium-linux-driver/latest/guides/headless-sessions/).
- The application must publish an accessibility tree; Qt and Electron need the
  [accessibility setup](https://appium.github.io/appium-linux-driver/latest/guides/accessibility-setup/).
- Element rects are relative to the window: Wayland has no reliable global coordinates.
- There is no touch or pen input, and no screen recording: use the screen stream.

## See Also

- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Appium Linux driver documentation](https://appium.github.io/appium-linux-driver)
