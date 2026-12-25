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

- The class needs a constructor with one parameter of the type `WebElement` (or a subtype). Its visibility does not
  matter. Without it the page factory fails with `NoSuchMethodError`.
- The page factory creates a subclass of the widget, so the class must not be `final`.
- `getWrappedElement()` is the root element, `getWrappedDriver()` is the driver, and `findElement` and `findElements`
  search inside the root.
- The class annotation takes the same annotations as a field: the generic ones and the ones of each driver, see
  [Locator annotations](locators.md).

## Use a Widget

Declare the widget, or a list of widgets, in a page object. The locator comes from the class of the widget. A locator
on the field replaces it for that field.

```java
--8<-- "PageObjectWidgetsSnippets.java:rows-page"
```

Each element that the locator finds becomes a widget. The widget is created when you first call it, and its fields
are filled at that moment.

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
with their common superclass and name the class of each content:

| Annotation | The widget class of |
|---|---|
| `@OverrideWidget(html = ...)` | A browser or a WebView |
| `@UiAutomator2OverrideWidget`, `@EspressoOverrideWidget`, `@XCUITestOverrideWidget`, `@WincoreOverrideWidget`, `@LinuxOverrideWidget` | The native content of that driver |

```java
--8<-- "PageObjectWidgetsSnippets.java:override-widget"
```

The page factory picks the class by the content of the session, and the root element is found by the locator of that
class. The field can have a locator of its own, which then replaces the one of the class.

- Each named class must extend the type of the field and must not be abstract.
- Content that has no override uses the class of the field itself. If that class is abstract, the page factory throws
  `InstantiationException` when the widget is used, so name a class for each content you run on.
- A `List` of the superclass works the same way.
- The widget you hold is a proxy of the platform class. `getSelfReference()` returns the real object, which you can
  cast to call a method that exists only in the platform class.

### An Interface as the Type of the Field

The field can be an interface instead of a class. The classes named in the annotations extend `Widget` and implement
the interface. The field must carry `@OverrideWidget` or the override annotation of a driver.

```java
--8<-- "PageObjectWidgetsSnippets.java:override-interface"
```

The interface must be public. A package-private or protected interface fails with `IllegalArgumentException` when the
page object is initialized.

## See Also

- [Timeouts and options](configuration.md): `@WithTimeout` and the strategy of a group on a widget class.
- [Locator annotations](locators.md)
- [Custom locators and drivers](custom.md): custom annotations work on widget classes as well.
