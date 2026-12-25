# Detox XCUITest Plugin

The [Appium Detox XCUITest plugin](https://github.com/appium/appium-ios/tree/main/packages/detox-plugin) adds a `DETOX`
context to XCUITest sessions on **simulators**. In that context, commands are served by the
[Detox](https://github.com/wix/Detox) framework inside the app, which waits for the app to be idle. The `NATIVE_APP`
context keeps using XCUITest. `DetoxXcuitestPlugin`, `DetoxOptions`, `DetoxBy` and `@DetoxFindBy` are the Java side.

The plugin needs Appium 4. Install it on the server and start the server with it:

```bash
appium driver install xcuitest
appium plugin install --source=npm @appium/detox-xcuitest-plugin
appium --use-plugins=detox-xcuitest
```

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:detox-xcuitest-plugin` |
| Package | `io.appium.java_client.plugins.detoxxcuitest` |
| Main class | [`DetoxXcuitestPlugin`](../api/io/appium/java_client/plugins/detoxxcuitest/DetoxXcuitestPlugin.html), which implements [`ExecutesDetoxCommands`](../api/io/appium/java_client/plugins/detoxxcuitest/ExecutesDetoxCommands.html) |
| Other classes | [`DetoxOptions`](../api/io/appium/java_client/plugins/detoxxcuitest/DetoxOptions.html), [`DetoxBy`](../api/io/appium/java_client/plugins/detoxxcuitest/DetoxBy.html), [`DetoxContext`](../api/io/appium/java_client/plugins/detoxxcuitest/DetoxContext.html) |
| Server plugin name | `detox-xcuitest` |
| Platforms | iOS simulators (XCUITest); Detox has no real device support |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:detox-xcuitest-plugin'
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
        <artifactId>detox-xcuitest-plugin</artifactId>
      </dependency>
      <dependency>
        <groupId>io.appium</groupId>
        <artifactId>xcuitest-driver</artifactId>
      </dependency>
    </dependencies>
    ```

The module brings the core `io.appium:java-client` with it. It does not depend on the
[XCUITest](../drivers/xcuitest.md) module, which you add yourself.

## Start a Session

Opt in with the `appium:detox` capability. `DetoxOptions.applyTo` sets it on any options or capabilities object.
Without the capability the plugin does nothing.

```java
--8<-- "DetoxXcuitestPluginSnippets.java:session"
```

`DetoxXcuitestPlugin` wraps the driver and keeps its class: `detox.driver()` returns the driver as the exact type you
gave. The plugin has no routes of its own, so it registers nothing in the driver.

The defaults can be changed:

```java
--8<-- "DetoxXcuitestPluginSnippets.java:options"
```

## Find and Use Elements

In the `DETOX` context the usual element commands work: click, `sendKeys`, `clear`, text, attributes, displayed,
enabled, rect and element screenshot. The locators are:

| Locator | Matches |
|---|---|
| `AppiumBy.accessibilityId`, `AppiumBy.id` | the `testID` or `accessibilityIdentifier` |
| `AppiumBy.name` | the accessibility label |
| `AppiumBy.className` | the native class, such as `UIButton` (not `XCUIElementTypeButton`) |
| `DetoxBy.predicate` | a [subset of NSPredicate](https://github.com/appium/appium-ios/blob/main/packages/detox-plugin/docs/elements.md#predicate) |
| `By.xpath` | the Detox view hierarchy, which `getPageSource` returns |

Other locators fail. See [Elements](https://github.com/appium/appium-ios/blob/main/packages/detox-plugin/docs/elements.md)
for how Detox elements behave, for example that an element is matched again on every command.

## Page Objects

The page factory treats the `DETOX` context of an `XCUITestDriver` as web content. With the driver it reads only
`@FindBy` there: `@XCUITestFindBy` and fields without an annotation do not work.

For a screen of the `DETOX` context, use `@DetoxFindBy` and give the page factory `detox.pageContext()` instead of
the driver:

```java
--8<-- "DetoxXcuitestPluginSnippets.java:page"
```

```java
--8<-- "DetoxXcuitestPluginSnippets.java:page-init"
```

`@DetoxFindBy` has the members `predicate`, `accessibility`, `id`, `name`, `className` and `xpath`.
[`@DetoxFindBys` and `@DetoxFindAll`](../api/io/appium/java_client/plugins/detoxxcuitest/pagefactory/package-summary.html)
chain or combine them. Keep two limits in mind:

- Such a page object is for the `DETOX` context only: the annotations of the driver are ignored on it.
- Fields inside a `Widget` still read only `@FindBy`. A `@DetoxFindAll` field of the page that is typed as a widget
  searches the nested fields in the first matched root only.

A screen that is used in both contexts can carry both kinds of annotations and be initialized with the driver:

```java
--8<-- "DetoxXcuitestPluginSnippets.java:both-contexts"
```

## Gestures

`DetoxXcuitestPlugin` offers the gestures that Detox runs: `swipe`, `scroll`, `scrollTo`, `longPress`,
`longPressAndDrag`, `tap`, `multiTap`, `pinch`, `tapKey`, `replaceText`, `adjustSlider`, `setPickerColumn` and
`setDatePickerDate`, plus `detoxStatus` and `reloadReactNative`.

```java
--8<-- "DetoxXcuitestPluginSnippets.java:gestures"
```

Alerts, app management and the other device commands stay with XCUITest, and Detox does not wait for them. See
[W3C support](https://github.com/appium/appium-ios/blob/main/packages/detox-plugin/docs/w3c-support.md).
