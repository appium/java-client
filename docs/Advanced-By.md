# Standard Selectors

## AndroidFindBy / iOSXCUITFindBy / WindowsFindBy

# Advanced Selectors

## iOS's String Predicates

You can specify a [predicate](https://developer.apple.com/documentation/foundation/nspredicate)
in your Class Chain to limit the number of matched items. There's
[a detailed guide to that](https://appium.io/docs/en/writing-running-appium/ios/ios-predicate/index.html)
on the Appium Docs website with some Appium-specific considerations.

## iOS's Class Chain Queries

Our XCUiTest integration has full support for the 'Class Chain' concept. This
can do much of what XPath does...but faster. Note that many Class Chains leverage
String Predicates too.

### String Predicates in Class Chains

There's a special array-style syntax for defining predicates in a Class Chain:

```
// Start with [
// Followed by `
// Followed by some text
// Followed by `
// End with ]
[`label != 'a'`]
[`isWDVisible == 1`]
[`value < 0`]
```

#### Searching Descendents

If you replace the backticks (`` ` ``) around a predicate with dollar signs (`$`),
then the Class Chain will match against the children, grandchildren, and other
descendants of each element.

```
// Find a cell element with the label 'here'
XCUIElementTypeCell[`label == 'here'`]
// Find a cell element which contains SOMETHING ELSE that has the label 'here'
XCUIElementTypeCell[$label == 'here'$]
```

#### Handling Quote Marks

Most of the time, you can treat pairs of single quotes or double quotes
interchangeably. If you're searching with a string that contains quote marks,
though, you [need to be careful](https://stackoverflow.com/q/14116217).

```c
// Make sure to escape each quote mark that matches your delimiter
"text with \"some\" 'quote' marks"
// To NSPredicate, the line above and the line below are equivalent
'text with "some" \'quote\' marks'
```
```java
// When defining a iOSXCUITFindBy annotation, you'll be constrained by the
// Java string-quoting rules too.
@iOSXCUITFindBy(iOSClassChain = "**/SomeElement[`'text with \"some\" \\\'quote\\\' marks'`]")
```

### External References

Refer to [the official WebDriverAgent query docs](https://github.com/facebookarchive/WebDriverAgent/wiki/Class-Chain-Queries-Construction-Rules)
to learn more about the general concept.

### Sample usage:

```java
// Selector for image elements
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeImage")

// Selector for the first image element on screen
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeImage[1]")
// Selector for the second image element on screen
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeImage[2]")
// Selector for the last image element on screen
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeImage[-1]")
// Selector for the penultimate image element on screen
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeImage[-2]")

// Selector for every cell with the name 'Foo' (single quote style)
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell[`name == 'Foo'`]")
// Selector for every cell with the name "Foo" (double quote style)
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell[`name == \"Foo\"`]")

// Selector for every cell with a name that starts with 'Foo' (single quote style)
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell[`name BEGINSWITH 'Foo'`]")
// Selector for every cell with a name that starts with "Foo" (double quote style)
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell[`name BEGINSWITH \"Foo\"`]")

// Selector for every cell with a name that starts with "it's not"
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell[`name BEGINSWITH \"it's not\"`]")

// Selector that'll match every top-level element on screen
@iOSXCUITFindBy(iOSClassChain = "*")
// Selector that'll match every leaf element on screen (watch out: this can be SLOW)
@iOSXCUITFindBy(iOSClassChain = "**/*")

// You can place an index after a predicate: the following finds the last image element with name 'Foo'
@iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell[`name == 'Foo'`][-1]")
```

## Android's Predicate String and Class Chain Queries

Available when using [AndroidBy](https://github.com/appium/java-client/blob/master/src/main/java/io/appium/java_client/pagefactory/AndroidBy.java) and [AndroidFindBy](https://github.com/appium/java-client/blob/master/src/main/java/io/appium/java_client/pagefactory/AndroidFindBy.java) with
[appium-uiautomator2-driver](https://github.com/appium/appium-uiautomator2-driver) 10.1.0 (class chain)
and 10.2.0 (predicate string) or newer. They are evaluated directly on the accessibility tree, are about as fast as
`UiSelector` and faster than XPath, and replace the deprecated [uiAutomator](#androids-uiautomator-string-deprecated) strategy.
Read the [Class Chain Locator Strategy](https://appium.github.io/appium-uiautomator2-driver/latest/guides/android-class-chain/)
guide for the syntax.

```java
// A predicate string finds the elements that satisfy it:
@AndroidFindBy(androidPredicate = "text == 'Hello World'")
@AndroidFindBy(androidPredicate = "class == 'android.widget.Button' AND enabled == true")
@AndroidFindBy(androidPredicate = "text CONTAINS[c] 'hello' OR content-desc BEGINSWITH 'menu'")

// A class chain can also address the parent, the descendants and the position of the elements:
@AndroidFindBy(androidClassChain = "**/android.widget.TextView[`text == 'Hello World'`]")
@AndroidFindBy(androidClassChain = "**/android.widget.ListView/android.widget.TextView[2]")
@AndroidFindBy(androidClassChain = "**/android.widget.LinearLayout[$text == 'Settings'$]")
```

The same locators are available as `AppiumBy.androidPredicateString` and `AppiumBy.androidClassChain`.

## Espresso's Text Query

Available when using [AndroidBy](https://github.com/appium/java-client/blob/master/src/main/java/io/appium/java_client/pagefactory/AndroidBy.java) and [AndroidFindBy](https://github.com/appium/java-client/blob/master/src/main/java/io/appium/java_client/pagefactory/AndroidFindBy.java) with
[appium-espresso-driver](https://github.com/appium/appium-espresso-driver). It finds the elements whose text is
exactly equal to the given value.

```java
@AndroidFindBy(androidText = "Hello World")
```

The same locator is available as `AppiumBy.androidText`.

## Android's uiAutomator String (deprecated)

**Deprecated:** Google is going to remove `UiSelector` and `UiScrollable` from the UiAutomator framework, so
this strategy is going to stop working. Use the predicate string and class chain queries above to find elements, and
`mobile: scroll` or `mobile: scrollGesture` to scroll. See
[Migrating from UiScrollable and UiSelector](https://appium.github.io/appium-uiautomator2-driver/latest/guides/migrating-from-uiscrollable/)
for the equivalents.

Available when using [AndroidBy](https://github.com/appium/java-client/blob/master/src/main/java/io/appium/java_client/pagefactory/AndroidBy.java) and [AndroidFindBy](https://github.com/appium/java-client/blob/master/src/main/java/io/appium/java_client/pagefactory/AndroidFindBy.java) with
[appium-uiautomator2-server](https://github.com/appium/appium-uiautomator2-server). This
string will be used by the server to construct a UiSelector or UiScrollable object.

### External References

For an overview of what the backend is capable of, please check out the

* [Main UI Automator Guide](https://developer.android.com/training/testing/ui-automator)
* [UiScrollable API docs](https://developer.android.com/reference/androidx/test/uiautomator/UiScrollable)
and
* [UiSelector API docs](https://developer.android.com/reference/androidx/test/uiautomator/UiSelector)

### Sample Strings

Here are some ways you could configure a UiSelector in your project:

```java
// Create a selector that looks for the text "Hello World":
@AndroidFindBy(uiAutomator = "new UiSelector().text(\"Hello World\")")

// Create a selector that tries to find an ImageView:
@AndroidFindBy(uiAutomator = "new UiSelector().className(\"android.widget.ImageView\")")

// Create a selector that matches resource ids against a regular expression:
private static final String looksLikeAPage = "page_number_\d*";
@AndroidFindBy(uiAutomator = "new UiSelector().resourceIdMatches(\"" + looksLikeAPage + "\")")

// The agent also supports some abbreviated forms - all 3 of the below
// strings are equivalent.
@AndroidFindBy(uiAutomator = "new UiSelector().className(\"android.widget.EditText\")")
@AndroidFindBy(uiAutomator = "UiSelector().className(\"android.widget.EditText\")")
@AndroidFindBy(uiAutomator = ".className(\"android.widget.EditText\")")

// You can connect up conditions to search for multiple things at once
@AndroidFindBy(uiAutomator = ".resourceId(\"android:id/list\").classNameMatches(\"\.*RecyclerView\").index(3)")
```

..and here are some that create UiScrollable objects:

```java
private static final String ourImageSelector = ".className(\"android.widget.ImageView\")";
private static final String ourListSelector = ".className(\"android.widget.ListView\")";

// Create a scrollable associated with a list (by itself, this doesn't do anything useful...)
@AndroidFindBy(uiAutomator = "new UiScrollable(" + ourListSelector + ")")

// Create a scrollable that scrolls forward along a list until it finds an ImageView:
@AndroidFindBy(uiAutomator = "new UiScrollable(" + ourListSelector + ").scrollIntoView(" + ourImageSelector + ")")

```

## WinCore's UIAutomation Locator

Available only via `AppiumBy` when using [appium-wincore-driver](https://github.com/appium/appium-wincore-driver),
since the client has no page factory annotations for Windows. The value is a UI Automation condition, see
the [documentation](https://appium.github.io/appium-wincore-driver/latest/reference/windows-uiautomation/).

```java
driver.findElement(AppiumBy.windowsUIAutomation(
        "new PropertyCondition(AutomationElement.NameProperty, 'OK')"));
```
