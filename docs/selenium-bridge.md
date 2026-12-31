# Selenium Interoperability

The drivers of the Appium client are not Selenium `RemoteWebDriver` instances: they implement `WebDriver` and the
other interfaces of `selenium-api`, and the client does not depend on `selenium-remote-driver`. Most tests do not
notice. Some Selenium code does need a `RemoteWebDriver`, for example the `Augmenter` or the BiDi modules like
`LogInspector`.

The optional artifact `io.appium:java-client-selenium-bridge` adapts an Appium driver to a `RemoteWebDriver` that
works in the same session.

| | |
|---|---|
| Artifact | `io.appium:java-client-selenium-bridge` |
| Package | `io.appium.java_client.selenium` |
| Entry point | [`SeleniumBridge`](api/io/appium/java_client/selenium/SeleniumBridge.html) |
| Brings | `io.appium:java-client` and `org.seleniumhq.selenium:selenium-remote-driver` (with its dependencies) |

## Setup

The bridge is released together with the client and has the same version. Add it next to `java-client`:

=== "Gradle"

    ```gradle
    dependencies {
        implementation 'io.appium:java-client:{{ client_version }}'
        implementation 'io.appium:java-client-selenium-bridge:{{ client_version }}'
    }
    ```

=== "Maven"

    ```xml
    <dependencies>
        <dependency>
            <groupId>io.appium</groupId>
            <artifactId>java-client</artifactId>
            <version>{{ client_version }}</version>
        </dependency>
        <dependency>
            <groupId>io.appium</groupId>
            <artifactId>java-client-selenium-bridge</artifactId>
            <version>{{ client_version }}</version>
        </dependency>
    </dependencies>
    ```

It works with every driver: `SeleniumBridge` takes any `AppiumRemoteWebDriver`, the base class of all the drivers
(`AndroidDriver`, `IOSDriver`, `AppiumDriver` and the others). The end-to-end tests of the bridge run with
`AndroidDriver` and `IOSDriver`.

The bridge needs `selenium-remote-driver` of the same Selenium version as `java-client`. Both declare the range from
4.50.0 to 5.0 and prefer 4.50.0, so the build resolves them to one version; see
[Transitive Dependencies](transitive-dependencies-management.md).

## RemoteWebDriver

[`SeleniumBridge.asRemoteWebDriver`](api/io/appium/java_client/selenium/SeleniumBridge.html) returns a
`BridgedRemoteWebDriver`, a Selenium `RemoteWebDriver` in the session of the Appium driver. Both share the same
session and the same HTTP client, so you can mix their commands freely.

```java
--8<-- "SeleniumBridgeSnippets.java:remote-web-driver"
```

- The driver must have a session, otherwise `IllegalStateException` is thrown.
- The same instance is returned for the same Appium driver as long as it is referenced, its BiDi connection is not
  closed and the driver still has a session.
- `getWrappedDriver()` returns the Appium driver.
- Quitting either driver ends the session. A later `asRemoteWebDriver` call for it throws `IllegalStateException`.

```java
--8<-- "SeleniumBridgeSnippets.java:wrapped"
```

!!! warning
    Elements are not interchangeable between the two drivers. An element that one driver found cannot be passed to the
    other one, for example as a script argument. Find it again with the driver that needs it.

The Selenium commands that Appium does not serve, like downloads, are not available.

## BiDi

Start the session with the `webSocketUrl` capability (`options.enableBiDi()`), then pass the Selenium driver to a
BiDi module. Selenium opens the WebSocket connection when the bridge is created. It uses the timeouts, the proxy,
the SSL context and the HTTP version of the `AppiumClientConfig` of the driver.

The server chooses the `webSocketUrl`, so the bridge checks it. It must start with `ws://` or `wss://`.

- If it points to the host of the server URL (the configured one, or the one of `directConnect`), the credentials
  of the `AppiumClientConfig` are used. Addresses of the local machine count as one host. A `ws://` URL gets no
  credentials from an `https` server.
- Another host, including another name of the server, gets no credentials of the `AppiumClientConfig`. A user name and
  password in the `webSocketUrl` itself are still sent. It must resolve, and not to a loopback,
  link-local, unspecified or multicast address. A name that also has an address of the server may have IPv6
  link-local ones.
- Otherwise the bridge logs a warning and has no BiDi connection.

The check resolves the name before Selenium does. The JVM normally caches the address, but a proxy, or a disabled DNS
cache, can lead the connection to another one.
The `SSLContext` is used for every host, so a client certificate in it is presented to the host that the server chose.
If the driver does not use an `AppiumCommandExecutor`, the server host is unknown and every host counts as another one.

Only the `webSocketUrl` is checked, and only BiDi goes without the credentials. `getClientConfig()` of the bridge keeps
them, so a DevTools connection (`getDevTools()` after the `Augmenter`) uses them, wherever the server points it.

This listens to the log events of the session with the `LogInspector` of Selenium:

```java
--8<-- "SeleniumBridgeSnippets.java:bidi-logs"
```

`onLog` receives all the log entries, `onGenericLog` the generic ones (the text, the level and the type). A
`LogInspector` created with a context id listens to that context only. `NATIVE_CONTEXT` (from `HasBrowserCheck`) is
the native app:

```java
--8<-- "SeleniumBridgeSnippets.java:bidi-native-logs"
```

The server driver has to support the events: the UiAutomator2 and XCUITest drivers send `log.entryAdded`. Without
the `webSocketUrl` capability the BiDi modules fail with `BiDiException`.

### The Connection

The connection stays open until `closeBiDi()` or `quit()`, so release it when you are done with the BiDi modules.
`closeBiDi()` keeps the session open, but the modules that were created before cannot be used afterwards. The next
`asRemoteWebDriver` call opens a new connection.

To customize the HTTP client that opens the connection, use the overload `asRemoteWebDriver(driver, factory)` with a
Selenium `HttpClient.Factory`. It creates a new Selenium driver with its own connection on every call.

## Migrating from the Logs Broadcast

`ListensToLogcatMessages` (Android) and `ListensToSyslogMessages` (iOS), together with the `StringWebSocketClient`
they use, are deprecated for removal since 11.1.0. The Appium drivers deprecated the `mobile: startLogsBroadcast` and
`mobile: stopLogsBroadcast` commands that they call. Subscribe to the BiDi `log.entryAdded` event instead. It is
delivered over the connection of the session, so there is no need to know the host and the port of the Appium server.

The `type` of a log entry is the source of the log. Filter by `syslog` to get the device log: the UiAutomator2
driver reports the `adb logcat` lines with this type, and the XCUITest driver the system log. Other types, like
`crashlog` on iOS, arrive in the same listener. The level is one of `debug`, `info`, `warn` and `error`.

```java
--8<-- "SeleniumBridgeSnippets.java:device-log"
```

## See Also

- [Event Listeners](The-event_firing.md)
- [Transitive Dependencies](transitive-dependencies-management.md)
- [UiAutomator2 driver](drivers/uiautomator2.md), [XCUITest driver](drivers/xcuitest.md)
