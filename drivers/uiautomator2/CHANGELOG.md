# Changelog

_1.0.0-beta.1_
- **[BREAKING CHANGE]**
  - FlutterIntegrationDriver (extends AppiumDriver) replaces FlutterAndroidDriver and FlutterIOSDriver. It still implements FlutterIntegrationTestDriver. [#2604](https://github.com/appium/java-client/pull/2604)
  - FlutterDriverOptions.setUiAutomator2Options / setXCUITestOptions are replaced by merge(Capabilities), which keeps the FlutterIntegration automation name. [#2604](https://github.com/appium/java-client/pull/2604)
  - The flutter module no longer depends on uiautomator2-driver and xcuitest-driver; they are test-only dependencies of the e2eFlutterTest suite. [#2604](https://github.com/appium/java-client/pull/2604)
  - The classes of io.appium.java_client.plugins.{storage,images,executedriver} are no longer in io.appium:java-client; add io.appium:storage-plugin, io.appium:images-plugin or io.appium:execute-driver-plugin. [#2568](https://github.com/appium/java-client/pull/2568)
  - The classes of io.appium.java_client.drivers.uiautomator2 are no longer in io.appium:java-client; add io.appium:uiautomator2-driver. [#2565](https://github.com/appium/java-client/pull/2565)
- **[BUG FIX]**
  - Backport the recent fixes and dependency bumps from master [#2605](https://github.com/appium/java-client/pull/2605)
