# IDE

The **Intellij Idea** is recommended.

# Settings 

## Importing the project

This is the Gradle project. 

![](https://cloud.githubusercontent.com/assets/4927589/18324097/6141ef7c-7543-11e6-8661-81d631615502.png)

Be sure that:

- The `JAVA_HOME` environmental contains a path to JDK 1.8+

## Coding Standards

Appium java-client strictly follows [Google Java Style](https://google.github.io/styleguide/javaguide.html) as a coding standards. Contributors are requested to follow this by configuring in their IDE's Editor Code style,

* Clone [Google Style Guide](https://github.com/google/styleguide.git) from git

**Intellij IDEA** users can configure this way,
`Files -> Other Settings -> Default Settings ->Editor -> Code Style -> Manage -> Manage -> Import -> eclipse-java-google-style.xml (Downloaded from Google Style Guide)-> Apply`

Reformat your code before raising a Pull Request.


## Code Coverage

`jacoco-maven-plugin` generates the coverage reports, once integration tests are successfully run by `maven-surefire-plugin`

**Intellij IDEA** user's can configure and view this way,
`Analyse -> show coverage Data -> Add -> Select ${basedir}/target/coverage-reports/jacoco-unit.exec (jacoco-unit.exec generated after integration test run) -> Click Show Selected -> Coverage Results displayed in IDE`

# Please do not forget to check the code before the pull-request proposal. 

It is needed to go to the directory where `java_client` is located. You can do it via command line. And then run the following command

`gradle check`. If everything is ok then all checks should be passed. Otherwise you can open reports at `JAVA_CLIENT_DIRECTORY/build/reports`

**The adding of new tests is required when new feature is added or some bug is fixed.**

# Modules

The repository is a multi-module Gradle build: `java-client` (core) is the root project, drivers and plugins are
modules next to it: `drivers/<x>` is the project `:<x>-driver` (artifact `io.appium:<x>-driver`) and `plugins/<x>` is
`:<x>-plugin`; `settings.gradle` includes every such folder that has a `build.gradle`. All modules apply the `io.appium.java-module` convention plugin from
`build-logic` (Java 11, checkstyle, javadoc with `-Xwerror`, jars, POM, `Automatic-Module-Name`).

To add a driver or plugin module (see the extraction of `mac2-driver` and `uiautomator2-driver`):

- Create the folder (`drivers/<x>`), add `<module>.version=1.0.0` to `gradle.properties` (this also puts it into the `io.appium:bom`
  platform, which `./gradlew check` verifies) and a `description`, an
  `Automatic-Module-Name` and the dependencies of the module to its `build.gradle`. A module with its own version
  depends on the published range of core (`api` on `io.appium:java-client` comes from the plugin), a build uses the
  sources of core. A module that builds on another one (Flutter on UiAutomator2) names it with `requiresModule
  'uiautomator2-driver'` in its `build.gradle`: the POM gets its range, and publishing needs its tag.
- Register the release unit in the `release { units }` block of the root `build.gradle`, named like the project (the
  tag prefix is `<project>-v`, `paths` and `changelogFile` point into the folder); `release.yml` and `publish.yml` publish a unit by its name.
- Tests of the module live in the module; `testImplementation project(':testkit')` gives a stub Appium server (`StubAppiumServer`) for
  tests that need HTTP, and `TestUtils` for the end-to-end tests. A module that has end-to-end tests defines its own
  `e2e<Name>Test` suite; add an entry for it to `.github/e2e-matrix.json` (see "End-to-end tests in CI").
- The tests of core use no driver or plugin module: `io.appium.java_client.teststubs` has two stand-in families of
  page-factory annotations and locators (`StubAlpha*`, `StubBeta*`), and the wire tests use `AppiumDriver`. They name no
  platform, which the architecture guardrails check for the test sources too. What a
  driver adds (routes, options, annotations) is tested in its module.
- Add it to `checked` in `architecture-tests/build.gradle`: the guardrails read the sources and the classes of every
  module, drivers may use the documented API of core only, and no package may be in two modules (they would split
  a package across jars). The guardrails have no list of known violations: they must pass.
- Add its page to `docs/drivers` (`docs/plugins` for a plugin) and to the matching section of the `nav` in `mkdocs.yml`.

# End-to-end tests in CI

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
| `setup` | `android` (runs the task on an emulator), `ios` (Xcode, simulator, prebuilt WebDriverAgent), `safari` (enables the remote automation of desktop Safari), `mac2` (Xcode, the Accessibility permission of Xcode Helper) or `none` (the runner as it is, e.g. for the browser drivers) |
| `driver-name`, `driver-package` | The driver to install in Appium (name in Appium, npm package whose peer range picks the version); none for a plugin that needs no driver |
| `plugins` | The plugins to install in Appium, separated by spaces (`storage`, `execute-driver`) |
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

# API compatibility

`./gradlew apiCompatibility` (the `API compatibility` job of `ci.yml`) compares the public API of every released module with its
last release: the `japicmp` task of a module compares its jar with the one of the last tag of its unit from Maven Central (a module
that was never released has none), and the report is in `build/reports/japicmp`. Types in `internal` packages and the ones marked
`@Internal` are not API. A change that breaks the binary or the source compatibility is announced by a breaking commit
(a commit type with `!`, e.g. `feat!:` or `refactor!:`, or a `BREAKING CHANGE:` footer) since that release, otherwise the next release would be a minor or a patch that
breaks its users, and the task fails. A pull request is squash-merged, so the `!` belongs in its title: the commit that lands on `master`/`beta` is the one that counts, and the job runs there again. After a prerelease the comparison is only informative: a prerelease line may break between its releases.

# Documentation

The documentation site is built with [Zensical](https://zensical.org) from the `docs` folder and the `mkdocs.yml`
config (Zensical reads the MkDocs format). Versions are published with the Zensical-compatible `mike` fork. Only
[uv](https://docs.astral.sh/uv/) and git are required; uv installs the tools pinned in `docs/requirements.txt` into its
cache (and fetches Python if needed), so there is no virtual environment to manage.

- `./gradlew docsServe` serves the site with live reload at <http://127.0.0.1:8000>.
- `./gradlew docsCheck` builds the site in strict mode; broken links, anchors and pages missing from the `nav` fail it.
  Pull requests that touch the docs run this check.
- Use `-PdocsPython=3.13` (or a path) to pick the Python interpreter, `-PdocsUv=/path/to/uv` if `uv` is not on the PATH.
- Link to sources and other repository files with absolute `https://github.com/appium/java-client/blob/master/...` URLs.

## Writing pages

- Every code sample longer than three lines is compiled: put it in a class under
  `docs-snippets/src/main/java/io/appium/java_client/docs/` (one `<Topic>Snippets.java` per page), wrap the lines to show
  in section markers (`// --8<-- [start:name]` and `// --8<-- [end:name]`; the markers and the indentation are removed
  in the page) and include it in the page with a `java` fence that contains the single line `--8<-- "<Topic>Snippets.java:name"`.
  `docs-snippets` depends on the core and on every driver and plugin module, so a sample breaks the build when an API changes.
- `./gradlew docsCheck` compiles the samples and fails for a new multi-line `java` block that is not an include. The
  pages that still have inline blocks are listed in `gradle/docs-legacy-inline-code.txt`; never add a page to it.
- Use `URI.create("http://127.0.0.1:4723").toURL()` for the server URL (`new URL(String)` is deprecated).
- Show Gradle and Maven side by side with tabs (`=== "Gradle"`); dependencies are written without a version,
  the version comes from the `io.appium:bom` platform.
- Link to other pages with relative `.md` links, to the API reference with relative `api/...` URLs, for example
  ``[`AppiumDriver`](api/io/appium/java_client/AppiumDriver.html)`` (`../api/...` from a folder). `docsCheck` fails
  if such a link points to a page that does not exist.
- Facts (class and method names, options, commands) are taken from the sources of this repository and the docs of the
  server driver, never from memory.

## API reference

`./gradlew docsApi` generates the merged Javadoc of every module into `docs/api` (not committed); the site build and
`docsServe` run it first, so every docs version contains the Javadoc of its own code. A new published module is
included automatically when its project is named `<x>-driver` or `<x>-plugin`.

Published versions of the site: `dev` (pushes to `master`), `beta` (pushes to the `beta` branch, the next major under
development), `<major>.<minor>` for each stable release, and the `latest` alias of the newest stable one. The site root
redirects to `latest`.
