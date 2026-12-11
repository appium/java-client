# Extending the Client

The client has a class for each Appium driver that the Appium team maintains, and a generic
[`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) for the rest. When you use a driver or a plugin
that has no class of its own, you can write a small client for it: options with typed capabilities, a driver class with
typed methods for its commands, locators and settings. The classes of the client that this is built on are the same
ones the shipped drivers use.

| You want a client for | Read |
|---|---|
| An Appium server driver (a platform, an app type, a browser) | [Writing a Driver Client](driver-client.md) |
| An Appium server plugin | [Writing a Plugin Client](plugin-client.md) |

Both guides share these rules:

- Everything is in `io.appium:java-client`. There is no module to depend on besides it, and no marker that tells the
  extension classes from the rest: the classes listed in the guides are the public API of the client and follow the
  version numbers of the client.
- Do not use the `internal` packages (`io.appium.java_client.internal` and the packages below it). They are public only
  because the other packages of the client use them, and they can change in any release.
- Register everything explicitly: commands with `AppiumDriver.addCommand`, page-factory annotations with
  `@PageFactoryFinder`. Nothing is discovered on the classpath.
- Keep the code of the client in your own packages, not in `io.appium.java_client`.

If you only need to try a driver, you do not need a class: `AppiumDriver`, `BaseOptions`, `executeScript` and a custom
locator talk to any Appium driver (see
[Do You Need a Class?](driver-client.md#do-you-need-a-class)).
