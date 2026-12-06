# Transitive Dependencies

The client is two artifacts: `io.appium:java-client` with every driver and plugin client inside, and the optional
`io.appium:java-client-selenium-bridge`. Each declares the libraries it needs, and your build resolves them. This
page tells what comes in, and how to control the versions.

## What an Artifact Brings

| Artifact | Brings (compile scope) | Brings (runtime scope) |
|---|---|---|
| `io.appium:java-client` | `org.seleniumhq.selenium:selenium-api` | `gson`, `byte-buddy`, `slf4j-api`, `jspecify` |
| `io.appium:java-client-selenium-bridge` | `io.appium:java-client`, `org.seleniumhq.selenium:selenium-remote-driver` | `slf4j-api`, `jspecify` |

The compile scope is what you can use in your code without declaring it. `selenium-api` comes with the client, so
`WebDriver`, `By`, `WebElement` and the Selenium actions are available.

!!! note
    The client depends on `selenium-api` only. The other Selenium artifacts are not dependencies of it:
    `selenium-support` (`WebDriverWait`, `ExpectedConditions`, `Select`, `EventFiringDecorator`),
    `selenium-remote-driver` (`RemoteWebDriver`), `selenium-http`, `selenium-json` and `selenium-os`.
    If your code uses their classes, declare them in your build. The Selenium bridge brings `selenium-remote-driver`
    and what it needs.

`slf4j-api` is the only logging dependency. Add the binding of your choice (Logback, `slf4j-simple`, ...) to your
build, the client does not bring one.

## Selenium Versions

The client declares `selenium-api` with the range from 4.50.0 to the next major version. The Selenium bridge declares
`selenium-remote-driver` the same way. The build tools handle a range differently.

=== "Gradle"

    Gradle reads the [module metadata](https://docs.gradle.org/current/userguide/publishing_gradle_module_metadata.html)
    that is published with every release. The range is strict and the
    [preferred](https://docs.gradle.org/current/userguide/rich_versions.html#rich-version-constraints) version is the
    lowest one, 4.50.0. A plain build gets that version. To use a newer one, declare it. It has to be inside the range:

    ```gradle
    dependencies {
        implementation 'io.appium:java-client:{{ client_version }}'
        implementation 'org.seleniumhq.selenium:selenium-api:A.B.C'
        implementation 'org.seleniumhq.selenium:selenium-support:A.B.C'
    }
    ```

    A version below the range makes the resolution fail, as the client is compiled against the API of 4.50.0
    and may not work with an older one.

=== "Maven"

    Maven resolves the [range](https://cwiki.apache.org/confluence/display/MAVENOLD/Dependency+Mediation+and+Conflict+Resolution#DependencyMediationandConflictResolution-DependencyVersionRanges)
    to the newest Selenium 4.x release that exists when it resolves the dependencies. A new Selenium release is
    picked up at the next build without any change of yours. Pin the version in `dependencyManagement`:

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

!!! tip
    The [compatibility table](compatibility.md) lists the Selenium versions that each client version was verified with.
    Selenium does not follow [Semantic Versioning](https://semver.org/), so a newer release may break the client even
    in a patch version. Pin the version that you tested.

## Exclude a Dependency

To take `selenium-api` from somewhere else entirely (a snapshot of your own, for example), exclude it from the client
and declare it yourself:

=== "Gradle"

    ```gradle
    implementation('io.appium:java-client:{{ client_version }}') {
        exclude group: 'org.seleniumhq.selenium', module: 'selenium-api'
    }
    implementation 'org.seleniumhq.selenium:selenium-api:A.B.C'
    ```

=== "Maven"

    ```xml
    <dependency>
        <groupId>io.appium</groupId>
        <artifactId>java-client</artifactId>
        <version>{{ client_version }}</version>
        <exclusions>
            <exclusion>
                <groupId>org.seleniumhq.selenium</groupId>
                <artifactId>selenium-api</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
    <dependency>
        <groupId>org.seleniumhq.selenium</groupId>
        <artifactId>selenium-api</artifactId>
        <version>A.B.C</version>
    </dependency>
    ```

Do not exclude the runtime dependencies of the client (`gson`, `byte-buddy`, `slf4j-api`): it needs them.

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

- [Selenium Interoperability](selenium-bridge.md)
- [Installation](getting-started/installation.md)
- [v10 to v11 Migration Guide](v10-to-v11-migration-guide.md)
