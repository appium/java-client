# Timeouts and Options

The behavior of the page factory is set in three places: the `AppiumFieldDecorator` you create, `@WithTimeout` on
fields and classes, and `@CacheLookup` on fields.

## Decorator Options

[`AppiumFieldDecorator`](../api/io/appium/java_client/pagefactory/AppiumFieldDecorator.html) takes the context to search
in and, optionally, the waiting time and the default group strategy.

| Constructor | Notes |
|---|---|
| `AppiumFieldDecorator(context)` | Waits for 1 second, default strategy `CHAIN` |
| `AppiumFieldDecorator(context, Duration)` | Waits for the given time |
| `AppiumFieldDecorator(context, LocatorGroupStrategy)` | Sets the [default group strategy](locators.md#group-strategy) |
| `AppiumFieldDecorator(context, Duration, LocatorGroupStrategy)` | Both |

The constructors with a `LocatorGroupStrategy` are available since 11.1.0.

```java
--8<-- "PageObjectConfigSnippets.java:decorators"
```

The context is a `WebDriver`, a `WebElement` or a `Widget`. The page object is searched inside it. The driver is taken
from the context, also when it is wrapped, for example by Selenium's `EventFiringDecorator`. A context that holds no
driver fails with `IllegalArgumentException`.

The platform, and with it the annotations that are used, is taken from the `platformName` capability of the session.
The elements keep only a weak reference to the driver, so keep your own reference to it for as long as you use the
page object.

## Waiting

An element is searched again until it is found or the time of the decorator has passed. The time is one second unless
you pass another one. After the time:

- an element throws `NoSuchElementException` when you call it;
- a list is empty.

Pass `Duration.ZERO` to search once and not wait.

```java
--8<-- "PageObjectConfigSnippets.java:no-waiting"
```

## @WithTimeout

[`@WithTimeout`](../api/io/appium/java_client/pagefactory/WithTimeout.html) sets the time of one field, or of all fields of
a class. Use it for an element that appears late, or for an element that you only check and do not want to wait for.
It takes the number as `time` and the unit as `chronoUnit`. On a class it is supported since 11.1.0.

```java
--8<-- "PageObjectConfigSnippets.java:with-timeout"
```

The time is taken from the first of these that is present:

1. `@WithTimeout` on the field.
2. `@WithTimeout` on the widget class of the field. It also sets the time of the search for the widget itself.
3. `@WithTimeout` on the page object class, its superclasses, or an enclosing class.
4. The time of the decorator.

Inside a widget, the class of the widget is the page object class of its fields.

## @CacheLookup

[`@CacheLookup`](../api/io/appium/java_client/support/CacheLookup.html) searches a field once and keeps the result. Use
it for elements that stay the same for as long as the page object is used.

```java
--8<-- "PageObjectConfigSnippets.java:cache-lookup"
```

A cached element is not searched again, so calls on an element that the app has removed or replaced fail. It also
works for lists and for widgets, which then keep the result of the first use, an empty list included. The Selenium
annotation of the same name is accepted too, see [Selenium annotations](custom.md#selenium-annotations).

## See Also

- [Locator annotations](locators.md#group-strategy): the group strategy annotation.
- [Widgets](widgets.md)
