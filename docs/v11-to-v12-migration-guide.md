This is the list of main changes between major versions 11 and 12 of Appium
java client. This list should help you to successfully migrate your
existing automated tests codebase.

The main theme of this release is that the client mirrors the Appium server. The core of the client (`AppiumDriver`,
the W3C and base-driver commands, the page factory engine, the server service builder) knows nothing about a
particular platform or driver. Everything that belongs to a driver lives under `io.appium.java_client.drivers.<driver>`,
and everything that belongs to a server plugin lives under `io.appium.java_client.plugins.<plugin>`. There is no
"Android" or "iOS" in the client anymore, only drivers: `UiAutomator2Driver`, `EspressoDriver`, `XCUITestDriver`, ...

For Appium 3 and newer servers nothing changes on the wire, with the exceptions listed in
[the removed APIs](#the-removed-apis): the requests, the capabilities and the options classes have the same names and
values as in v11. What you need to adapt are the imports and the class names of the drivers, plus the usages of the
removed APIs.

## Migration Steps

1. Run the [OpenRewrite recipe](#automated-migration) with the v11 client still on the classpath. It moves most of the
types and marks the code that needs a manual change.
2. Change the [dependencies](#dependencies): the BOM and one artifact per driver and plugin you use.
3. Fix what is left of the compilation errors using the [tables](#what-moved) below.
4. Check the [behavior changes](#behavior-changes), they do not break the compilation.

## Dependencies

Version 11 was one artifact, `io.appium:java-client`, with every driver in it. In version 12 the core is still
`io.appium:java-client` and has no driver in it; every driver and every server plugin is an artifact of its own, with its
own version and its own releases. The `io.appium:bom` platform lists the latest version of each module, so you write one
version, the one of the BOM, and name the modules without a version. The first beta is `12.0.0-beta.1`.

=== "Gradle"

    ```groovy
    dependencies {
        // before
        // testImplementation 'io.appium:java-client:11.1.0'

        testImplementation platform('io.appium:bom:{{ bom_version }}')
        testImplementation 'io.appium:uiautomator2-driver'   // was AndroidDriver
        testImplementation 'io.appium:xcuitest-driver'       // was IOSDriver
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
            <artifactId>uiautomator2-driver</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    ```

Pick the artifact by the driver you automate, see [what moved](#the-drivers) for the list. The driver artifacts bring the
core with them, the plugins work with any driver (add `io.appium:images-plugin`, `io.appium:execute-driver-plugin` or
`io.appium:storage-plugin` for the plugin you use), and `io.appium:java-client-selenium-bridge` keeps its name. A project that
used the generic `AppiumDriver` only keeps `io.appium:java-client`. The [installation page](getting-started/installation.md)
has the details, including the build without the BOM.

## Automated Migration

The [recipe file](openrewrite/migrate-to-v12.yml) is a declarative [OpenRewrite](https://docs.openrewrite.org)
recipe. Run it **before** changing the client version, while the v11 types are still on the classpath.
Save the file as `rewrite.yml` in the root of your project and run:

Maven

```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.activeRecipes=io.appium.java_client.FindV12Breakages,io.appium.java_client.MigrateToV12
```

Gradle

```gradle
plugins {
    id 'org.openrewrite.rewrite' version '7.39.0'
}

rewrite {
    activeRecipe('io.appium.java_client.FindV12Breakages', 'io.appium.java_client.MigrateToV12')
}
```

```bash
./gradlew rewriteRun
```

| Recipe                                       | What it does                                                                                                                                  |
|----------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|
| `io.appium.java_client.FindV12Breakages`      | Marks (`/*~~>*/`) the usages of the removed or changed APIs that have no replacement. Keep it **before** `MigrateToV12`, as it looks for the v11 types. |
| `io.appium.java_client.MigrateToV12`          | Moves the types, the locator factories and the constants to the v12 packages, see [what moved](#what-moved).                                  |
| `io.appium.java_client.MigrateToV12ForEspresso`, `...ForXCUITest`, `...ForMac2`, `...ForWincore`, `...ForUiAutomator2` | Use one of them **instead of** `MigrateToV12` on a module (a source set) that automates one driver only. |

The drivers copy many types (`LocksDevice`, `Location`, the option mixins, the page-factory annotations, ...), so the
right target depends on the driver. `MigrateToV12` decides it per file, from the types the file uses: `EspressoOptions`
for Espresso, `IOSDriver` or `XCUITestOptions` for XCUITest, `Mac2Driver` or `Mac2Options`, `WincoreDriver`, `WincoreOptions`,
`WindowsDriver` or `WindowsOptions`. Any other file that uses a copied type gets **UiAutomator2**. Page objects and helpers
rarely mention the driver, so if your project automates Espresso, XCUITest, Mac2 or Wincore, run the `MigrateToV12For<Driver>`
recipe on its module instead (the rewrite plugin runs per module). A helper that is shared between the drivers (for
example, a method that takes `LocksDevice`) is **not** split by the recipe, review such files. The recipe does not touch
your build files.

## What Moved

### The Drivers

| v11                                                                                                  | v12                                                                                               |
|------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------|
| `io.appium.java_client.android.*`, `AndroidDriver`                                                   | `io.appium.java_client.drivers.uiautomator2.*`, `UiAutomator2Driver`, or `drivers.espresso.*`, `EspressoDriver` |
| `io.appium.java_client.ios.*`, `IOSDriver`                                                           | `io.appium.java_client.drivers.xcuitest.*`, `XCUITestDriver`                                      |
| `io.appium.java_client.mac.*`                                                                        | `io.appium.java_client.drivers.mac2.*`                                                            |
| `io.appium.java_client.windows.*`, `WindowsDriver`, `WindowsOptions`                                 | `io.appium.java_client.drivers.wincore.*`, `WincoreDriver`, `WincoreOptions`                      |
| `io.appium.java_client.{wincore,safari,gecko,chromium}.*`                                            | `io.appium.java_client.drivers.{wincore,safari,gecko,chromium}.*`                                 |
| `io.appium.java_client.flutter.*`                                                                    | `io.appium.java_client.drivers.flutterintegration.*` (`FlutterAndroidDriver` and `FlutterIOSDriver` are the single `FlutterIntegrationDriver`; `setUiAutomator2Options` and `setXCUITestOptions` of `FlutterDriverOptions` are `merge`) |

Each driver is its own artifact, with its own version. The recipe renames the packages but does not change your build
files: add the dependency of every driver you use (the artifact brings `java-client` with it).

| Driver | Artifact | Page |
|---|---|---|
| Mac2 | `io.appium:mac2-driver` | [Mac2 driver](drivers/mac2.md) |
| Wincore | `io.appium:wincore-driver` | [Wincore driver](drivers/wincore.md) |
| Flutter Integration | `io.appium:flutter-integration-driver` | [Flutter Integration driver](drivers/flutter-integration.md) |
| XCUITest | `io.appium:xcuitest-driver` | [XCUITest driver](drivers/xcuitest.md) |
| UiAutomator2 | `io.appium:uiautomator2-driver` | [UiAutomator2 driver](drivers/uiautomator2.md) |
| Espresso | `io.appium:espresso-driver` | [Espresso driver](drivers/espresso.md) |
| Safari | `io.appium:safari-driver` | [Safari driver](drivers/safari.md) |
| Gecko | `io.appium:gecko-driver` | [Gecko driver](drivers/gecko.md) |
| Chromium | `io.appium:chromium-driver` | [Chromium driver](drivers/chromium.md) |

Every driver is an artifact of its own; `io.appium:java-client` is the core with no driver in it.

Subpackages move with their driver (`options.*`, `pagefactory`, `nativekey`, ...). The names that contained "iOS" follow
the driver: `IOSSetting` is `XCUITestSetting`, `HasIOSSettings` is `HasXCUITestSettings`, `HasIOSClipboard` is
`HasXCUITestClipboard`, `IOSBatteryInfo` is `XCUITestBatteryInfo`, `IOSStartScreenRecordingOptions` and
`IOSStopScreenRecordingOptions` are `XCUITestStartScreenRecordingOptions` and `XCUITestStopScreenRecordingOptions`,
and the inner `IOSAlert` is `XCUITestAlert`.

There is no shared Android module. Every type that both Android drivers used exists in both
`drivers.uiautomator2` and `drivers.espresso` (the same simple name, so the two are different types), `AndroidSetting`
and a few types of one driver only stay in that driver. Pick the package of the driver you automate.

The Windows driver (`appium-windows-driver`, `WindowsDriver`) is not supported by Appium 4. Use `WincoreDriver`; the four
option types it shared with `WindowsDriver` (`PowerShellData`, `SupportsAppArgumentsOption`, `SupportsAppTopLevelWindowOption`,
`SupportsAppWorkingDirOption`) are in `drivers.wincore.options`. The Windows-only mixins
(`SupportsCreateSessionTimeoutOption`, `SupportsMsExperimentalWebDriverOption`, `SupportsMsWaitForAppLaunchOption`,
`SupportsSystemPortOption`) and `WindowsStart/StopScreenRecordingOptions` are removed.

Constructors: the debugging constructor `UiAutomator2Driver(URL, String automationName)` is `UiAutomator2Driver(URL)` (the
same for `EspressoDriver`; the `(URL, String)` of `FlutterAndroidDriver` is `FlutterIntegrationDriver(URL, String platformName)`: its string is the platform now, not the automation name). The drivers add their own `automationName`, next
to the `platformName`, when it is missing.

### The Plugins

The images and execute-driver plugins are not part of `AppiumDriver` anymore. `AppiumDriver` does not implement
`ComparesImages` and `ExecutesDriverScript`, so `driver.getImagesSimilarity(...)` and `driver.executeDriverScript(...)`
do not compile on it.

| v11                                                                                     | v12                                                                                              |
|-----------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|
| `driver.getImagesSimilarity(a, b)`, `matchImagesFeatures`, `findImageOccurrence`        | `new ImagesPlugin<>(driver).getImagesSimilarity(a, b)`                                           |
| `driver.executeDriverScript(script, options)`                                           | `new ExecuteDriverPlugin<>(driver).executeDriverScript(script, options)`                         |
| `AppiumBy.image(b64)`                                                                   | `ImagesBy.image(b64)`                                                                            |
| `Setting.IMAGE_*`                                                                       | `ImagesSetting.IMAGE_*` (`io.appium.java_client.plugins.images`)                                 |
| `io.appium.java_client.{ComparesImages, ScreenshotState, imagecomparison.*}`            | `io.appium.java_client.plugins.images.{ComparesImages, ScreenshotState, comparison.*}`           |
| `io.appium.java_client.{ExecutesDriverScript, driverscripts.*}`                         | `io.appium.java_client.plugins.executedriver.*`                                                  |
| `MobileCommand.compareImagesCommand(...)`                                               | `ImagesCommands.compareImagesCommand(...)`                                                       |

Each plugin is an artifact of its own, with its own version: [`io.appium:images-plugin`](plugins/images.md), [`io.appium:execute-driver-plugin`](plugins/execute-driver.md) and [`io.appium:storage-plugin`](plugins/storage.md). Add the one you use.

The plugins need `--use-plugins=images` and `--use-plugins=execute-driver` (with
`--allow-insecure=<driver>:execute_driver_script`) on the server, as before. If you want the methods on your own driver
class, implement `ComparesImages` or `ExecutesDriverScript` there and register `ImagesCommands.COMMANDS` or
`ExecuteDriverCommands.COMMANDS` with `addCommands(...)` in the constructor. `StorageClient` keeps its package
(`plugins.storage`) and gets a `StorageClient(driver)` constructor.

### Capability Interfaces That Only Some Drivers Have

The base driver does not implement these capabilities (it only declares some routes), so each driver that has them owns a copy. They are different
types: a helper written against `LocksDevice` needs one overload per driver (or the `mobile:` commands).

| v11                                                                                                              | v12                                                                          |
|------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------|
| `HasAppStrings`, `LocksDevice`, `remote.SupportsLocation`, `Location`                                           | `drivers.{uiautomator2,espresso,xcuitest}.*`                                 |
| `HidesKeyboardWithKeyName`                                                                                       | `drivers.xcuitest`                                                           |
| `battery.{HasBattery, BatteryInfo}`                                                                              | `drivers.{uiautomator2,xcuitest}.battery`                                    |
| `clipboard.{HasClipboard, ClipboardContentType}`                                                                 | `drivers.{uiautomator2,espresso,xcuitest}.clipboard`                         |
| `screenrecording.{CanRecordScreen, Base*ScreenRecordingOptions, ScreenRecordingUploadOptions}`                   | `drivers.{uiautomator2,espresso,xcuitest,mac2}.screenrecording`              |
| `ExecuteCDPCommand`                                                                                              | `drivers.{uiautomator2,espresso}`                                            |
| `HasDeviceTime`, `HasOnScreenKeyboard`, `HidesKeyboard`, `InteractsWithApps`, `PullsFiles`, `PushesFiles`, `remote.SupportsRotation`, `appmanagement.*` | `drivers.{uiautomator2,espresso,xcuitest}.*` (Wincore has `PullsFiles` and `PushesFiles`) |

The core keeps only the capabilities that the base driver implements: `HasSettings`, `LogsEvents` and `SupportsContextSwitching` (the page factory needs the contexts).
The `AppiumCommand` constants of the moved routes (`PULL_FILE`, `PULL_FOLDER`, `PUSH_FILE`, `GET_SCREEN_ORIENTATION`, `SET_SCREEN_ORIENTATION`, `GET_SCREEN_ROTATION`, `SET_SCREEN_ROTATION`) are removed; the drivers register them in their `*Commands` classes (`PULL_FOLDER` is dropped, no driver uses it).

### The Capability Mixins

The core `remote.options` keeps only the W3C and the base-driver mixins (`AcceptInsecureCerts`, `BrowserName`,
`BrowserVersion`, `PageLoadStrategy`, `Proxy`, `SetWindowRect`, `UnhandledPromptBehavior`, `WebSocketUrl`, `App`,
`AutomationName`, `FullReset`, `NewCommandTimeout`, `NoReset`, `PlatformVersion`, `PrintPageSourceOnFindFailure`).
The others have a copy in the `options` package of each driver that honours the capability. The capability names and the
methods did not change, the options classes (`UiAutomator2Options`, `XCUITestOptions`, ...) keep their methods.

| v11 `remote.options.*`                                                                                                        | v12                                                                                         |
|-------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------|
| `Supports{AutoWebView,EnforceAppInstall,IsHeadless,Language,Locale,Orientation,OtherApps,Udid}Option`                          | `drivers.{uiautomator2,espresso,xcuitest}.options`                                          |
| `SupportsEnablePerformanceLoggingOption`                                                                                       | `drivers.{uiautomator2,espresso,xcuitest}.options` (deprecated by the Android driver)       |
| `SupportsClearSystemFilesOption`, `SupportsSkipLogCaptureOption`                                                               | `drivers.xcuitest.options` only                                                             |
| `SupportsDeviceNameOption`                                                                                                     | `drivers.{uiautomator2,espresso,xcuitest,wincore}.options`                                  |
| `Supports{Prerun,Postrun}Option`, `SystemScript`                                                                               | `drivers.{mac2,wincore}.options`                                                            |

### Locators

`AppiumBy` keeps the cross-driver strategies (`accessibilityId`, `className`, `id`, `name`, `custom`) and has the new
`AppiumBy.of(strategy, value)`, the way to define a strategy by its server name. The driver strategies are factories on
classes that extend `AppiumBy`, so one import is enough and the inherited statics keep working.

| v11                                                                                              | v12                                                                          |
|--------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------|
| `AppiumBy.androidUIAutomator`, `androidClassChain`, `androidPredicateString`                      | `UiAutomator2Locators` (`drivers.uiautomator2`)                              |
| `AppiumBy.androidDataMatcher`, `androidViewMatcher`, `androidViewTag`                            | `EspressoLocators` (`drivers.espresso`)                                      |
| `AppiumBy.iOSClassChain`, `iOSNsPredicateString`                                                 | `XCUITestLocators` (`drivers.xcuitest`)                                      |
| `AppiumBy.flutter*`, `AppiumBy.FlutterBy`, `AppiumBy.FlutterByHierarchy`                         | `FlutterBy`, `FlutterByHierarchy` (`drivers.flutterintegration`)             |
| `AppiumBy.image`                                                                                 | `ImagesBy.image`                                                             |
| the nested `AppiumBy.ByAndroid*`, `ByIos*`, `ByFlutter*`                                         | nested in the new classes                                                    |

The string form of a locator and the wire format are unchanged.

### Page Objects

The page factory support is registered per driver. `UiAutomator2Driver`, `EspressoDriver`, `XCUITestDriver` and
`WincoreDriver` return it from `HasNativeLocators#nativeLocators()`, so `new AppiumFieldDecorator(driver)` works as before.
A custom driver implements `HasNativeLocators`, or the registration is passed with the new `AppiumFieldDecorator(context,
duration, strategy, nativeLocators)` constructor. A generic `AppiumDriver` without a registration logs a warning when a
field uses a driver annotation, as the annotation would be ignored.

| v11                                                                             | v12                                                                                                           |
|---------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------|
| `@AndroidFindBy`, `@AndroidFindBys`, `@AndroidFindAll`, `@AndroidBy`            | `@UiAutomator2FindBy...` or `@EspressoFindBy...` (`drivers.<driver>.pagefactory`; the Espresso ones have `androidDataMatcher` and `androidViewMatcher`) |
| `@iOSXCUITFindBy`, `@iOSXCUITFindBys`, `@iOSXCUITFindAll`, `@iOSXCUITBy`        | `@XCUITestFindBy...`                                                                                          |
| `@iOSBy`                                                                        | removed                                                                                                       |
| `@HowToUseLocators(androidAutomation = X, iOSXCUITAutomation = Y)`                | One annotation per driver with a single `value`: `@UiAutomator2HowToUseLocators(X)`, `@EspressoHowToUseLocators(X)`, `@XCUITestHowToUseLocators(Y)`. The recipe only marks the usages |
| `@OverrideWidget(androidUIAutomator = ..., iOSXCUITAutomation = ..., windowsAutomation = ...)`           | `@OverrideWidget` keeps only `html`; use `@UiAutomator2OverrideWidget`, `@EspressoOverrideWidget`, `@XCUITestOverrideWidget` and `@WincoreOverrideWidget` |
| `Strategies`, the platform and automation name inputs of `AppiumByBuilder`, `DefaultElementByBuilder`, `WidgetByBuilder` | removed, `NativeLocators` replaces them                                           |
| `ContentType.NATIVE_MOBILE_SPECIFIC`                                            | `ContentType.NATIVE_SPECIFIC`                                                                                 |
| `AppiumByBuilder#buildMobileNativeBy()`                                         | `buildNativeBy()`                                                                                             |

A group strategy (`@HowToUseLocators`) of one driver no longer forces `CHAIN` on the other drivers: they use the decorator
default. Shared page objects for several drivers can annotate a field with the annotations of each driver.

### Settings

`Setting` is an interface now (`getName()`), and each owner has its own enum: `AndroidSetting` (`drivers.uiautomator2`),
`XCUITestSetting` (`drivers.xcuitest`) and `ImagesSetting` (`plugins.images`). `Setting.of("name")` creates a setting for
a name that has no enum, for example a setting of a third-party driver. `SHOULD_USE_COMPACT_RESPONSES` and
`ELEMENT_RESPONSE_ATTRIBUTES` exist in both `AndroidSetting` and `XCUITestSetting`.

| v11                                                          | v12                                                                       |
|--------------------------------------------------------------|---------------------------------------------------------------------------|
| `Setting.WAIT_FOR_IDLE_TIMEOUT` (an Android setting)         | `AndroidSetting.WAIT_FOR_IDLE_TIMEOUT`                                    |
| `Setting.NATIVE_WEB_TAP` (an iOS setting)                    | `XCUITestSetting.NATIVE_WEB_TAP`                                          |
| `EnumMap<Setting, Object>` passed to `setSettings`           | `EnumMap<AndroidSetting, Object>` (or another enum that implements `Setting`) |
| several owners in one call                                   | new `applySettings(Map<? extends Setting, ?>)`                            |

`ImagesSetting` gets `IMAGE_MATCH_METHOD`, which the client missed.

### The Server

| v11                                                                                                                                          | v12                                                                                          |
|----------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|
| `AndroidServerFlag`, `IOSServerFlag`                                                                                                         | removed (none of the arguments exists in Appium 2+). Use `withDriverArgument(driverName, flag[, value])`, see below |
| `GeneralServerFlag.{SHELL, CALLBACK_ADDRESS, CALLBACK_PORT, CONFIGURATION_FILE, STRICT_CAPS, DEBUG_LOG_SPACING, ENABLE_HEAP_DUMP}`           | removed, Appium 4 has no such flags                                                          |
| `GeneralServerFlag.ASYNC_TRACE`                                                                                                              | removed. Use `--long-stacktrace`                                                             |
| `service.local.flags.XCUITestServerFlag`                                                                                                     | `drivers.xcuitest.XCUITestServerFlag`                                                        |

`AppiumServiceBuilder#withDriverArgument(driverName, flag[, value])` and `withPluginArgument(pluginName, flag[, value])`
build `--driver-<name>-<flag>` and `--plugin-<name>-<flag>`. The names must not be blank, and the flag must not start with a dash.

### The Core Types That Were Renamed or Removed

| v11                                                                                               | v12                                                                                          |
|---------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|
| `MobileCommand`                                                                                   | `AppiumCommand`. The recording, location and CDP routes moved to the drivers (`UiAutomator2Commands`, `EspressoCommands`, `XCUITestCommands`, `Mac2Commands`) |
| `ErrorCodesMobile`                                                                                | `AppiumErrorCodes`                                                                           |
| `AutomationName`                                                                                  | removed. Use the `AUTOMATION_NAME` constant of the driver options (`UiAutomator2Options`, `EspressoOptions`, `XCUITestOptions`, `Mac2Options`, `WincoreOptions`, `ChromiumOptions`, `GeckoOptions`, `SafariOptions`, `FlutterDriverOptions`). `YOUI_ENGINE` and the deprecated `WINDOWS` name are dropped |
| `MobilePlatform` (`ANDROID`, `IOS`, `MAC`, `WINDOWS`, `FIREFOX_OS`, `TVOS`)                      | removed without a replacement. The options classes of the drivers set `platformName` themselves; otherwise use a string or `org.openqa.selenium.Platform` |
| `MobileBrowserType`                                                                               | removed. `UiAutomator2Options.BROWSER_CHROME`/`BROWSER_CHROMIUM`/`BROWSER_DEFAULT`, `XCUITestOptions.BROWSER_SAFARI` |
| `internal.CapabilityHelpers`                                                                      | `remote.options.CapabilityReader`: `new CapabilityReader(this).getBoolean(NAME)` and friends, they return `Optional`s |
| `Setting`, `HasSettings`                                                                          | `settings.Setting`, `settings.HasSettings`                                                   |
| `remote.SupportsContextSwitching`, `HasBrowserCheck`, `NoSuchContextException`                    | `contexts.*`                                                                                 |
| `LogsEvents`                                                                                      | `serverevents.LogsEvents`                                                                    |

## The Removed APIs

| v11                                                                                                                                | v12                                                                                            |
|------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------|
| `io.appium.java_client.ws.*`, `LogBroadcastEndpoints`, `ListensToLogcatMessages`, `ListensToSyslogMessages` (`startLogcatBroadcast`, `startSyslogBroadcast`, `getLogcatClient`, ...) | Removed, they were deprecated for removal. Enable BiDi and subscribe to `log.entryAdded`, see [Selenium interoperability](selenium-bridge.md#migrating-from-the-logs-broadcast) |
| `WincoreDriver#startRecordingScreen`, `stopRecordingScreen`, `WincoreStart/StopScreenRecordingOptions`                              | Removed, the driver has no such route. Use `executeScript("windows: startRecordingScreen", ...)` and `windows: stopRecordingScreen` |
| `SupportsSkipLogCaptureOption` on the Android options, `SupportsClearSystemFilesOption` on the Android options                    | Removed, the Android drivers ignore them (`skipLogcatCapture` is the Android one)             |
| `EspressoOptions` MJPEG options                                                                                                    | Removed, the Espresso driver has no such capabilities                                          |
| `SupportsAppInstallStrategyOption`, `SupportsUseSimpleBuildTestOption`, `SupportsSimpleIsVisibleCheckOption`, `SupportsWaitForQuiescenceOption` (use `waitForIdleTimeout`), `SupportsIncludeDeviceCapsToSessionInfoOption`, `SupportsWebkitResponseTimeoutOption` (use `webviewConnectTimeout`), `SupportsLaunchWithIdbOption`, `SupportsCalendarAccessAuthorizedOption` | Removed, the XCUITest driver dropped these capabilities |
| `GET_ALLSESSION` (`GET /sessions`)                                                                                                 | Removed, no supported base driver has it. `GET_SESSION` is deprecated for removal              |
| `PerformsActions`, `HideKeyboardStrategy`, `InvalidNodeJSInstance`                                                                 | Removed, nothing used them                                                                     |
| `internal.Preconditions`, `internal.Strings`                                                                                       | Removed, `internal` is not public API                                                          |
| The page-factory plumbing: `pagefactory.bys..*`, `interceptors..*`, `locator..*`, `utils..*`, `AppiumElementLocatorFactory`, `DefaultElementByBuilder`, `WidgetByBuilder`, the element and widget interceptors, `SearchingWidgetRoot` | Moved to `io.appium.java_client.internal.pagefactory`, which is not public API. Use `AppiumFieldDecorator`, `NativeLocators` and `Widget` instead |

The Espresso driver does not implement `HasAndroidSettings`, `HasBattery`, `CanReplaceElementValue` and `HasNotifications`,
as the Espresso driver does not have these features.

## Behavior Changes

- The drivers register their own commands (routes) on every instance. A driver that you create from your own
  `AppiumCommandExecutor` gets them added with the `KEEP_EXISTING` policy.
- `addCommands(Map<String, AppiumCommandInfo>[, CommandClashPolicy])` is new on `AppiumDriver` and `AppiumCommandExecutor`.
  It is the way plugin clients register routes. `AppiumCommandInfo` has `equals`, `hashCode` and `toString`.
- `AppiumDriver#getAppiumClientConfig()` and `getHttpClientFactory()` are public, `new StorageClient(driver)` uses them.
- A `PageFactory` field that uses a driver annotation on a generic `AppiumDriver` is not resolved, and logs a warning.
- The jars have a fixed Java module name (`Automatic-Module-Name`): `io.appium.java_client` for `java-client` and
  `io.appium.java_client.selenium` for `java-client-selenium-bridge` (a driver module: `io.appium.java_client.drivers.<driver>`).
  In version 11 it came from the file name (`java.client`), so `requires java.client;` in a `module-info.java` must change.

## What the Recipe Does Not Do

- It does not split a helper that is typed against a per-driver capability type for several drivers.
- It does not rewrite `driver.getImagesSimilarity(...)` and `driver.executeDriverScript(...)` to the plugin classes, the
  calls are marked.
- It does not change `EnumMap<Setting, Object>`, `AppiumByBuilder` subclasses, custom drivers (add `HasNativeLocators`)
  and the usages of the removed constants of `MobileCommand`.
- It does not move the nested locator classes (`AppiumBy.ByAndroidClassChain`, `ByIosClassChain`, `ByFlutterKey`, ...): they are
  nested in `UiAutomator2Locators`, `EspressoLocators`, `XCUITestLocators` and `FlutterBy` now. `AppiumBy.FlutterBy`,
  `AppiumBy.FlutterByHierarchy` and `AppiumBy.ByImage` (now `ImagesBy`) are moved.
- It marks, but does not rewrite, `@HowToUseLocators` and `@OverrideWidget` (the per-driver attributes are gone), the removed
  `GeneralServerFlag` constants and the removed XCUITest mixins.
- It does not change calls of the platform drivers on `FlutterAndroidDriver` and `FlutterIOSDriver` (`installApp`,
  `pressKey`, ...): `FlutterIntegrationDriver` has none of them, use `driver.makeNativeDriver(UiAutomator2Driver.class)` (or `XCUITestDriver.class`) or `executeScript("mobile: ...")` instead. It also does
  not add the `platformName` that the old classes defaulted: `FlutterDriverOptions` needs the platform from the merged
  `UiAutomator2Options`, `XCUITestOptions` or `Mac2Options`, or from `setPlatformName`.
- It does not change the dependencies in your build files.
