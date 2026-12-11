# Custom Locators

The page factory is open in three places: you can define your own locator annotations, keep using the Selenium
annotations, and replace the decorator or the locator factory.

## Custom Locator Annotations

!!! note
    `@PageFactoryFinder` was added after the release 11.1.0 and comes with the next release of the client.

An annotation that is marked with
[`@PageFactoryFinder`](../api/io/appium/java_client/support/PageFactoryFinder.html) is a locator annotation. The
builder class that the marker names turns the annotation into a `By`. Use it for locators of your project, like a test
id, or to give a driver that has no locator annotations of its own a short form of the locators it supports.

```java
--8<-- "PageObjectCustomSnippets.java:custom-annotation"
```

Use it on fields and on widget classes like `@FindBy`:

```java
--8<-- "PageObjectCustomSnippets.java:custom-annotation-usage"
```

A driver without locator annotations, like Mac2, gets a short form of a locator it understands the same way:

```java
--8<-- "PageObjectCustomSnippets.java:accessibility-annotation"
```

```java
--8<-- "PageObjectCustomSnippets.java:accessibility-usage"
```

### The Builder

- The class extends [`AbstractFindByBuilder<A>`](../api/io/appium/java_client/support/AbstractFindByBuilder.html) and
  has a constructor without parameters. The constructor and the class may be non-public.
- `buildIt(annotation, field)` gets the annotated field, or `null` when the annotation is on a widget class.
- When `buildIt` returns `null`, the page factory searches the field by its name, as an id or a name.
- Only the annotations marked with `io.appium.java_client.support.PageFactoryFinder` count. The Selenium marker of the
  same name is ignored.

To let users repeat the annotation for a chain, declare it `@Repeatable`. Java then wraps two or more of them into
the container annotation, which needs its own `@PageFactoryFinder` builder that returns a chain of the single
locators:

```java
--8<-- "PageObjectCustomSnippets.java:repeatable"
```

### Combining the Annotations

- A custom annotation gives the web locator, like `@FindBy`. Together with the annotations of a platform on the same
  field, the page factory uses the custom locator in a WebView or a browser and the one of the platform in native
  content. A field with only a custom annotation uses it in both.
- `@FindBy`, `@FindBys`, `@FindAll` and the custom annotations are alternatives. Two of them on one field throw
  `IllegalArgumentException`. On a widget class that has several, the page factory tries them in the order `@FindBy`,
  `@FindBys`, `@FindAll`, then the custom ones by the name of the annotation, and goes on when a builder returns `null`.
- A widget class takes the annotation of its own over the one of its superclass.

## Selenium Annotations

`AppiumFieldDecorator` also reads the annotations of `org.openqa.selenium.support`, when `selenium-support` is on the
classpath: `@FindBy`, `@FindBys`, `@FindAll` and `@CacheLookup`. The client does not depend on that library, so add it
to your build if you use them. A field that has the Selenium and the Appium annotation of the same name uses the
Appium one.

Selenium's own `PageFactory.initElements(driver, page)` uses Selenium's decorator, which does not know the annotations
of the platforms. Use `io.appium.java_client.support.PageFactory` with an `AppiumFieldDecorator`, and the same
`initElements` call as in [the first page object](../Page-objects.md#a-first-page-object). The shortcut that takes only
a driver does not exist there.

## Other Platforms

The page factory reads the annotations of Android and iOS only, chosen by the `platformName` of the session. There is
no registration for the annotations of another driver. For Windows, Mac2, Safari, Gecko, Chromium or a driver of your
own use `@FindBy` or a custom annotation as above: they are used in native content when the field has no annotation
of the platform. Only `@OverrideWidget` has a member for Windows (`windowsAutomation`).

## Lower-Level Extension Points

The core engine is in `io.appium.java_client.support.pagefactory`. `AppiumFieldDecorator` is a
[`FieldDecorator`](../api/io/appium/java_client/support/pagefactory/FieldDecorator.html); you can write your own, wrap
the one of the client, and pass it to `PageFactory.initElements(FieldDecorator, page)`:

```java
--8<-- "PageObjectCustomSnippets.java:custom-decorator"
```

```java
--8<-- "PageObjectCustomSnippets.java:custom-decorator-use"
```

| Type | Role |
|---|---|
| `FieldDecorator` | Decides the value of each field of the page object |
| `ElementLocatorFactory` and `ElementLocator` | Create the locator of a field and search with it |
| `DefaultFieldDecorator` | Decorates `WebElement` fields and lists that have a finder annotation (`@FindBy` or a custom one), without the annotations of Android and iOS and without widgets |
| [`AppiumElementLocatorFactory`](../api/io/appium/java_client/pagefactory/AppiumElementLocatorFactory.html) | The locator factory of `AppiumFieldDecorator`, which takes a [`DefaultElementByBuilder`](../api/io/appium/java_client/pagefactory/DefaultElementByBuilder.html) that reads the annotations of the platform |

## See Also

- [Locator annotations](locators.md)
- [Widgets](widgets.md)
