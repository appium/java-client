# Changelog

_1.0.0-beta.1_
- **[BREAKING CHANGE]**
  - FlutterIntegrationDriver (extends AppiumDriver) replaces FlutterAndroidDriver and FlutterIOSDriver. It still implements FlutterIntegrationTestDriver. [#2604](https://github.com/appium/java-client/pull/2604)
  - FlutterDriverOptions.setUiAutomator2Options / setXCUITestOptions are replaced by merge(Capabilities), which keeps the FlutterIntegration automation name. [#2604](https://github.com/appium/java-client/pull/2604)
  - The flutter module no longer depends on uiautomator2-driver and xcuitest-driver; they are test-only dependencies of the e2eFlutterTest suite. [#2604](https://github.com/appium/java-client/pull/2604)
  - `Mac2Driver`, `Mac2Options` and the rest of `io.appium.java_client.drivers.mac2` are no longer in `io.appium:java-client`; add `io.appium:mac2-driver`. [#2560](https://github.com/appium/java-client/pull/2560)
