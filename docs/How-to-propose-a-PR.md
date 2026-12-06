# Proposing a pull request

Fork the repository, create a branch from `master` (or from `beta` for a change of the next major version) and open the
pull request against it. [Development notes](Note-for-developers.md) tell how to build and test the project.

## Before you open it

- Run `./gradlew check`. It runs the unit tests, checkstyle, Javadoc and the architecture guardrails.
- Add tests for a new feature or a fix. Add or update the documentation page of the module you change
  (`./gradlew docsCheck` validates it).
- Keep the pull request focused on one change. It is squash-merged, so its title becomes the commit.
- A change of the public API of a module that was released needs a breaking title (see below), otherwise the
  `API compatibility` job fails.
- Do not call classes from `internal` packages or types marked `@Internal` from a driver or plugin: the
  [architecture guardrails](Note-for-developers.md#modules) fail the build.

## The title

The title of the pull request must follow [Conventional Commits](https://www.conventionalcommits.org/):

```text
<type>(<optional scope>)<!>: <short description in the imperative>
```

The `Conventional Commits` check validates it. After the squash merge the title is the commit on `master` or `beta`, and
the release takes the version bump and the release notes from it, see [Release procedure](release.md):

| Type | Release |
|---|---|
| `feat` | Minor version, listed under ENHANCEMENTS |
| `fix`, `perf` | Patch version, listed under BUG FIX |
| `refactor`, `chore`, `revert` | Patch version, listed under REFACTOR, CHORE and REVERT |
| `docs`, `test`, `ci`, `build`, `style` | No release alone; `docs` is listed in the notes |
| Any type with `!`, or a `BREAKING CHANGE:` footer in the description | Major version, listed under BREAKING CHANGE |

Examples:

```text
feat: add the setting X to the UiAutomator2 driver
fix: do not fail closing a websocket that the server has just closed
refactor!: move the Safari driver into its own module
docs: describe the Page Factory locators
```

Each driver and plugin is released on its own, from the commits that change its folder, so a change of
`drivers/xcuitest` is a change of `xcuitest-driver` only. Write what the user gets, not what you did in the code.

## The description

[PULL_REQUEST_TEMPLATE.md](https://github.com/appium/java-client/blob/master/PULL_REQUEST_TEMPLATE.md) is filled in when
you open the pull request. It asks for:

- The changes in a few lines and the modules they touch.
- The type of the change (a bugfix, a feature, a breaking change, no production code).
- Details: the reason, how it works, a code sample for a new feature. Put the sample in the description or in a
  [gist](https://gist.github.com).
- The issue it closes (`Fixes #123`).

## After you open it

CI runs the build on several JDKs, the API compatibility check and the end-to-end jobs that your files can affect, see
[End-to-end tests in CI](Note-for-developers.md#end-to-end-tests-in-ci). A reviewer from
[CODEOWNERS](https://github.com/appium/java-client/blob/master/.github/CODEOWNERS) looks at the pull request; push the
fixes to the same branch.
