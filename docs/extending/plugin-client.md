# Writing a Plugin Client

A plugin client is a Java class set for one Appium server plugin. The client ships three: the
[images](../plugins/images.md) plugin (`ComparesImages`, the `-image` locator), the
[execute driver](../plugins/execute-driver.md) plugin (`ExecutesDriverScript`) and the
[storage](../plugins/storage.md) plugin (`StorageClient`). You can write yours for a plugin that has none.

A plugin client uses the same classes as a [driver client](driver-client.md), so read the first sections of that page
first. This page shows what is specific to plugins. The samples build a client for an invented "notes" plugin that lets
a test attach notes to a session.

## What a Server Plugin Can Do, and What the Client Does

| The server plugin | The client |
|---|---|
| Adds routes to a session (`newMethodMap`) | Registers commands with `addCommand`, calls them with `CommandExecutionHelper` |
| Adds execute methods (`executeMethodMap`) | Calls them with `CommandExecutionHelper.executeScript` |
| Handles a locator strategy | A subclass of `AppiumBy` with a named factory, like `AppiumBy.image(...)` |
| Has settings | `setSetting(String, Object)` of `HasSettings`, with constants of your own |
| Serves routes outside a session | A small HTTP client, like `StorageClient` |
| Intercepts or changes standard commands | Nothing to register. The client has no hook that transforms standard commands or their results, except the [method call listeners](../The-event_firing.md#method-call-listeners) of your own process. |

A plugin cannot add capability mixins to the options class of a driver. If the plugin reads a capability, set it with
`options.setCapability("name", value)` or `amend`.

There are two shapes of client. Choose by the routes of the plugin.

- Routes inside a session (`/session/:sessionId/...`): a client that wraps a driver. The shipped ones are interfaces that
  the driver implements (`ComparesImages`, `ExecutesDriverScript`).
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
with the standard commands or with other plugins. A name that is added twice replaces the earlier route, and a plugin
does not know that, so the prefix is the only protection.

### The Typed Methods

Put the methods in an interface that extends `ExecutesMethod`:

```java
--8<-- "notes/HasNotes.java:mixin"
```

The interface works with any object that can execute commands. A user can implement it in their own driver class
(`class MyDriver extends AndroidDriver implements HasNotes`), as long as that class registers the commands with
`NotesCommands.addTo(this)`. That is easy to forget, and the shipped driver classes cannot be changed, so give users
the wrapper below.

### The Plugin Class

The plugin class wraps a driver, registers the routes in it and offers the methods. It does not change the class of
the driver:

```java
--8<-- "notes/NotesPlugin.java:plugin"
```

- The type parameter says what the plugin needs from the driver. `AppiumDriver` has `addCommand` and the execute
  methods, and every driver class of the client extends it.
- `driver()` returns the driver as the type the user gave, so the methods of the driver stay reachable.
- Creating the same plugin twice for a driver is fine, because the same definition replaces itself. Several plugins can
  wrap the same driver independently. Registration is explicit: nothing is discovered on the classpath, so a plugin
  client does nothing until the user creates it.

The plugin has to be enabled on the server. The client cannot know that, and a missing plugin shows up as an error
response of the first call. Turn the typical failure into a message that names the plugin, as `ExecutesDriverScript`
does.

```java
--8<-- "ExtendingPluginSnippets.java:usage"
```

### Locators

If the plugin handles a locator strategy, give it a named factory with a subclass of `AppiumBy`, in a class of the
plugin:

```java
--8<-- "notes/NotesBy.java:locators"
```

A locator is plain data, so `NotesBy.note(...)` needs no plugin instance and works with `driver.findElement`,
`element.findElement` and any other search context. `AppiumBy.image(...)` is the shipped example.

### Settings

A plugin with settings works through `HasSettings`, which every `AppiumDriver` has. The `Setting` enum cannot be
extended, so use the names. A request can set the settings of the driver and of the plugins together:

```java
--8<-- "ExtendingPluginSnippets.java:settingsTogether"
```

Offer constants for the names, or a typed shortcut in an interface that extends `HasSettings` (see
[Settings](driver-client.md#step-6-settings) of the driver client), so that nobody writes `"maxNotes"` by hand.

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
- The constructor that takes a driver reads its executor, which is the `AppiumCommandExecutor` of every driver class of
  the client.

```java
--8<-- "ExtendingPluginSnippets.java:adminUsage"
```

`StorageClient` shows the longer cases: JSON bodies, uploads over WebSockets, and finding the route root when plugin
versions mount their routes under different prefixes.

## Tests

Use a fake HTTP server, as for a driver (see [Tests](driver-client.md#tests)). It answers the routes outside a session
the same way: `GET /appium/notes/summary` with `{"value":{"count":2}}` gives `2` in `summary().get("count")`.

For a session plugin, check the request line and the body of every command after creating the plugin client with a
driver that is connected to the fake server.

## Packaging

The same as for a [driver client](driver-client.md#packaging), with these differences:

- The artifact is named `<name>-plugin`, for example `notes-plugin`.
- A plugin client depends on the client only, not on a driver of yours. It must work with every driver, so type its
  parameters by the classes it needs (`AppiumDriver`, `ExecutesMethod`, `HasSettings`) and not by the class of one
  driver.

## See Also

- [Writing a Driver Client](driver-client.md)
- The server side: [Build an Appium plugin](https://appium.io/docs/en/latest/developing/build-plugins/)
- The plugins of the client: [Images](../plugins/images.md), [Execute Driver](../plugins/execute-driver.md),
  [Storage](../plugins/storage.md)
