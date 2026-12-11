# Installation

The client is one artifact, `io.appium:java-client`, on [Maven Central](https://central.sonatype.com/artifact/io.appium/java-client).
It has every driver class (`AndroidDriver`, `IOSDriver`, ...) and the clients of the Appium server plugins inside, so
there is nothing else to pick. An optional second artifact, `io.appium:java-client-selenium-bridge`, adapts a session
for the code that needs Selenium's `RemoteWebDriver`.

!!! note "Requirements"
    Java 11 or newer, and `selenium-api` 4.50.0 or newer (the client brings it in). Your test framework (JUnit, TestNG, ...)
    is your own choice, the client has no opinion about it.

## Add the Client

The latest release is `{{ client_version }}`.

=== "Gradle"

    ```groovy
    dependencies {
        testImplementation 'io.appium:java-client:{{ client_version }}'
    }
    ```

=== "Gradle (Kotlin)"

    ```kotlin
    dependencies {
        testImplementation("io.appium:java-client:{{ client_version }}")
    }
    ```

=== "Maven"

    ```xml
    <dependency>
        <groupId>io.appium</groupId>
        <artifactId>java-client</artifactId>
        <version>{{ client_version }}</version>
        <scope>test</scope>
    </dependency>
    ```

## Artifacts

| Artifact | What it is |
|---|---|
| `io.appium:java-client` | The client: `AppiumDriver`, the drivers of all the platforms with their options, `AppiumBy`, the page factory, the plugin clients, the local server service |
| `io.appium:java-client-selenium-bridge` | The optional [Selenium bridge](../selenium-bridge.md) for code that needs `RemoteWebDriver`. Use the same version as the client |

There is no BOM and no artifact per driver. Which Appium driver a session talks to is decided by the options you pass
(the `automationName`), the Java classes of all of them are already on the classpath.

## Selenium

The client depends on `selenium-api` only, with an open range, so your build picks the newest 4.x. To pin it, or to
use classes of other Selenium libraries (`WebDriverWait`, `ExpectedConditions`, `RemoteWebDriver`), see
[Transitive dependencies](../transitive-dependencies-management.md). The versions that fit each release are in the
[compatibility matrix](../compatibility.md).

## Unreleased Code

The code that is not released yet can be used through [JitPack](https://jitpack.io/#appium/java-client): add the
repository `https://jitpack.io`, use the group `com.github.appium` (instead of `io.appium`) and the ID of a commit
of the `master` branch as the version.

=== "Gradle"

    ```groovy
    allprojects {
        repositories {
            // ...
            maven { url 'https://jitpack.io' }
        }
    }

    dependencies {
        testImplementation 'com.github.appium:java-client:<latest commit ID from master>'
    }
    ```

=== "Gradle (Kotlin)"

    ```kotlin
    repositories {
        // ...
        maven { url = uri("https://jitpack.io") }
    }

    dependencies {
        testImplementation("com.github.appium:java-client:<latest commit ID from master>")
    }
    ```

=== "Maven"

    ```xml
    <repositories>
        <repository>
            <id>jitpack.io</id>
            <url>https://jitpack.io</url>
        </repository>
    </repositories>

    <dependencies>
        <dependency>
            <groupId>com.github.appium</groupId>
            <artifactId>java-client</artifactId>
            <version>latest commit ID from master</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
    ```

## Version 12

Version 12 is in beta. It splits the client into a core and one artifact per driver, and has its own documentation at
<https://appium.github.io/java-client/beta/>. This documentation is about version 11.

## What Next

[Start your first session](first-session.md).
