# Release Procedure

This page describes how the client is released to Maven Central. Its target audience is the project maintainers.

One release publishes two artifacts with the same version: `io.appium:java-client` and
`io.appium:java-client-selenium-bridge`. The version is `appiumClient.version` in
[gradle.properties](https://github.com/appium/java-client/blob/master/gradle.properties).

## Release Steps

The release is one run of the [Release](https://github.com/appium/java-client/blob/master/.github/workflows/release.yml)
workflow (Actions > Release > Run workflow, branch `master`). Only Appium TC members and the java-client reviewers
(see `CODEOWNERS`) can run it; for anyone else the job is skipped. The list is in the workflow file, update it
when the TC or the reviewers change.

1. Run the workflow with `dry_run` enabled (the default). It prints the next version and the release
   notes in the job summary and changes nothing. The version is calculated from the
   [conventional commits](https://www.conventionalcommits.org/) since the last `v*` tag:
   `feat` bumps the minor version, `fix`, `perf`, `revert`, `refactor` and `chore` bump the patch version, `feat!`/`fix!` or a
   `BREAKING CHANGE:` footer (any commit type, in the last paragraph(s) of the body, the value may continue in the following
   paragraphs, also after a later trailer) bump the major version. `docs` commits are listed in the notes, and dependency
   bumps are listed under `DEPENDENCY CHANGE`, but a release is not created for them (or for `ci`, `test` and
   `build` commits) alone.
1. Run the workflow again with `dry_run` disabled. It then:
   1. updates `appiumClient.version` in [gradle.properties](https://github.com/appium/java-client/blob/master/gradle.properties)
      and adds the notes to the [Changelog](https://github.com/appium/java-client/blob/master/CHANGELOG.md),
   1. builds and tests the release commit (`./gradlew clean build`),
   1. commits `chore: release <version>` and pushes it to `master` together with the `v<version>` tag,
   1. publishes both artifacts to Maven Central (`./gradlew publish` and `./gradlew jreleaserDeploy`),
   1. creates the GitHub release with the same notes,
   1. publishes the documentation of the released `<major>.<minor>` version to the
      [site](https://appium.github.io/java-client/) as `latest` (the
      [Docs](https://github.com/appium/java-client/blob/master/.github/workflows/docs.yml) workflow,
      see [Development Notes](Note-for-developers.md#documentation)).
1. Open [Maven Central Repository](https://central.sonatype.com/) and log in using the credentials stored in
   1Password (contact the Appium maintainers for access). Under `Publish` > `Deployments` the new deployment
   goes through the `publishing` state, which sometimes takes a while but eventually completes.
1. After the release is published, it becomes available in
   [Maven Central](https://repo1.maven.org/maven2/io/appium/java-client/)
   within 30 minutes. Once artifacts are in Maven Central, it normally
   takes 1-2 hours before they appear in
   [search results](https://central.sonatype.com/artifact/io.appium/java-client).

### Options and Notes

- The notes are generated from the PR titles, so they must follow the Conventional Commits format (checked by
  the `Conventional Commits` PR check). Edit the generated entry in `CHANGELOG.md` in a follow-up PR if a
  manual correction is needed.
- The notes have the sections BREAKING CHANGE, ENHANCEMENTS, DEPRECATION, BUG FIX, REVERT, REFACTOR, CHORE, DOCUMENTATION
  and DEPENDENCY CHANGE. A title that starts with `deprecate` goes to DEPRECATION whatever the commit type, so use
  that wording.
- The workflow refuses to run unless the version in `gradle.properties` equals the highest `v*` tag reachable
  from `master`, and the working tree is clean. If it complains, tag the previous release first.
- If `master` moved since the run started, the push fails as a whole (commit and tag together); just run the
  workflow again.
- `revert:` commits (and the default `Revert "..."` messages of `git revert` and GitHub) release a patch and are listed
  under `REVERT`, but the reverted `feat` or `fix` stays in the notes of the earlier release; they are not removed
  automatically. Commits that are not Conventional Commits are ignored.
- To preview locally: `./gradlew release --preview` (the same checks, nothing is changed). The notes and the version
  are written to `build/release`.
- The first release of a new major needs a breaking commit (`feat!:` or a `BREAKING CHANGE:` footer).

### If a Run Fails

- Before the push (including a failed build or a rejected push): nothing was published and no tag exists
  remotely, run the workflow again.
- After the push, when the artifacts were not published (the publishing step failed or never started): create the
  GitHub release for the `v<version>` tag by hand (web UI, or `gh release create v<version> --notes-file ...`, the
  notes are in `CHANGELOG.md`). That alone starts the
  [Publish package](https://github.com/appium/java-client/blob/master/.github/workflows/publish.yml) workflow
  (`release: published`, so saving a draft is not enough, publish it); do not also run it manually and
  do not run the Release workflow again, the version is already tagged.
- If Maven Central already accepted the deployment and only the GitHub release step failed: wait until both
  `https://repo1.maven.org/maven2/io/appium/java-client/<version>/java-client-<version>.pom` and
  `https://repo1.maven.org/maven2/io/appium/java-client-selenium-bridge/<version>/java-client-selenium-bridge-<version>.pom`
  open (up to about 30 minutes), then create the release from the tag by hand as above. Publish package checks
  Maven Central first and skips itself when the version is there. It fails, instead of deploying, if Central
  cannot be queried or shows only one of the two POMs; run it again later. If you create the release before the POMs
  appear, the run tries to deploy the version again. To re-publish a version that is not on Central yet, start
  Publish package manually with the tag, without creating a release.
- If only the `docs` job of the Release run failed, the release itself is complete: use "Re-run failed jobs" on the
  run. The docs of a release are built from its `v<version>` tag.

## Documentation Versions

The [site](https://appium.github.io/java-client/) has the version `dev`, which every push to `master` that changes
`docs/**`, `docs-snippets/**`, `mkdocs.yml`, the docs build files or the sources (`src/main/**`,
`selenium-bridge/src/main/**`) publishes, and one version `<major>.<minor>` per release. A patch release updates the
version of its `<major>.<minor>`. The release makes its version the `latest` alias and the default of the site root.
To publish a version by hand, run the Docs workflow with `version` and `alias` (`./gradlew docsDeploy`).

## Manual Release (Fallback)

1. Update the [Changelog](https://github.com/appium/java-client/blob/master/CHANGELOG.md) for the given version based on previous commits.
1. Bump the `appiumClient.version` number in [gradle.properties](https://github.com/appium/java-client/blob/master/gradle.properties).
1. Create a pull request to approve the changelog and version bump and merge it.
1. Create and push the `v<major>.<minor>.<patch>` tag.
1. Create a [Release](https://github.com/appium/java-client/releases/new) in GitHub with the changelog in the
   notes and the name of the tag. Creating it by hand triggers the `Publish package` workflow.

## Snapshots

[JitPack](https://jitpack.io/#appium/java-client) builds any commit on request (`jitpack.yml` runs
`./gradlew clean build publishToMavenLocal -PsigningDisabled=true`), so there is no snapshot release to do.
