# Development Notes

How to set up, build, test and document the Appium Java client. For the release process see
[Release Procedure](release.md); for the pull request and issue rules see [Proposing a PR](How-to-propose-a-PR.md) and
[Reporting an Issue](How-to-report-an-issue.md).

- [Setup](#setup)
- [Build and Test](#build-and-test)
- [Code Style](#code-style)
- [Project Layout](#project-layout)
- [End-to-End Tests in CI](#end-to-end-tests-in-ci)
- [Documentation](#documentation)
- [Releases](#releases)

## Setup

The project is a Gradle build. Open the root folder in an IDE as a Gradle project
([IntelliJ IDEA](https://www.jetbrains.com/idea/) is recommended).

- Use JDK 17 or newer to run the build. CI builds on 17, 21 and 25. The sources compile for Java 11, the minimum that
  the client supports.
- Use the Gradle wrapper (`./gradlew`), there is nothing else to install. The documentation tasks also need
  [uv](https://docs.astral.sh/uv/), see [Documentation](#documentation).

## Build and Test

| Command | What it does |
|---|---|
| `./gradlew build` | Compiles, runs the unit tests, checkstyle and Javadoc (warnings fail it) of the client and of the Selenium bridge, and the tests of the release plugin. The `build` jobs of CI run `./gradlew clean build` |
| `./gradlew check` | The same without assembling the jars |
| `./gradlew test` | Unit tests of the client |
| `./gradlew :selenium-bridge:test` | Unit tests of the Selenium bridge |
| `./gradlew checkstyleMain` | Checkstyle of the sources of the client (`checkstyleTest` for its tests) |
| `./gradlew docsCheck` | The [documentation](#documentation) check |

The reports are in `build/reports`. Pass `-Pselenium.version=<version>` to build against another Selenium version (the
default is in `gradle.properties`).

The end-to-end suites (`e2e*`) are not part of `build` or `check`: they need a live Appium server and a device, see
[End-to-End Tests on Your Machine](#end-to-end-tests-on-your-machine).

**A new feature or a bug fix needs tests.** Unit tests go to `src/test`. A test that needs an HTTP server can start the
JDK `HttpServer`, see
[`AppiumDriverOverHttpTest`](https://github.com/appium/java-client/blob/master/src/test/java/io/appium/java_client/remote/AppiumDriverOverHttpTest.java).

### Code Coverage

JaCoCo covers the client: `./gradlew test` writes the report to `build/Reports/jacoco/index.html`. In IntelliJ IDEA you
can also use "Run with Coverage" on a test.

### End-to-End Tests on Your Machine

A test starts a local Appium server with `AppiumServiceBuilder` on the port 4723 (stop other servers first), opens a
session and checks the green path.

1. Install the Appium server and the driver of the suite. The test finds the server with `npm root -g`, or set
   `APPIUM_BINARY_PATH` to the `main.js` of Appium:

    ```bash
    npm install --location=global appium
    appium driver install uiautomator2
    ```

2. Prepare what the platform needs, e.g. a running Android emulator or an iOS simulator.
3. Run the task of the suite:

    ```bash
    ./gradlew e2eAndroidTest
    ```

| Task | Appium driver | Needs |
|---|---|---|
| `e2eAndroidTest` | `uiautomator2` | An Android emulator or device. The task also runs the BiDi test of `selenium-bridge`. Some tests are excluded in `build.gradle` because they fail and need a review |
| `e2eIosTest` | `xcuitest` | macOS, Xcode and an iOS simulator. The tests read `IOS_DEVICE_NAME`, `IOS_PLATFORM_VERSION` and `PREBUILT_WDA_PATH` (a prebuilt WebDriverAgent) from the environment. The task also runs the BiDi test of `selenium-bridge` |
| `e2eFlutterTest` | `uiautomator2` or `xcuitest`, and `appium-flutter-integration-driver` | An emulator or a simulator and an app with the Flutter server: `-Pplatform=android` or `-Pplatform=ios`, `-PflutterApp=<URL or path of the app>` |

The setup of the CI jobs, including the versions, is in
[`.github/workflows/ci.yml`](https://github.com/appium/java-client/blob/master/.github/workflows/ci.yml).

## Code Style

The client follows [Google Java Style](https://google.github.io/styleguide/javaguide.html) with the changes of
[`config/checkstyle/appium-style.xml`](https://github.com/appium/java-client/blob/master/config/checkstyle/appium-style.xml).
Checkstyle runs in `build` and `check`, and a violation fails the build. The main rules:

- 4 spaces, no tabs, lines up to 120 characters, braces on every block, no star imports.
- Imports in the order: others, `javax.*`, `java.*`, static; sorted alphabetically in each group.
- Javadoc on the public methods that are longer than one line, with a summary sentence.

`config/checkstyle/import-control.xml` keeps the `support` (page factory and wait engine) and `http` packages independent
of the rest of the client and of the Selenium artifacts other than `selenium-api`.

Run `./gradlew check` before a pull request. In IntelliJ IDEA you can import the Google style from the
[Google style guide repository](https://github.com/google/styleguide) (Settings > Editor > Code Style) and reformat the code.

## Project Layout

The repository is a Gradle build with these projects:

| Project | What it is |
|---|---|
| The root project (`src/main`, `src/test`, `src/e2e*`) | `io.appium:java-client`, the client with every driver and plugin class (`io.appium.java_client.android`, `ios`, `mac`, `windows`, `wincore`, `safari`, `gecko`, `chromium`, `flutter`, `plugins`, ...) |
| `selenium-bridge` | `io.appium:java-client-selenium-bridge`, the optional Selenium interoperability, see [Selenium Interoperability](selenium-bridge.md) |
| `docs-snippets` | The compiled code samples of the documentation. It is never published or run |
| `build-logic` | An included build with the `io.appium.release` plugin that calculates the version and the notes of a release |

Both published artifacts are built from the same version, `appiumClient.version` in `gradle.properties`. The Selenium
version is `selenium.version` there. The client declares `selenium-api` as a range from that version to the next major
one, see [Transitive Dependencies](transitive-dependencies-management.md).

## End-to-End Tests in CI

A pull request runs the `build` jobs (JDK 17, 21 and 25, each against the stable Selenium and against the current
Selenium snapshot; a failure of a snapshot job does not fail the pull request) and then four end-to-end jobs:
`ios`, `flutter-ios`, `android` and `flutter-android`. They install the Appium server and the driver that
`.github/scripts/resolve-appium-versions.mjs` picks (the beta server is used if it is newer than the stable one and the driver supports it; the Flutter jobs
always use the stable server), prepare an emulator or a simulator, and run `./gradlew e2eAndroidTest`, `e2eIosTest` or
`e2eFlutterTest`. Changes of `docs/**` and of the markdown files in the root folder do not run `ci.yml`.

| Workflow | What it does |
|---|---|
| `ci.yml` | The `build` and `e2e` jobs above |
| `pr-title.yml` (`Conventional Commits`) | Checks the title of a pull request, see [Proposing a PR](How-to-propose-a-PR.md#the-title) |
| `docs.yml` | `./gradlew docsCheck` for the pull requests that touch the docs or the sources; publishes the `dev` version of the site on pushes to `master` |
| `release.yml`, `publish.yml` | The release and the publication to Maven Central, see [Release Procedure](release.md) |

## Documentation

The documentation site is built with [Zensical](https://zensical.org) from the `docs` folder and the `mkdocs.yml`
config (Zensical reads the MkDocs format). Versions are published with the Zensical-compatible `mike` fork. Only
[uv](https://docs.astral.sh/uv/) and git are required; uv installs the tools pinned in `docs/requirements.txt` into its
cache (and fetches Python if needed), so there is no virtual environment to manage.

| Task | What it does |
|---|---|
| `./gradlew docsServe` | Serves the site with live reload at <http://127.0.0.1:8000> |
| `./gradlew docsApi` | Generates the merged Javadoc of the client and of the Selenium bridge into `docs/api` (not committed). The site build and `docsServe` run it first, so every docs version has the Javadoc of its own code |
| `./gradlew docsBuild` | Builds the site into `build/docs-site` in strict mode: broken links, anchors and pages missing from the `nav` fail it |
| `./gradlew docsCheck` | `docsBuild`, the check of the links to the API reference, the check of the inline code, and the compilation of the samples. Pull requests that touch the docs run it |
| `./gradlew docsDeploy -PdocsVersion=<version>` | Publishes a version to the `docs-site` branch with `mike` (CI does it; see [Release Procedure](release.md)) |

Use `-PdocsPython=3.13` (or a path) to pick the Python interpreter, `-PdocsUv=/path/to/uv` if `uv` is not on the PATH.

### Writing Pages

- Every code sample longer than three lines is compiled: put it in a class under
  `docs-snippets/src/main/java/io/appium/java_client/docs/` (one `<Topic>Snippets.java` per page), wrap the lines to show
  in section markers (`// --8<-- [start:name]` and `// --8<-- [end:name]`; the markers and the indentation are removed
  in the page) and include it in the page with a `java` fence that contains the single line `--8<-- "<Topic>Snippets.java:name"`.
  `docs-snippets` depends on the client and on the Selenium bridge, so a sample breaks the build when an API changes.
- `./gradlew docsCheck` compiles the samples and fails for a `java` block of more than three lines that is not an
  include. The old migration guides are exempt, they are listed in `gradle/docs-legacy-inline-code.txt`; never add a page to it.
- Never write the version of the client in an install sample: use `{{ client_version }}`. The site build replaces it with
  the version of `gradle.properties` (`gradle/docs-ext/docs_versions.py`, fed by `gradle/docs.gradle`), so a release
  updates the docs by itself. Versions in statements like "since 11.1.0" are facts and stay literal.
- Show Gradle and Maven side by side with tabs (`=== "Gradle"`).
- Link to other pages with relative `.md` links, to the API reference with relative `api/...` URLs, for example
  ``[`AppiumDriver`](api/io/appium/java_client/AppiumDriver.html)`` (`../api/...` from a folder). `docsCheck` fails
  if such a link points to a page that does not exist.
- Link to sources and other repository files with absolute `https://github.com/appium/java-client/blob/master/...` URLs.
- Facts (class and method names, options, commands) are taken from the sources of this repository and the docs of the
  server driver, never from memory.

### Published Versions

The site has the version `dev` (pushes to `master`), `<major>.<minor>` for each release (built from the tag of the
release), and the `latest` alias of the newest release. The site root redirects to `latest`.

## Releases

Maintainers release with the `Release` workflow. The version and the release notes come from the titles of the merged
pull requests, see [Release Procedure](release.md).
