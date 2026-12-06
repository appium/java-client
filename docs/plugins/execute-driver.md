# Execute Driver Plugin

The [execute-driver plugin](https://github.com/appium/appium/tree/master/packages/execute-driver-plugin) runs a
WebdriverIO script on the Appium server, in the session you send it from. The script makes many WebDriver commands in
one request, which saves round trips when the server is far from the test. The script is JavaScript.
`ExecuteDriverPlugin` sends it from Java and returns what it returned and what it logged.

Install the plugin on the server and start the server with it. The plugin runs arbitrary JavaScript, so it also needs
an insecure feature to be allowed:

```bash
appium plugin install execute-driver
appium --use-plugins=execute-driver --allow-insecure=<driver>:execute_driver_script
```

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:execute-driver-plugin` |
| Package | `io.appium.java_client.plugins.executedriver` |
| Main class | [`ExecuteDriverPlugin`](../api/io/appium/java_client/plugins/executedriver/ExecuteDriverPlugin.html) |
| Other classes | [`ScriptOptions`](../api/io/appium/java_client/plugins/executedriver/ScriptOptions.html), [`ScriptValue`](../api/io/appium/java_client/plugins/executedriver/ScriptValue.html), [`ScriptType`](../api/io/appium/java_client/plugins/executedriver/ScriptType.html) |
| Server plugin name | `execute-driver` |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:execute-driver-plugin'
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
        <artifactId>execute-driver-plugin</artifactId>
      </dependency>
    </dependencies>
    ```

The module brings the core `io.appium:java-client` with it.

## Run a Script

Wrap the driver of the session. The wrapper registers the command of the plugin in the driver and does not change the
driver class: `scripts.driver()` returns the driver as the exact type you gave.

```java
--8<-- "ExecuteDriverPluginSnippets.java:run"
```

In the script, `driver` is a WebdriverIO driver attached to your session. Use `await`, and `return` the value you want
back.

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
  `chromium:execute_driver_script` for the [Chromium driver](../drivers/chromium.md), which the end-to-end test of the
  module uses. Without the flag the server refuses the command and its error names the flag to set.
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
- `new ExecuteDriverPlugin<>(driver)` throws an `IllegalArgumentException` if the driver already has the command with
  another route. Wrapping the same driver twice is fine.
- The end-to-end test of the module (`./gradlew e2eExecuteDriverTest`) runs a script that reads an element text and a
  script that logs to the console, against headless Chrome.

Coming from v11? `AppiumDriver` no longer has `executeDriverScript`. Wrap the driver as above, or implement
`ExecutesDriverScript` on your own driver class and register `ExecuteDriverCommands.COMMANDS` in its constructor. See
the [migration guide](../v11-to-v12-migration-guide.md#the-plugins).

## See Also

- [Execute driver plugin README](https://github.com/appium/appium/tree/master/packages/execute-driver-plugin) and the
  [plugin API](https://appium.io/docs/en/latest/reference/api/plugins/#execute-driver-plugin) on the server side
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Storage plugin](storage.md), [Images plugin](images.md)
