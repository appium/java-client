# Troubleshooting and environment

This page helps with the usual failures: the server does not start, the session is not created, a variable or a
binary is missing, or the versions of the libraries do not fit. It ends with the way to collect logs and to report an
issue.

## First checks

1. Is the server up? Open `http://127.0.0.1:4723/status` (use your host and port) in a browser or with `curl`. A
   running server answers with its build information. A refused connection means that nothing listens there.
2. Does the server log show the request? If the client reports an error but the server log has no trace of the
   request, the problem is between the two: the address, the base path, a proxy or a firewall.
3. Is the failure in the client or in the server? An error message that starts with a server-side text (the driver
   or Appium names, an `adb` or `xcodebuild` error) came from the server. Read the server log first. See
   [Logs](#logs).

## Environment variables

### What the client reads

The client reads only these, and only when it starts a [local server](The-starting-of-an-app-using-Appium-node-server-started-programmatically.md):

| Variable | Meaning |
|---|---|
| `NODE_BINARY_PATH` | The Node.js executable (`node` or `node.exe`) |
| `APPIUM_BINARY_PATH` | The main script of Appium, `node_modules/appium/build/lib/main.js` |
| `PATH` | Where `node` and `npm` are searched if the paths above are not set |

`NODE_BINARY_PATH` and `APPIUM_BINARY_PATH` are read from the Java system property of the same name first
(`-DAPPIUM_BINARY_PATH=...`), then from the environment.

### What the server and its drivers read

Everything else is read by the Appium server and its drivers, not by the client. The documentation of the driver
lists them. For example, the UiAutomator2 driver needs `JAVA_HOME` and `ANDROID_HOME`. Appium itself reads
`APPIUM_HOME` (where the drivers and plugins are installed), among others, see the
[environment variables of the server](https://appium.io/docs/en/latest/reference/cli/env-vars/).

If the server is started by the client, it gets the environment of the Java process. If you start it yourself,
it gets the environment of your shell.

### How to verify what is missing

Appium is a Node.js application and uses the environment of its `node` process. If an error mentions a missing
variable or a binary (`ANDROID_HOME`, `adb`, `java`, `xcodebuild`, ...), check the environment of that process, not
of your shell.

On macOS, `ps eww <PID>` prints the environment of a process, where `PID` is the process ID of the Node.js process of
Appium. On Linux, use `tr '\0' '\n' < /proc/<PID>/environ`. On Windows, [Process Explorer](https://learn.microsoft.com/sysinternals/downloads/process-explorer)
shows it. Then check:

- The variable is there and has the right value.
- For a missing binary, the folder of the binary is in `PATH`, the binary exists, and you can run it from a terminal.

### How to fix a missing variable

A server that is started from a terminal inherits the variables of that shell (`bash`, `zsh`, `cmd`). Check them with
`env` on macOS and Linux or `set` on Windows.

- On macOS and Linux, `export NAME=value` changes the current shell session. To keep the change, add it to the
  config file of your shell (`~/.zshrc` or `~/.bashrc`; `echo $SHELL` shows the shell) and reload it with
  `source ~/.zshrc` or open a new terminal.
- On Windows, `set NAME=value` changes the current session. To keep the change, edit the variables in the system
  settings and open a new command prompt.
- A variable can be set for one process only: `NAME=value appium` on macOS and Linux. This helps when Appium is
  started automatically with the operating system, before the usual environment is loaded.

### The server started from your test code

When the client starts the server, the server is a child of the Java process. It does not see the variables of your
shell, only those of the Java process. That is the reason of errors about missing variables even though they are
set in your terminal. Typical cases: an IDE or a Gradle daemon that was started from a launcher, not from a terminal,
a CI agent that runs as a service, a Java process started by another tool.

Print what the Java process has (`System.getenv()`), and add the variables the server needs on the builder.

```java
--8<-- "LocalServiceSnippets.java:environment"
```

The builder starts from the environment of the Java process, `withEnvironment` adds to it and overrides it. For other
ways to find Node.js and Appium, see
[how the client finds Node.js and Appium](The-starting-of-an-app-using-Appium-node-server-started-programmatically.md#how-the-client-finds-nodejs-and-appium).

## Typical errors

### The server is not found

| Message | Cause and fix |
|---|---|
| `NodeJS is either not installed or its executable not present in PATH` | Install Node.js, add it to `PATH`, or set `NODE_BINARY_PATH` |
| `The main NodeJS executable does not exist at '...'` | `NODE_BINARY_PATH` or `usingDriverExecutable` points to a missing file |
| `Node Package Manager (npm) is either not installed or its executable is not present in PATH` | The client runs `npm root -g` to find Appium. Add `npm` to `PATH` or set `APPIUM_BINARY_PATH` |
| `The main Appium script does not exist at '...'` | Appium is not installed globally at that place. Install it with `npm install -g appium`, or set `APPIUM_BINARY_PATH` to the `main.js` of your installation |

All of them are `InvalidServerInstanceException`, thrown by `AppiumServiceBuilder.build()`.

### The server does not start

`AppiumServerHasNotBeenStartedLocallyException` carries the details: the URL, the Node.js path, the arguments and the
last part of the server output.

| Message starts with | Cause and fix |
|---|---|
| `Appium HTTP server is not listening at ... after ... ms timeout` | The server is slow or crashed. Read the output in the message, increase `withTimeout(...)` |
| `Appium HTTP server has started and is listening although we were unable to get an OK response` | The base path of the server and the client differ. Use the same `--base-path` in both |

If the output shows an error about an argument, check the flags against the server version, see
[server flags](The-starting-of-an-app-using-Appium-node-server-started-programmatically.md#server-flags). Node.js must
also fit the server: Appium 3 needs Node.js 20.19 or newer, Appium 4 needs 22.22.2 or newer.

### Connection refused

A refused connection is reported as a `WebDriverException`. The message tells which case it is:

| Message | Meaning |
|---|---|
| `The appium server has accidentally died!` | The driver started the local server and the server is not running any more. Read the server log |
| `The session is closed!` | The local server is running, but the connection was refused. The session was most likely closed already |
| `Connection refused` | The driver was given an address and nothing listens on it. Check the host, the port, whether the server runs, and whether `localhost` and `127.0.0.1` resolve to the same interface |

A server that the client starts listens on `0.0.0.0` by default, and the client connects to the URL with this address.
Use `withIPAddress("127.0.0.1")` to make it a concrete address.

### The session is not created

`SessionNotCreatedException` has the reason of the server in its message. The usual ones:

- An unknown or missing `automationName`, or a driver that is not installed on the server. Check
  `appium driver list --installed`.
- A capability that the driver does not accept or with a wrong type. The server names it.
- The device, the simulator or the app is not available. The messages are specific to the driver; the driver
  documentation has a troubleshooting section for them.
- With direct connect, `Only 'https' is supported` and similar messages: the server returned a direct connect address
  that the client refuses, see [Client configuration](concepts/options.md#direct-connect).

`NoSuchSessionException` with `Session ID is null. Using WebDriver after calling quit()?` means the driver was used
after `quit()`.

### Versions of Selenium and of the modules

The client depends on `selenium-api` only, the version range is 4.50.0 up to (but not including) 5.0. Another version
of Selenium on the classpath shows up as `NoSuchMethodError`, `NoClassDefFoundError` or `ClassNotFoundException` for
`org.openqa.selenium` classes, often right at the first session.

1. Print the dependency tree (`./gradlew dependencies --configuration runtimeClasspath` or `mvn dependency:tree`) and
   find the versions of `selenium-api` and of the other `selenium-*` libraries.
2. All the Selenium libraries must have the same version, and it must not be lower than 4.50.0. A build that pins
   an older Selenium (for example through `selenium-java`) must be updated.
3. Classes of `selenium-support`, `selenium-remote-driver` and the others are not brought by the client. Declare what
   you use. See [Transitive dependencies](transitive-dependencies-management.md).

The modules of the client (core, drivers, plugins) have versions of their own. Import the BOM `io.appium:bom` and
leave out the versions of the modules, so that a set that was released together is used.

### InaccessibleObjectException on Java 16 and newer

The client reads and writes private members of your classes by reflection: the fields of page objects that the
[page factory](Page-objects.md) fills, the constructors and methods of widgets, and the conversion methods
(`toJson`, `asMap`, `toMap`) of the values you pass as command arguments.

On the classpath this works without any setup. `InaccessibleObjectException` appears if the class that is
accessed is in a named module (a Java module with `module-info.java`, or a library on the module path) and the
module does not open its package. The exception message names the module and the package, for example
`module my.tests does not "opens my.tests.pages" to module io.appium.java_client`.

Fix it on the side of that module, in this order:

1. Open the package in the `module-info.java` of your tests: `opens my.tests.pages to io.appium.java_client;`.
2. If you cannot change the module, add the JVM option the message asks for:
   `--add-opens my.tests/my.tests.pages=io.appium.java_client`. When the client is on the classpath, use
   `ALL-UNNAMED` instead of the client module name.
3. For a JDK module, the same option works, for example `--add-opens java.base/java.lang=ALL-UNNAMED`. Use the module
   and the package from the message, do not add options that the message does not name.

Downgrading Java is not needed.

## Logs

### Client logs

The client logs with the [SLF4J](https://www.slf4j.org) API and brings no logging implementation. Without one,
SLF4J prints a notice and drops the messages. Add an implementation, for example `slf4j-simple`:

=== "Gradle"

    ```gradle
    dependencies {
        testRuntimeOnly 'org.slf4j:slf4j-simple:2.0.20'
    }
    ```

=== "Maven"

    ```xml
    <dependency>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-simple</artifactId>
        <version>2.0.20</version>
        <scope>test</scope>
    </dependency>
    ```

Then turn on the DEBUG level for the client in `src/test/resources/simplelogger.properties`:

```properties
org.slf4j.simpleLogger.log.io.appium.java_client=debug
```

The logger names are the class names, below `io.appium.java_client`. At the DEBUG level the client logs each command
and its response (`AppiumRemoteWebDriver`), each HTTP request with its duration (`JdkHttpClient`), the created session
and the retries (see `withRetries`). With Logback or Log4j, set the level of the logger `io.appium.java_client` in
their configuration.

### Server logs

- Started by the client: the output of the server goes to `System.out`. Send it to a file or to your logger, or read it
  with `getStdOut()`, see [Logs](The-starting-of-an-app-using-Appium-node-server-started-programmatically.md#logs).
  `withLogFile(File)` makes the server write its log to a file.
- Started by you: add `--log appium.log` to the command line.
- To see more detail, start the server with `--log-level debug`
  (`withArgument(GeneralServerFlag.LOG_LEVEL, "debug")` in the builder). Appium 4 changed the default level from
  `debug` to `info`.
- A driver may offer log types through the session. `driver.manage().logs().getAvailableLogTypes()` lists them and
  `driver.manage().logs().get(type)` reads one.

Keep the server log of the whole failed session. It is what the maintainers need first.

## Report an issue

Check the [Appium issues](https://github.com/appium/appium/issues) first: the Java client only sends requests and
receives responses, and most failures come from the server or the driver. If the problem is in the client, follow
[How to report an issue](How-to-report-an-issue.md). Include the versions of the client modules, of Selenium, of Java,
of Appium and of the driver, a minimal code sample, the stack trace and the full server log, each as a gist or a
file.

## See also

- [Starting a local Appium server](The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Sessions, options and capabilities](concepts/options.md)
- [Transitive dependencies](transitive-dependencies-management.md)
- [How to report an issue](How-to-report-an-issue.md)
