# Locator Annotations

A locator annotation on a field tells the page factory how to find the element. There are two families: the generic
annotations of the core, and the annotations of each driver for its native content.

## Generic Annotations

`@FindBy`, `@FindBys`, `@FindAll` and `@CacheLookup` are in the package `io.appium.java_client.support`. They keep the
names and the attributes of the Selenium annotations.

```java
--8<-- "PageObjectLocatorsSnippets.java:find-by"
```

| Annotation | Meaning |
|---|---|
| [`@FindBy`](../api/io/appium/java_client/support/FindBy.html) | One locator: `id`, `name`, `className`, `css`, `tagName`, `linkText`, `partialLinkText` or `xpath`, or `how` with `using` |
| [`@FindBys`](../api/io/appium/java_client/support/FindBys.html) | A chain: each `@FindBy` is searched inside the element found by the previous one |
| [`@FindAll`](../api/io/appium/java_client/support/FindAll.html) | Alternatives: the elements that match any of the `@FindBy` annotations |

Set exactly one locator in each `@FindBy`. A field can have only one of `@FindBy`, `@FindBys`, `@FindAll` and a
[custom finder annotation](custom.md#custom-locator-annotations): two of them throw `IllegalArgumentException`.

The generic annotations locate HTML in a browser or a WebView. A field that has no annotation of the driver uses them
in native content too.

## Annotations of a Driver

Each driver has its own `FindBy`, `FindBys` and `FindAll`, and `By` for the elements of `FindBys` and `FindAll`. They
add the locators of the platform to the common ones.

| Member | UiAutomator2 | Espresso | XCUITest |
|---|:---:|:---:|:---:|
| `accessibility` | yes | yes | yes |
| `id` | yes | yes | yes |
| `className` | yes | yes | yes |
| `tagName` | yes | yes | yes |
| `xpath` | yes | yes | yes |
| `androidPredicate` | yes | | |
| `androidClassChain` | yes | | |
| `uiAutomator` (deprecated) | yes | | |
| `androidDataMatcher`, `androidViewMatcher` | | yes | |
| `iOSNsPredicate`, `iOSClassChain` | | | yes |
| `priority` | yes | yes | yes |

Set exactly one locator member in each annotation. The values of the platform members are described on the
[advanced locators](../Advanced-By.md) page and in the documentation of the server drivers.

=== "UiAutomator2"

    ```java
    --8<-- "PageObjectLocatorsSnippets.java:uiautomator2"
    ```

=== "XCUITest"

    ```java
    --8<-- "PageObjectLocatorsSnippets.java:xcuitest"
    ```

=== "Espresso"

    ```java
    --8<-- "PageObjectLocatorsSnippets.java:espresso"
    ```

The annotations are in `io.appium.java_client.drivers.<driver>.pagefactory`:

| Driver | Package | Names |
|---|---|---|
| UiAutomator2 | `drivers.uiautomator2.pagefactory` | [`UiAutomator2FindBy`](../api/io/appium/java_client/drivers/uiautomator2/pagefactory/UiAutomator2FindBy.html), `UiAutomator2FindBys`, `UiAutomator2FindAll`, `UiAutomator2By` |
| Espresso | `drivers.espresso.pagefactory` | [`EspressoFindBy`](../api/io/appium/java_client/drivers/espresso/pagefactory/EspressoFindBy.html), `EspressoFindBys`, `EspressoFindAll`, `EspressoBy` |
| XCUITest | `drivers.xcuitest.pagefactory` | [`XCUITestFindBy`](../api/io/appium/java_client/drivers/xcuitest/pagefactory/XCUITestFindBy.html), `XCUITestFindBys`, `XCUITestFindAll`, `XCUITestBy` |
| Linux | `drivers.linux.pagefactory` | [`LinuxFindBy`](../api/io/appium/java_client/drivers/linux/pagefactory/LinuxFindBy.html), `LinuxFindBys`, `LinuxFindAll`, `LinuxBy` |

`LinuxFindBy` has `accessibility`, `id`, `className`, `xpath`, `linuxPredicate`, `linuxClassChain` and `priority`; the
[Linux driver](../drivers/linux.md#page-objects) page has an example.

The decorator reads only the annotations of the driver in use. A `@XCUITestFindBy` on a field is ignored when the test
runs on `UiAutomator2Driver`. If a field has native annotations, but none applies and neither the field nor its
widget class gives another locator, the decorator logs a warning once.

!!! warning
    The annotations of a driver are ignored when the decorator gets a driver without native locators, for example a
    plain `AppiumDriver`. The decorator logs a warning for each such field. Use the driver class of the platform, or
    pass the registration explicitly, see
    [Support for a driver of your own](custom.md#support-for-a-driver-of-your-own).

## Web and Native Content

A field can have the generic and the driver annotations together. The decorator checks the context of the session at
every search and picks the locator:

- In a native context (`NATIVE_APP`) it uses the annotations of the driver.
- In a WebView or a browser it uses `@FindBy`, `@FindBys` or `@FindAll`.
- A field with only generic annotations uses them in both contexts.
- A field with only driver annotations is searched in a WebView by the name of the field, as an id or a name.

```java
--8<-- "PageObjectLocatorsSnippets.java:cross-platform"
```

## Chains

Repeat the annotation of a driver to search each element inside the previous one. The elements are searched in the order
of the annotations.

```java
--8<-- "PageObjectLocatorsSnippets.java:chain"
```

`@UiAutomator2FindBys`, `@EspressoFindBys` and `@XCUITestFindBys` hold the same chain in one annotation, and the
`FindAll` variants hold alternatives. They take `By` annotations of the same driver:

```java
--8<-- "PageObjectLocatorsSnippets.java:find-bys-all"
```

## Priority and Mixed Groups

The annotations of one driver on a field form a group: the single ones, the chains and the alternative sets. The group
is chained by default. Each annotation has a `priority`, and the group is ordered by it: a lower number goes first, the
default is `0`. The elements of a `FindBys` or `FindAll` are ordered the same way.

Annotations with the same priority are taken by kind (single, `FindBys`, `FindAll`), not in the order of the source.
Set the priority when the order matters.

```java
--8<-- "PageObjectLocatorsSnippets.java:priority"
```

## Group Strategy

`LocatorGroupStrategy` decides how the group of a driver is used:

| Value | Meaning |
|---|---|
| `CHAIN` (default) | Each locator is searched inside the element found by the previous one |
| `ALL_POSSIBLE` | The locators are alternatives. A single element is the first match of the first locator that finds one, a list holds the matches of all locators |

Set it with the group strategy annotation of the driver: `@UiAutomator2HowToUseLocators`,
`@EspressoHowToUseLocators` or `@XCUITestHowToUseLocators`. Each platform has its own annotation, so a field can chain
on Android and use alternatives on iOS.

```java
--8<-- "PageObjectLocatorsSnippets.java:group-strategy"
```

The strategy is taken from the first of these that is present:

1. The annotation on the field.
2. The annotation on the widget class of the field.
3. The annotation on the page object class, its superclasses and interfaces, or an enclosing class.
4. The default of the decorator, see [Timeouts and options](configuration.md#decorator-options).
5. `CHAIN`.

The group strategy applies to the annotations of the driver. It does not change `@FindBys` and `@FindAll`.

## Locators as Fields

A field of the type `By` or `AppiumBy` gets the locator instead of an element. It is filled with the same rules as
an element field.

```java
--8<-- "PageObjectLocatorsSnippets.java:by-fields"
```

- A `By` field gets a locator that picks the web or the native variant when it is used.
- An `AppiumBy` field gets the native locator and is only set when that locator is an `AppiumBy` itself. `xpath` and
  `tagName` build a plain `By`, and a chain or a set builds a group, so the field stays `null` and the decorator logs a
  warning.
- A field that has a value already, a `final` field and a `static` field are not touched.

## See Also

- [Widgets](widgets.md): the same annotations on classes.
- [Advanced locators](../Advanced-By.md)
- [Custom locators and drivers](custom.md)
