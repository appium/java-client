# Appium Java Client Release Procedure

This document describes how the client, its drivers and plugins and the BOM are released to Maven Central.
It is written for the project maintainers.

## Release Steps

The release is one run of the [Release](https://github.com/appium/java-client/blob/master/.github/workflows/release.yml) workflow
(Actions > Release > Run workflow, branch `master` for stable releases or `beta` for the prereleases of the next major, see [Beta releases](#beta-releases)). Only Appium TC members and the java-client reviewers
(see `CODEOWNERS`) can run it; for anyone else the job is skipped. The list is in the workflow file, update it
when the TC or the reviewers change.

1. Run the workflow with `dry_run` enabled (the default). It prints the next version of every unit that has releasable
   commits and its release notes in the job summary and changes nothing (see [Units](#units)). The version of a unit is
   calculated from the [conventional commits](https://www.conventionalcommits.org/) that touch its folder since its last tag
   (`v*` for the client):
   `feat` bumps the minor version, `fix`, `perf`, `revert`, `refactor` and `chore` bump the patch version, `feat!`/`fix!` or a
   `BREAKING CHANGE:` footer (any commit type, in the last paragraph(s) of the body, the value may continue in the following paragraphs, also after a later trailer) bump the major version. `docs` commits are listed in the notes, and dependency
   bumps are listed under `DEPENDENCY CHANGE`, but a release is not created for them (or for `ci`, `test` and
   `build` commits) alone.
1. Run the workflow again with `dry_run` disabled. It then:
   1. updates the version of every released unit in [gradle.properties](https://github.com/appium/java-client/blob/master/gradle.properties)
      (`appiumClient.version` for the client) and adds the notes to its changelog (the
      [Changelog](https://github.com/appium/java-client/blob/master/CHANGELOG.md) for the client),
   1. commits `chore(release): <unit> <version>` for each unit and pushes the commits to the branch of the run together
      with the tags (`v<version>` for the client),
   1. publishes the artifacts to Maven Central,
   1. creates a GitHub release for each tag with the same notes,
   1. publishes the documentation of the released `<major>.<minor>` version of the client to the
      [site](https://appium.github.io/java-client/) as `latest` (the [Docs](https://github.com/appium/java-client/blob/master/.github/workflows/docs.yml) workflow,
      see [Development notes](Note-for-developers.md#documentation)).
1. Open [Maven Central Repository](https://central.sonatype.com/) and log in using the credentials stored in
   1Password (contact the Appium maintainers for access). Under `Publish` > `Deployments` the new deployments
   go through the `publishing` state, which sometimes takes a while but eventually completes.
1. After the release is published, it becomes available in
   [Maven Central](https://repo1.maven.org/maven2/io/appium/)
   within 30 minutes. Once artifacts are in Maven Central, it normally
   takes 1-2 hours before they appear in
   [search results](https://central.sonatype.com/search?q=g:io.appium).

### Options and Notes

- The notes are generated from the PR titles, so they must follow the Conventional Commits format (checked by
  the `Conventional Commits` PR check, see [Proposing a PR](How-to-propose-a-PR.md#the-title)). Edit the generated entry
  in the changelog in a follow-up PR if a manual correction is needed.
- The workflow refuses to run unless the version of a unit in `gradle.properties` equals its highest tag reachable
  from the branch, and the working tree is clean. If it complains, tag the previous release first.
- The release is built and tested (`./gradlew clean build`) before anything is pushed. If the branch moved
  since the run started, the push fails as a whole (commit and tag together); just run the workflow again.
- `revert:` commits (and the default `Revert "..."` messages of `git revert` and GitHub) release a patch and are listed under `REVERT`, but the reverted `feat` or `fix` stays in
  the notes of the earlier release; they are not removed automatically. Commits that are not Conventional
  Commits are ignored.
- `deprecate ...` titles get their own `DEPRECATION` section whatever the commit type, so use that wording.
- To preview locally: `./gradlew release --preview` (the same checks, nothing is changed).
- The first release of a new major needs a breaking commit (`feat!:` or a `BREAKING CHANGE:` footer).
- Release commits (`chore(release): <unit> <version>`) are never counted as changes.

### Beta Releases

The next major is developed on the long-lived `beta` branch. Run the workflow on that branch (with `dry_run` first) to
publish prereleases of every unit that has releasable commits since its last tag:

- The version is `<major>.<minor>.<patch>-beta.<N>`. The first beta of a line takes the base from the commits since the
  last stable tag (a breaking commit gives the next major, e.g. `12.0.0-beta.1`); the next ones only increase `N`, unless
  a bigger bump is needed (a breaking commit after a `11.1.0-beta.N` line starts `12.0.0-beta.1`).
- Prerelease tags are `v12.0.0-beta.1`; the GitHub release is marked as a prerelease and is not the latest release. The
  documentation of the `beta` version is published from the branch on every push (the `beta` version of the site, see
  [Development notes](Note-for-developers.md#documentation)); the `latest` version stays the last stable release.
- Every unit (see `release { units }` in `build.gradle`) is versioned independently; a unit without tags starts at the
  version of its property in `gradle.properties` (`1.0.0-beta.1` for a new driver). The units release in one run: one commit
  per unit, one atomic push of the commits and the tags, then one publication.
- To make the stable release of a prerelease line, run the workflow on `master` (after the `beta` branch is merged into it)
  with `graduate` enabled: it releases the base version (e.g. `12.0.0`) with the notes since the last stable tag. A plain
  stable run is refused while the last tag is a prerelease.
- To preview locally: `./gradlew release --preview --prerelease=beta` (`--unit=<name>` limits it to one unit).

### Units

| Unit | Published artifacts | Tag | Version in `gradle.properties` |
|---|---|---|---|
| `java-client` | `io.appium:java-client`, `io.appium:java-client-selenium-bridge` | `v<version>` | `appiumClient.version` |
| `mac2-driver` | `io.appium:mac2-driver` | `mac2-driver-v<version>` | `mac2-driver.version` |
| `wincore-driver` | `io.appium:wincore-driver` | `wincore-driver-v<version>` | `wincore-driver.version` |
| `linux-driver` | `io.appium:linux-driver` | `linux-driver-v<version>` | `linux-driver.version` |
| `flutter-integration-driver` | `io.appium:flutter-integration-driver` | `flutter-integration-driver-v<version>` | `flutter-integration-driver.version` |
| `storage-plugin` | `io.appium:storage-plugin` | `storage-plugin-v<version>` | `storage-plugin.version` |
| `images-plugin` | `io.appium:images-plugin` | `images-plugin-v<version>` | `images-plugin.version` |
| `execute-driver-plugin` | `io.appium:execute-driver-plugin` | `execute-driver-plugin-v<version>` | `execute-driver-plugin.version` |
| `flutter-plugin` | `io.appium:flutter-plugin` | `flutter-plugin-v<version>` | `flutter-plugin.version` |
| `detox-xcuitest-plugin` | `io.appium:detox-xcuitest-plugin` | `detox-xcuitest-plugin-v<version>` | `detox-xcuitest-plugin.version` |
| `xcuitest-driver` | `io.appium:xcuitest-driver` | `xcuitest-driver-v<version>` | `xcuitest-driver.version` |
| `uiautomator2-driver` | `io.appium:uiautomator2-driver` | `uiautomator2-driver-v<version>` | `uiautomator2-driver.version` |
| `espresso-driver` | `io.appium:espresso-driver` | `espresso-driver-v<version>` | `espresso-driver.version` |
| `safari-driver` | `io.appium:safari-driver` | `safari-driver-v<version>` | `safari-driver.version` |
| `gecko-driver` | `io.appium:gecko-driver` | `gecko-driver-v<version>` | `gecko-driver.version` |
| `chromium-driver` | `io.appium:chromium-driver` | `chromium-driver-v<version>` | `chromium-driver.version` |
| `bom` | `io.appium:bom` | `bom-v<version>` | none, derived from the units of a run (see [BOM](#bom)) |

### BOM

`io.appium:bom` lists the versions of all modules that were tested together (`gradle.properties` at the release commit), so
users import it and declare the modules without versions. It has no commits and no changelog of its own and is released by the
same run as the units, with the tag `bom-v<version>`; the GitHub release lists its modules:

- The first BOM has the version of the core. Every later one bumps the last `bom-v*` tag by the highest change of a unit in the
  run: a major of the core is a major, a major or minor of any other unit (or a unit that is released for the first time) a
  minor, anything else a patch. In the beta line the BOM counts its own prereleases (`12.0.0-beta.1`, `-beta.2`, ...; a bigger
  change than its line, e.g. a core major, starts a new one), and
  graduating releases the base of the last one. The first beta BOM needs the core in the same line (release it in the same run).
- A run without a released unit has no BOM; a run that releases any unit (also a limited one) releases a BOM, so every change of a
  unit is in some BOM. A stable run is refused while the last BOM tag is a prerelease (graduate first).
- After the release build and before anything is pushed, `.github/scripts/check-bom-central.mjs` verifies that every module the BOM
  names is on Maven Central or published by the same run. If not, the run stops with nothing tagged: release the missing unit first.
- A BOM that must be published again goes through the `Publish package` workflow with its tag (`bom-v12.0.0`).

A run publishes only the artifacts of the units it released. A driver depends on the range of `java-client` it was
released with (`[<core minor>, <next major>)`, for a prerelease of the core: from that prerelease), so release the
client first when a driver needs its new API (the same holds for a driver that builds on another one, see `requiresModule`); `--unit=<name>` / the `units` input limits a run.

### If a Run Fails

- Before the push (including a failed build or a rejected push): nothing was published and no tag exists
  remotely, run the workflow again.
- After the push, when the artifacts were not published (the publishing step failed or never started): create the
  GitHub release for the tag of the unit (`v<version>` for the client) by hand (web UI, or `gh release create v<version> --notes-file ...`, the
  notes are in `CHANGELOG.md`). That alone starts the
  [Publish package](https://github.com/appium/java-client/blob/master/.github/workflows/publish.yml) workflow (`release: published`, so saving a draft is not enough, publish it); do not also run it manually and
  do not run the Release workflow again, the version is already tagged.
- If Maven Central already accepted the deployment and only the GitHub release step failed: wait until both
  `https://repo1.maven.org/maven2/io/appium/java-client/<version>/java-client-<version>.pom` and
  `https://repo1.maven.org/maven2/io/appium/java-client-selenium-bridge/<version>/java-client-selenium-bridge-<version>.pom`
  open (up to about 30 minutes), then create the release from the tag by hand as above. Publish package checks
  Maven Central first and skips itself when the version is there. It fails, instead of deploying, if Central
  cannot be queried or shows only one of the two POMs; run it again later. If you create the release before the POMs appear, the run tries to deploy
  the version again. To re-publish a version that is not on Central yet, start Publish package manually with the
  tag, without creating a release.
- If only the `docs` job of the Release run failed, the release itself is complete: use "Re-run failed jobs" on the
  run. Docs of a release are built from its `v<version>` tag. The `dev` version is published from `master` (and `beta`
  from the `beta` branch) on every change of the docs sources, so it needs no release step.

### Manual Release of the Client (Fallback)

1. Update the [Changelog](https://github.com/appium/java-client/blob/master/CHANGELOG.md) for the given version based on previous commits.
1. Bump the `appiumClient.version` number in [gradle.properties](https://github.com/appium/java-client/blob/master/gradle.properties)
   (the `<unit>.version` property for another unit).
1. Create a pull request to approve the changelog and version bump and merge it.
1. Create and push the `v<major>.<minor>.<patch>` tag (`<unit>-v<version>` for another unit).
1. Create a [Release](https://github.com/appium/java-client/releases/new) in GitHub with the changelog in the
   notes and the name of the tag. Creating it by hand triggers the `Publish package` workflow.
