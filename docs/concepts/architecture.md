# Architecture

The client mirrors the Appium server. The server has a base driver, drivers that build on it and plugins that extend
them; the client has a core, driver modules that build on it and plugin modules that extend a session.

```mermaid
graph TD
    subgraph "Your tests"
        T[Test code]
    end
    subgraph "Driver modules"
        UIA[uiautomator2-driver]
        ESP[espresso-driver]
        XCUI[xcuitest-driver]
        MAC[mac2-driver]
        WIN[wincore-driver]
        BRW[safari / gecko / chromium]
        FLU[flutter-integration-driver]
    end
    subgraph "Plugin modules"
        PL[storage / images / execute-driver]
    end
    CORE[java-client: core]
    SEL[selenium-api]
    T --> UIA & XCUI & MAC & WIN & BRW & FLU & PL
    FLU --> UIA & XCUI
    UIA & ESP & XCUI & MAC & WIN & BRW & PL --> CORE
    CORE --> SEL
```

## The core

`io.appium:java-client` knows no platform. It has what every Appium session needs and nothing that exists for one
platform, driver or browser:

- `AppiumDriver`, the generic driver that works with any Appium server driver, and the command executor, codecs and
  error handling that sit under every driver;
- the capability basics: `BaseOptions` and the W3C and base-driver options (`app`, `automationName`, `noReset`, ...);
- `AppiumBy` with the strategies that every driver has (`accessibilityId`, `className`, `id`, `name`, `custom`);
- the page factory engine (`AppiumFieldDecorator`, `Widget`, `@WithTimeout`, ...), see [page objects](../Page-objects.md);
- the settings, the contexts and the server events of the base driver;
- `AppiumDriverLocalService`, to start the server on your machine.

The core depends on `selenium-api` only.

## Drivers

A driver module is the client of one Appium driver. It contains the driver class (`UiAutomator2Driver`,
`XCUITestDriver`, ...), the options class with all the capabilities of the driver as typed setters, the locators
(`UiAutomator2Locators`), the settings and the commands of the driver (`mobile:` commands as typed methods), and the
page-factory annotations (`@UiAutomator2FindBy`). Everything lives in `io.appium.java_client.drivers.<driver>`.

The modules do not share code with each other, even the two Android ones. A type that two drivers both have, such as
`LocksDevice`, exists in each of them, so a change of one driver never needs a release of another. The Flutter Integration
driver is the exception that proves it: it builds on UiAutomator2 and XCUITest and names them as dependencies.

## Plugins

A server plugin adds routes to a driver. Its client is a class that you create around a driver instance, for example
`new StorageClient(driver)` or `new ImagesPlugin<>(driver)`. The plugin module registers its routes on that instance, so
the driver classes stay free of plugin code. See the pages of the [plugins](../plugins/storage.md).

## Versions and releases

Every module is released on its own, with its own version, when its code changes. A change in a driver does not make a
release of the others. The core is the compatibility contract: it follows semantic versioning, a driver or a plugin
declares the range of the core it works with, and a major release of the core marks a break of its
[extension API](../extending/driver-client.md). The `io.appium:bom` platform lists the latest version of every module,
so a project names one version, see [installation](../getting-started/installation.md#bom).

## What stays the same

The wire protocol and the capabilities. A request that version 11 sent is the same in version 12; what changed is the
Java packages and the artifacts, see the [migration guide](../v11-to-v12-migration-guide.md).
