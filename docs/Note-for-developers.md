# Development Notes

How to set up, build, test and document the Appium Java client. For the release process see
[Release procedure](release.md); for the pull request and issue rules see [Proposing a PR](How-to-propose-a-PR.md) and
[Reporting an issue](How-to-report-an-issue.md).

- [Setup](#setup)
- [Build and test](#build-and-test)
- [Code style](#code-style)
- [Modules](#modules)
- [End-to-end tests in CI](#end-to-end-tests-in-ci)
- [API compatibility](#api-compatibility)
- [Documentation](#documentation)
- [Releases](#releases)

## Setup

The project is a multi-module Gradle build. Open the root folder in an IDE as a Gradle project
([IntelliJ IDEA](https://www.jetbrains.com/idea/) is recommended).

- Use JDK 17 or newer to run the build. CI builds on 17, 21 and 25. The modules compile for Java 11, the minimum that
  the client supports.
- Use the Gradle wrapper (`./gradlew`), there is nothing else to install. The documentation tasks also need
  [uv](https://docs.astral.sh/uv/), see [Documentation](#documentation).

## Build and Test

| Command | What it does |
|---|---|
| `./gradlew build` | Compiles, runs the unit tests, checkstyle, Javadoc (warnings fail it), the architecture guardrails and the BOM check of every module. The `build` jobs of CI run `./gradlew clean build` |
| `./gradlew check` | The same without assembling the jars |
| `./gradlew test` | Unit tests of the core |
| `./gradlew :uiautomator2-driver:test` | Unit tests of one module (`:<x>-driver`, `:<x>-plugin`, `:selenium-bridge`) |
| `./gradlew :architecture-tests:test` | The [architecture guardrails](#modules) only |
| `./gradlew :uiautomator2-driver:checkstyleMain` | Checkstyle of one module (`checkstyleTest` for its tests) |
| `./gradlew apiCompatibility` | The [API compatibility](#api-compatibility) check |
| `./gradlew docsCheck` | The [documentation](#documentation) check |

The reports are in the `build/reports` folder of each module. Pass `-Pselenium.version=<version>` to build against another
Selenium version.

The end-to-end suites (`e2e*`) are not part of `build` or `check`: they need a live Appium server and a device, see
[End-to-end tests on your machine](#end-to-end-tests-on-your-machine).

**A new feature or a bug fix needs tests.** Unit tests go to `src/test` of the module. A test that needs an HTTP
server uses the stub server of the `testkit` module.

### Code Coverage

JaCoCo covers the core: `./gradlew test` writes the report to `build/Reports/jacoco/index.html`. In IntelliJ IDEA you can
also use "Run with Coverage" on a test.

### End-to-End Tests on Your Machine

Each driver and plugin module has an end-to-end suite named after it. A test starts a local Appium server with
`AppiumServiceBuilder`, opens a session and checks the green path. Some suites use the fixed port 4723, so stop other
servers first.

1. Install the Appium server and the driver (or the plugin) of the suite. The test finds the server with `npm root -g`,
   or set `APPIUM_BINARY_PATH` to the `main.js` of Appium:

    ```bash
    npm install --location=global appium
    appium driver install uiautomator2
    ```

2. Prepare what the platform needs, e.g. a running Android emulator or an iOS simulator.
3. Run the task of the suite, for one module:

    ```bash
    ./gradlew :uiautomator2-driver:e2eUiAutomator2Test
    ```

| Task | Appium driver or plugin | Needs |
|---|---|---|
| `e2eUiAutomator2Test` | `uiautomator2` | An Android emulator or device. Without the module prefix the task also runs the BiDi test of `selenium-bridge` |
| `e2eEspressoTest` | `espresso` | An Android emulator or device |
| `e2eXcuitestTest` | `xcuitest` | macOS, Xcode and an iOS simulator. The tests read `IOS_DEVICE_NAME`, `IOS_PLATFORM_VERSION` and `PREBUILT_WDA_PATH` (a prebuilt WebDriverAgent) from the environment. Without the module prefix the task also runs the BiDi test of `selenium-bridge` |
| `e2eFlutterTest` | `uiautomator2` or `xcuitest`, and `flutter-integration` | An emulator or a simulator and an app with the Flutter server: `-Pplatform=android` or `-Pplatform=ios`, `-PflutterApp=<URL or path of the app>` |
| `e2eSafariTest` | `safari` | macOS with Safari and the remote automation enabled (`sudo safaridriver --enable`) |
| `e2eMac2Test` | `mac2` | macOS with Xcode and the Accessibility permission of Xcode Helper |
| `e2eWincoreTest` | `wincore` | Windows |
| `e2eLinuxTest` | `@appium/linux-driver` (`appium driver install --source=npm`) | Linux with GNOME Calculator in a desktop session, headless: `dbus-run-session -- .github/scripts/headless-linux.sh ./gradlew --no-daemon :linux-driver:e2eLinuxTest` |
| `e2eGeckoTest`, `e2eChromiumTest` | `gecko`, `chromium` | The browser on the machine |
| `e2eStorageTest` | plugin `storage` | `appium plugin install storage` |
| `e2eExecuteDriverTest` | driver `chromium`, plugin `execute-driver` | Both installed |

The setup of every CI job, including the versions, is in
[`.github/e2e-matrix.json`](https://github.com/appium/java-client/blob/master/.github/e2e-matrix.json) and the composite
actions in `.github/actions`.

## Code Style

The client follows [Google Java Style](https://google.github.io/styleguide/javaguide.html) with the changes of
[`config/checkstyle/appium-style.xml`](https://github.com/appium/java-client/blob/master/config/checkstyle/appium-style.xml).
Checkstyle runs in `build` and `check` for every source set of every module, and a violation fails the build. The main rules:

- 4 spaces, no tabs, lines up to 120 characters, braces on every block, no star imports.
- Imports in the order: others, `javax.*`, `java.*`, static; sorted alphabetically in each group.
- Javadoc on the public methods that are longer than one line, with a summary sentence.

`config/checkstyle/import-control.xml` keeps the `support` (page factory) and `http` packages of the core independent of
the rest of the client.

Run `./gradlew check` before a pull request. In IntelliJ IDEA you can import the Google style from the
[Google style guide repository](https://github.com/google/styleguide) (Settings > Editor > Code Style) and reformat the code.

## Modules

The repository is a multi-module Gradle build: `java-client` (core) is the root project, drivers and plugins are
modules next to it: `drivers/<x>` is the project `:<x>-driver` (artifact `io.appium:<x>-driver`) and `plugins/<x>` is
`:<x>-plugin`; `settings.gradle` includes every such folder that has a `build.gradle`. All modules apply the `io.appium.java-module` convention plugin from
`build-logic` (Java 11, checkstyle, javadoc with `-Xwerror`, jars, POM, `Automatic-Module-Name`).

The other projects are `selenium-bridge` (artifact `io.appium:java-client-selenium-bridge`), `bom`, and the ones that are
never released: `testkit` (test helpers), `architecture-tests` and `docs-snippets`.

To add a driver or plugin module (see the extraction of `mac2-driver` and `uiautomator2-driver`):

- Create the folder (`drivers/<x>`), add `<module>.version=1.0.0` to `gradle.properties` (this also puts it into the `io.appium:bom`
  platform, which `./gradlew check` verifies) and a `description`, an
  `Automatic-Module-Name` and the dependencies of the module to its `build.gradle`. A module with its own version
  depends on the published range of core (`api` on `io.appium:java-client` comes from the plugin), a build uses the
  sources of core. A module that builds on another one names it with `requiresModule
  '<module>-driver'` in its `build.gradle`: the POM gets its range, and publishing needs its tag.
- Register the release unit in the `release { units }` block of the root `build.gradle`, named like the project (the
  tag prefix is `<project>-v`, `paths` and `changelogFile` point into the folder); `release.yml` and `publish.yml` publish a unit by its name.
- Tests of the module live in the module; `testImplementation project(':testkit')` gives a stub Appium server (`StubAppiumServer`) for
  tests that need HTTP, and `TestUtils` for the end-to-end tests. A module that has end-to-end tests defines its own
  `e2e<Name>Test` suite; add an entry for it to `.github/e2e-matrix.json` (see [End-to-end tests in CI](#end-to-end-tests-in-ci)).
- The tests of core use no driver or plugin module: `io.appium.java_client.teststubs` has two stand-in families of
  page-factory annotations and locators (`StubAlpha*`, `StubBeta*`), and the wire tests use `AppiumDriver`. They name no
  platform, which the architecture guardrails check for the test sources too. What a
  driver adds (routes, options, annotations) is tested in its module.
- Add it to `checked` in `architecture-tests/build.gradle`: the guardrails read the sources and the classes of every
  module, drivers may use the documented API of core only, and no package may be in two modules (they would split
  a package across jars). The guardrails have no list of known violations: they must pass.
- Add its page to `docs/drivers` (`docs/plugins` for a plugin) and to the matching section of the `nav` in `mkdocs.yml`.

## End-to-End Tests in CI

A pull request runs only the end-to-end jobs that its files can affect (the `changes` job of `ci.yml`). The scope of a
suite is every project on its runtime classpath (`./gradlew e2eScopes` prints it to `build/e2e-scopes.json`), so a change
of `drivers/uiautomator2` runs the Android job and the Flutter ones, a change of `drivers/mac2` none. A change of the
core, of the build (`build.gradle`, `gradle`, `build-logic`, ...) or of `ci.yml` or of a composite action in `.github/actions` runs all of them; markdown, `jitpack.yml`, `mkdocs.yml`, `.gitignore` and
the other workflows are ignored. The jobs are listed in `.github/e2e-matrix.json`; an entry says all a job needs, and
`ci.yml` has no step per driver:

| Field | Meaning |
|---|---|
| `platform`, `e2e-tests` | The runner (also `windows-latest`; the steps run in bash) and the name of the job (`e2e - <platform> <e2e-tests>`) |
| `task` | The Gradle task of the suite |
| `setup` | `android` (runs the task on an emulator), `ios` (Xcode, simulator, prebuilt WebDriverAgent), `safari` (enables the remote automation of desktop Safari), `mac2` (Xcode, the Accessibility permission of Xcode Helper), `linux` (desktop packages, runs the task in a headless Wayland session) or `none` (the runner as it is, e.g. for the browser drivers) |
| `driver-name`, `driver-package` | The driver to install in Appium (name in Appium, npm package whose peer range picks the version); none for a plugin that needs no driver |
| `driver-source` | `npm` installs `driver-package` from npm, for a driver that Appium does not know by name |
| `plugins` | The plugins to install in Appium, separated by spaces (`storage`, `execute-driver`) |
| `plugin-source` | `npm` installs the `plugins` from npm, for a plugin that Appium does not know by name |
| `stable` | `true` forces the stable Appium server |
| `extra-driver-package` | A second driver installed from npm (the Flutter driver); the job is skipped if no version supports the stable server |
| `gradle-args` | Extra Gradle arguments, the shell expands the variables of the workflow |

The steps are the composite actions in `.github/actions` (`setup-appium`, `android-emulator`, `ios-simulator`, `mac2-permissions`). The `build` matrix is never
filtered. The e2e jobs do not wait for all of it: `build-passed` succeeds as soon as one build job has, so a build job that fails
for a reason of the infrastructure (a rate limit) does not delay them. The required check of the end-to-end tests is `e2e-gate`: it passes when the jobs that had to run passed,
also when none was needed.

The Gradle build cache is on (`org.gradle.caching`) and the modules build in parallel. The pushes to `master` and `beta` save the
cache in CI and the pull requests restore it, so a pull request recompiles and retests only the modules it changes (and the ones that
depend on them); `e2e*` suites are never cached, they need a live server.

### Other Jobs and Workflows

| Workflow or job | What it does |
|---|---|
| `ci.yml`, `build` | `./gradlew clean build` on JDK 17, 21 and 25 against the stable Selenium, and against the current Selenium snapshot (a failure of a snapshot job does not fail the pull request) |
| `ci.yml`, `api` | `./gradlew apiCompatibility`, see [API compatibility](#api-compatibility) |
| `pr-title.yml` (`Conventional Commits`) | Checks the title of a pull request, see [Proposing a PR](How-to-propose-a-PR.md#the-title) |
| `docs.yml` | `./gradlew docsCheck` for the pull requests that touch the docs; publishes the `dev` and `beta` versions of the site on pushes to `master` and `beta` |
| `release.yml`, `publish.yml` | The release and the publication to Maven Central, see [Release procedure](release.md) |

## API Compatibility

`./gradlew apiCompatibility` (the `API compatibility` job of `ci.yml`) compares the public API of every released module with its
last release: the `japicmp` task of a module compares its jar with the one of the last tag of its unit from Maven Central (a module
that was never released has none), and the report is in `build/reports/japicmp`. Types in `internal` packages and the ones marked
`@Internal` are not API. A change that breaks the binary or the source compatibility is announced by a breaking commit
(a commit type with `!`, e.g. `feat!:` or `refactor!:`, or a `BREAKING CHANGE:` footer) since that release, otherwise the next release would be a minor or a patch that
breaks its users, and the task fails. A pull request is squash-merged, so the `!` belongs in its title: the commit that lands on `master`/`beta` is the one that counts, and the job runs there again. After a prerelease the comparison is only informative: a prerelease line may break between its releases.

## Documentation

The documentation site is built with [Zensical](https://zensical.org) from the `docs` folder and the `mkdocs.yml`
config (Zensical reads the MkDocs format). Versions are published with the Zensical-compatible `mike` fork. Only
[uv](https://docs.astral.sh/uv/) and git are required; uv installs the tools pinned in `docs/requirements.txt` into its
cache (and fetches Python if needed), so there is no virtual environment to manage.

- `./gradlew docsServe` serves the site with live reload at <http://127.0.0.1:8000>.
- `./gradlew docsCheck` builds the site in strict mode, compiles the code samples and checks the links to the API
  reference; broken links, anchors and pages missing from the `nav` fail it. Pull requests that touch the docs run this check.
- Use `-PdocsPython=3.13` (or a path) to pick the Python interpreter, `-PdocsUv=/path/to/uv` if `uv` is not on the PATH.
- Link to sources and other repository files with absolute `https://github.com/appium/java-client/blob/master/...` URLs.

### Writing Pages

- Every code sample longer than three lines is compiled: put it in a class under
  `docs-snippets/src/main/java/io/appium/java_client/docs/` (one `<Topic>Snippets.java` per page), wrap the lines to show
  in section markers (`// --8<-- [start:name]` and `// --8<-- [end:name]`; the markers and the indentation are removed
  in the page) and include it in the page with a `java` fence that contains the single line `--8<-- "<Topic>Snippets.java:name"`.
  `docs-snippets` depends on the core and on every driver and plugin module, so a sample breaks the build when an API changes.
- `./gradlew docsCheck` compiles the samples and fails for a new `java` block of more than three lines that is not an include. The
  pages that still have inline blocks are listed in `gradle/docs-legacy-inline-code.txt`; never add a page to it.
- Use `URI.create("http://127.0.0.1:4723").toURL()` for the server URL (`new URL(String)` is deprecated).
- Never write the version of the BOM in an install sample: use `{{ bom_version }}`. The site build replaces it with the
  version of the latest `bom-v*` tag (`gradle/docs-ext/docs_versions.py`, fed by `gradle/docs.gradle`), so a release
  updates the docs by itself. Versions in statements like "the first beta" are facts and stay literal.
- Show Gradle and Maven side by side with tabs (`=== "Gradle"`); dependencies are written without a version,
  the version comes from the `io.appium:bom` platform.
- Link to other pages with relative `.md` links, to the API reference with relative `api/...` URLs, for example
  ``[`AppiumDriver`](api/io/appium/java_client/AppiumDriver.html)`` (`../api/...` from a folder). `docsCheck` fails
  if such a link points to a page that does not exist.
- Facts (class and method names, options, commands) are taken from the sources of this repository and the docs of the
  server driver, never from memory.

### API Reference

`./gradlew docsApi` generates the merged Javadoc of every module into `docs/api` (not committed); the site build and
`docsServe` run it first, so every docs version contains the Javadoc of its own code. A new published module is
included automatically when its project is named `<x>-driver` or `<x>-plugin`.

### Published Versions

The site has the versions `dev` (pushes to `master`), `beta` (pushes to the `beta` branch, the next major under
development), `<major>.<minor>` for each stable release, and the `latest` alias of the newest stable one. The site root
redirects to `latest`.

## Releases

Maintainers release with the `Release` workflow. The version of every unit and the release notes come from the titles of
the merged pull requests, see [Release procedure](release.md).
