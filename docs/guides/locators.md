# Finding Elements

A locator tells the server how to find an element. Selenium's `By` provides the standard ones (`By.xpath`,
`By.cssSelector`, ...). The client adds the Appium ones as static factories of
[`AppiumBy`](../api/io/appium/java_client/AppiumBy.html), which extends `By` and is in the core artifact
`io.appium:java-client`. Every driver of the client takes them. The factories create instances of the nested
classes of `AppiumBy`, for example `AppiumBy.ByAccessibilityId`.

## The Core Locators

These are the strategies of the Appium base driver. They work with every driver that supports them.

```java
--8<-- "LocatorSnippets.java:core"
```

| Factory | Strategy | Finds by |
|---|---|---|
| `AppiumBy.accessibilityId(String)` | `accessibility id` | The accessibility id: the content description on Android, the name on iOS. |
| `AppiumBy.id(String)` | `id` | The resource id on Android, the name on iOS. |
| `AppiumBy.name(String)` | `name` | The name of the element. |
| `AppiumBy.className(String)` | `class name` | The full class name: `android.widget.TextView`, `XCUIElementTypeButton`. |
| `AppiumBy.custom(String)` | `-custom` | A separately installed element finding plugin. It needs the `customFindModules` capability. |
| `AppiumBy.image(String)` | `-image` | A template image, base64-encoded. It needs the [images plugin](../plugins/images.md) on the server. |

## The Locators of a Driver

The other strategies belong to one server driver. The factories are in the same class, but the client does not
know the platform of the session, so it does not check them. A strategy that the server driver does not know fails
with an error from the server.

| Driver | Factories |
|---|---|
| UiAutomator2 | `androidPredicateString`, `androidClassChain`, `androidUIAutomator` (deprecated) |
| Espresso | `androidDataMatcher`, `androidViewMatcher`, `androidViewTag`, `androidText` (*) |
| XCUITest | `iOSNsPredicateString`, `iOSClassChain` |
| Wincore | `windowsUIAutomation` (*) |
| Flutter Integration | `flutterKey`, `flutterType`, `flutterText`, `flutterTextContaining`, `flutterSemanticsLabel`, `flutterDescendant`, `flutterAncestor` |

(*) Added after the release 11.1.0, comes with the next release of the client.

The Mac2, Wincore, Safari, Gecko and Chromium drivers have no locators of their own. Use the core and the standard
ones with them.

=== "UiAutomator2"

    ```java
    --8<-- "LocatorSnippets.java:uiautomator2"
    ```

=== "XCUITest"

    ```java
    --8<-- "LocatorSnippets.java:xcuitest"
    ```

=== "Espresso"

    ```java
    --8<-- "LocatorSnippets.java:espresso"
    ```

=== "Flutter"

    ```java
    --8<-- "LocatorSnippets.java:flutter"
    ```

=== "Image"

    ```java
    --8<-- "LocatorSnippets.java:image"
    ```

The syntax of a locator value belongs to the server driver, see its documentation. The class chain and predicate
strategies of UiAutomator2 need the driver 10.1.0 (class chain) and 10.2.0 (predicate string) or newer on the
server, and were added to the client in 11.1.0. The Flutter ones need the Flutter Integration driver, and
`flutterDescendant` and `flutterAncestor` its version 1.4.0 or newer.

## Which One to Use

1. Start with `accessibilityId`. It is the same locator for Android and iOS if the app sets the ids, and it is fast.
2. Use `id` when the app has resource ids (Android) or names (iOS).
3. If the element has no id, or has to be found by several attributes, use `androidPredicateString` or
   `iOSNsPredicateString`. They are evaluated by the platform and are fast.
4. If the element can only be found from its parent, descendants or siblings, use `androidClassChain` or
   `iOSClassChain`.
5. Use XPath only when nothing above fits. It is the slowest strategy, as the server has to build the whole page
   source first.

!!! warning
    `AppiumBy.androidUIAutomator` is deprecated since 11.1.0. Google is going to remove `UiSelector` and
    `UiScrollable` from the UiAutomator framework. Use `androidPredicateString` or `androidClassChain` to find
    elements and `mobile: scrollGesture` to scroll, see [Gestures](gestures.md).

## Use Locators in Page Objects

The page factory takes the same strategies as annotations: `@AndroidFindBy(androidClassChain = "...")`,
`@iOSXCUITFindBy(iOSNsPredicate = "...")` and so on. See [Page objects](../Page-objects.md).

## See Also

- [Advanced By locators](../Advanced-By.md): the syntax details and how to add a strategy of your own
- [Page objects](../Page-objects.md)
- [UiAutomator2 driver](../drivers/uiautomator2.md), [XCUITest driver](../drivers/xcuitest.md)
