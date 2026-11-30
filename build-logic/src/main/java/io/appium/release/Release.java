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

        Result(String version, String tag, String notes, boolean applied) {
            this.version = version;
            this.tag = tag;
            this.notes = notes;
            this.applied = applied;
        }
    }

    private final ReleaseConfig config;
    private final GitRepo git;

    Release(ReleaseConfig config) {
        this.config = config;
        this.git = new GitRepo(config.projectDir);
    }

    /**
     * @param preview         compute only, change nothing
     * @param versionOverride explicit version instead of the calculated one (e.g. the first release of a major)
     * @return empty when there is nothing to release
     */
    Optional<Result> run(boolean preview, String versionOverride) {
        Version current = Version.parse(readVersion());
        String lastTag = git.lastReleaseTag(config.tagPrefix)
                .orElseThrow(() -> new IllegalStateException("No '" + config.tagPrefix + "x.y.z' tag found"));
        Version tagged = Version.parse(lastTag.substring(config.tagPrefix.length()));
        if (!current.equals(tagged)) {
            throw new IllegalStateException("The version in " + config.propertiesFile + " is " + current
                    + " but the last tag is " + lastTag + ". Tag the previous release first.");
        }

        if (!preview && !git.isClean()) {
            throw new IllegalStateException("The working tree has uncommitted changes");
        }
        List<ConventionalCommit> commits = git.commitsSince(lastTag, config.paths);
        Version next;
        if (versionOverride != null && !versionOverride.isBlank()) {
            next = Version.parse(versionOverride);
            if (next.compareTo(current) <= 0) {
                throw new IllegalArgumentException("The version " + next + " must be greater than " + current);
            }
        } else {
            Optional<Version.Bump> bump = BumpCalculator.calculate(commits);
            if (bump.isEmpty()) {
                return Optional.empty();
            }
            next = current.bump(bump.get());
        }
        String tag = config.tagPrefix + next;
        if (git.hasTag(tag)) {
            throw new IllegalStateException("The tag " + tag + " already exists");
        }

        ChangelogRenderer renderer = new ChangelogRenderer(config.repoUrl);
        String notes = renderer.renderSections(commits);
        if (!preview) {
            writeVersion(next);
            insertChangelog(renderer.renderEntry(next.toString(), commits));
            git.commit("chore: release " + next, List.of(config.propertiesFile, config.changelogFile));
            git.tag(tag);
        }
        return Optional.of(new Result(next.toString(), tag, notes, !preview));
    }

    private Pattern versionLine() {
        return Pattern.compile("(?m)^(" + Pattern.quote(config.versionProperty) + "\\s*=\\s*)(\\S+)\\s*$");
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
        String text = read(config.changelogFile);
        Matcher first = Pattern.compile("(?m)^_\\d+\\.\\d+\\.\\d+_$").matcher(text);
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
