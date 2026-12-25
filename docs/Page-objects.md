# Page Objects

The page factory fills the fields of a class with elements. You say how to find each element once, in an annotation on
the field, and then use the field like any `WebElement`. The element is searched when you use it, not when the page
object is created.

The engine lives in the core artifact (`io.appium.java_client.support` and `io.appium.java_client.pagefactory`). The
annotations of a platform come with its driver, for example `@UiAutomator2FindBy` and `@XCUITestFindBy`.

## Set Up

Add the BOM and the drivers you test with. The drivers bring the core with them.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:uiautomator2-driver'
        implementation 'io.appium:xcuitest-driver'
    }
    ```

=== "Maven"

    ```xml
    <dependencyManagement>
      <dependencies>
        <dependency>
          <groupId>io.appium</groupId>
          <artifactId>bom</artifactId>
          <version>{{ bom_version }}</version>
          <type>pom</type>
          <scope>import</scope>
        </dependency>
      </dependencies>
    </dependencyManagement>
    <dependencies>
      <dependency>
        <groupId>io.appium</groupId>
        <artifactId>uiautomator2-driver</artifactId>
      </dependency>
      <dependency>
        <groupId>io.appium</groupId>
        <artifactId>xcuitest-driver</artifactId>
      </dependency>
    </dependencies>
    ```

## A First Page Object

A page object is a plain class. Its fields are `WebElement`s or lists of them, each with the locators of the platforms
it runs on. The page factory fills the fields with
[`PageFactory.initElements`](api/io/appium/java_client/support/PageFactory.html), which takes an
[`AppiumFieldDecorator`](api/io/appium/java_client/pagefactory/AppiumFieldDecorator.html) built from the driver.

```java
--8<-- "PageObjectSnippets.java:login-page"
```

The same class works on both platforms: the decorator reads the annotations of the driver that runs the test and
ignores the others.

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
| `By`, `AppiumBy` | The locator of the field, not an element, see [Locator annotations](page-objects/locators.md#locators-as-fields) |

The decorator can search in a `WebDriver`, in a `WebElement` or in a `Widget`: it unwraps what the driver is wrapped
in, for example by Selenium's `EventFiringDecorator`.

## Annotations of the Drivers

Every driver has its own annotation family. A field can carry the annotations of several drivers, so one page object
serves several platforms.

| Driver | Locators | Group strategy | Widget class |
|---|---|---|---|
| `UiAutomator2Driver` | `@UiAutomator2FindBy`, `@UiAutomator2FindBys`, `@UiAutomator2FindAll` | `@UiAutomator2HowToUseLocators` | `@UiAutomator2OverrideWidget` |
| `EspressoDriver` | `@EspressoFindBy`, `@EspressoFindBys`, `@EspressoFindAll` | `@EspressoHowToUseLocators` | `@EspressoOverrideWidget` |
| `XCUITestDriver` | `@XCUITestFindBy`, `@XCUITestFindBys`, `@XCUITestFindAll` | `@XCUITestHowToUseLocators` | `@XCUITestOverrideWidget` |
| `LinuxDriver` | `@LinuxFindBy`, `@LinuxFindBys`, `@LinuxFindAll` | `@LinuxHowToUseLocators` | `@LinuxOverrideWidget` |
| `WincoreDriver` | none | none | `@WincoreOverrideWidget` |
| `Mac2Driver`, `FlutterIntegrationDriver`, `SafariDriver`, `GeckoDriver`, `ChromiumDriver` | none | none | none |

The generic `@FindBy`, `@FindBys` and `@FindAll` of the core work with every driver. A driver without locator
annotations can use them or a [custom locator annotation](page-objects/custom.md).

!!! note "Coming from v11"
    `@AndroidFindBy` and `@iOSXCUITFindBy` are replaced by the annotations of the drivers. The
    [migration guide](v11-to-v12-migration-guide.md#page-objects) has the full table.

## In This Section

- [Locator annotations](page-objects/locators.md): the generic and the per-driver annotations, chains, alternatives,
  priorities, the group strategy and the locators of web content.
- [Widgets](page-objects/widgets.md): groups of elements, lists of widgets, one widget class per platform.
- [Timeouts and options](page-objects/configuration.md): `AppiumFieldDecorator` options, `@WithTimeout`, `@CacheLookup`.
- [Custom locators and drivers](page-objects/custom.md): your own locator annotations with `@PageFactoryFinder`,
  Selenium annotations, support for a driver of your own.

## See Also

- [Advanced locators](Advanced-By.md): class chain, predicate and the other platform locators.
- [Migration from v11 to v12](v11-to-v12-migration-guide.md)
- [Selenium's description of the page object pattern](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)
