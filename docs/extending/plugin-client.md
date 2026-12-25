# Writing a Plugin Client

A plugin client is a Java module for one Appium server plugin. The modules in this repository
([`images-plugin`](../plugins/images.md), [`execute-driver-plugin`](../plugins/execute-driver.md),
[`storage-plugin`](../plugins/storage.md), [`flutter-plugin`](../plugins/flutter.md),
[`detox-xcuitest-plugin`](../plugins/detox-xcuitest.md)) are plugin clients, and so can yours be, for a plugin that has no module here.

A plugin client uses the same extension API as a [driver client](driver-client.md), with the same stability promise,
so read the first sections of that page first. This page shows what is specific to plugins. The samples build a client
for an invented "notes" plugin that lets a test attach notes to a session.

## What a Server Plugin Can Do, and What the Client Does

| The server plugin | The client |
|---|---|
| Adds routes to a session (`newMethodMap`) | Registers commands with `addCommands`, calls them with `CommandExecutionHelper` |
| Adds execute methods (`executeMethodMap`) | Calls them with `CommandExecutionHelper.executeScript` |
| Handles a locator strategy | A factory over `AppiumBy.of`, like `ImagesBy.image(...)` |
| Has settings | An enum that implements `Setting` |
| Serves routes outside a session | A small HTTP client, like `StorageClient` |
| Intercepts or changes standard commands | Nothing to register. The core has no hook that transforms standard commands or their results. |

A plugin cannot add capability mixins to the options class of a driver. If the plugin reads a capability, set it with
`options.setCapability("name", value)`.

There are two shapes of client. Choose by the routes of the plugin.

- Routes inside a session (`/session/:sessionId/...`): a client that wraps a driver. See
  [`ImagesPlugin`](../api/io/appium/java_client/plugins/images/ImagesPlugin.html) and
  [`ExecuteDriverPlugin`](../api/io/appium/java_client/plugins/executedriver/ExecuteDriverPlugin.html).
- Routes of the server (`/appium/...`), usable without a session: a client with its own HTTP client. See
  [`StorageClient`](../api/io/appium/java_client/plugins/storage/StorageClient.html).

## A Client for the Routes of a Session

### The Commands

The routes are commands, described the same way as the routes of a driver (see
[the routes of the driver](driver-client.md#step-2-the-routes-of-the-driver)):

```java
--8<-- "notes/NotesCommands.java:commands"
```

Commands are named and shaped by the server plugin. Give the names a prefix of the plugin so that they do not clash
with the standard commands or with other plugins.

### The Typed Methods

Put the methods in an interface that extends `ExecutesMethod`:

```java
--8<-- "notes/HasNotes.java:mixin"
```

The interface works with any object that can execute commands. A user can implement it in their own driver class
(`class MyDriver extends AcmeDriver implements HasNotes`), as long as that class registers
`NotesCommands.COMMANDS`. That is easy to forget, so give users the wrapper below.

### The Plugin Class

The plugin class wraps a driver, registers the routes in it and offers the methods. It does not change the class of
the driver:

```java
--8<-- "notes/NotesPlugin.java:plugin"
```

- The type parameter says what the plugin needs from the driver: `ExecutesMethod` to run commands, `CanAddCommands`
  to register routes. `AppiumDriver` and every driver module have both. Add `HasSettings` if the plugin works with
  settings, as `ImagesPlugin` does.
- `driver()` returns the driver as the type the user gave, so the methods of the driver stay reachable.
- The plugin registers its commands with `CommandClashPolicy.FAIL`. A clash means that two plugins, or a plugin and
  a driver, disagree about a command name. It is better to learn that at once than to send a request to the wrong route.
  Creating the same plugin twice for a driver is fine, because the same definition is never a clash.
- Several plugins can wrap the same driver independently. Registration is explicit: nothing is discovered on the
  classpath, so a plugin client does nothing until the user creates it.

The plugin has to be enabled on the server. The client cannot know that, and a missing plugin shows up as an error
response of the first call. Turn the typical failure into a message that names the plugin, as
[`ExecutesDriverScript`](../api/io/appium/java_client/plugins/executedriver/ExecutesDriverScript.html) does.

```java
--8<-- "ExtendingPluginSnippets.java:usage"
```

### Locators

If the plugin handles a locator strategy, give it a named factory over `AppiumBy.of`, in a class of the plugin:

```java
--8<-- "notes/NotesBy.java:locators"
```

A locator is plain data, so `NotesBy.note(...)` needs no plugin instance and works with `driver.findElement`,
`element.findElement` and any other search context. `ImagesBy.image(...)` is the shipped example.

### Settings

A plugin with settings has an enum that implements `Setting`:

```java
--8<-- "notes/NotesSetting.java:settings"
```

The enum works with `setSetting` of every driver, also in one request with the settings of the driver and of other
plugins. For a setting that has no enum, `Setting.of("name")` creates one:

```java
--8<-- "ExtendingPluginSnippets.java:settingsTogether"
```

`ImagesPlugin` also offers `setSetting(ImagesSetting, value)` so that users of the plugin need not reach for the driver.

## A Client for the Routes of the Server

Some plugin routes do not belong to a session: they exist before and after one. Such a client needs no driver. It
needs the address of the server and the HTTP settings of the user (headers, proxy, timeouts), so take an
[`AppiumClientConfig`](../api/io/appium/java_client/AppiumClientConfig.html) and an
`HttpClient.Factory`, and offer a constructor that reads both from a driver:

```java
--8<-- "notes/NotesAdminClient.java:client"
```

- `AppiumClientConfig` is immutable. With direct connect on, the address in a driver's config is the direct connect
  address.
- `AppiumW3CHttpResponseCodec` decodes the response, as `StorageClient` does. An error response comes back as a
  `WebDriverException` in the value, which the client throws.
- `HttpClient` can also open WebSockets (`openSocket`), which `StorageClient` uses to upload files.
- The client does not touch the session, so it stays usable after `driver.quit()`.

```java
--8<-- "ExtendingPluginSnippets.java:adminUsage"
```

`StorageClient` shows the longer cases: JSON bodies, uploads over WebSockets, and finding the route root when plugin
versions mount their routes under different prefixes.

## Tests

Use a fake HTTP server, as for a driver (see [Tests](driver-client.md#tests)). The same `StubAppiumServer` answers the
routes outside a session too:

```java
server.respond("GET /appium/notes/summary", "{\"value\":{\"count\":2}}");
var summary = new NotesAdminClient(driver).summary();
assertEquals(2, ((Number) summary.get("count")).intValue());
```

For a session plugin, check the request line and the body of every command after creating the plugin client with a
driver that is connected to the stub server.

## Packaging

The same as for a [driver client](driver-client.md#packaging), with these differences:

- The artifact is named `<name>-plugin`, for example `notes-plugin`.
- The modules of this repository use the package `io.appium.java_client.plugins.<name>`; use a package of your own.
- A plugin client depends on the core only, not on a driver module. It must work with every driver, so type its
  parameters by the interfaces it needs (`ExecutesMethod`, `CanAddCommands`, `HasSettings`) and not by a driver class.

## See Also

- [Writing a driver client](driver-client.md)
- The server side: [Build an Appium plugin](https://appium.io/docs/en/latest/developing/build-plugins/)
- The plugin modules: [Images](../plugins/images.md), [Execute driver](../plugins/execute-driver.md),
  [Storage](../plugins/storage.md), [Flutter](../plugins/flutter.md), [Detox XCUITest](../plugins/detox-xcuitest.md)
