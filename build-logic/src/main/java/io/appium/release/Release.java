/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.appium.release;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Computes the next version and notes from the commits and, unless previewing, commits and tags the release. */
final class Release {
    /** The outcome of a release run. */
    static final class Result {
        final String version;
        final String tag;
        final String notes;
        final boolean applied;
        /** The version of the unit before this release, null for its first one. */
        final String previous;

        Result(String version, String tag, String notes, boolean applied, String previous) {
            this.version = version;
            this.tag = tag;
            this.notes = notes;
            this.applied = applied;
            this.previous = previous;
        }
    }

    private final ReleaseConfig config;
    private final GitRepo git;

    Release(ReleaseConfig config) {
        this.config = config;
        this.git = new GitRepo(config.projectDir);
    }

    /** Which kind of version the run produces. */
    enum Channel {
        /** The next stable version from the commits since the last tag. */
        STABLE,
        /** The next {@code -beta.N} prerelease. */
        BETA,
        /** The stable version of the current prerelease line, e.g. {@code 12.0.0} after {@code 12.0.0-beta.7}. */
        GRADUATE
    }

    private static final String BETA = "beta";

    /** Whether the last tag of the unit is a prerelease, i.e. a stable release needs a graduation first. */
    boolean onPrerelease() {
        return git.lastTag(config.tagPrefix)
                .map(t -> Version.parse(t.substring(config.tagPrefix.length())).isPrerelease()).orElse(false);
    }

    Optional<Result> run(boolean preview) {
        return run(preview, Channel.STABLE);
    }

    /**
     * @param preview compute only, change nothing
     * @param channel the kind of version to produce
     * @return empty when there is nothing to release
     */
    Optional<Result> run(boolean preview, Channel channel) {
        Version current = Version.parse(readVersion());
        Optional<String> lastTag = git.lastTag(config.tagPrefix);
        Optional<String> lastStableTag = git.lastReleaseTag(config.tagPrefix);
        Version tagged = lastTag.map(t -> Version.parse(t.substring(config.tagPrefix.length()))).orElse(null);
        // A unit without any tag releases the version of its properties file as the first one
        if (tagged != null && !current.equals(tagged)) {
            throw new IllegalStateException("The version in " + config.propertiesFile + " is " + current
                    + " but the last tag is " + lastTag.get() + ". Tag the previous release first.");
        }
        if (!preview && !git.isClean()) {
            throw new IllegalStateException("The working tree has uncommitted changes");
        }

        Version next;
        List<ConventionalCommit> notes;
        switch (channel) {
            case GRADUATE:
                if (tagged == null || !tagged.isPrerelease()) {
                    return Optional.empty(); // nothing to graduate, e.g. a unit that had no changes in the beta line
                }
                next = tagged.base();
                notes = git.commitsSince(lastStableTag.orElse(null), config.paths);
                break;
            case BETA:
                List<ConventionalCommit> sinceStable = git.commitsSince(lastStableTag.orElse(null), config.paths);
                Optional<Version.Bump> stableBump = BumpCalculator.calculate(sinceStable);
                if (stableBump.isEmpty()) {
                    return Optional.empty();
                }
                Version target = lastStableTag.isPresent()
                        ? Version.parse(lastStableTag.get().substring(config.tagPrefix.length())).bump(stableBump.get())
                        : current.base();
                notes = git.commitsSince(lastTag.orElse(null), config.paths);
                if (tagged != null && tagged.isPrerelease() && BETA.equals(tagged.preId())
                        && tagged.base().compareTo(target) >= 0) {
                    if (BumpCalculator.calculate(notes).isEmpty()) {
                        return Optional.empty();
                    }
                    next = tagged.nextPrerelease();
                } else {
                    next = target.firstPrerelease(BETA);
                }
                break;
            default:
                if (tagged != null && tagged.isPrerelease()) {
                    throw new IllegalStateException("The last tag " + lastTag.get() + " is a prerelease: release the "
                            + "next prerelease (--prerelease=beta) or graduate to the stable version (--graduate)");
                }
                notes = git.commitsSince(lastTag.orElse(null), config.paths);
                Optional<Version.Bump> bump = BumpCalculator.calculate(notes);
                if (bump.isEmpty()) {
                    return Optional.empty();
                }
                next = tagged == null ? current : current.bump(bump.get());
        }
        String tag = config.tagPrefix + next;
        if (git.hasTag(tag)) {
            throw new IllegalStateException("The tag " + tag + " already exists");
        }

        ChangelogRenderer renderer = new ChangelogRenderer(config.repoUrl);
        String text = renderer.renderSections(notes);
        if (!preview) {
            writeVersion(next);
            insertChangelog(renderer.renderEntry(next.toString(), notes));
            git.commit("chore(release): " + config.unit + " " + next, List.of(config.propertiesFile, config.changelogFile));
            git.tag(tag);
        }
        return Optional.of(new Result(next.toString(), tag, text, !preview, tagged == null ? null : tagged.toString()));
    }

    private Pattern versionLine() {
        return Pattern.compile("(?m)^(" + Pattern.quote(config.versionProperty) + "\\s*=\\s*)(\\S+)\\s*$");
    }

    /** The version in the properties file now. */
    String currentVersion() {
        return readVersion();
    }

    private String readVersion() {
        Matcher m = versionLine().matcher(read(config.propertiesFile));
        if (!m.find()) {
            throw new IllegalStateException(config.versionProperty + " is not set in " + config.propertiesFile);
        }
        return m.group(2);
    }

    private void writeVersion(Version version) {
        String text = read(config.propertiesFile);
        Matcher m = versionLine().matcher(text);
        if (!m.find()) {
            throw new IllegalStateException(config.versionProperty + " is not set in " + config.propertiesFile);
        }
        write(config.propertiesFile, text.substring(0, m.start(2)) + version + text.substring(m.end(2)));
    }

    /** Puts the entry above the newest one (the first line like {@code _11.0.0_}). */
    private void insertChangelog(String entry) {
        String text = Files.exists(config.projectDir.resolve(config.changelogFile))
                ? read(config.changelogFile) : "# Changelog\n";
        Matcher first = Pattern.compile("(?m)^_\\d+\\.\\d+\\.\\d+(?:-[A-Za-z]+\\.\\d+)?_$").matcher(text);
        String updated = first.find()
                ? text.substring(0, first.start()) + entry + "\n" + text.substring(first.start())
                : text.stripTrailing() + "\n\n" + entry;
        write(config.changelogFile, updated);
    }

    private String read(String file) {
        try {
            return Files.readString(config.projectDir.resolve(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
    }

    private void write(String file, String content) {
        try {
            Path target = config.projectDir.resolve(file);
            Files.writeString(target, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write " + file, e);
        }
    }
}
