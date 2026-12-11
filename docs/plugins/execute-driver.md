# Execute Driver Plugin

The [execute-driver plugin](https://github.com/appium/appium/tree/master/packages/execute-driver-plugin) runs a
WebdriverIO script on the Appium server, in the session you send it from. The script makes many WebDriver commands in
one request, which saves round trips when the server is far from the test. The script is JavaScript.
`ExecutesDriverScript` sends it from Java and returns what it returned and what it logged. Every `AppiumDriver`
implements this interface, so `executeDriverScript` is a method of the driver.

Install the plugin on the server and start the server with it. The plugin runs arbitrary JavaScript, so it also needs
an insecure feature to be allowed:

```bash
appium plugin install execute-driver
appium --use-plugins=execute-driver --allow-insecure=<driver>:execute_driver_script
```

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` (nothing else to add) |
| Interface | [`ExecutesDriverScript`](../api/io/appium/java_client/ExecutesDriverScript.html), implemented by [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) |
| Package of the helpers | `io.appium.java_client.driverscripts` |
| Other classes | [`ScriptOptions`](../api/io/appium/java_client/driverscripts/ScriptOptions.html), [`ScriptValue`](../api/io/appium/java_client/driverscripts/ScriptValue.html), [`ScriptType`](../api/io/appium/java_client/driverscripts/ScriptType.html) |
| Server plugin name | `execute-driver` |

## Installation

The plugin client is part of the core artifact: there is nothing else to add. It needs Java 11+, Selenium 4.50.0+ and an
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

## Run a Script

Call `executeDriverScript` on the driver of the session. In the script, `driver` is a WebdriverIO driver attached to
your session. Use `await`, and `return` the value you want back.

```java
--8<-- "ExecuteDriverPluginSnippets.java:run"
```

## Read the Result and the Logs

`executeDriverScript(script)` returns a `ScriptValue`. `getResult()` is the value the script returned, as plain JSON
data: a string, a number, a boolean, a list or a map. `getLogs()` maps the console levels `log`, `warn` and `error` to
the lists of messages the script printed.

Pass `ScriptOptions` to set the script type and a timeout:

```java
--8<-- "ExecuteDriverPluginSnippets.java:options"
```

| `ScriptOptions` method | What it does |
|---|---|
| `withScriptType(ScriptType)` | The script flavour. `WEBDRIVERIO` is the only value, and the default. |
| `withTimeout(long)` | The time in milliseconds the server gives the script. The server default is one hour. |

## What the Server Needs

- The plugin enabled with `--use-plugins=execute-driver`.
- The insecure feature `execute_driver_script` allowed for the driver of the session, in the form
  `--allow-insecure=<driver>:execute_driver_script`. `<driver>` is the automation name of that driver, for example
  `chromium:execute_driver_script` for the [Chromium driver](../drivers/chromium.md). Without the flag the server
  refuses the command and its error names the flag to set.
- A local server started from Java gets both through the builder:

```java
--8<-- "ExecuteDriverPluginSnippets.java:server"
```

The plugin works with any driver; the script drives the same session through WebdriverIO.

## Limitations

- Only WebdriverIO scripts are supported, so the script is JavaScript.
- The script runs in a Node.js `vm` context. The server docs say that `vm` is not a full security boundary and that the
  plugin is highly privileged: enable it only for clients you trust.
- If the plugin is not active, `executeDriverScript` fails with a `WebDriverException` that points at the plugin and the
  flag.

## See Also

- [Execute driver plugin README](https://github.com/appium/appium/tree/master/packages/execute-driver-plugin) and the
  [plugin API](https://appium.io/docs/en/latest/reference/api/plugins/#execute-driver-plugin) on the server side
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Storage plugin](storage.md), [Images plugin](images.md)
