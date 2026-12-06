# Advanced By Locators

This page covers the details behind the [locators](guides/locators.md): how a locator reaches the server, the syntax
of the iOS and Android queries, and how a driver adds a locator strategy of its own.

## How a Locator Works

[`AppiumBy`](api/io/appium/java_client/AppiumBy.html) extends Selenium's `By` and implements `By.Remotable`. A
locator is a pair: the name of the strategy (`using`) and the value. The driver sends both to the server as they
are, so the server driver decides what the strategy means.

The names of the strategies of the Appium drivers start with `-` (`-ios class chain`, `-android class chain`, ...),
except the ones of the base driver (`accessibility id`, `id`, `name`, `class name`). The value must not be empty:
the constructor of `AppiumBy` throws `IllegalArgumentException` for an empty one.

`toString()` of a locator is `AppiumBy.<factory name>: <value>`, which is what shows up in the exceptions and logs.

## The Extensions in the Modules

| Class | Module | Strategies |
|---|---|---|
| `AppiumBy` | `io.appium:java-client` | `accessibility id`, `id`, `name`, `class name`, `-custom`, or any name via `AppiumBy.of` |
| `UiAutomator2Locators` | `io.appium:uiautomator2-driver` | `-android predicate string`, `-android class chain`, `-android uiautomator` (deprecated) |
| `EspressoLocators` | `io.appium:espresso-driver` | `-android datamatcher`, `-android viewmatcher`, `-android viewtag` |
| `XCUITestLocators` | `io.appium:xcuitest-driver` | `-ios predicate string`, `-ios class chain` |
| `FlutterBy` | `io.appium:flutter-integration-driver` | `-flutter key`, `-flutter type`, `-flutter text`, `-flutter semantics label`, `-flutter text containing`, `-flutter descendant`, `-flutter ancestor` |
| `ImagesBy` | `io.appium:images-plugin` | `-image` |

The locator classes of the modules extend `AppiumBy` only to inherit its factories. They add nothing else, so
`UiAutomator2Locators.id("...")` and `AppiumBy.id("...")` are the same locator.

## XCUITest Predicate Strings and Class Chains

`XCUITestLocators.iOSNsPredicateString` takes an [NSPredicate](https://developer.apple.com/documentation/foundation/nspredicate)
expression. `XCUITestLocators.iOSClassChain` takes a chain of element types, optionally restricted by predicates and
positions. The syntax is described in the
[class chain](https://appium.github.io/appium-xcuitest-driver/latest/reference/ios-class-chain/) and
[predicate](https://appium.github.io/appium-xcuitest-driver/latest/reference/ios-predicate/) guides of the driver.

A predicate in a class chain is put between backticks. Dollar signs instead of the backticks match the predicate
against the descendants of the element:

```java
--8<-- "LocatorSnippets.java:xcuitest"
```

Single and double quotes are interchangeable around a string in a predicate. If the text contains one kind, enclose
it in the other, or escape the quote. The Java string needs its own escaping on top of that:

```java
--8<-- "LocatorSnippets.java:xcuitest-quotes"
```

## UiAutomator2 Predicate Strings and Class Chains

`UiAutomator2Locators.androidPredicateString` and `androidClassChain` are evaluated on the accessibility tree of
the device. They are about as fast as the deprecated `UiSelector` and faster than XPath. The predicate syntax
is a subset of NSPredicate, as for iOS, over the element attributes of Android (`text`, `content-desc`,
`resource-id`, `class`, ...):

- A predicate string finds all elements that satisfy it:
  `text CONTAINS[c] 'hello' OR content-desc BEGINSWITH 'menu'`.
- A class chain can also address the parent, the descendants and the position of the elements:
  `**/android.widget.LinearLayout[$text == 'Settings'$]`.

The strategies need UiAutomator2 driver 10.1.0 (class chain) and 10.2.0 (predicate string) or newer on the
server. The syntax is described in the
[class chain guide](https://appium.github.io/appium-uiautomator2-driver/latest/guides/android-class-chain/) of
the driver.

## Add a Locator Strategy

A server driver can define a strategy that the client does not know. There are two ways to use it.

### Without a class: AppiumBy.of

[`AppiumBy.of(strategy, value)`](api/io/appium/java_client/AppiumBy.html) creates a locator for any strategy name:

```java
--8<-- "LocatorSnippets.java:of"
```

Use it for a one-off or for a strategy that is new on the server. The optional third argument is the name that
`toString()` shows; it defaults to the name of the strategy.

### With a Class: Extend AppiumBy

A client module of a driver should give its users named factories instead of strategy names. Extend `AppiumBy`,
keep the strategy name in the constructor of a nested locator class, and add a static factory:

```java
--8<-- "LocatorSnippets.java:custom-by"
```

The three arguments of the `AppiumBy` constructor are the name of the strategy, the value and the name of the factory
method, which `toString()` shows. This is how all the classes in the table above are written. `AppiumBy` is marked
with [`@ExtensionApi`](api/io/appium/java_client/annotations/ExtensionApi.html), the API that the authors of
driver clients build on. Make the locator `Serializable`, as the modules do.

A locator class is enough for `findElement` and `findElements` on a driver and on an element. For the page
factory (`@FindBy`-style annotations for native content), the driver also implements `HasNativeLocators`, which
returns a `NativeLocators` registration with the annotations and the strategies they use. See
[Page objects](Page-objects.md).

## See Also

- [Finding elements](guides/locators.md)
- [Page objects](Page-objects.md)
- [Migrating from v11](v11-to-v12-migration-guide.md): the locator factories moved from `AppiumBy` to the locator
  classes of the drivers
