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
        return new ReleaseConfig(dir, "v", "appiumClient.version", "gradle.properties", "CHANGELOG.md",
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
        assertEquals("chore: release 11.1.0", git("log", "-1", "--format=%s").trim());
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
}
