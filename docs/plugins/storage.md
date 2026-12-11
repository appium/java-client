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
| Artifact | `io.appium:java-client` (nothing else to add) |
| Package | `io.appium.java_client.plugins.storage` |
| Main class | [`StorageClient`](../api/io/appium/java_client/plugins/storage/StorageClient.html) |
| Item class | [`StorageItem`](../api/io/appium/java_client/plugins/storage/StorageItem.html) (name, path on the server, size in bytes) |
| Server plugin name | `storage` |

## Installation

The client is part of the core artifact: there is nothing else to add. It needs Java 11+, Selenium 4.50.0+ and an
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

## Use the Server of a Driver

`StorageClient` has no constructor that takes a driver. To talk to the server of a session, pass
`driver.getRemoteAddress()`. The client does not use the session, so it works after `driver.quit()` too. It does not
inherit the client config of the driver: if the driver was created with an `AppiumClientConfig` (authentication, a
proxy, timeouts), pass the same config to `StorageClient` instead.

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

## See Also

- [Storage plugin README](https://github.com/appium/appium/tree/master/packages/storage-plugin) and the
  [plugin API](https://appium.io/docs/en/latest/reference/api/plugins/#storage-plugin) on the server side
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Images plugin](images.md), [Execute driver plugin](execute-driver.md)
