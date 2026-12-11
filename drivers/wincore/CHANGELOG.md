# Changelog

_1.0.0-beta.1_
- **[BREAKING CHANGE]**
  - FlutterIntegrationDriver (extends AppiumDriver) replaces FlutterAndroidDriver and FlutterIOSDriver. It still implements FlutterIntegrationTestDriver. [#2604](https://github.com/appium/java-client/pull/2604)
  - FlutterDriverOptions.setUiAutomator2Options / setXCUITestOptions are replaced by merge(Capabilities), which keeps the FlutterIntegration automation name. [#2604](https://github.com/appium/java-client/pull/2604)
  - The flutter module no longer depends on uiautomator2-driver and xcuitest-driver; they are test-only dependencies of the e2eFlutterTest suite. [#2604](https://github.com/appium/java-client/pull/2604)
  - WincoreDriver, WincoreOptions and the rest of io.appium.java_client.drivers.wincore are no longer in io.appium:java-client; add io.appium:wincore-driver. [#2561](https://github.com/appium/java-client/pull/2561)
- **[ENHANCEMENTS]**
  - Add the Android text and Windows UIAutomation locators (#2512) [#2594](https://github.com/appium/java-client/pull/2594)
