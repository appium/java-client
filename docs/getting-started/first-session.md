# First Session

A session is one run of one app (or browser) on one device, driven through an Appium server. This page starts one, finds
an element, clicks it and ends the session.

## Before You Start

1. [Add the client](installation.md) to your build, it is one artifact.
2. Install [Appium](https://appium.io/docs/en/latest/quickstart/install/) and the driver of your platform, then start the server:

    ```bash
    npm install -g appium
    appium driver install uiautomator2   # or xcuitest, mac2, ...
    appium
    ```

    The server listens on `http://127.0.0.1:4723` by default. The client can also start it for you, see
    [local server](#let-the-client-start-the-server).
3. Prepare a device or an emulator, as the page of your [driver](../index.md#choose-the-driver-class) describes.

## Start, Use and Quit

Describe what you want with the **options** class of the driver, pass it with the server address to the **driver**
class, and always quit the session, so that the device is released.

=== "Android"

    ```java
    --8<-- "FirstSessionSnippets.java:android"
    ```

=== "iOS"

    ```java
    --8<-- "FirstSessionSnippets.java:ios"
    ```

- The options are typed: `setApp`, `setDeviceName`, `setUdid` and so on. They are the `appium:` capabilities of the
  driver, see [options and capabilities](../concepts/options.md).
- The driver constructor sends the request that creates the session and throws if the server refuses it. The message of
  the server has the reason.
- `AppiumBy.accessibilityId` finds an element by its accessibility id (the content description on Android). The other
  strategies are in [locators](../guides/locators.md).
- `quit()` ends the session. Put it in `finally`, or in the teardown of your test framework.

## Let the Client Start the Server { #let-the-client-start-the-server }

`AppiumDriverLocalService` starts Appium on your machine and stops it again, so a test run needs no manual step. The
drivers accept the service (or an `AppiumServiceBuilder`) instead of the URL. The driver starts the service when it
creates the session, and `quit()` stops it.

```java
--8<-- "FirstSessionSnippets.java:local-server"
```

The service finds Node.js on the `PATH` and Appium in the global `node_modules` of npm (the environment variables
`NODE_BINARY_PATH` and `APPIUM_BINARY_PATH` override both). Its options are in [Starting a local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md).

## A Platform That Has No Driver Class

Any Appium driver works with the generic `AppiumDriver`, with the capabilities you pass in.

```java
--8<-- "FirstSessionSnippets.java:generic"
```

## If the Session Does Not Start

Read the message of the exception first: the server reports a missing driver, an unknown capability or a device it
cannot find. [Troubleshooting](../environment.md) lists the usual causes.

## What Next

- [Locators](../guides/locators.md) and [page objects](../Page-objects.md) organize the tests.
- The page of your driver, for example [UiAutomator2](../drivers/uiautomator2.md) or [XCUITest](../drivers/xcuitest.md), shows what else the driver can do.
- [Architecture](../concepts/architecture.md) explains how the pieces fit.
