# Custom Locators and Drivers

The page factory is open in three places: you can define your own locator annotations, keep using the Selenium
annotations, and register the annotations of a driver of your own.

## Custom Locator Annotations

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

### The Builder

- The class extends [`AbstractFindByBuilder<A>`](../api/io/appium/java_client/support/AbstractFindByBuilder.html) and
  has a constructor without parameters. The constructor and the class may be non-public.
- `buildIt(annotation, field)` gets the annotated field, or `null` when the annotation is on a widget class.
- When `buildIt` returns `null`, the page factory searches the field by its name, as an id or a name.
- Only the annotations marked with `io.appium.java_client.support.PageFactoryFinder` count. The Selenium marker of the
  same name is ignored.
- To let users repeat the annotation for a chain, declare it `@Repeatable` and mark the container annotation with its
  own `@PageFactoryFinder` builder that returns a chain of the single locators.

### Combining the Annotations

- A custom annotation gives the web locator, like `@FindBy`. Together with the annotations of a driver on the same
  field, the page factory uses the custom locator in a WebView or a browser and the one of the driver in native content.
- `@FindBy`, `@FindBys`, `@FindAll` and the custom annotations are alternatives. Two of them on one field throw
  `IllegalArgumentException`. On a widget class that has several, the page factory tries them in the order `@FindBy`,
  `@FindBys`, `@FindAll`, then the custom ones by the name of the annotation, and goes on when a builder returns `null`.
- A widget class takes the annotation of its own over the one of its superclass.

## Selenium Annotations

`AppiumFieldDecorator` also reads the annotations of `org.openqa.selenium.support`, when `selenium-support` is on the
classpath: `@FindBy`, `@FindBys`, `@FindAll` and `@CacheLookup`. A field that has the Selenium and the Appium
annotation of the same name uses the Appium one.

Selenium's own `PageFactory.initElements(driver, page)` uses Selenium's decorator, which does not know the annotations
of the drivers. Use `io.appium.java_client.support.PageFactory` with an `AppiumFieldDecorator`, and the same
`initElements` call as in [the first page object](../Page-objects.md#a-first-page-object).

## Support for a Driver of Your Own

A driver registers its annotations in a [`NativeLocators`](../api/io/appium/java_client/pagefactory/NativeLocators.html)
object. The decorator reads it from a driver that implements `HasNativeLocators`. The drivers of this repository do it
the same way, see `UiAutomator2PageFactory` and `XCUITestPageFactory`.

A registration has:

| Part | What it is |
|---|---|
| Locator annotations | `FindBy`, `FindBys` and `FindAll` of the driver, marked with `@NativeLocator`. `FindBys` and `FindAll` hold an array of a `By` annotation with the same members as `FindBy` in `value()` |
| Locator strategies | The members of the annotations that are not common to all drivers, each with a function from the value to a `By` |
| Group strategy | The annotation that holds a `LocatorGroupStrategy`, optional |
| Widget override | The annotation that names a widget class, marked with `@NativeWidgetOverride`, optional |

Every locator annotation, the `By` annotation included, has a `priority()` member, and every locator member is a `String`. The members
`accessibility`, `className`, `id`, `tagName`, `name`, `xpath`, `linkText` and `partialLinkText` are common: a
registration cannot redefine them, and a driver annotation may use any of them. To let users repeat a locator annotation
for a chain, declare it `@Repeatable` with a container annotation, as `UiAutomator2FindBy` does with
`UiAutomator2FindBySet`.

```java
--8<-- "PageObjectCustomSnippets.java:native-annotations"
```

Register them and return the registration from the driver:

```java
--8<-- "PageObjectCustomSnippets.java:native-locators"
```

If you cannot change the driver class, pass the registration to the decorator:

```java
--8<-- "PageObjectCustomSnippets.java:explicit-registration"
```

## Lower-Level Extension Points

The core engine is in `io.appium.java_client.support.pagefactory`. `AppiumFieldDecorator` is a
[`FieldDecorator`](../api/io/appium/java_client/support/pagefactory/FieldDecorator.html); you can write your own and pass
it to `PageFactory.initElements(FieldDecorator, page)`.

| Type | Role |
|---|---|
| `FieldDecorator` | Decides the value of each field of the page object |
| `ElementLocatorFactory` and `ElementLocator` | Create the locator of a field and search with it |
| `DefaultFieldDecorator` | Decorates `WebElement` fields and lists that have a finder annotation (`@FindBy` or a custom one), without the annotations of a driver |

## See Also

- [Locator annotations](locators.md)
- [Widgets](widgets.md)
