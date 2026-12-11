# Proposing a Pull Request

Fork the repository, create a branch from `master` and open the pull request against it.
[Development Notes](Note-for-developers.md) tell how to build and test the project.

## Before You Open It

- Run `./gradlew check`. It runs the unit tests, checkstyle and Javadoc.
- Add tests for a new feature or a fix. Add or update the documentation page of what you change
  (`./gradlew docsCheck` validates the docs).
- Keep the pull request focused on one change. It is squash-merged, so its title becomes the commit.
- A change that breaks the public API needs a breaking title (see below) and goes to a new major version.

## The Title

The title of the pull request must follow [Conventional Commits](https://www.conventionalcommits.org/):

```text
<type>(<optional scope>)<!>: <short description in the imperative>
```

The `Conventional Commits` check validates it. After the squash merge the title is the commit on `master`, and the
release takes the version bump and the release notes from it, see [Release Procedure](release.md):

| Type | Release |
|---|---|
| `feat` | Minor version, listed under ENHANCEMENTS |
| `fix`, `perf` | Patch version, listed under BUG FIX |
| `refactor`, `chore`, `revert` | Patch version, listed under REFACTOR, CHORE and REVERT |
| `docs`, `test`, `ci`, `build`, `style` | No release alone; `docs` is listed in the notes |
| Any type with `!`, or a `BREAKING CHANGE:` footer in the description | Major version, listed under BREAKING CHANGE |

A title that starts with `deprecate` is listed under DEPRECATION whatever its type.

Examples:

```text
feat: add the setting X to the Mac2 driver
fix: do not fail closing a websocket that the server has just closed
refactor!: remove the deprecated touch actions
docs: describe the page factory locators
```

Write what the user gets, not what you did in the code.

## The Description

[PULL_REQUEST_TEMPLATE.md](https://github.com/appium/java-client/blob/master/PULL_REQUEST_TEMPLATE.md) is filled in when
you open the pull request. It asks for:

- The changes in a few lines.
- The type of the change (a bugfix, a feature, a breaking change, no production code).
- Details: the reason, how it works, a code sample for a new feature. Put the sample in the description or in a
  [gist](https://gist.github.com).
- The issue it closes (`Fixes #123`).

## After You Open It

CI runs the build on several JDKs and the end-to-end jobs for Android, iOS and Flutter, see
[End-to-End Tests in CI](Note-for-developers.md#end-to-end-tests-in-ci). A reviewer from
[CODEOWNERS](https://github.com/appium/java-client/blob/master/.github/CODEOWNERS) looks at the pull request; push the
fixes to the same branch.
