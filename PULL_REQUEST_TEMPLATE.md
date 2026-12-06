<!--
The title of the pull request must follow Conventional Commits, e.g. `feat: add ...`, `fix: ...`, `refactor!: ...`
(`!` or a `BREAKING CHANGE:` footer for a breaking change). It becomes the commit and the release note.
See https://appium.github.io/java-client/ (Contributing > Proposing a PR).
-->

## Change list

Briefly describe the changes and the modules they touch (core, a driver, a plugin, the BOM, the docs).

## Types of changes

_Put an `x` in the boxes that apply_

- [ ] No changes in production code (tests, docs, build, CI).
- [ ] Bugfix (non-breaking change which fixes an issue)
- [ ] New feature (non-breaking change which adds functionality)
- [ ] Breaking change (fix or feature that would cause existing functionality to not work as expected; the title has `!`)

## Checklist

- [ ] The title follows Conventional Commits.
- [ ] `./gradlew check` passes.
- [ ] Tests are added or updated for a new feature or a fix.
- [ ] The documentation page of the module is updated (`./gradlew docsCheck` passes).

## Details

Provide more details if necessary: the reason for the change, how it works, a code sample for a new feature.
Long samples can go to a [gist](https://gist.github.com). Link the issue it closes (`Fixes #123`).
