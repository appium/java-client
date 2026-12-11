# Page Objects

The page factory fills the fields of a class with elements. You say how to find each element once, in an annotation on
the field, and then use the field like any `WebElement`. The element is searched when you use it, not when the page
object is created.

The engine and the generic annotations are in the package `io.appium.java_client.support`. The annotations for the
native content of Android and iOS, the decorator and the widgets are in `io.appium.java_client.pagefactory`. All of
them are in the one artifact `io.appium:java-client`.

## Set Up

The page factory needs nothing but the client (Java 11 or newer, Selenium 4.50.0 or newer, Appium server 3 or newer, see
[Installation](getting-started/installation.md)).

=== "Gradle"

    ```gradle
    dependencies {
        testImplementation 'io.appium:java-client:{{ client_version }}'
    }
    ```

=== "Maven"

    ```xml
    <dependency>
      <groupId>io.appium</groupId>
      <artifactId>java-client</artifactId>
      <version>{{ client_version }}</version>
      <scope>test</scope>
    </dependency>
    ```

!!! note
    The client does not depend on `selenium-support` since 11.0.0. `@FindBy`, `@FindBys`, `@FindAll`,
    `@CacheLookup` and `PageFactory` come from `io.appium.java_client.support`, with the same names and attributes as
    the Selenium ones. Page objects that still use the annotations of `org.openqa.selenium.support` keep working when
    `selenium-support` is on your classpath, see [Selenium annotations](page-objects/custom.md#selenium-annotations).

## A First Page Object

A page object is a plain class. Its fields are `WebElement`s or lists of them, each with the locators of the platforms
it runs on. The page factory fills the fields with
[`PageFactory.initElements`](api/io/appium/java_client/support/PageFactory.html), which takes an
[`AppiumFieldDecorator`](api/io/appium/java_client/pagefactory/AppiumFieldDecorator.html) built from the driver.

```java
--8<-- "PageObjectSnippets.java:login-page"
```

The same class works on both platforms: the decorator reads the `platformName` of the session and uses the annotations
of that platform and ignores the others.

## A First Test

Create the driver, pass it to the page object and use the page.

=== "Android"

    ```java
    --8<-- "PageObjectSnippets.java:android-test"
    ```

=== "iOS"

    ```java
    --8<-- "PageObjectSnippets.java:ios-test"
    ```

## What Happens at Run Time

- `initElements` replaces each field with a proxy. Nothing is searched yet.
- Each call on an element, like `click()` or `getText()`, searches the element and then runs the call. The element is
  searched again by the next call, so the proxy never goes stale. [`@CacheLookup`](page-objects/configuration.md#cachelookup)
  turns this off for a field.
- The search is repeated until the element is found or the timeout passes. The default timeout is one second, see
  [Timeouts and options](page-objects/configuration.md).
- An element that is not found throws `NoSuchElementException` when you use it. A list that finds nothing is empty.
- A field without a locator annotation is searched by its name, as an id (in a web context, as an id or a name).

## Field Types

| Type of the field | What you get |
|---|---|
| `WebElement`, [`AppiumWebElement`](api/io/appium/java_client/remote/AppiumWebElement.html) | A proxy of one element |
| `List<WebElement>`, `List<AppiumWebElement>` | A proxy of a list, searched at every use |
| A [`Widget`](api/io/appium/java_client/pagefactory/Widget.html) subclass, or a list of them | A group of elements with its own logic, see [Widgets](page-objects/widgets.md) |
| An interface with `@OverrideWidget`, or a list of them | A widget with a class for each platform, see [Widgets](page-objects/widgets.md#an-interface-as-the-type-of-the-field) |
| `By`, `AppiumBy` | The locator of the field, not an element, see [Locator annotations](page-objects/locators.md#locators-as-fields) |

The proxy of an element is an `AppiumWebElement`, so declare the fields as `WebElement` or `AppiumWebElement`.
`AndroidElement`, `IOSElement` and `MobileElement` do not exist in v11.

The decorator can search in a `WebDriver`, in a `WebElement` or in a `Widget`: it unwraps what the driver is wrapped
in, for example by Selenium's `EventFiringDecorator`.

## Annotations of the Platforms

The decorator takes the platform from the `platformName` capability of the session. Every platform has its own
annotation family. A field can carry the annotations of several platforms, so one page object serves several of them.

| Platform | Locators | Group strategy | Widget class |
|---|---|---|---|
| Android: `AndroidDriver` (UiAutomator2, Espresso), `FlutterAndroidDriver` | `@AndroidFindBy`, `@AndroidFindBys`, `@AndroidFindAll` | `@HowToUseLocators(androidAutomation = ...)` | `@OverrideWidget(androidUIAutomator = ...)` |
| iOS and tvOS: `IOSDriver`, `FlutterIOSDriver` | `@iOSXCUITFindBy`, `@iOSXCUITFindBys`, `@iOSXCUITFindAll` | `@HowToUseLocators(iOSXCUITAutomation = ...)` | `@OverrideWidget(iOSXCUITAutomation = ...)` |
| Windows: `WindowsDriver`, `WincoreDriver` | none | none | `@OverrideWidget(windowsAutomation = ...)` |
| `Mac2Driver`, `SafariDriver`, `GeckoDriver`, `ChromiumDriver`, `AppiumDriver` | none | none | none |

The generic `@FindBy`, `@FindBys` and `@FindAll` work with every driver. A driver without locator annotations can
use them or a [custom locator annotation](page-objects/custom.md).

!!! note "Annotations that are gone"
    `@iOSFindBy`, `TimeOutDuration` and the `AppiumFieldDecorator` constructors that take a
    `TimeUnit` do not exist in v11. There is no `@WindowsFindBy` or `@Mac2FindBy` either.

## In This Section

- [Locator annotations](page-objects/locators.md): the generic and the platform annotations, chains, alternatives,
  priorities, the group strategy and the locators of web content.
- [Widgets](page-objects/widgets.md): groups of elements, lists of widgets, one widget class per platform.
- [Timeouts and options](page-objects/configuration.md): `AppiumFieldDecorator` options, `@WithTimeout`, `@CacheLookup`.
- [Custom locators](page-objects/custom.md): your own locator annotations with `@PageFactoryFinder`,
  Selenium annotations, the extension points of the page factory.

## See Also

- [Advanced locators](Advanced-By.md): class chain, predicate and the other platform locators.
- [Selenium's description of the page object pattern](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)
