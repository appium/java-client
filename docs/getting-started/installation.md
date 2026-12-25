# Installation

The client is a set of artifacts in the `io.appium` group on [Maven Central](https://central.sonatype.com/namespace/io.appium):
a core, one artifact per Appium driver and one per Appium server plugin. You add the artifacts of the drivers
you automate, and the BOM keeps their versions together.

!!! note "Requirements"
    Java 11 or newer, and `selenium-api` 4.50.0 or newer (the client brings it in). Your test framework (JUnit, TestNG, ...)
    is your own choice, the client has no opinion about it.

## BOM { #bom }

Every module has its own version and its own releases. The `io.appium:bom` platform lists the latest released version of
all of them, so you write one version and none for the modules. The first beta of the version 12 line is `12.0.0-beta.1`.

=== "Gradle"

    ```groovy
    dependencies {
        testImplementation platform('io.appium:bom:{{ bom_version }}')

        testImplementation 'io.appium:uiautomator2-driver'
        testImplementation 'io.appium:xcuitest-driver'
    }
    ```

=== "Gradle (Kotlin)"

    ```kotlin
    dependencies {
        testImplementation(platform("io.appium:bom:{{ bom_version }}"))

        testImplementation("io.appium:uiautomator2-driver")
        testImplementation("io.appium:xcuitest-driver")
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
        <dependency>
            <groupId>io.appium</groupId>
            <artifactId>xcuitest-driver</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    ```

A driver artifact brings the core (`io.appium:java-client`) with it, so you only add the core yourself when you use no
driver module, for example with the generic `AppiumDriver`.

## Artifacts

| Artifact | What it is |
|---|---|
| `io.appium:java-client` | The core: `AppiumDriver`, `AppiumBy`, the options and settings basics, the page factory engine, the local server service |
| `io.appium:uiautomator2-driver` | [UiAutomator2](../drivers/uiautomator2.md): native Android apps, WebViews, mobile browsers |
| `io.appium:espresso-driver` | [Espresso](../drivers/espresso.md): native Android apps through the Espresso instrumentation |
| `io.appium:xcuitest-driver` | [XCUITest](../drivers/xcuitest.md): iOS and tvOS |
| `io.appium:mac2-driver` | [Mac2](../drivers/mac2.md): macOS applications |
| `io.appium:wincore-driver` | [Wincore](../drivers/wincore.md): Windows applications |
| `io.appium:linux-driver` | [Linux](../drivers/linux.md): Linux desktop applications |
| `io.appium:safari-driver` | [Safari](../drivers/safari.md): desktop and iOS Safari |
| `io.appium:gecko-driver` | [Gecko](../drivers/gecko.md): Firefox and other Gecko browsers |
| `io.appium:chromium-driver` | [Chromium](../drivers/chromium.md): Chrome and Edge |
| `io.appium:flutter-integration-driver` | [Flutter Integration](../drivers/flutter-integration.md): Flutter apps (brings the UiAutomator2 and XCUITest drivers) |
| `io.appium:storage-plugin`, `images-plugin`, `execute-driver-plugin`, `flutter-plugin`, `detox-xcuitest-plugin` | Clients of the [Appium server plugins](../plugins/storage.md) |
| `io.appium:java-client-selenium-bridge` | The [Selenium bridge](../selenium-bridge.md) for code that needs `RemoteWebDriver` |
| `io.appium:bom` | The platform with the versions of all the above |

The artifacts of the drivers and the plugins name the range of the core they work with, and the BOM names the latest
release of every module, so a mix from the BOM resolves.

## Without the BOM

Name the versions yourself (`X.Y.Z` below). The version of a driver is its own, look it up on Maven Central or in the
[GitHub releases](https://github.com/appium/java-client/releases) (a driver release is tagged `<driver>-v<version>`).

=== "Gradle"

    ```groovy
    dependencies {
        testImplementation 'io.appium:uiautomator2-driver:X.Y.Z'
    }
    ```

=== "Maven"

    ```xml
    <dependency>
        <groupId>io.appium</groupId>
        <artifactId>uiautomator2-driver</artifactId>
        <version>X.Y.Z</version>
        <scope>test</scope>
    </dependency>
    ```

To use a newer core than the one the driver was released with, add `io.appium:java-client` with the version you want,
as long as it is in the range that the driver declares.

## Selenium

The client depends on `selenium-api` only, with an open range, so your build picks the newest 4.x. To pin it, or to
use classes of other Selenium libraries (`WebDriverWait`, `ExpectedConditions`, `RemoteWebDriver`), see
[Transitive dependencies](../transitive-dependencies-management.md).

## Betas and Unreleased Code

A beta of the new major is a regular release on Maven Central, the version of the BOM ends with `-beta.N`.

The code that is not released yet can be used through [JitPack](https://jitpack.io/#appium/java-client): add the
repository `https://jitpack.io` and use the group `com.github.appium` and the commit or the branch name as the version.
JitPack builds the core (`com.github.appium:java-client`) from the sources. A driver or a plugin from JitPack still
depends on a released range of the core from Maven Central.

## What Next

[Start your first session](first-session.md).
