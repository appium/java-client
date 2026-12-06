# Gestures

There are two ways to perform a gesture:

- W3C actions: you describe the pointer movements, and every driver replays them. The client provides the
  transport; the building blocks are the Selenium classes.
- `mobile:` commands: the server driver performs a ready-made gesture (a swipe, a scroll, a pinch, ...). The client
  sends the command with `executeScript`.

Start with the `mobile:` gestures if your driver has the one you need. They are shorter, and the driver knows the
platform. Use W3C actions for anything else.

## W3C actions

Every driver is an `Interactive` driver of Selenium: `driver.perform(Collection<Sequence>)` sends the actions
and `driver.resetInputState()` releases all the pressed keys and buttons. The core of the client has no helper
classes for actions of its own. Build the sequences with the classes of Selenium (`selenium-api`):

| Class | Purpose |
|---|---|
| `PointerInput` | An input source: a finger (`Kind.TOUCH`), a mouse or a pen. It creates the pointer actions. |
| `Sequence` | The actions of one input source, in order. |
| `Pause` | A pause of an input source. |
| `Actions` | A builder of sequences. |

### Tap

A tap is a move to the point, a pointer down and a pointer up:

```java
--8<-- "GestureSnippets.java:tap"
```

### Swipe

A swipe moves the pointer while it is down. The duration of the last move sets the speed:

```java
--8<-- "GestureSnippets.java:swipe"
```

### Relative to an element

The origin of a move is the viewport, the current position of the pointer or an element. With an element,
the offset is counted from its center:

```java
--8<-- "GestureSnippets.java:origin"
```

Several fingers (a pinch, for example) are several `PointerInput` sources with a `Sequence` each. Pass all of them
to one `perform` call, so that they run at the same time.

### Selenium Actions

`Actions` builds the same sequences with a fluent API. Select the touch pointer, as the default one is a mouse:

```java
--8<-- "GestureSnippets.java:actions"
```

!!! note
    What a driver accepts as W3C actions depends on the driver. Check its documentation if a sequence has no effect.

## mobile: commands

The drivers of the Appium server publish their gestures as `mobile:` commands. The ones for gestures are not wrapped
by the client modules: there is no typed `swipe` or `scroll` method in `UiAutomator2Driver` or `XCUITestDriver`.
Call them with `executeScript`, with the arguments as one map. The server documents every command with its
arguments:

| Driver | Gestures | Reference |
|---|---|---|
| UiAutomator2 | `mobile: clickGesture`, `longClickGesture`, `doubleClickGesture`, `dragGesture`, `flingGesture`, `pinchOpenGesture`, `pinchCloseGesture`, `scrollGesture`, `swipeGesture` | [Execute methods](https://appium.github.io/appium-uiautomator2-driver/latest/reference/execute-methods/) |
| XCUITest | `mobile: tap`, `doubleTap`, `touchAndHold`, `twoFingerTap`, `dragFromToForDuration`, `scroll`, `pinch`, `rotateElement`, ... | [Gestures guide](https://appium.github.io/appium-xcuitest-driver/latest/guides/gestures/) |

An element goes into the arguments as the string `elementId`. Get it from `AppiumWebElement.getId()`:

=== "UiAutomator2"

    ```java
    --8<-- "GestureSnippets.java:raw"
    ```

=== "XCUITest"

    ```java
    --8<-- "GestureSnippets.java:raw-ios"
    ```

`executeScript` returns what the command returns: `null` for most gestures, or a value like the `boolean` of
`flingGesture`.

## Typed methods

Some `mobile:` commands that are not gestures have typed methods. They are default methods of the interfaces of a
driver, so they are available on the driver class:

=== "UiAutomator2"

    ```java
    --8<-- "GestureSnippets.java:typed-key"
    ```

=== "XCUITest"

    ```java
    --8<-- "GestureSnippets.java:typed-shake"
    ```

The Flutter Integration driver is the one that has typed gestures. Its commands are `flutter:` scripts, wrapped
by `SupportsGestureOnFlutterElements` and `SupportsScrollingOfFlutterElements`:

```java
--8<-- "GestureSnippets.java:flutter"
```

### Add a typed method for a mobile: command

The drivers write their methods as a default method of an interface over `ExecutesMethod`, and
`CommandExecutionHelper.executeScript` builds the command. Do the same for the commands you use often:

```java
--8<-- "GestureSnippets.java:typed-wrapper"
```

Implement the interface in your own driver class. A driver class has the constructors of its super class, so you
only need the ones you call:

```java
--8<-- "GestureSnippets.java:typed-driver"
```

```java
--8<-- "GestureSnippets.java:typed-use"
```

## See also

- [Finding elements](locators.md)
- [UiAutomator2 driver](../drivers/uiautomator2.md), [XCUITest driver](../drivers/xcuitest.md),
  [Flutter Integration driver](../drivers/flutter-integration.md)
- [`CommandExecutionHelper`](../api/io/appium/java_client/CommandExecutionHelper.html)
