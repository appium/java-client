# Starting a Local Appium Server

The client can start an Appium server on the local machine, wait until it answers, and stop it at the end. This is
what [`AppiumDriverLocalService`](api/io/appium/java_client/service/local/AppiumDriverLocalService.html) does. It is
configured with [`AppiumServiceBuilder`](api/io/appium/java_client/service/local/AppiumServiceBuilder.html). Both are
in the `io.appium:java-client` artifact.

!!! note
    The service starts the server process. It does not install Appium or its drivers. Install them first with
    `npm install -g appium` and `appium driver install <name>`, see the
    [Appium documentation](https://appium.io/docs/en/latest/quickstart/install/).

## Start with the Defaults

```java
--8<-- "LocalServiceSnippets.java:default"
```

`buildDefaultService()` is the same as `new AppiumServiceBuilder().build()`. The service is `Closeable`: `close()`
calls `stop()`.

## How the Client Finds Node.js and Appium

The service runs `node <main.js> <arguments>`. It looks for both files in this order and uses the first one that
exists:

| What | 1 | 2 | 3 |
|---|---|---|---|
| Node.js executable | `usingDriverExecutable(File)` | the `NODE_BINARY_PATH` system property, then the environment variable | `node` found in `PATH` |
| Appium main script | `withAppiumJS(File)` | the `APPIUM_BINARY_PATH` system property, then the environment variable | `<npm root -g>/appium/build/lib/main.js` |

The names are also available as `AppiumServiceBuilder.NODE_PATH` and `AppiumServiceBuilder.APPIUM_PATH`.

If a path you set does not exist, or nothing is found, `build()` throws `InvalidServerInstanceException` with the
location that it checked. The third way for Appium needs `npm` in `PATH`. A server that is installed locally (without
`-g`), with `nvm` versions that differ from the one in `PATH`, or in a custom prefix is not found there. Set
`APPIUM_BINARY_PATH` (the file `node_modules/appium/build/lib/main.js` of the installation) for such setups.

```java
--8<-- "LocalServiceSnippets.java:paths"
```

## Configure the Server

```java
--8<-- "LocalServiceSnippets.java:builder"
```

| Method | Meaning |
|---|---|
| `usingPort(int)` | The port. The builder starts with 4723. A negative value is rejected |
| `usingAnyFreePort()` | Pick a free port when `build()` is called |
| `withIPAddress(String)` | The address to listen on. The default is `0.0.0.0`, all interfaces |
| `withLogFile(File)` | Passes `--log <file>` to the server |
| `withArgument(ServerArgument)` | A flag without a value |
| `withArgument(ServerArgument, String)` | A flag with a value |
| `withCapabilities(Capabilities)` | The default capabilities of the server, see below |
| `withEnvironment(Map)` | The environment of the server process, see below |
| `withTimeout(Duration)` | How long `start()` waits for the server. The default is 20 seconds |

The methods return the builder, so calls chain. `build()` returns a service that is not started yet.

Passing `--port`, `--address`, `--log` or `--base-path` through `withArgument` has the same effect as the dedicated
method (`usingPort`, `withIPAddress`, `withLogFile`).

!!! tip
    The server listens on all interfaces by default. Use `withIPAddress("127.0.0.1")` if only the local machine
    needs it.

### Server Flags

[`GeneralServerFlag`](api/io/appium/java_client/service/local/flags/GeneralServerFlag.html) lists the common server
flags, for example `LOG_LEVEL`, `LOG_TIMESTAMP`, `SESSION_OVERRIDE`, `BASEPATH`, `USE_DRIVERS`, `USE_PLUGINS`,
`ALLOW_INSECURE`, `KEEP_ALIVE_TIMEOUT` and `TEMP_DIRECTORY`. A boolean flag is passed without a value.

`ServerArgument` has one method, `getArgument()`, so a flag that has no constant can be passed as a lambda that
returns its name. The flags of a driver or a plugin have the form `--driver-<name>-<flag>` and
`--plugin-<name>-<flag>`. `XCUITestServerFlag` is a ready-made constant for `--driver-xcuitest-webdriveragent-port`
(Appium 4 and later).

```java
--8<-- "LocalServiceSnippets.java:scoped-arguments"
```

A flag that the server does not recognize fails the server startup, and `start()` throws. Check the flags against the
[server CLI reference](https://appium.io/docs/en/latest/reference/cli/server/) of your Appium version.

!!! warning "Deprecated flags"
    Appium 4 removed several server arguments. The matching constants of `GeneralServerFlag` (`SHELL`,
    `CALLBACK_ADDRESS`, `CALLBACK_PORT`, `CONFIGURATION_FILE`, `STRICT_CAPS`, `DEBUG_LOG_SPACING`, `ASYNC_TRACE`,
    `ENABLE_HEAP_DUMP`) and the whole `AndroidServerFlag` and `IOSServerFlag` enums are deprecated. They have no effect
    on Appium 4, and the server can reject them as unknown arguments. Use `LONG_STACKTRACE` instead of `ASYNC_TRACE`.

### Drivers, Plugins and Insecure Features

Plugins must be installed on the server and activated. A feature that Appium treats as insecure must be allowed.

```java
--8<-- "LocalServiceSnippets.java:plugins"
```

!!! note "Appium 3 and later"
    Appium 3 requires the scope prefix in `--allow-insecure`: `uiautomator2:adb_shell` for one driver, `*:adb_shell`
    for all of them. A name without the prefix makes the server fail at startup.

### Default Capabilities

`withCapabilities` passes the options to the server as `--default-capabilities`. The server adds them to
the capabilities of every session. A repeated call merges the capabilities.

```java
--8<-- "LocalServiceSnippets.java:default-capabilities"
```

On Windows, pass `true` as the second argument, `withCapabilities(caps, true)`, to quote the JSON for the command
line.

### Environment

The server process inherits the environment of the Java process. `withEnvironment(Map)` adds variables to it and
overrides the ones with the same name. This is the place for variables the server needs and the Java process does
not have, such as `ANDROID_HOME` or `APPIUM_HOME`. See [Troubleshooting](environment.md).

```java
--8<-- "LocalServiceSnippets.java:environment"
```

## Port and Address

`service.getUrl()` is the base URL of the server: the address, the port and the base path. The port is chosen when
`build()` runs, so `getUrl()` has the real value even with `usingAnyFreePort()`.

After `build()` the builder forgets the port. The next `build()` of the same builder picks a free port. Set
`usingPort(...)` again if you want a fixed one.

With a base path, `getUrl()` includes it.

```java
--8<-- "LocalServiceSnippets.java:base-path"
```

## Use the Service with a Driver

Every driver class accepts an `AppiumServiceBuilder` or an `AppiumDriverLocalService` in the constructor, in place
of the server URL. The driver builds the service if needed, starts it when it creates the session, and stops it
in `quit()`.

```java
--8<-- "LocalServiceSnippets.java:with-driver"
```

If you pass the URL to the driver, the driver does not own the server and `quit()` leaves it running. Use this
form when one server serves several sessions.

```java
--8<-- "LocalServiceSnippets.java:service-outlives-driver"
```

A driver created without a URL or a service, `new AndroidDriver(options)`, starts a default service
(`AppiumDriverLocalService.buildDefaultService()`), so it listens on port 4723. If your own server already uses this
port, pass its URL to the driver.

## Logs

The output of the server (stdout and stderr together) goes to `System.out`. Change it with the output stream
methods.

```java
--8<-- "LocalServiceSnippets.java:logs"
```

`getStdOut()` returns the output that the service has collected, or `null` if the server was never started.
`removeOutPutStream` removes one stream, `clearOutPutStreams` all of them, including `System.out`.

To route the lines to your SLF4J logging, use `enableDefaultSlf4jLoggingOfOutputData()`. A line becomes a message of
the logger `appium.service.<module>`, where `<module>` is the first bracketed word of the line in lower case (for
example `[ADB]` is logged by `appium.service.adb`), and `appium.service` for the lines without one. The colors of
the line, the session signature that the server puts before the module, as in `[1a2b3c4d][ADB]`, and the instance id
of a driver or plugin, as in `[XCUITestDriver@a1b2]`, are skipped. The driver that follows a plugin name is skipped
too, so `[FakePlugin@1a2b <FakeDriver@3c4d>]` is logged by `appium.service.fakeplugin`. The lines that start with
`[debug]` are logged at the DEBUG level, the others at INFO. The server must not print timestamps (the default) for
this parsing to work.
`addSlf4jLogMessageConsumer` gives you the line and the logger to do something else.

```java
--8<-- "LocalServiceSnippets.java:slf4j"
```

## Start, Stop and Timeouts

- `start()` runs the server and waits until `/status` answers. It returns at once if the server is running already.
  The wait is limited by `withTimeout` (20 seconds by default) and ends as soon as the server process exits, unless
  another process already listened at the address before the start. On failure
  `AppiumServerHasNotBeenStartedLocallyException` is thrown, and the process is destroyed if this call started it. The
  message has the URL, the response of the server if there was one, the path to Node.js, the arguments and the tail of
  the server output.
- `start()` logs a warning if another process already listens at the address, because the driver may then use that
  process. The next major version will throw an exception if the driver would do so.
- `isRunning()` is true if the process is alive and answers `/status`.
- `stop()` asks the process to end and waits for up to 60 seconds, then forces it. It does nothing if the server
  is not running.

Increase `withTimeout` on slow machines, in CI, or when many drivers and plugins load at startup.

!!! note
    `AppiumDriverLocalService` and `AppiumServiceBuilder` do not extend Selenium's `DriverService` since version 11.
    They manage the server of the machine that runs the test only, not a remote one.

## See Also

- [Sessions and Options](concepts/options.md)
- [Troubleshooting](environment.md)
- [`AppiumDriverLocalService`](api/io/appium/java_client/service/local/AppiumDriverLocalService.html),
  [`AppiumServiceBuilder`](api/io/appium/java_client/service/local/AppiumServiceBuilder.html) and
  [`GeneralServerFlag`](api/io/appium/java_client/service/local/flags/GeneralServerFlag.html) in the API reference
- [Appium server CLI reference](https://appium.io/docs/en/latest/reference/cli/server/)
