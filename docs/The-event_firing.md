# Event Listeners

The client offers three ways to watch what a test does:

| Mechanism | Watches | Provided by |
|---|---|---|
| `EventFiringDecorator` | The calls of the `WebDriver` API on the driver, its elements and alerts | Selenium (`selenium-support`) |
| Method call listeners (`createProxy`) | Every public method of a driver class, including the driver-specific ones; can replace results | `io.appium.java_client.proxy` |
| Server events | The commands and the custom events that the Appium server logged for the session | `io.appium.java_client.serverevents` |

The first two run in your process and see the calls of your test. The third one is the view of the server.

## EventFiringDecorator

[`EventFiringDecorator`](https://github.com/SeleniumHQ/selenium/blob/trunk/java/src/org/openqa/selenium/support/events/EventFiringDecorator.java)
wraps a `WebDriver` and notifies a
[`WebDriverListener`](https://github.com/SeleniumHQ/selenium/blob/trunk/java/src/org/openqa/selenium/support/events/WebDriverListener.java)
about the calls. Both classes are in `selenium-support`, which the Appium client does not bring since version 11,
so add it to your project:

=== "Gradle"

    ```gradle
    dependencies {
        implementation 'io.appium:java-client:{{ client_version }}'
        implementation 'org.seleniumhq.selenium:selenium-support:A.B.C'
    }
    ```

=== "Maven"

    ```xml
    <dependency>
        <groupId>org.seleniumhq.selenium</groupId>
        <artifactId>selenium-support</artifactId>
        <version>A.B.C</version>
    </dependency>
    ```

Replace `A.B.C` with the Selenium version that the rest of your build resolves, see
[Transitive Dependencies](transitive-dependencies-management.md).

### The Listener

A `WebDriverListener` has an empty default for every method, so override only the events you need. There are
three kinds of events:

- "before": a method is about to be called;
- "after": the method returned a result;
- "error": the method threw an exception.

A listener can subscribe to a specific event (`beforeGet`, `afterFindElement`, ...) or to a generic one
(`beforeAnyCall`, `beforeAnyWebDriverCall`, ...). The name of a specific event is `before` or `after` and the name
of the method. Its arguments are the driver (or the element) and the arguments of the method. An "after" event also
gets the result.

To listen to a method that is not a part of the `WebDriver` API, name the event after it the same way. For example,
a public `setOrientation` method of the driver gives `beforeSetOrientation(WebDriver driver, ...)`.

!!! warning
    The listener class and its event methods must be public.

### Decorate a Driver

```java
--8<-- "EventListenerSnippets.java:event-firing-decorator"
```

Use the decorated driver in the test, not the original one. The decorated object implements the same interfaces as
the original driver (`WebDriver`, `JavascriptExecutor`, and the interfaces of the driver class).

### A Class Cannot Be the Type of a Decorated Driver

The decorator returns a proxy of the interfaces of the driver, so it is not an instance of the driver class.
This cast fails:

```java
--8<-- "EventListenerSnippets.java:class-type-cast"
```

Cast to an interface instead, or use a method call listener, which proxies the class itself.

### With Page Objects

`AppiumFieldDecorator` accepts a decorated driver. The elements of the page object are wrapped too, so the listener
sees their calls (see [Page Objects](Page-objects.md)).

```java
--8<-- "EventListenerSnippets.java:page-object"
```

## Method Call Listeners

`createProxy` of [`Helpers`](api/io/appium/java_client/proxy/Helpers.html) creates an instance of a class (or of
a public interface) and calls your [`MethodCallListener`](api/io/appium/java_client/proxy/MethodCallListener.html)
around every public method of it. The result is a subclass of the class, so it can be assigned to the driver type:

```java
--8<-- "EventListenerSnippets.java:create-proxy"
```

The arguments are the class, the constructor arguments, their types and the listener(s). The constructor runs, so
this creates the driver and starts the session. The class needs a public constructor.

A `MethodCallListener` has four callbacks. All of them have an empty default:

| Callback | Called | Effect |
|---|---|---|
| `beforeCall` | Before the method | Nothing; an exception is logged and ignored. |
| `call` | Instead of the method | A value other than `UNSET` replaces the original call and its result. An exception replaces the exception of the method. |
| `afterCall` | After the method returned (or the replacement) | Nothing; an exception is logged and ignored. It gets the result. |
| `onError` | When the method or `call` threw | Return a value to recover from the error, or throw to propagate it. |

A callback that throws `NotImplementedException` is skipped without a log message. This is the way to listen to a few
methods only (see `create-proxy` above). The callbacks are not called for the methods that every `Object` has, like
`toString` or `equals`.

The listeners are called in the order they are passed. For `call`, the first listener that returns something other than
`UNSET` wins.

```java
--8<-- "EventListenerSnippets.java:replace-call"
```

### Listen to the Elements

A listener on the driver does not see the calls on the elements that the driver returns.
[`ElementAwareWebDriverListener`](api/io/appium/java_client/proxy/ElementAwareWebDriverListener.html) wraps every
`AppiumWebElement` (or list of elements) that a proxied driver returns into a proxy with the same listener, so one
listener sees the calls on both:

```java
--8<-- "EventListenerSnippets.java:element-aware-listener"
```

Do not override `call` in a subclass: it does the wrapping.

## Server Events

Appium keeps a timeline of the session: when each command started and finished, and the events of the server.
Every driver of the client (`AppiumDriver` implements `LogsEvents`) can read it, and add events of your own, for
example to mark the steps of a test in the timeline:

```java
--8<-- "EventListenerSnippets.java:server-events"
```

[`ServerEvents`](api/io/appium/java_client/serverevents/ServerEvents.html) has:

| Field | Type | Content |
|---|---|---|
| `commands` | `List<CommandEvent>` | The commands with the name and the start and end Unix timestamps. |
| `events` | `List<TimedEvent>` | The other events: the name and the Unix timestamps of its occurrences. |
| `jsonData` | `String` | The raw JSON of the server. `save(Path)` writes it to a file. |

A custom event needs a vendor and a name. The server reports it as `<vendor>:<name>`, e.g. `appium:funEvent`.
The timestamps are in milliseconds.

!!! note
    The device logs are not a part of this API. To receive them as events, use the BiDi `log.entryAdded` event,
    see [Selenium Interoperability](selenium-bridge.md#bidi). To read the logs on request, use
    `driver.manage().logs().get(logType)`.

!!! warning "Deprecated: the logs broadcast"
    `ListensToLogcatMessages` (Android), `ListensToSyslogMessages` (iOS) and `StringWebSocketClient` are deprecated
    for removal since 11.1.0. Use the BiDi events instead, see
    [Migrating from the Logs Broadcast](selenium-bridge.md#migrating-from-the-logs-broadcast).

## See Also

- [Selenium Interoperability](selenium-bridge.md): BiDi events
- [Transitive Dependencies](transitive-dependencies-management.md)
- [`io.appium.java_client.proxy`](api/io/appium/java_client/proxy/package-summary.html)
