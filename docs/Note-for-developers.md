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

## Code samples

Multi-line Java examples are compiled, so that an API change breaks the build instead of the docs:

1. Put the example in a class under `docs-snippets/src/main/java/io/appium/java_client/docs/` and wrap the lines
   to show in section markers: `// --8<-- [start:name]` and `// --8<-- [end:name]` (the markers and the indentation
   are removed in the page).
1. Include it in a page: a `java` fence containing the single line `--8<-- "MyClass.java:name"`.
1. `./gradlew docsCheck` compiles the samples and fails for a new multi-line `java` block that is not an include.
   The pages that still have inline blocks are listed in `gradle/docs-legacy-inline-code.txt`; remove a page from
   the list when you rewrite it, and do not add new ones.

## API reference

`./gradlew docsApi` generates the merged Javadoc of the published modules into `docs/api` (not committed); the site
build and `docsServe` run it first, so every docs version contains the Javadoc of its own code. Link to it with a
relative URL, for example ``[`AppiumDriver`](api/io/appium/java_client/AppiumDriver.html)``. `docsCheck` fails if
such a link points to a page that does not exist. A new published module has to be added to `apiModules` in
`gradle/docs.gradle`.
