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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiCompatibilityTest {
    @TempDir
    Path dir;

    private static List<ConventionalCommit> commits(String... subjects) {
        return Stream.of(subjects).map(s -> ConventionalCommit.parse(s, "").orElseThrow()).collect(Collectors.toList());
    }

    @Test
    void readsTheIncompatibleClassesOfAReport() throws IOException {
        Path report = dir.resolve("japicmp.xml");
        Files.writeString(report, "<japicmp><classes>"
                + "<class fullyQualifiedName='a.Kept' binaryCompatible='true' sourceCompatible='true'/>"
                + "<class fullyQualifiedName='a.Removed' binaryCompatible='false' sourceCompatible='false'/>"
                + "<class fullyQualifiedName='a.Renamed' binaryCompatible='true' sourceCompatible='false'/>"
                + "</classes></japicmp>");

        assertEquals(List.of("a.Removed", "a.Renamed"), ApiCompatibility.incompatibleClasses(report.toFile()));
    }

    @Test
    void aBreakingCommitAnnouncesTheChange() {
        assertTrue(ApiCompatibility.undeclared(Version.parse("11.1.0"),
                commits("fix: a (#1)", "refactor!: remove b (#2)")).isEmpty());
    }

    @Test
    void aMinorOrPatchThatBreaksTheApiIsNotAnnounced() {
        assertTrue(ApiCompatibility.undeclared(Version.parse("12.0.0"), commits("feat: add a (#1)"))
                .orElseThrow().contains("12.1.0"));
        assertTrue(ApiCompatibility.undeclared(Version.parse("12.0.0"), commits("fix: a (#1)"))
                .orElseThrow().contains("12.0.1"));
        assertTrue(ApiCompatibility.undeclared(Version.parse("12.0.0"), commits("docs: a (#1)"))
                .orElseThrow().contains("not planned"));
    }

    @Test
    void aPrereleaseLineMayBreakBetweenItsReleases() {
        assertTrue(ApiCompatibility.undeclared(Version.parse("12.0.0-beta.1"), commits("fix: a (#1)")).isEmpty());
    }
}
