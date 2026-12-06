# Storage Plugin

The [storage plugin](https://github.com/appium/appium/tree/master/packages/storage-plugin) gives the Appium server a
folder for files, for example application packages. You upload a file once and every session of that server can use
it. `StorageClient` uploads, lists and deletes the files from Java.

Install the plugin on the server and start the server with it:

```bash
appium plugin install storage
appium --use-plugins=storage
```

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:storage-plugin` |
| Package | `io.appium.java_client.plugins.storage` |
| Main class | [`StorageClient`](../api/io/appium/java_client/plugins/storage/StorageClient.html) |
| Item class | [`StorageItem`](../api/io/appium/java_client/plugins/storage/StorageItem.html) (name, path on the server, size in bytes) |
| Server plugin name | `storage` |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:storage-plugin'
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
        <artifactId>storage-plugin</artifactId>
      </dependency>
    </dependencies>
    ```

The module brings the core `io.appium:java-client` with it.

## Add, List and Delete Files

The client needs the address of the server and no session.

```java
--8<-- "StoragePluginSnippets.java:manage"
```

| Method | What it does |
|---|---|
| `add(File)` | Uploads the file under its own name. |
| `add(File, String)` | Uploads the file under the given name. An item with that name is replaced. |
| `list()` | Returns the items as `List<StorageItem>`. |
| `delete(String)` | Deletes the item by name and returns `true`, or `false` if the server did not delete anything. |
| `reset()` | Removes all items. |

`add` sends the SHA-1 of the file, streams the content over a web socket and returns when the server confirms that the
checksums match. It waits for the confirmation for the time the server announces for the upload and throws an
`IllegalStateException` after that. If the server reports an error, `add` throws a `WebDriverException` with its
message.

## Connect with a Client Config

Use an `AppiumClientConfig` when the server is behind a base path, needs authentication or a proxy, or when you need
other timeouts. The base URL of the config is the address of the server, with the base path if there is one.

```java
--8<-- "StoragePluginSnippets.java:config"
```

## Use the Settings of a Driver

`new StorageClient(driver)` talks to the server of the driver the same way the driver does: the same address
(the direct connect address when that is enabled), client config and HTTP client factory. The client does not use the
session, so it works after `driver.quit()` too.

```java
--8<-- "StoragePluginSnippets.java:driver"
```

## What the Server Does

- One storage exists for the whole server process, shared by all sessions. It is a flat folder: no subfolders.
- The files are kept in a new temporary folder. The server reads `APPIUM_STORAGE_ROOT` (another folder) and
  `APPIUM_STORAGE_KEEP_ALL` (keep the files on `reset`) from its environment.
- `StorageItem.getPath()` is the full path of the item on the file system of the server.
- Several uploads can run in parallel, up to 20.
- The routes are mounted at `/appium/storage` under the base path of the server. The client also tries the older
  layouts of the plugin (without the base path, and the legacy `/storage` prefix) and keeps the first that answers.

## Limitations

- Everything on the server side comes from the plugin; the client adds no storage features of its own.
- The plugin is meant for servers in private networks. The server docs advise to check the setup with your security
  team before you enable it on a public server.
- The end-to-end test of the module (`./gradlew e2eStorageTest`) starts a local server with the plugin and adds, lists,
  deletes and resets files.

Coming from v11? The package did not change, only the artifact is new, see the
[migration guide](../v11-to-v12-migration-guide.md#the-plugins).

## See Also

- [Storage plugin README](https://github.com/appium/appium/tree/master/packages/storage-plugin) and the
  [plugin API](https://appium.io/docs/en/latest/reference/api/plugins/#storage-plugin) on the server side
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Images plugin](images.md), [Execute driver plugin](execute-driver.md)
