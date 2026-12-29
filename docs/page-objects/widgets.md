# Widgets

A widget is a class for a group of elements that belong together and have behavior of their own: a list row, a dialog,
a toolbar. It is built on one root element, and the elements inside it are searched in that root only. A page object
that uses widgets is shorter and the widget is reused on every screen that has it.

## Write a Widget

Extend [`Widget`](../api/io/appium/java_client/pagefactory/Widget.html), give it a constructor that takes the root
element, and annotate the class with the locator of the root element. The fields of the widget are searched inside
the root.

```java
--8<-- "PageObjectWidgetsSnippets.java:row-widget"
```

- The class needs a constructor with a single `WebElement` parameter, which receives the root element. The visibility
  of the constructor does not matter. Without one the page factory fails with `NoSuchMethodError`. A non-static inner
  class has no such constructor, as the compiler adds the outer instance to it: declare a widget as a top-level or a
  `static` class.
- The page factory creates a subclass of the widget, so the class must not be `final`.
- `getWrappedElement()` is the root element, `getWrappedDriver()` is the driver, and `findElement` and `findElements`
  search inside the root.
- The class annotation takes the same annotations as a field: the generic ones and the ones of each platform, see
  [Locator annotations](locators.md).

## Use a Widget

Declare the widget, or a list of widgets, in a page object. The locator comes from the class of the widget. A locator
on the field replaces it for that field.

```java
--8<-- "PageObjectWidgetsSnippets.java:rows-page"
```

Each element that the locator finds becomes a widget. The widget is created when you first call it, and its fields
are filled at that moment.

## Use WebElement APIs

Extend [`WebElementWidget`](../api/io/appium/java_client/pagefactory/WebElementWidget.html) when the widget itself
needs to be a `WebElement`. Its element methods, such as `click`, `getText` and `getScreenshotAs`, act on its root.
You can override them and pass the widget directly to Selenium conditions such as `elementToBeClickable`.

```java
--8<-- "PageObjectWidgetsSnippets.java:element-widget"
```

Use `AppiumFieldDecorator` to initialize the widget and its nested fields. A default element decorator
cannot create a concrete widget. A custom interface that extends `WebElement` can use `@OverrideWidget`
to select a widget implementation for each platform.

Each poll of a condition on an uncached widget can locate the root and initialize nested fields again. It also
asks for the current context if the [native and web content](locators.md#web-and-native-content) have different
locators or widget classes. For frequent polling, consider waiting on the root locator before using the widget.
Existing subclasses of `Widget` keep their method signatures and can use `getWrappedElement()` to access the root.

When the declared type of a field, or of the items of a list, is a class that extends `WebElementWidget` or an
interface that extends `WebElement`, the widgets are equal if their root elements are, like the element proxies of
the page factory. `equals` and `hashCode` of an uncached field look the root up, so adding the widget to a `HashSet`
costs a lookup and throws `NoSuchElementException` if the root is absent.

With these types, `equals` and `hashCode` overrides in the widget class are only used by the items of a list declared
with a class, and by widgets you create yourself. A single field and the items of a list declared with an interface
ignore them and compare the root element.

Such an `equals` can get a generated subclass of the widget to compare with, for example in
`rows.contains(rows.get(0))`. Its annotated fields are `null`, so check the type with `instanceof` instead of
`getClass()` and read the other widget through its methods.

## Nest Widgets

A widget can hold other widgets and lists of them. The inner ones are searched inside the root of the outer one.

```java
--8<-- "PageObjectWidgetsSnippets.java:nested-widgets"
```

## Subclasses

A subclass uses the locator of its superclass. A locator on the subclass replaces the locators of the superclasses.

```java
--8<-- "PageObjectWidgetsSnippets.java:widget-inheritance"
```

## One Widget for All Platforms

When the logic is the same on every platform and only the locators differ, annotate the class and its fields with
the annotations of every platform you run on.

```java
--8<-- "PageObjectWidgetsSnippets.java:cross-platform-widget"
```

## A Widget Class for Each Platform

When the platforms behave differently, write one class for each of them and let the field choose. Declare the field
with their common superclass and name the class of each content with
[`@OverrideWidget`](../api/io/appium/java_client/pagefactory/OverrideWidget.html):

| Member of `@OverrideWidget` | The widget class of |
|---|---|
| `html` | A browser or a WebView |
| `androidUIAutomator` | Native Android content (UiAutomator2, Espresso) |
| `iOSXCUITAutomation` | Native iOS content |
| `windowsAutomation` | Native Windows content |

```java
--8<-- "PageObjectWidgetsSnippets.java:override-widget"
```

The page factory picks the class by the content of the session, and the root element is found by the locator of that
class. The field can have a locator of its own, which then replaces the one of the class.

- Each named class must extend the type of the field and must not be abstract.
- Content that has no override uses the class of the field itself. If that class is abstract, the page factory throws
  `InstantiationException` when the widget is used, so name a class for each content you run on. The other platforms,
  for example macOS, use the class of `html`.
- A `List` of the superclass works the same way.
- The widget you hold is a proxy of the platform class. `getSelfReference()` returns the real object, which you can
  cast to call a method that exists only in the platform class.

### An Interface as the Type of the Field

Since 11.1.0 the field can be an interface instead of a class. The classes named in `@OverrideWidget` extend `Widget`
and implement the interface. The field must carry `@OverrideWidget`.

```java
--8<-- "PageObjectWidgetsSnippets.java:override-interface"
```

The interface must be public. A package-private or protected interface fails with `IllegalArgumentException` when the
page object is initialized. A content that has no class in `@OverrideWidget` cannot be created, as an interface cannot
be instantiated: name a class for each content you run on.

## See Also

- [Timeouts and options](configuration.md): `@WithTimeout` and `@CacheLookup` on widgets.
- [Locator annotations](locators.md): the group strategy of a widget class is set with `@HowToUseLocators`.
- [Custom locators](custom.md): custom annotations work on widget classes as well.
