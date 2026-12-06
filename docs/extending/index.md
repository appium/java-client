# Extending the Client

The Appium Java client is built for extension. The core artifact `io.appium:java-client` has the protocol, the session
and a set of documented extension points, and it knows no platform. Every driver and plugin module of this repository
is built only on those points, and so can be a module that you write for an Appium driver or plugin that has no module here.

| You want a client for | Read |
|---|---|
| An Appium server driver (a platform, an app type, a browser) | [Writing a driver client](driver-client.md) |
| An Appium server plugin | [Writing a plugin client](plugin-client.md) |

Both guides share these rules:

- Build on the types marked `@ExtensionApi`. They follow the compatibility rules of the public API, so a module built
  against a 12.x core works with every later 12.x.
- Do not use `internal` packages or anything marked `@Internal`. They can change in any release.
- Register everything explicitly: commands with `addCommands`, page-factory annotations with `NativeLocators`.
  Nothing is discovered on the classpath.
- A module depends on the core only, and has its own version line.

If you only need to try a driver, you do not need a module: `AppiumDriver`, `BaseOptions`, `executeScript` and
`AppiumBy.of` talk to any Appium driver (see
[Do you need a module?](driver-client.md#do-you-need-a-module)).
