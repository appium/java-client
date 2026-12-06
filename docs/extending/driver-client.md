# Writing a Driver Client

A driver client is a Java class set for one Appium server driver: its options class, its driver class, and typed
methods for the commands, locators and settings of that driver. The drivers that the client ships
([`SafariDriver`](../drivers/safari.md), [`Mac2Driver`](../drivers/mac2.md), ...) are built this way, and so can yours
be, for a driver that has no class in the client.

This page builds a small driver client for an invented driver called "Acme" and says what to use and what to avoid.
Every sample is compiled with the documentation build, and the steps were run against a stub server.

## Do You Need a Class?

Maybe not. `AppiumDriver` talks to any Appium driver. Options, scripts, routes and locators have generic forms:

```java
--8<-- "ExtendingDriverSnippets.java:withoutModule"
```

A class of your own adds what these calls lack: typed options, typed methods for the routes of the driver, settings and
locators with names, page-object annotations. Write one when you or your team use the driver in many tests.

## What the Client Offers

All of these are in `io.appium:java-client`:

| You need to | Use |
|---|---|
| Create the session and send commands | [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html), [`AppiumClientConfig`](../api/io/appium/java_client/AppiumClientConfig.html), [`AppiumCommandExecutor`](../api/io/appium/java_client/remote/AppiumCommandExecutor.html) |
| Add the routes of the driver | `AppiumDriver.addCommand`, [`MobileCommand`](../api/io/appium/java_client/MobileCommand.html) (`getC`, `postC`, `deleteC`), [`AppiumCommandInfo`](../api/io/appium/java_client/AppiumCommandInfo.html) |
| Call the routes and the execute methods | [`ExecutesMethod`](../api/io/appium/java_client/ExecutesMethod.html), [`CommandExecutionHelper`](../api/io/appium/java_client/CommandExecutionHelper.html) |
| Define the capabilities | [`BaseOptions`](../api/io/appium/java_client/remote/options/BaseOptions.html), [`CanSetCapability`](../api/io/appium/java_client/remote/options/CanSetCapability.html), and the `Supports*Option` mixins of the capabilities that every driver has |
| Define locator strategies | [`AppiumBy`](../api/io/appium/java_client/AppiumBy.html) (a subclass of it) |
| Define settings | [`HasSettings`](../api/io/appium/java_client/HasSettings.html) |
| Support page objects | [`@PageFactoryFinder`](../api/io/appium/java_client/support/PageFactoryFinder.html), [`AbstractFindByBuilder`](../api/io/appium/java_client/support/AbstractFindByBuilder.html), [`AppiumFieldDecorator`](../api/io/appium/java_client/pagefactory/AppiumFieldDecorator.html) |
| Support contexts (webviews), files, screen recording | The interfaces [`SupportsContextSwitching`](../api/io/appium/java_client/remote/SupportsContextSwitching.html), [`PullsFiles`](../api/io/appium/java_client/PullsFiles.html), [`PushesFiles`](../api/io/appium/java_client/PushesFiles.html), [`CanRecordScreen`](../api/io/appium/java_client/screenrecording/CanRecordScreen.html) |
| Pass arguments to a local server | [`ServerArgument`](../api/io/appium/java_client/service/local/flags/ServerArgument.html), [`AppiumServiceBuilder`](../api/io/appium/java_client/service/local/AppiumServiceBuilder.html) |
| Make your own HTTP calls | The `io.appium.java_client.http` package |

The client does not tell the extension classes from the rest, and it has no registry of drivers. A platform and an
automation name are plain strings that your classes define. The `AutomationName` and `MobilePlatform` classes list the
names of the shipped drivers only.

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
the `appium:` prefix when it is set, and `getCapability` finds it with or without the prefix. The value has the type
that the caller of `amend` passed, so convert it on reading when the server accepts more than one type.

The options class collects the mixins and sets the platform and automation names:

```java
--8<-- "acme/AcmeOptions.java:options"
```

- Reuse the mixins from `io.appium.java_client.remote.options` for the capabilities the base driver has, for example
  `SupportsAppOption` and `SupportsDeviceNameOption`. The mixins of the shipped drivers (`io.appium.java_client.android.options`,
  `io.appium.java_client.ios.options`, ...) belong to their platforms, but a driver that has the same capability
  can use them too.
- Keep `AUTOMATION_NAME` as a constant. The driver class uses it, and so do your users.
- `BaseOptions` copies options with `clone` and `merge`, which call the public constructor that takes `Capabilities`.
  Without it the options cannot be merged.

## Step 2: The Routes of the Driver

A driver adds HTTP routes to the base protocol. Describe each as a command: a name, a method and a URL template.

```java
--8<-- "acme/AcmeCommands.java:commands"
```

- `MobileCommand.getC`, `postC` and `deleteC` create the definitions ([`AppiumCommandInfo`](../api/io/appium/java_client/AppiumCommandInfo.html)).
- `:sessionId` is filled in with the id of the session. Any other `:name` is taken from the command parameter of
  the same name and URL-encoded. The parameter is also sent in the body of the request.
- The parameters of a `POST` command are sent as the JSON body.
- `addCommand` works on one driver instance and needs the session, as the commands are registered in its codec. Do it
  right after the session is created, as the driver class below does.
- Command names are not checked. Adding a name that the driver already has replaces its route silently, also a name of a
  standard command. Give yours a prefix of the driver (here `acme`) so that they cannot clash.

To have the commands known before the session is created, build the executor yourself and pass a map to it:
`new AppiumCommandExecutor(commands, serverUrl)`, where `commands` has the entries of `MobileCommand.commandRepository`
and yours, and give the executor to the constructor of your driver. Most drivers do not need that.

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

An interface per feature keeps the driver class small, and users can pick features in their own driver subclasses.

## Step 4: The Driver Class

The driver extends [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html), implements the feature interfaces,
and registers its commands.

```java
--8<-- "acme/AcmeDriver.java:driver"
```

- The constructors pass the capabilities through `ensurePlatformAndAutomationNames`, so a user who creates the driver
  with plain `Capabilities` still gets the right `platformName` and `automationName`. An automation name that the user
  has set is kept.
- The instance initializer runs after `super(...)` in every constructor, so one call covers them all. The session is
  already created at that point, and the commands are known to it immediately.
- `AppiumDriver` has eleven constructors (server URL, with an HTTP client factory, local service, service builder,
  default service, `AppiumClientConfig`, a ready command executor, and the debug constructor for a running session).
  [`SafariDriver`](../api/io/appium/java_client/safari/SafariDriver.html) declares all of them and is the best template
  to copy. The sample shows four.
- Commands exist only on the driver instance that registered them. Two drivers in one JVM never see each other's routes.
- Add the interfaces of the client that the server driver supports to the `implements` list, for example
  `SupportsContextSwitching` for webviews or `CanRecordScreen`. They use the standard routes and `mobile:` scripts of
  the Appium server.

!!! warning
    `ensurePlatformAndAutomationNames` fills `platformName` when the capabilities have none. Version 11.1.0 treats a
    platform name that Selenium's `Platform` enum does not know as no platform, and replaces it with the default. A
    fix is in the code after 11.1.0 (#2519). A driver class should have a single platform name either way.

## Step 5: Locators

A locator strategy is a name that the server driver understands, and a value. `AppiumBy` has a protected constructor
for it, so a subclass creates the locator:

```java
--8<-- "acme/AcmeLocators.java:locators"
```

Offer a named factory like `AcmeLocators.label(...)` and a constant for the strategy name, so nobody writes
`"-acme label"` by hand. The result works with `driver.findElement`, with `element.findElement` and in the page
factory. The value must not be empty.

## Step 6: Settings

`HasSettings` is already a part of `AppiumDriver`. It reads and writes the settings of the session by name:
`setSetting(String, Object)`, `setSettings(Map)` and `getSettings()`. The `Setting` enum of the client lists the
settings of the shipped drivers and cannot be extended, so give the settings of your driver as constants and add typed
shortcuts in an interface that extends `HasSettings`, as `HasAndroidSettings` and `HasIOSSettings` do:

```java
--8<-- "acme/HasAcmeSettings.java:settings"
```

## Step 7: Page-Object Support

The page-object annotations `@AndroidFindBy` and `@iOSXCUITFindBy` serve the Android and iOS drivers. For another
driver, `@FindBy` of the client (`io.appium.java_client.support.FindBy`) works with the standard strategies, and
`AppiumFieldDecorator` reads the platform and the automation name from the capabilities of the driver. Fields annotated
with `@FindBy` (`id`, `xpath`, ...) work with any driver, see [Page Objects](../Page-objects.md).

A strategy that only your driver has needs an annotation of your own. Mark it with `@PageFactoryFinder` and name a
builder that makes the locator:

```java
--8<-- "acme/AcmeFindBy.java:findBy"
```

!!! note "Not in 11.1.0"
    Custom `@PageFactoryFinder` annotations were added after the 11.1.0 release. Use a release that has them, or a
    snapshot, or call `driver.findElement(AcmeLocators.label(...))` in the methods of the page object.

Page objects then work as usual:

```java
--8<-- "ExtendingDriverSnippets.java:pageObject"
```

```java
--8<-- "ExtendingDriverSnippets.java:initPage"
```

- A field has one finder annotation. `@FindBy` and your annotation on the same field fail with
  `IllegalArgumentException`.
- Nothing is discovered on the classpath: the annotation works because the page factory finds `@PageFactoryFinder`
  on it.

## Step 8: Server Arguments

A driver on a local server may have command line arguments (`--driver-<name>-<flag>`). Offer them as an enum that
implements [`ServerArgument`](../api/io/appium/java_client/service/local/flags/ServerArgument.html), like
`XCUITestServerFlag`:

```java
--8<-- "ExtendingDriverSnippets.java:serverArgument"
```

A user passes it to `AppiumServiceBuilder.withArgument(AcmeServerFlag.POLL_INTERVAL, "250")`, see
[Starting a Local Appium Server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

## Using the Result

```java
--8<-- "ExtendingDriverSnippets.java:usage"
```

## Tests

Test the client without a device: a fake HTTP server records the requests and answers with canned JSON. The JDK
`com.sun.net.httpserver.HttpServer` is enough. The tests of the client do it, see
[`AppiumDriverOverHttpTest`](https://github.com/appium/java-client/blob/master/src/test/java/io/appium/java_client/remote/AppiumDriverOverHttpTest.java).

How it works:

- Start the server on a free local port (`new InetSocketAddress("127.0.0.1", 0)`) and connect the driver to it.
- Answer `POST /session` with `{"value":{"sessionId":"s1","capabilities":{"platformName":"Acme"}}}`. The session has
  the id `s1`, and the later requests are `/session/s1/...`.
- Answer a route with `{"value": ...}`, for example `{"value":7}` for the volume. Any other answer must be valid JSON
  with a `value` too.
- Record the method, the path and the body of every request, and assert on them.

Test at least these things, as the tests of the client do:

- the options: capability names and values in the body of `POST /session`;
- every command: the request line and the body;
- a locator: the `using` and `value` of the find request;
- the page factory: that an annotated field sends the expected find request.

Numbers in the bodies that you parse with Gson are `Double`. Compare them through `Number`.

An end-to-end suite against a real server and device is a separate test suite that you run by hand or in CI.

## Packaging

| What | Convention |
|---|---|
| Artifact | `<name>-driver`, with your own group id. |
| Package | Your own, for example `com.acme.appium.driver`. Do not use `io.appium.java_client`: a package must not be in two jars. |
| Client | A dependency on `io.appium:java-client` with a range: from the lowest 11 version you tested, up to but excluding 12. |
| Java | 11 or newer, like the client. |
| Module name | `Automatic-Module-Name` in the jar manifest. |
| Versions | Your own version line, independent of the client. |

=== "Gradle"

    ```gradle
    dependencies {
        api('io.appium:java-client') {
            version {
                strictly '[{{ client_version }},12)'
                prefer '{{ client_version }}'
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
        <version>[{{ client_version }},12)</version>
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

The client brings Selenium (`selenium-api`) with it, so you need no Selenium dependency of your own. It does not need
`selenium-remote-driver`, and neither should you. If users need a Selenium `RemoteWebDriver` of the session, they use the
[Selenium bridge](../selenium-bridge.md) (`io.appium:java-client-selenium-bridge`). See
[Transitive Dependencies](../transitive-dependencies-management.md) for the Selenium versions.

## What to Avoid

- Everything in an `io.appium.java_client.internal` package, including the helpers of the page factory in
  `io.appium.java_client.support.pagefactory.internal`. Use `@PageFactoryFinder` to extend the page factory.
- Writing to `MobileCommand.commandRepository`. It is the table of the standard routes that every driver of the JVM
  shares. Register commands per driver with `addCommand`.
- Subclassing a shipped driver (`AndroidDriver`, `IOSDriver`, ...) to add the routes of another driver. Its interfaces
  are for its platform. Extend `AppiumDriver`. To add a few routes to a shipped driver, call `addCommand` on the instance.
- Vendor constants in a shared place. Each driver client owns its automation name.

## See Also

- [Writing a Plugin Client](plugin-client.md)
- The server side: [Build an Appium driver](https://appium.io/docs/en/latest/developing/build-drivers/)
- Smallest drivers to read: [Safari](../drivers/safari.md), [Gecko](../drivers/gecko.md), [Mac2](../drivers/mac2.md)
- [Development Notes](../Note-for-developers.md)
