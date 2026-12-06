# Transitive Dependencies

The client is a set of artifacts: the core, one artifact per driver and plugin, and the Selenium bridge. Each
artifact declares the artifacts it needs, and your build resolves them. This page tells what comes in, and how to
control the versions.

## The BOM

`io.appium:bom` lists the versions of all the artifacts that were tested together. Add it once, and name the artifacts
without versions:

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:uiautomator2-driver'
        implementation 'io.appium:xcuitest-driver'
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
        </dependency>
        <dependency>
            <groupId>io.appium</groupId>
            <artifactId>xcuitest-driver</artifactId>
        </dependency>
    </dependencies>
    ```

The BOM manages `java-client` (the core), the drivers (`<x>-driver`), the plugins (`<x>-plugin`) and
`java-client-selenium-bridge`. It does not manage Selenium or any other third-party library, see
[Selenium versions](#selenium-versions).

Every artifact has its own version and its own release, so the BOM is the way to get a set that is known to work
together. The core, the drivers and the plugins do not need to be upgraded in lockstep, but a driver
declares the range of the core that it works with.

## What an Artifact Brings

You do not need to declare the core: every driver and plugin brings `io.appium:java-client`.

| Artifact | Brings (compile scope) | Brings (runtime scope) |
|---|---|---|
| `io.appium:java-client` | `org.seleniumhq.selenium:selenium-api` | `gson`, `byte-buddy`, `slf4j-api`, `jspecify` |
| Drivers and plugins | `io.appium:java-client` | `jspecify`; `gson` for `xcuitest-driver`, `flutter-integration-driver` and `storage-plugin` |
| `io.appium:flutter-integration-driver` | also `io.appium:uiautomator2-driver` and `io.appium:xcuitest-driver` | |
| `io.appium:java-client-selenium-bridge` | `io.appium:java-client`, `org.seleniumhq.selenium:selenium-remote-driver` | `slf4j-api`, `jspecify` |

The compile scope is what you can use in your code without declaring it. `selenium-api` comes with the core, so
`WebDriver`, `By`, `WebElement` and the Selenium actions are available.

!!! note
    The client depends on `selenium-api` only. The other Selenium artifacts are not dependencies of the core:
    `selenium-support` (`WebDriverWait`, `ExpectedConditions`, `Select`, `EventFiringDecorator`),
    `selenium-remote-driver` (`RemoteWebDriver`), `selenium-http`, `selenium-json` and `selenium-os`.
    If your code uses their classes, declare them in your build. The Selenium bridge brings `selenium-remote-driver`
    and what it needs.

`slf4j-api` is the only logging dependency. Add the binding of your choice (Logback, `slf4j-simple`, ...) to your
build, the client does not bring one.

## Versions of the Appium Artifacts

A driver or a plugin declares the core as a range, from the core version it was released with up to the next major
version. In Gradle the range is strict and the lowest version is the preferred one. The BOM pins the version, so
the range never matters if you use it.

Without the BOM, name the versions yourself. In Maven a range resolves to the newest version in it, which is why
the BOM is the recommended way there. To use a newer core than the one in the BOM, declare it in your build inside
the range of the drivers:

```gradle
implementation 'io.appium:java-client:X.Y.Z'
```

A version outside the range fails the resolution in Gradle.

## Selenium Versions

The core declares `selenium-api` with the range from 4.50.0 (the first beta of v12) to the next major version.
The Selenium bridge declares `selenium-remote-driver` the same way.

=== "Gradle"

    The range is strict and the preferred version is the lowest one, 4.50.0. A plain build gets that version.
    To use a newer one, declare it. It has to be inside the range:

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:uiautomator2-driver'
        implementation 'org.seleniumhq.selenium:selenium-api:A.B.C'
        implementation 'org.seleniumhq.selenium:selenium-support:A.B.C'
    }
    ```

    A version below the range makes the resolution fail, as the client is compiled against the API of 4.50.0
    and may not work with an older one.

=== "Maven"

    Maven resolves the range to the newest Selenium 4.x release that exists when it resolves the dependencies.
    Pin the version in `dependencyManagement`, next to the import of the BOM:

    ```xml
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.seleniumhq.selenium</groupId>
                <artifactId>selenium-api</artifactId>
                <version>A.B.C</version>
            </dependency>
        </dependencies>
    </dependencyManagement>
    ```

    An entry in `dependencyManagement` is applied to the transitive dependencies too.

Use the same version for every `org.seleniumhq.selenium` artifact of your build. `selenium-support` and
`selenium-remote-driver` are compiled against `selenium-api` of the same release.

## Exclude What You Do Not Need

The Flutter Integration driver brings both platform drivers. If you automate Android only, exclude the iOS one:

=== "Gradle"

    ```gradle
    implementation('io.appium:flutter-integration-driver') {
        exclude group: 'io.appium', module: 'xcuitest-driver'
    }
    ```

=== "Maven"

    ```xml
    <dependency>
        <groupId>io.appium</groupId>
        <artifactId>flutter-integration-driver</artifactId>
        <exclusions>
            <exclusion>
                <groupId>io.appium</groupId>
                <artifactId>xcuitest-driver</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
    ```

Then use `FlutterAndroidDriver` only.

To take the Selenium artifact from somewhere else entirely (a snapshot of your own, for example), exclude
`org.seleniumhq.selenium:selenium-api` from the Appium artifact in the same way and declare it yourself.
Do not exclude the runtime dependencies of the core (`gson`, `byte-buddy`, `slf4j-api`): it needs them.

## Check What You Get

=== "Gradle"

    ```bash
    ./gradlew dependencies --configuration runtimeClasspath
    ./gradlew dependencyInsight --dependency selenium-api --configuration runtimeClasspath
    ```

=== "Maven"

    ```bash
    mvn dependency:tree -Dincludes=org.seleniumhq.selenium,io.appium
    ```

## See Also

- [Selenium interoperability](selenium-bridge.md)
- [v11 to v12 migration guide](v11-to-v12-migration-guide.md)
