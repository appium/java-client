# Locator Annotations

A locator annotation on a field tells the page factory how to find the element. Generic annotations locate web content.
Native locators can be shared across platforms or specific to one platform.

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

The generic annotations locate HTML in a browser or a WebView. A field without a matching native locator uses
them in native content too.

## Shared Accessibility IDs

Use [`@AccessibilityId`](../api/io/appium/java_client/pagefactory/AccessibilityId.html) when Android and iOS
use the same accessibility ID. It also applies to tvOS. The ID must not be blank.

```java
--8<-- "PageObjectLocatorsSnippets.java:shared-accessibility"
```

Here, both native apps locate **Save** by accessibility ID. A WebView uses `save-web` instead.
A platform-specific locator on the same field or widget class takes precedence over the shared ID.
Android therefore locates **Cancel** by resource ID, while iOS uses the accessibility ID.

## Annotations of a Platform

Android and iOS have their own `FindBy`, `FindBys` and `FindAll`, and `By` for the elements of `FindBys` and
`FindAll`. They add the locators of the platform to the common ones.

| Member | `@AndroidFindBy` | `@iOSXCUITFindBy` |
|---|:---:|:---:|
| `accessibility` | yes | yes |
| `id` | yes | yes |
| `className` | yes | yes |
| `tagName` | yes | yes |
| `xpath` | yes | yes |
| `androidPredicate` | yes | |
| `androidClassChain` | yes | |
| `uiAutomator` (deprecated) | yes | |
| `androidDataMatcher`, `androidViewMatcher` | yes (Espresso) | |
| `androidText` (added after 11.1.0) | yes (Espresso) | |
| `iOSNsPredicate`, `iOSClassChain` | | yes |
| `priority` | yes | yes |

Set exactly one locator member in each annotation. The page factory throws `IllegalArgumentException` when none is
set, and does not define which one is used when there are several. The values of the platform members are described on
the [advanced locators](../Advanced-By.md) page and in the documentation of the server drivers.

=== "Android"

    ```java
    --8<-- "PageObjectLocatorsSnippets.java:android"
    ```

=== "iOS"

    ```java
    --8<-- "PageObjectLocatorsSnippets.java:ios"
    ```

=== "Espresso"

    ```java
    --8<-- "PageObjectLocatorsSnippets.java:espresso"
    ```

| Platform | Locators | `By` for the sets |
|---|---|---|
| Android | [`@AndroidFindBy`](../api/io/appium/java_client/pagefactory/AndroidFindBy.html), `@AndroidFindBys`, `@AndroidFindAll` | `@AndroidBy` |
| iOS, tvOS | [`@iOSXCUITFindBy`](../api/io/appium/java_client/pagefactory/iOSXCUITFindBy.html), `@iOSXCUITFindBys`, `@iOSXCUITFindAll` | `@iOSXCUITBy` |

All of them are in `io.appium.java_client.pagefactory`. The decorator takes the platform from the `platformName`
capability of the session, so it does not matter which driver class you use: an `AppiumDriver` with the Android
capabilities reads the Android annotations. A `@iOSXCUITFindBy` on a field is ignored when the test runs on Android.

!!! warning
    `uiAutomator` of `@AndroidFindBy` and `@AndroidBy` is deprecated since 11.1.0. Use `androidPredicate` or
    `androidClassChain`, see [Advanced locators](../Advanced-By.md#uiautomator-string-deprecated).

!!! note
    The other platforms have no annotations of their own: Windows, Mac2, Safari, Gecko and Chromium. Use `@FindBy`
    with them, or a [custom locator annotation](custom.md#custom-locator-annotations) for the strategies of the driver.

## Web and Native Content

A field can have the generic and the platform annotations together. The decorator checks the context of the session at
every search and picks the locator:

- In a native context (`NATIVE_APP`) it uses the annotations of the platform.
- In a WebView or a browser it uses `@FindBy`, `@FindBys` or `@FindAll`.
- A field with only generic annotations uses them in both contexts. The decorator does not ask for the context if both
  contexts have the same locator and the same widget class.
- A field with only platform annotations is searched in a WebView by the name of the field, as an id or a name.

```java
--8<-- "PageObjectLocatorsSnippets.java:cross-platform"
```

## Chains

Repeat the annotation of a platform to search each element inside the previous one. The elements are searched in the
order of the annotations.

```java
--8<-- "PageObjectLocatorsSnippets.java:chain"
```

`@AndroidFindBys` and `@iOSXCUITFindBys` hold the same chain in one annotation, and the `FindAll` variants hold
alternatives. They take `By` annotations of the same platform:

```java
--8<-- "PageObjectLocatorsSnippets.java:find-bys-all"
```

## Priority and Mixed Groups

The annotations of one platform on a field form a group: the single ones, the chains and the alternative sets. The
group is chained by default. Each annotation has a `priority`, and the group is ordered by it: a lower number goes
first, the default is `0`. The elements of a `FindBys` or `FindAll` are ordered the same way.

Annotations with the same priority are taken by kind (single, `FindBys`, `FindAll`), not in the order of the source.
Set the priority when the order matters.

```java
--8<-- "PageObjectLocatorsSnippets.java:priority"
```

## Group Strategy

[`LocatorGroupStrategy`](../api/io/appium/java_client/pagefactory/LocatorGroupStrategy.html) decides how the group of
a platform is used:

| Value | Meaning |
|---|---|
| `CHAIN` (default) | Each locator is searched inside the element found by the previous one |
| `ALL_POSSIBLE` | The locators are alternatives. A single element is the first match of the first locator that finds one, a list holds the matches of all locators |

Set it with [`@HowToUseLocators`](../api/io/appium/java_client/pagefactory/HowToUseLocators.html), which has an
attribute for each platform: `androidAutomation` and `iOSXCUITAutomation`. A field can chain on Android and use
alternatives on iOS. The annotation goes on a field, or on a page object or widget class, where it is inherited by the
subclasses.

```java
--8<-- "PageObjectLocatorsSnippets.java:group-strategy"
```

!!! warning
    Both attributes of `@HowToUseLocators` default to `CHAIN`. When the annotation is present, the platform that it
    does not name is `CHAIN`, and not the default of the decorator.

The strategy is taken from the first of these that is present:

1. The annotation on the field.
2. The annotation on the widget class of the field.
3. The annotation on the page object class, its superclasses and interfaces, or an enclosing class.
4. The default of the decorator, set since 11.1.0, see [Timeouts and options](configuration.md#decorator-options).
5. `CHAIN`.

The group strategy applies to the annotations of the platform. It does not change `@FindBys` and `@FindAll`.

## Locators as Fields

A field of the type `By` or `AppiumBy` gets the locator instead of an element. It is filled with the same rules as
an element field. This is supported since 11.1.0.

```java
--8<-- "PageObjectLocatorsSnippets.java:by-fields"
```

- A `By` field gets a locator that picks the web or the native variant when it is used.
- An `AppiumBy` field gets the native locator and is only set when that locator is an `AppiumBy` itself.
  `xpath` and `tagName` build a plain `By`, and a chain or a set of several locators builds a group, so the field
  stays `null` and the decorator logs a warning.
- A field that has a value already, a `final` field and a `static` field are not touched.

## See Also

- [Widgets](widgets.md): the same annotations on classes.
- [Advanced locators](../Advanced-By.md)
- [Custom locators](custom.md)
