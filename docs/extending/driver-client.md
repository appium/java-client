# Writing a Driver Client

A driver client is a Java module for one Appium server driver: its options class, its driver class, and typed methods
for the commands, locators and settings of that driver. The modules in this repository
([`uiautomator2-driver`](../drivers/uiautomator2.md), [`mac2-driver`](../drivers/mac2.md), ...) are built this way,
and so can yours be, for a driver that has no module here.

This page builds a small driver client for an invented driver called "Acme" and says what to use and what to avoid.
Every sample is compiled with the documentation build, and the steps were run against a stub server.

## Do You Need a Module?

Maybe not. `AppiumDriver` talks to any Appium driver. Options, scripts and locators have generic forms:

```java
--8<-- "ExtendingDriverSnippets.java:withoutModule"
```

A module adds what these calls lack: typed options, typed methods for the driver's routes, settings and locators with
names, page-factory annotations. Write one when you or your team use the driver in many tests.

## What the Core Promises

`io.appium.java_client` (the core) is built for this use. It has no platform or driver in it, and its types are marked:

| Marker | Meaning |
|---|---|
| [`@ExtensionApi`](../api/io/appium/java_client/annotations/ExtensionApi.html) | What driver and plugin authors build on. |
| [`@Internal`](../api/io/appium/java_client/annotations/Internal.html), or any type in an `internal` package | Public only because other packages of the library need it. It can change or disappear in any release. Do not use it. |
| no marker | The public API for applications. |

Everything public that is not `@Internal` follows one compatibility rule. The API of every released
module is compared with its last release in CI. A change that breaks the binary or the source compatibility needs a
new major version of the core, and the change is announced by a breaking commit. While a version line is a prerelease
(`12.0.0-beta.N`), the API can still change between its releases.

In practice: a module compiled against core 12.0 keeps working with every later 12.x, so it can declare the range
`[12.0.0,13)` (see [Packaging](#packaging)). The modules in this repository follow the rule themselves: a test of the
build fails when a driver or plugin module uses an `internal` package or any `@Internal` member.

The extension API, by task:

| You need to | Use |
|---|---|
| Create the session and send commands | [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html), [`AppiumClientConfig`](../api/io/appium/java_client/AppiumClientConfig.html), [`AppiumCommandExecutor`](../api/io/appium/java_client/remote/AppiumCommandExecutor.html) |
| Add the routes of the driver | [`CanAddCommands`](../api/io/appium/java_client/CanAddCommands.html) (`addCommands`), [`CommandClashPolicy`](../api/io/appium/java_client/CommandClashPolicy.html), [`AppiumCommand`](../api/io/appium/java_client/AppiumCommand.html), [`AppiumCommandInfo`](../api/io/appium/java_client/AppiumCommandInfo.html) |
| Call the routes and the execute methods | [`ExecutesMethod`](../api/io/appium/java_client/ExecutesMethod.html), [`CommandExecutionHelper`](../api/io/appium/java_client/CommandExecutionHelper.html) |
| Define the capabilities | [`BaseOptions`](../api/io/appium/java_client/remote/options/BaseOptions.html), [`CanSetCapability`](../api/io/appium/java_client/remote/options/CanSetCapability.html), [`CapabilityReader`](../api/io/appium/java_client/remote/options/CapabilityReader.html), and the `Supports*Option` mixins of the W3C and base-driver capabilities |
| Define locator strategies | [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) (`AppiumBy.of`) |
| Define settings | [`Setting`](../api/io/appium/java_client/settings/Setting.html), [`HasSettings`](../api/io/appium/java_client/settings/HasSettings.html) |
| Support page objects | [`HasNativeLocators`](../api/io/appium/java_client/pagefactory/HasNativeLocators.html), [`NativeLocators`](../api/io/appium/java_client/pagefactory/NativeLocators.html) |
| Support contexts (webviews) | [`SupportsContextSwitching`](../api/io/appium/java_client/contexts/SupportsContextSwitching.html) |
| Pass arguments to a local server | [`ServerArgument`](../api/io/appium/java_client/service/local/flags/ServerArgument.html), [`AppiumServiceBuilder`](../api/io/appium/java_client/service/local/AppiumServiceBuilder.html) |
| Make your own HTTP calls | The `io.appium.java_client.http` package |

The core knows no driver names: there is no `AutomationName` or `MobilePlatform` constant to extend. Your module
defines its own automation name.

## Step 1: Options

The options class sets the capabilities of the session. It extends
[`BaseOptions`](../api/io/appium/java_client/remote/options/BaseOptions.html), which already has the base-driver
capabilities (`automationName`, `noReset`, `newCommandTimeout`, ...), and it adds one `Supports...Option` mixin per
capability.

A mixin for a capability of the driver:

```java
--8<-- "acme/SupportsAcmeDeviceIpOption.java:optionMixin"
```

`amend` sets the capability and returns the options for chaining. A capability name that is not defined by W3C gets
the `appium:` prefix when it is set. Read values with `CapabilityReader`, which also finds the prefixed name and
converts the type (`getBoolean`, `getInteger`, `getDuration`, `getUrl`, ...).

The options class collects the mixins and sets the platform and automation names:

```java
--8<-- "acme/AcmeOptions.java:options"
```

- Use the mixins from `io.appium.java_client.remote.options` for the capabilities the base driver has, for example
  `SupportsAppOption`. They are the only option mixins in the core; everything else belongs to the driver.
- Keep `AUTOMATION_NAME` as a constant. The driver class uses it, and so do your users.
- `BaseOptions` copies options with `clone` and `merge`, which call the public constructor that takes `Capabilities`.
  Without it the options cannot be merged.

## Step 2: The Routes of the Driver

A driver adds HTTP routes to the base protocol. Describe each as a command: a name, a method and a URL template.

```java
--8<-- "acme/AcmeCommands.java:commands"
```

- `AppiumCommand.getC`, `postC` and `deleteC` create the definitions.
- `:sessionId` is filled in with the id of the session. Any other `:name` is taken from the command parameter of
  the same name, URL-encoded. The element routes of the protocol use `/session/:sessionId/element/:id/...`.
- The parameters of a `POST` command are sent as the JSON body.
- Command names share one namespace with the standard commands of the driver. Give yours a prefix of the driver (here
  `acme`) so that they cannot clash.

## Step 3: Typed Methods

A capability interface turns a command into a method. It extends
[`ExecutesMethod`](../api/io/appium/java_client/ExecutesMethod.html) and uses the helper:

```java
--8<-- "acme/HasAcmeVolume.java:capability"
```

- `CommandExecutionHelper.execute(this, name)` and `execute(this, Map.entry(name, parameters))` send a registered
  command and return the value of the response. The result type is inferred from the assignment. Numbers arrive as
  `Number`, so convert them explicitly.
- `CommandExecutionHelper.executeScript(this, name, args)` calls an
  [execute method](https://appium.io/docs/en/latest/developing/build-drivers/) of the driver (the `mobile:` style
  scripts, here `acme: pressKey`). It needs no registration, it is a standard `executeScript` request.
- Server errors are thrown as Selenium exceptions. You do not handle them.

An interface per feature keeps the driver class small and lets users pick features in their own driver subclasses.

## Step 4: The Driver Class

The driver extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html), implements the feature interfaces,
and registers its commands.

```java
--8<-- "acme/AcmeDriver.java:driver"
```

- The constructors pass the capabilities through `ensurePlatformAndAutomationNames`, so a user who creates the driver
  with plain `Capabilities` still gets the right `platformName` and `automationName`. An automation name that the user
  has set is kept.
- The instance initializer runs after `super(...)` in every constructor, so one `addCommands` call covers them all.
  The session is already created at that point, and the commands are known to it immediately.
- `AppiumDriver` has eleven constructors (server URL, with an HTTP client factory, local service, service builder,
  default service, `AppiumClientConfig`, a ready command executor, and the debug constructor for a running session).
  [`SafariDriver`](../api/io/appium/java_client/drivers/safari/SafariDriver.html) declares all of them and is
  the best template to copy.
- Commands exist only on the driver instance that registered them. Two drivers in one JVM never see each other's routes.

!!! warning
    `ensurePlatformAndAutomationNames` fills `platformName` when `Capabilities.getPlatformName()` returns nothing. For a
    platform name that Selenium's `Platform` enum does not know, that is always the case, so the default replaces a
    different value that the user set. A driver class should have a single platform name.

### Clashes

`addCommands(commands)` keeps a command that is already known with another route and logs a warning. Choose the
behavior with a [`CommandClashPolicy`](../api/io/appium/java_client/CommandClashPolicy.html):

| Policy | When a command is known with another method or URL |
|---|---|
| `KEEP_EXISTING` (default) | Ignores the new one, logs a warning. |
| `REPLACE` | Replaces the known one, logs it. The only way to override a standard W3C command. |
| `FAIL` | Throws `IllegalArgumentException` and adds none of the commands. |

Adding the very same definition again is never a clash. Do not add to `AppiumCommand.commandRepository`: it is the
table of the base-driver routes, shared by all drivers.

If you build the `AppiumCommandExecutor` yourself, pass your commands together with `AppiumCommand.commandRepository`
to its constructor instead.

## Step 5: Locators

A locator strategy is a name that the server driver understands, and a value. `AppiumBy.of` creates it for any name:

```java
--8<-- "acme/AcmeLocators.java:locators"
```

Offer a named factory like `AcmeLocators.label(...)` and a constant for the strategy name, so nobody writes
`"-acme label"` by hand. The class extends `AppiumBy` only to inherit its static factories (`id`, `accessibilityId`,
`className`, `name`), so one import is enough. The result works with `driver.findElement`, with
`element.findElement` and in the page factory. The value must not be empty.

## Step 6: Settings

An enum with the names of the driver settings makes them discoverable:

```java
--8<-- "acme/AcmeSetting.java:settings"
```

`AppiumDriver` already has `setSetting(Setting, Object)`, `setSettings(...)`, `applySettings(...)` and `getSettings()`.
`AcmeSetting.POLL_INTERVAL` works with all of them, also together with the settings of a plugin. Add typed shortcuts
in an interface that extends [`HasSettings`](../api/io/appium/java_client/settings/HasSettings.html) when they
are worth it, as `HasXCUITestSettings` does.

## Step 7: Page-Factory Support

Page objects need to know the locator annotations of your driver. Register them in a
[`NativeLocators`](../api/io/appium/java_client/pagefactory/NativeLocators.html) object and return it from
`nativeLocators()` of the driver. A driver without native annotations returns `NativeLocators.NONE`, like
`SafariDriver`.

The registration names the annotations; the shipped drivers have a family of six. The single locator:

```java
--8<-- "acme/AcmeFindBy.java:findBy"
```

Every `String` member is a locator strategy. Users set exactly one of them per annotation. `accessibility`,
`className`, `id`, `name`, `tagName`, `xpath`, `linkText` and `partialLinkText` are known to all drivers, so a
driver cannot redefine them. Any other member is yours and is registered with its factory below.

The chain and the set of alternatives hold an array of an annotation with the same members:

```java
--8<-- "acme/AcmeBy.java:by"
```

```java
--8<-- "acme/AcmeFindBys.java:findBys"
```

`AcmeFindAll` has the same shape as `AcmeFindBys`. The annotation that chooses between chaining and alternatives,
and the one that overrides the widget class, complete the family:

```java
--8<-- "acme/AcmeHowToUseLocators.java:howToUse"
```

```java
--8<-- "acme/AcmeOverrideWidget.java:overrideWidget"
```

The registration ties them together:

```java
--8<-- "acme/AcmePageFactory.java:pageFactory"
```

- `@NativeLocator` and `@NativeWidgetOverride` mark your annotations. When a page object uses them with a driver that
  does not implement `HasNativeLocators`, the decorator logs a warning instead of ignoring the field silently.
  Such a driver can still get the registration through a constructor of `AppiumFieldDecorator` that takes
  `NativeLocators`.
- Give the single annotation `@Repeatable` containers if users should repeat it, as the shipped drivers do.
- No `ServiceLoader` is involved: registration is explicit.

Page objects then work as usual:

```java
--8<-- "ExtendingDriverSnippets.java:pageObject"
```

```java
--8<-- "ExtendingDriverSnippets.java:initPage"
```

## Step 8: Server Arguments

A driver on a local server may have command line arguments (`--driver-<name>-<flag>`). Offer them as an enum that
implements [`ServerArgument`](../api/io/appium/java_client/service/local/flags/ServerArgument.html), like
`XCUITestServerFlag`. A user passes it to `AppiumServiceBuilder.withArgument`, or uses
`withDriverArgument("acme", "flag", "value")` without any enum.

## Using the Result

```java
--8<-- "ExtendingDriverSnippets.java:usage"
```

## Tests

Test the client without a device: a fake HTTP server records the requests and answers with canned JSON. The
repository has one for its own modules, `StubAppiumServer` in the `testkit` module. It is a test helper that
is not published, so a module outside this repository copies the
[source](https://github.com/appium/java-client/blob/beta/testkit/src/main/java/io/appium/java_client/testkit/StubAppiumServer.java)
(one file on top of the JDK `HttpServer` and Gson) or writes its own.

How it works:

- `new StubAppiumServer("Acme")` starts on a free local port. The session it creates has the id `s1` and reports the
  given platform name. `url()` is the address to connect the driver to.
- `respond("GET /session/s1/acme/volume", "{\"value\":7}")` sets the whole response body of a request. A request
  without a canned response gets `{"value":null}`.
- `lastRequest()` and `lastBody()` return the last request as `"POST /session/s1/acme/volume"` and its parsed JSON body.
  `requests()` and `bodies()` return all of them in order.
- `close()` stops the server.

A test of the volume getter is three lines:

```java
server.respond("GET /session/s1/acme/volume", "{\"value\":7}");
var driver = new AcmeDriver(server.url(), new AcmeOptions());
assertEquals(7, driver.getVolume());
```

Test at least these things, as the modules of this repository do:

- the options: capability names and values in the new-session request (`bodies().get(0)`);
- every command: the request line and the body that `lastRequest()` and `lastBody()` return;
- a locator: the `using` and `value` of the find request;
- the page factory: that an annotated field sends the expected find request;
- that `nativeLocators()` returns your registration.

Numbers in the parsed bodies are `Double`. Compare them through `Number`.

An end-to-end suite against a real server and device is a separate test suite that you run by hand or in CI.

## Packaging

| What | Convention |
|---|---|
| Artifact | `<name>-driver`, for example `acme-driver`. The modules of this repository are `io.appium:<name>-driver`; use your own group id. |
| Package | Your own, for example `com.acme.appium.driver`. This repository uses `io.appium.java_client.drivers.<name>`, and a package must not be in two jars. |
| Core | An `api` dependency on `io.appium:java-client` with a range: from the lowest 12 version you tested, up to but excluding 13. |
| Java | 11 or newer, like the core. |
| Module name | `Automatic-Module-Name` in the jar manifest. |
| Versions | Your own version line, independent of the core. |

=== "Gradle"

    ```gradle
    dependencies {
        api('io.appium:java-client') {
            version {
                strictly '[12.0.0,13)'
                prefer '12.0.0'
            }
        }
    }

    jar.manifest.attributes('Automatic-Module-Name': 'com.acme.appium.driver')
    ```

=== "Maven"

    ```xml
    <dependency>
        <groupId>io.appium</groupId>
        <artifactId>java-client</artifactId>
        <version>[12.0.0,13)</version>
    </dependency>
    ```

    ```xml
    <plugin>
        <artifactId>maven-jar-plugin</artifactId>
        <configuration>
            <archive>
                <manifestEntries>
                    <Automatic-Module-Name>com.acme.appium.driver</Automatic-Module-Name>
                </manifestEntries>
            </archive>
        </configuration>
    </plugin>
    ```

The core brings Selenium (`selenium-api`) with it, so you need no Selenium dependency of your own. The core does not
need `selenium-remote-driver`, and neither should you; if users need a Selenium `RemoteWebDriver` of the session, they use the
[Selenium bridge](../selenium-bridge.md) (`io.appium:java-client-selenium-bridge`).

Your artifact is not in the `io.appium:bom`, so users name its version. The core version comes from your range, or from
the BOM they use already.

## What to Avoid

- Everything in an `io.appium.java_client.internal` package, and everything marked `@Internal`. This includes public
  classes of the page-factory machinery (`internal.pagefactory`) and members such as
  `AppiumFieldDecorator.currentDefaultStrategy()`. Use `NativeLocators` to extend the page factory.
- The packages of this repository's modules (`io.appium.java_client.drivers`, `io.appium.java_client.plugins`) for
  your own code.
- A dependency on another driver module. A driver module depends on the core only. If two drivers of one platform need
  the same helper, copy it.
- Writing to `AppiumCommand.commandRepository`. Register commands per driver with `addCommands`.
- Subclassing a driver of this repository to add your routes. Extend `AppiumDriver`.
- Vendor constants in a shared place. Each driver module owns its automation name.

!!! note "Coming from v11"
    The types of v11 that drivers used moved: `MobileCommand` is `AppiumCommand`, `Setting` is in
    `io.appium.java_client.settings`, `AutomationName` and `MobilePlatform` no longer exist. See the
    [migration guide](../v11-to-v12-migration-guide.md).

## See Also

- [Writing a plugin client](plugin-client.md)
- The server side: [Build an Appium driver](https://appium.io/docs/en/latest/developing/build-drivers/)
- Smallest modules to read: [Safari](../drivers/safari.md), [Gecko](../drivers/gecko.md), [Mac2](../drivers/mac2.md)
- [Development notes](../Note-for-developers.md): how a module is added to this repository
