# Safari Driver

The Safari driver automates the Safari browser on macOS, iOS and iPadOS. `SafariDriver` is the Java client of the
[Appium Safari driver](https://appium.github.io/appium-safari-driver), which proxies Apple's `safaridriver`; the server
prerequisites are described in its
[getting started page](https://appium.github.io/appium-safari-driver/latest/getting-started/) and in the
[Appium requirements](https://appium.io/docs/en/latest/quickstart/requirements/).

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:safari-driver` |
| Packages | `io.appium.java_client.drivers.safari` and its subpackages |
| Driver class | [`SafariDriver`](../api/io/appium/java_client/drivers/safari/SafariDriver.html) |
| Options class | [`SafariOptions`](../api/io/appium/java_client/drivers/safari/options/SafariOptions.html) |
| Appium driver (`automationName`) | `Safari` |
| Platform (`platformName`) | `iOS` by default; set `mac` for Safari on macOS |

## Installation

Import the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:safari-driver'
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
        <artifactId>safari-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The artifact brings the core `io.appium:java-client` (and with it `selenium-api`).

!!! note "Coming from v11"
    The Safari classes moved to `io.appium.java_client.drivers.safari`. See the
    [v11 to v12 migration guide](../v11-to-v12-migration-guide.md).

## Start a Session

`SafariOptions` and `SafariDriver` default to the platform `iOS`. For Safari on macOS set the platform name to `mac`.
On macOS a session can start only when Safari is not running.

```java
--8<-- "SafariSnippets.java:session"
```

To let the client start a local Appium server, pass the service or the builder in place of the URL. See
[Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

```java
--8<-- "SafariSnippets.java:service"
```

### Safari on iOS and iPadOS

Select the device with the `safari:` options. A simulator:

```java
--8<-- "SafariSnippets.java:ios-simulator"
```

A real device, found by its UDID (without a UDID the driver uses the first connected device):

```java
--8<-- "SafariSnippets.java:ios-device"
```

### Options

`SafariOptions` has a method for the capabilities of the driver, named after the capability (`safariUseSimulator`,
`setSafariDeviceName`, ...), and a getter that returns an `Optional`. What each capability does and the values it
takes are in the [capabilities reference](https://appium.github.io/appium-safari-
driver/latest/reference/capabilities/) of the server driver, the methods are in the [Javadoc of the options
class](../api/io/appium/java_client/drivers/safari/options/SafariOptions.html). A capability without a method goes
through `setCapability(String, Object)`. The class also has the W3C browser options (`setAcceptInsecureCerts`,
`setPageLoadStrategy`, `setProxy`, ...), and the `safari:` and `webkit:` ones.

The WebRTC policies are an object:

```java
--8<-- "SafariSnippets.java:webrtc"
```

The options class has no typed setter for `appium:permissions` (simulator only), `webkit:alwaysAllowAutoplay` and
`webkit:siteIsolationEnabled`. Set them by name:

```java
--8<-- "SafariSnippets.java:untyped"
```

## Find Elements

Safari is a browser: the locators are the standard WebDriver ones (`By.cssSelector`, `By.xpath`, `By.id`, ...). The
driver adds none.

### Page Objects

`SafariDriver` registers no native annotations, because there is no native content. The page factory works with the
HTML locators of the core: `@FindBy`, `@FindBys`, `@FindAll` and `@CacheLookup` from `io.appium.java_client.support`.
See [Page objects](../Page-objects.md).

## Common Tasks

`SafariDriver` adds no methods to `AppiumDriver`: the commands are the standard WebDriver ones.

```java
--8<-- "SafariSnippets.java:tasks"
```

### Interfaces of the Driver

`SafariDriver` extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) and implements:

| Interface | What it gives |
|---|---|
| [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html) | The page factory registration (empty for this driver) |

`AppiumDriver` itself brings the W3C commands, [`HasSettings`](../api/io/appium/java_client/settings/HasSettings.html),
`getExecuteMethod` and `addCommand` for the custom commands.

## Requirements and Known Limitations

- macOS: the `safaridriver` binary must be on the `PATH`. It is pre-installed but must be enabled once with
  `safaridriver --enable` (it asks for an administrator password).
- macOS: Safari must not be running when the session starts: quit it fully.
- iOS and iPadOS: the OS is 13 or later. A simulator needs Xcode and the simulator runtime.
- A real iOS device needs Settings, Apps, Safari, Advanced, Web Inspector and Remote Automation turned on. It does not
  need WebDriverAgent.
- `safaridriver` automates web content only. It cannot control native UI, such as the system alerts, or the simulator
  settings. For native alerts use the [XCUITest driver](xcuitest.md) with the browser name `Safari`.
- The XCUITest-only capabilities (for example `safariAllowPopups`) have no effect in this driver.
- On a real device the permission prompts (geolocation, ...) are granted by hand in the device settings. The
  `appium:permissions` capability works on simulators only.

## See Also

- [XCUITest driver](xcuitest.md), which also automates Safari on iOS
- [Page objects](../Page-objects.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Appium Safari driver documentation](https://appium.github.io/appium-safari-driver)
- [v11 to v12 migration guide](../v11-to-v12-migration-guide.md)
