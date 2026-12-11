# Sessions, Options and Capabilities

A driver object is a session. The constructor sends the capabilities to the server, the server starts the session,
and `quit()` ends it. The capabilities come from an options object: a typed builder for the capabilities of one
driver.

## Create a Session

Every platform has its own options class. Use the setters instead of capability names.

```java
--8<-- "OptionsSnippets.java:typed"
```

The options of the other platforms look the same.

```java
--8<-- "OptionsSnippets.java:ios"
```

| Driver | Driver class | Options class | `automationName` |
|---|---|---|---|
| UiAutomator2 | `AndroidDriver` | `io.appium.java_client.android.options.UiAutomator2Options` | `UIAutomator2` |
| Espresso | `AndroidDriver` | `io.appium.java_client.android.options.EspressoOptions` | `Espresso` |
| XCUITest | `IOSDriver` | `io.appium.java_client.ios.options.XCUITestOptions` | `XCuiTest` |
| Mac2 | `Mac2Driver` | `io.appium.java_client.mac.options.Mac2Options` | `Mac2` |
| Wincore | `WincoreDriver` | `io.appium.java_client.wincore.options.WincoreOptions` | `Wincore` |
| Windows (deprecated) | `WindowsDriver` | `io.appium.java_client.windows.options.WindowsOptions` | `Windows` |
| Safari | `SafariDriver` | `io.appium.java_client.safari.options.SafariOptions` | `Safari` |
| Gecko | `GeckoDriver` | `io.appium.java_client.gecko.options.GeckoOptions` | `Gecko` |
| Chromium | `ChromiumDriver` | `io.appium.java_client.chromium.options.ChromiumOptions` | `Chromium` |
| Flutter Integration | `FlutterAndroidDriver`, `FlutterIOSDriver` | `io.appium.java_client.flutter.FlutterDriverOptions` | `FlutterIntegration` |

The values are the constants of [`AutomationName`](../api/io/appium/java_client/remote/AutomationName.html). The
constructors of the options set the automation name. They set `platformName` too, except for the Gecko, Chromium and
Flutter Integration options. The Android, Mac2, Wincore and Windows options always set it; the XCUITest and Safari
options keep a `platformName` that is set already (for example `tvOS`).

`AndroidDriver` is the class of two Android drivers, so the options class is what chooses between them. Pass
`EspressoOptions` to run the same code through Espresso.

```java
--8<-- "OptionsSnippets.java:espresso"
```

The driver classes fill in a missing `platformName`, and for the classes that serve one driver (`Mac2Driver`,
`WincoreDriver`, `SafariDriver`, `GeckoDriver`, `ChromiumDriver`) a missing `automationName`, so options built in another
way (a map, a `Capabilities` object) work as well. `AndroidDriver` and `IOSDriver` fill in the `platformName` only.

!!! note
    The constructors that copy capabilities, `new UiAutomator2Options(map)` for example, set `platformName` and
    `automationName` after the copy. The defaults of the class win over the copied values, except for the
    `platformName` of the XCUITest and Safari options.

After the session starts, `driver.getCapabilities()` returns the capabilities that the server reported back, not the
ones you sent.

## Typed Setters and Mixins

The setters of an options class come from small interfaces, one per capability. They are named
`Supports<Capability>Option` and live next to the options class: the generic ones are in
[`io.appium.java_client.remote.options`](../api/io/appium/java_client/remote/options/package-summary.html), the ones of
a platform in the `options` package of that platform (`io.appium.java_client.android.options`, ...):

| Capability | Setter | Getter |
|---|---|---|
| `automationName` | `setAutomationName(String)` | `getAutomationName()` |
| `platformVersion` | `setPlatformVersion(String)` | `getPlatformVersion()` |
| `app` | `setApp(String)`, `setApp(URL)` | `getApp()` |
| `noReset` | `noReset()`, `setNoReset(boolean)` | `doesNoReset()` |
| `fullReset` | `fullReset()`, `setFullReset(boolean)` | `doesFullReset()` |
| `newCommandTimeout` | `setNewCommandTimeout(Duration)` | `getNewCommandTimeout()` |
| `printPageSourceOnFindFailure` | `printPageSourceOnFindFailure()`, `setPrintPageSourceOnFindFailure(boolean)` | `doesPrintPageSourceOnFindFailure()` |
| `browserName` | `withBrowserName(String)` | `getBrowserName()` |
| `webSocketUrl` | `enableBiDi()`, `setWebSocketUrl(boolean)` | `getWebSocketUrl()` |

The W3C capabilities `acceptInsecureCerts`, `browserVersion`, `pageLoadStrategy`, `proxy`, `setWindowRect` and
`unhandledPromptBehavior` have their mixins in the same package. So do the other capabilities that several drivers
share: `deviceName`, `udid`, `autoWebview`, `language`, `locale`, `orientation`, `isHeadless` and others.

The conventions are the same everywhere:

- `setX(value)` sets a value and returns the options object, so calls chain.
- `x()` is a shorthand for `setX(true)` for boolean capabilities.
- `getX()` or `doesX()` returns an `Optional`. Durations are `Duration`, URLs are `URL`.
- `newCommandTimeout` and other time capabilities are converted to the unit that the server expects. Use `Duration`.

The capabilities that exist only for one driver are in the options class of that driver. Look at its
[API reference](../api/index.html) or at the capabilities reference of the server driver.

!!! note "`App` and the other core mixins"
    `BaseOptions` implements the automation name, platform version, `noReset`, `fullReset`, `newCommandTimeout`,
    `printPageSourceOnFindFailure`, browser name and `webSocketUrl` mixins. A mixin such as `SupportsAppOption` is
    added by the options class of each driver that has the capability.

!!! warning "Deprecated capabilities"
    Some setters and mixins are marked `@Deprecated`, because the server driver dropped the capability or the client
    moved it (for example the `eventTimings` mixin and several XCUITest and Espresso capabilities). The Javadoc of
    the setter says what to use instead.

## Custom and Vendor Capabilities

A capability without a setter is set by name with `amend` (it returns the options object) or `setCapability`.

```java
--8<-- "OptionsSnippets.java:custom"
```

The name is converted to the W3C form by `BaseOptions.toW3cName`:

- The names that W3C defines stay as they are: `acceptInsecureCerts`, `browserName`, `browserVersion`,
  `platformName`, `pageLoadStrategy`, `proxy`, `setWindowRect`, `strictFileInteractability`, `timeouts`,
  `unhandledPromptBehavior`, `userAgent` and `webSocketUrl`.
- A name with a vendor prefix (`appium:app`, `vendor:build`) stays as it is.
- Any other name gets the `appium:` prefix.

`asMap()` returns the capabilities with the converted names. `getCapability(name)` finds a value by the name with or
without `appium:`.

Cloud providers usually take their own capabilities under a prefix of their own. Set them the same way, with the
prefix in the name.

## Options from a Map or a File

Every options class has constructors that copy a `Capabilities` object or a `Map`. To load a capabilities file, parse
the JSON with the library of your project and pass the map.

```java
--8<-- "OptionsSnippets.java:from-map"
```

The typed getters convert the values: a number read from JSON is a valid `Duration` source, a string such as `"true"`
is a valid boolean.

`merge(Capabilities)` returns a new options object with the values of both. The values of the argument win and `null`
values are ignored. `clone()` makes a copy. Use them for a common set that each test extends.

```java
--8<-- "OptionsSnippets.java:merge"
```

## Options of a Driver Without a Class

`BaseOptions` is the base of all options classes. It is enough for a server driver that has no class of its own, with
the generic `AppiumDriver`.

```java
--8<-- "OptionsSnippets.java:generic"
```

A typed class of your own extends `BaseOptions`. It must be public and have a public constructor that takes
`Capabilities`, because `clone()` and `merge()` look it up by reflection.

```java
--8<-- "OptionsSnippets.java:custom-options"
```

## Client Configuration

The options describe the session. [`AppiumClientConfig`](../api/io/appium/java_client/AppiumClientConfig.html)
describes how the client talks to the server: the address, the timeouts, the proxy and the filters. Every driver
constructor accepts it.

```java
--8<-- "OptionsSnippets.java:client-config"
```

The object is immutable. Each method returns a new instance.

| Method | Default | Meaning |
|---|---|---|
| `baseUri(URI)`, `baseUrl(URL)` | none | The address of the server |
| `connectionTimeout(Duration)` | 10 seconds | How long to wait for a connection |
| `readTimeout(Duration)` | 10 minutes | How long to wait for a response to a command |
| `wsTimeout(Duration)` | 30 seconds | The WebSocket handshake timeout; zero means the read timeout |
| `proxy(java.net.Proxy)` | none | The proxy between the client and the server |
| `authenticateAs(Credentials)` | none | The credentials for HTTP authentication |
| `sslContext(SSLContext)` | none | The SSL context for HTTPS |
| `version(String)` | `HTTP_1_1` | The HTTP version, a constant name of `java.net.http.HttpClient.Version` |
| `withFilter(Filter)` | | A request/response filter, see below |
| `withRetries()` | off | Retries the requests that failed to connect or got an empty 500 or a 503 response |
| `directConnect(boolean)` | off | Direct connect, see below |

A negative timeout is rejected. The client adds the `User-Agent` header and, for the session creation request, an
`X-Idempotency-Key` header.

A filter wraps the HTTP handler. `withFilter` replaces the filters that were set before it (the default ones stay),
so call it before `withRetries`.

```java
--8<-- "OptionsSnippets.java:client-config-filter"
```

With `withRetries`, a request that fails to connect is repeated up to 3 times, a request that gets an empty 500 or a 503
response up to 2 times.

### Direct Connect

Some grids answer the session request with the address of the node that runs the session. With `directConnect(true)`
the client sends the following commands to that address. The server reports it in the `directConnectProtocol`,
`directConnectHost`, `directConnectPort` and `directConnectPath` values (with or without the `appium:` prefix).

```java
--8<-- "OptionsSnippets.java:direct-connect"
```

Only `https` is accepted. Any other protocol fails the session creation with `SessionNotCreatedException`. The client
also refuses a loopback, link-local, unspecified or multicast address. If the response has no direct connect values,
the client stays on the original address.

### HTTP Client

The default transport is based on `java.net.http`. To use another HTTP stack, implement
[`HttpClient.Factory`](../api/io/appium/java_client/http/HttpClient.Factory.html) and pass it to the constructor
together with the server address (or use `AppiumCommandExecutor` for full control). The command executor of the driver
returns what the driver uses, for example to create a client of a plugin that talks to the same server.

```java
--8<-- "OptionsSnippets.java:http-factory"
```

## Quit and Session Reuse

Always end the session. `quit()` sends the command and releases the HTTP client. If the driver started the local
Appium service (see [Starting a local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)),
`quit()` stops the service too. Calling `quit()` on a driver without a session does nothing.

```java
--8<-- "OptionsSnippets.java:quit"
```

A driver can attach to a session that is running already, if you pass the address of the session
(`<server>/session/<id>`) to the constructor. The client does not check the session and does not know its
capabilities, except for the platform and automation names that you give. Use it for debugging only.

```java
--8<-- "OptionsSnippets.java:reuse"
```

`AndroidDriver` takes the automation name as well (UiAutomator2 or Espresso), `AppiumDriver` takes the platform and the
automation names. `IOSDriver` and the drivers of a single platform (`Mac2Driver`, `WincoreDriver`, `SafariDriver`, ...)
take the address only.

## See Also

- [Settings and contexts](settings-and-contexts.md)
- [Starting a local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Troubleshooting and environment](../environment.md)
- [`BaseOptions`](../api/io/appium/java_client/remote/options/BaseOptions.html) and
  [`AppiumClientConfig`](../api/io/appium/java_client/AppiumClientConfig.html) in the API reference
