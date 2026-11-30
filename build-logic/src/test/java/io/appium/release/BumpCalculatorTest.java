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

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BumpCalculatorTest {
    private static Optional<Version.Bump> bump(String... subjects) {
        List<ConventionalCommit> commits = Stream.of(subjects)
                .map(s -> ConventionalCommit.parse(s, "").orElseThrow()).collect(Collectors.toList());
        return BumpCalculator.calculate(commits);
    }

    @Test
    void highestBumpWins() {
        assertEquals(Optional.of(Version.Bump.PATCH), bump("fix: a", "docs: b"));
        assertEquals(Optional.of(Version.Bump.PATCH), bump("refactor: a"));
        assertEquals(Optional.of(Version.Bump.PATCH), bump("revert: feat: add b (#4)", "docs: c"));
        assertEquals(Optional.of(Version.Bump.PATCH), bump("docs: a", "chore: b"));
        assertEquals(Optional.of(Version.Bump.MINOR), bump("fix: a", "feat: b"));
        assertEquals(Optional.of(Version.Bump.MAJOR), bump("feat: a", "refactor!: b"));
    }

    @Test
    void nonReleasableCommitsDoNotRelease() {
        assertEquals(Optional.empty(), bump("docs: a", "build(deps): Bump x from 1 to 2", "ci: b", "test: c", "build: d"));
        assertEquals(Optional.empty(), bump());
    }

    @Test
    void versionsBump() {
        assertEquals("12.0.0", Version.parse("11.4.2").bump(Version.Bump.MAJOR).toString());
        assertEquals("11.5.0", Version.parse("11.4.2").bump(Version.Bump.MINOR).toString());
        assertEquals("11.4.3", Version.parse("11.4.2").bump(Version.Bump.PATCH).toString());
    }
}
