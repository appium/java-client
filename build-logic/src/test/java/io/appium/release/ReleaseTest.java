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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReleaseTest {
    @TempDir
    Path dir;

    private ReleaseConfig config(List<String> paths) {
        return new ReleaseConfig(dir, "java-client", "v", "appiumClient.version", "gradle.properties", "CHANGELOG.md",
                "https://github.com/appium/java-client", paths);
    }

    private String git(String... args) throws Exception {
        List<String> cmd = new java.util.ArrayList<>(List.of("git", "-c", "user.name=t", "-c", "user.email=t@t",
                "-c", "commit.gpgsign=false", "-c", "tag.gpgsign=false"));
        cmd.addAll(List.of(args));
        Process p = new ProcessBuilder(cmd).directory(dir.toFile()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, p.waitFor(), out);
        return out;
    }

    private void commit(String message, String file) throws Exception {
        Path target = dir.resolve(file);
        Files.createDirectories(target.getParent());
        Files.writeString(target, Files.exists(target) ? Files.readString(target) + "x" : "x");
        git("add", ".");
        git("commit", "-m", message);
    }

    @BeforeEach
    void init() throws Exception {
        git("init", "-q", "-b", "master");
        // the CI runners have no global git identity, and a local one may sign commits
        git("config", "user.name", "test");
        git("config", "user.email", "test@example.com");
        git("config", "commit.gpgsign", "false");
        git("config", "tag.gpgsign", "false");
        Files.writeString(dir.resolve("gradle.properties"), "org.gradle.daemon=true\n\n# bump\nappiumClient.version=11.0.0\n");
        Files.writeString(dir.resolve("CHANGELOG.md"), "# Changelog\n\nintro\n\n_11.0.0_\n- **[BUG FIX]**\n  - Old [#1](u)\n");
        git("add", ".");
        git("commit", "-m", "chore: release 11.0.0");
        git("tag", "v11.0.0");
    }

    @Test
    void releasesMinorWithChangelogCommitAndTag() throws Exception {
        commit("fix: a (#2)", "src/a.txt");
        commit("feat: add b (#3)", "src/b.txt");

        Release.Result r = new Release(config(List.of())).run(false).orElseThrow();

        assertEquals("11.1.0", r.version);
        assertEquals("v11.1.0", r.tag);
        assertTrue(Files.readString(dir.resolve("gradle.properties")).contains("appiumClient.version=11.1.0\n"));
        assertTrue(Files.readString(dir.resolve("gradle.properties")).contains("org.gradle.daemon=true\n\n# bump\n"));
        String changelog = Files.readString(dir.resolve("CHANGELOG.md"));
        assertTrue(changelog.contains("intro\n\n_11.1.0_\n- **[ENHANCEMENTS]**\n  - Add b"), changelog);
        assertTrue(changelog.indexOf("_11.1.0_") < changelog.indexOf("_11.0.0_"));
        assertEquals("chore(release): java-client 11.1.0", git("log", "-1", "--format=%s").trim());
        assertEquals("v11.1.0", git("tag", "--list", "v11.1.0").trim());
        assertEquals("", git("status", "--porcelain").trim());
    }

    @Test
    void previewChangesNothing() throws Exception {
        commit("fix: a (#2)", "src/a.txt");
        Release.Result r = new Release(config(List.of())).run(true).orElseThrow();
        assertEquals("11.0.1", r.version);
        assertFalse(r.applied);
        assertTrue(Files.readString(dir.resolve("gradle.properties")).contains("11.0.0"));
        assertEquals("", git("tag", "--list", "v11.0.1").trim());
    }

    @Test
    void nothingToReleaseForDocsOnly() throws Exception {
        commit("docs: a (#2)", "docs/a.md");
        assertEquals(Optional.empty(), new Release(config(List.of())).run(false));
    }

    @Test
    void breakingCommitReleasesTheNextMajor() throws Exception {
        commit("feat!: big change (#9)", "src/a.txt");
        assertEquals("v12.0.0", new Release(config(List.of())).run(false).orElseThrow().tag);
    }

    @Test
    void onlyCommitsOfTheUnitPathsCount() throws Exception {
        commit("feat: other module (#2)", "other/a.txt");
        commit("fix: bridge (#3)", "selenium-bridge/a.txt");
        Release.Result r = new Release(config(List.of("selenium-bridge"))).run(true).orElseThrow();
        assertEquals("11.0.1", r.version);
    }

    @Test
    void ignoresHigherTagsThatAreNotReachableFromHead() throws Exception {
        git("checkout", "-q", "-b", "hotfix");
        commit("fix: hotfix (#5)", "src/h.txt");
        git("tag", "v11.5.0");
        git("checkout", "-q", "master");
        commit("fix: a (#2)", "src/a.txt");
        assertEquals("11.0.1", new Release(config(List.of())).run(true).orElseThrow().version);
    }

    @Test
    void refusesToReleaseWithUncommittedChanges() throws Exception {
        commit("fix: a (#2)", "src/a.txt");
        Files.writeString(dir.resolve("stray.txt"), "x");
        git("add", "stray.txt");
        assertThrows(IllegalStateException.class, () -> new Release(config(List.of())).run(false));
        assertEquals("", git("tag", "--list", "v11.0.1").trim());
    }

    @Test
    void failsWhenPreviousVersionIsNotTagged() throws Exception {
        commit("feat: a (#2)", "src/a.txt");
        Files.writeString(dir.resolve("gradle.properties"), "appiumClient.version=11.1.0\n");
        git("commit", "-qam", "chore: bump");
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> new Release(config(List.of())).run(false));
        assertTrue(e.getMessage().contains("Tag the previous release first"), e.getMessage());
    }

    private ReleaseConfig driver(String name, List<String> paths) {
        return new ReleaseConfig(dir, name, name + "-v", name + ".version", "gradle.properties",
                name + "/CHANGELOG.md", "https://github.com/appium/java-client", paths);
    }

    private Release.Result beta(ReleaseConfig config) {
        return new Release(config).run(false, Release.Channel.BETA).orElseThrow();
    }

    @Test
    void firstBetaOfABreakingLineIsTheNextMajor() throws Exception {
        commit("fix: a (#2)", "src/a.txt");
        commit("refactor!: big change (#9)", "src/b.txt");
        Release.Result r = beta(config(List.of()));
        assertEquals("12.0.0-beta.1", r.version);
        assertEquals("v12.0.0-beta.1", r.tag);
        assertTrue(Files.readString(dir.resolve("gradle.properties")).contains("appiumClient.version=12.0.0-beta.1\n"));
        assertTrue(Files.readString(dir.resolve("CHANGELOG.md")).contains("intro\n\n_12.0.0-beta.1_\n"));
    }

    @Test
    void nextBetaCountsUpAndIgnoresCommitsBeforeTheLastBeta() throws Exception {
        commit("feat!: big change (#9)", "src/a.txt");
        beta(config(List.of()));
        commit("fix: later (#10)", "src/b.txt");
        Release.Result second = beta(config(List.of()));
        assertEquals("12.0.0-beta.2", second.version);
        assertTrue(second.notes.contains("Later"), second.notes);
        assertFalse(second.notes.contains("Big change"), second.notes);
        assertTrue(Files.readString(dir.resolve("CHANGELOG.md")).indexOf("_12.0.0-beta.2_")
                < Files.readString(dir.resolve("CHANGELOG.md")).indexOf("_12.0.0-beta.1_"));
    }

    @Test
    void noBetaWithoutReleasableCommitsSinceTheLastBeta() throws Exception {
        commit("feat!: big change (#9)", "src/a.txt");
        beta(config(List.of()));
        commit("docs: a (#10)", "docs/a.md");
        assertEquals(Optional.empty(), new Release(config(List.of())).run(false, Release.Channel.BETA));
    }

    @Test
    void aMajorAfterAMinorBetaLineStartsANewBetaLine() throws Exception {
        commit("feat: minor (#2)", "src/a.txt");
        assertEquals("11.1.0-beta.1", beta(config(List.of())).version);
        commit("feat!: breaking (#3)", "src/b.txt");
        assertEquals("12.0.0-beta.1", beta(config(List.of())).version);
    }

    @Test
    void stableReleaseIsRefusedAfterABeta() throws Exception {
        commit("feat!: big change (#9)", "src/a.txt");
        beta(config(List.of()));
        commit("fix: a (#10)", "src/b.txt");
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> new Release(config(List.of())).run(false));
        assertTrue(e.getMessage().contains("--graduate"), e.getMessage());
    }

    @Test
    void graduateReleasesTheBaseVersionWithTheNotesSinceTheLastStable() throws Exception {
        commit("feat!: big change (#9)", "src/a.txt");
        beta(config(List.of()));
        commit("fix: later (#10)", "src/b.txt");
        beta(config(List.of()));
        Release.Result r = new Release(config(List.of())).run(false, Release.Channel.GRADUATE).orElseThrow();
        assertEquals("12.0.0", r.version);
        assertTrue(r.notes.contains("Big change") && r.notes.contains("Later"), r.notes);
        assertEquals("v12.0.0", git("tag", "--list", "v12.0.0").trim());
    }

    @Test
    void aUnitThatIsNotOnAPrereleaseHasNothingToGraduate() throws Exception {
        commit("feat: a (#2)", "src/a.txt");
        Release release = new Release(config(List.of()));
        assertFalse(release.onPrerelease());
        assertEquals(Optional.empty(), release.run(true, Release.Channel.GRADUATE));
    }

    @Test
    void reportsAUnitOnAPrerelease() throws Exception {
        commit("feat!: a (#2)", "src/a.txt");
        beta(config(List.of()));
        assertTrue(new Release(config(List.of())).onPrerelease());
    }

    @Test
    void aUnitWithoutTagsStartsAtItsPropertyVersion() throws Exception {
        Files.writeString(dir.resolve("gradle.properties"),
                Files.readString(dir.resolve("gradle.properties")) + "mac2-driver.version=1.0.0\n");
        git("commit", "-qam", "chore: add the unit");
        commit("feat(mac2): the driver (#4)", "mac2-driver/a.txt");
        ReleaseConfig unit = driver("mac2-driver", List.of("mac2-driver"));
        assertEquals("1.0.0-beta.1", beta(unit).version);
        assertEquals("mac2-driver-v1.0.0-beta.1", git("tag", "--list", "mac2-driver-v*").trim());
        assertTrue(Files.readString(dir.resolve("mac2-driver/CHANGELOG.md")).contains("_1.0.0-beta.1_"));
        commit("fix(mac2): a (#5)", "mac2-driver/b.txt");
        assertEquals("1.0.0-beta.2", beta(unit).version);
    }

    @Test
    void releaseCommitsOfOtherUnitsAreNotReleasableChanges() throws Exception {
        Files.writeString(dir.resolve("gradle.properties"),
                Files.readString(dir.resolve("gradle.properties")) + "mac2-driver.version=1.0.0\n");
        git("commit", "-qam", "chore: add the unit");
        commit("feat!: breaking (#4)", "mac2-driver/a.txt");
        commit("feat!: core breaking (#5)", "src/a.txt");
        ReleaseConfig core = new ReleaseConfig(dir, "java-client", "v", "appiumClient.version", "gradle.properties",
                "CHANGELOG.md", "https://github.com/appium/java-client", List.of(":(exclude)mac2-driver"));
        beta(driver("mac2-driver", List.of("mac2-driver")));
        // the driver release commit touches gradle.properties, which belongs to the core paths
        assertEquals("12.0.0-beta.1", beta(core).version);
        commit("docs: only docs (#6)", "docs/a.md");
        assertEquals(Optional.empty(), new Release(core).run(false, Release.Channel.BETA));
    }

    @Test
    void excludedPathsDoNotCountForTheUnit() throws Exception {
        commit("feat: driver (#2)", "mac2-driver/a.txt");
        ReleaseConfig core = new ReleaseConfig(dir, "java-client", "v", "appiumClient.version", "gradle.properties",
                "CHANGELOG.md", "https://github.com/appium/java-client", List.of(":(exclude)mac2-driver"));
        assertEquals(Optional.empty(), new Release(core).run(true));
        commit("fix: core (#3)", "src/a.txt");
        assertEquals("11.0.1", new Release(core).run(true).orElseThrow().version);
    }
}
