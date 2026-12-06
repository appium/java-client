# Advanced By Locators

This page covers the details behind the [locators](guides/locators.md): how a locator reaches the server, the syntax
of the iOS and Android queries, and how to add a locator strategy of your own.

## How a Locator Works

[`AppiumBy`](api/io/appium/java_client/AppiumBy.html) extends Selenium's `By` and implements `By.Remotable`. A
locator is a pair: the name of the strategy (`using`) and the value. The driver sends both to the server as they
are, so the server driver decides what the strategy means.

The names of the strategies of the Appium drivers start with `-` (`-ios class chain`, `-android class chain`, ...),
except the ones of the base driver (`accessibility id`, `id`, `name`, `class name`). The value must not be empty:
the constructor of `AppiumBy` throws `IllegalArgumentException` for an empty one.

`toString()` of a locator is `AppiumBy.<name>: <value>`, which is what shows up in the exceptions and logs.

## All the Strategies

| Factory | Strategy name | Driver |
|---|---|---|
| `accessibilityId` | `accessibility id` | any |
| `id`, `name`, `className` | `id`, `name`, `class name` | any |
| `custom` | `-custom` | any, with an element finding plugin on the server |
| `image` | `-image` | any, with the images plugin on the server |
| `androidPredicateString` | `-android predicate string` | UiAutomator2 |
| `androidClassChain` | `-android class chain` | UiAutomator2 |
| `androidUIAutomator` (deprecated) | `-android uiautomator` | UiAutomator2 |
| `androidDataMatcher`, `androidViewMatcher`, `androidViewTag` | `-android datamatcher`, `-android viewmatcher`, `-android viewtag` | Espresso |
| `androidText` | `text` | Espresso |
| `windowsUIAutomation` | `-windows uiautomation` | Wincore |
| `iOSNsPredicateString` | `-ios predicate string` | XCUITest |
| `iOSClassChain` | `-ios class chain` | XCUITest |
| `flutterKey`, `flutterType`, `flutterText`, `flutterTextContaining`, `flutterSemanticsLabel`, `flutterDescendant`, `flutterAncestor` | `-flutter key`, `-flutter type`, `-flutter text`, `-flutter text containing`, `-flutter semantics label`, `-flutter descendant`, `-flutter ancestor` | Flutter Integration |

## XCUITest Predicate Strings and Class Chains

`AppiumBy.iOSNsPredicateString` takes an [NSPredicate](https://developer.apple.com/documentation/foundation/nspredicate)
expression. `AppiumBy.iOSClassChain` takes a chain of element types, optionally restricted by predicates and
positions. A class chain does much of what XPath does, but faster. The syntax is described in the
[class chain](https://appium.github.io/appium-xcuitest-driver/latest/reference/ios-class-chain/) and
[predicate](https://appium.github.io/appium-xcuitest-driver/latest/reference/ios-predicate/) guides of the driver.

| Class chain | Finds |
|---|---|
| `**/XCUIElementTypeImage` | Every image |
| `**/XCUIElementTypeImage[1]`, `[2]` | The first and the second image |
| `**/XCUIElementTypeImage[-1]`, `[-2]` | The last and the penultimate image |
| ``**/XCUIElementTypeCell[`name == 'Foo'`]`` | Every cell named `Foo` |
| ``**/XCUIElementTypeCell[`name BEGINSWITH 'Foo'`]`` | Every cell with a name that starts with `Foo` |
| ``**/XCUIElementTypeCell[`name == 'Foo'`][-1]`` | The last cell named `Foo`: the index goes after the predicate |
| `*` | Every top-level element |
| `**/*` | Every element of the screen. It can be slow. |

A predicate in a class chain is put between backticks. Dollar signs instead of the backticks match the predicate
against the children, grandchildren and other descendants of the element, so that
``XCUIElementTypeCell[`label == 'here'`]`` is a cell with the label `here`, and
`XCUIElementTypeCell[$label == 'here'$]` is a cell that contains an element with that label.

```java
--8<-- "LocatorSnippets.java:xcuitest"
```

Single and double quotes are interchangeable around a string in a predicate. If the text contains one kind, enclose
it in the other, or escape the quote. The Java string needs its own escaping on top of that:

```java
--8<-- "LocatorSnippets.java:xcuitest-quotes"
```

## UiAutomator2 Predicate Strings and Class Chains

`AppiumBy.androidPredicateString` and `AppiumBy.androidClassChain` are evaluated on the accessibility tree of
the device. They are about as fast as the deprecated `UiSelector` and faster than XPath. The predicate syntax
is a subset of NSPredicate, as for iOS, over the element attributes of Android (`text`, `content-desc`,
`resource-id`, `class`, ...):

- A predicate string finds all elements that satisfy it:
  `text CONTAINS[c] 'hello' OR content-desc BEGINSWITH 'menu'`.
- A class chain can also address the parent, the descendants and the position of the elements:
  ``**/android.widget.LinearLayout[$text == 'Settings'$]``.

The strategies need UiAutomator2 driver 10.1.0 (class chain) and 10.2.0 (predicate string) or newer on the
server, and the client 11.1.0 or newer. The syntax is described in the
[class chain guide](https://appium.github.io/appium-uiautomator2-driver/latest/guides/android-class-chain/) of
the driver.

```java
--8<-- "LocatorSnippets.java:uiautomator2"
```

## UiAutomator String (Deprecated)

`AppiumBy.androidUIAutomator` takes the string that the server turns into a `UiSelector` or a `UiScrollable`:

```java
--8<-- "LocatorSnippets.java:ui-automator"
```

!!! warning
    The factory and the `ByAndroidUIAutomator` class are deprecated since 11.1.0, and so is the `uiAutomator`
    member of `@AndroidFindBy`. Google is going to remove `UiSelector` and `UiScrollable` from the UiAutomator
    framework, so the strategy is going to stop working. Use the predicate string and class chain queries to find
    elements, and `mobile: scrollGesture` to scroll, see [Gestures](guides/gestures.md). The driver documents the
    equivalents in
    [Migrating from UiScrollable and UiSelector](https://appium.github.io/appium-uiautomator2-driver/latest/guides/migrating-from-uiscrollable/).

## Espresso's Text Query

`AppiumBy.androidText` finds the elements whose text is exactly equal to the value: `TextView` elements (the Espresso
`withText`) and Jetpack Compose nodes. An empty string is a valid value and matches the elements with no text. In
page objects it is the `androidText` member of `@AndroidFindBy`.

!!! note
    `androidText` and `windowsUIAutomation` were added after the release 11.1.0 and come with the next release of the client.

## Wincore's UIAutomation Locator

`AppiumBy.windowsUIAutomation` takes a UI Automation condition, for example
`new PropertyCondition(AutomationElement.NameProperty, 'OK')`, see the
[reference](https://appium.github.io/appium-wincore-driver/latest/reference/windows-uiautomation/) of the server driver.
The client has no page factory annotation for Windows, so it is available through `AppiumBy` only.

## Add a Locator Strategy

A server driver can define a strategy that the client does not know. `AppiumBy` has a protected constructor for
this: extend it, keep the strategy name in a nested locator class, and add a static factory:

```java
--8<-- "LocatorSnippets.java:custom-by"
```

```java
--8<-- "LocatorSnippets.java:custom-by-use"
```

The three arguments of the `AppiumBy` constructor are the name of the strategy, the value and the name of the
locator, which `toString()` shows. This is how the nested classes of `AppiumBy` are written. Make the locator
`Serializable`, as they are.

A locator class is enough for `findElement` and `findElements` on a driver and on an element. To use it in a page
object, write an annotation for it, see [Custom locators](page-objects/custom.md#custom-locator-annotations).

## See Also

- [Finding elements](guides/locators.md)
- [Page objects](Page-objects.md)
