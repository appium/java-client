# Finding Elements

A locator tells the server how to find an element. Selenium's `By` provides the standard ones (`By.xpath`,
`By.cssSelector`, ...). The client adds the Appium ones as subclasses of
[`AppiumBy`](../api/io/appium/java_client/AppiumBy.html).

There are two groups:

- The strategies of the Appium base driver, in `AppiumBy` of the core artifact `io.appium:java-client`.
  They work with every driver that supports them.
- The strategies of one driver or plugin, in a locator class of its module.

## The Core Locators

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
| `AppiumBy.of(String, String)` | any | A strategy by its server-side name, see [Advanced By locators](../Advanced-By.md#add-a-locator-strategy). |

The core knows no platform, so these factories do not check what the driver supports. A strategy that the server
driver does not know fails with an error from the server.

## The Locators of a Driver or a Plugin

Each module that has its own strategies has a locator class. The class extends `AppiumBy`, so one import gives
you both the core and the module factories.

| Module | Class | Factories |
|---|---|---|
| `io.appium:uiautomator2-driver` | [`UiAutomator2Locators`](../api/io/appium/java_client/drivers/uiautomator2/UiAutomator2Locators.html) | `androidPredicateString`, `androidClassChain`, `androidUIAutomator` (deprecated) |
| `io.appium:xcuitest-driver` | [`XCUITestLocators`](../api/io/appium/java_client/drivers/xcuitest/XCUITestLocators.html) | `iOSNsPredicateString`, `iOSClassChain` |
| `io.appium:espresso-driver` | [`EspressoLocators`](../api/io/appium/java_client/drivers/espresso/EspressoLocators.html) | `androidDataMatcher`, `androidViewMatcher`, `androidViewTag`, `androidText` |
| `io.appium:wincore-driver` | [`WincoreLocators`](../api/io/appium/java_client/drivers/wincore/WincoreLocators.html) | `windowsUIAutomation` |
| `io.appium:linux-driver` | [`LinuxLocators`](../api/io/appium/java_client/drivers/linux/LinuxLocators.html) | `linuxPredicateString`, `linuxClassChain` |
| `io.appium:flutter-integration-driver` | [`FlutterBy`](../api/io/appium/java_client/drivers/flutterintegration/FlutterBy.html) | `flutterKey`, `flutterType`, `flutterText`, `flutterTextContaining`, `flutterSemanticsLabel`, `flutterDescendant`, `flutterAncestor` |
| `io.appium:images-plugin` | [`ImagesBy`](../api/io/appium/java_client/plugins/images/ImagesBy.html) | `image` |

The other drivers (Mac2, Safari, Gecko, Chromium) have no locator class. Use the core and the standard
locators with them.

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

=== "Images plugin"

    ```java
    --8<-- "LocatorSnippets.java:images"
    ```

The server side has to support the strategy too: the `-image` strategy needs the images plugin on the server,
the Flutter ones need the Flutter Integration driver, and so on. The syntax of a locator value belongs to the
server driver, see its documentation.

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
    `androidUIAutomator` is deprecated. Google is going to remove `UiSelector` and `UiScrollable` from the
    UiAutomator framework. Use `androidPredicateString` or `androidClassChain` to find elements and
    `mobile: scrollGesture` to scroll, see [Gestures](gestures.md).

## Use Locators in Page Objects

The page factory takes the same strategies as annotations: `@UiAutomator2FindBy(androidClassChain = "...")`,
`@XCUITestFindBy(iOSNsPredicate = "...")` and so on. See [Page objects](../Page-objects.md).

## See Also

- [Advanced By locators](../Advanced-By.md): the syntax details and how to add a strategy of your own
- [Page objects](../Page-objects.md)
- [UiAutomator2 driver](../drivers/uiautomator2.md), [XCUITest driver](../drivers/xcuitest.md)
