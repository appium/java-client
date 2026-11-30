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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConventionalCommitTest {
    @Test
    void parsesTypeScopeAndPullRequest() {
        ConventionalCommit c = ConventionalCommit.parse("fix(uiautomator2): handle null (#2512)", "").orElseThrow();
        assertEquals("fix", c.type());
        assertEquals("uiautomator2", c.scope());
        assertEquals("handle null", c.subject());
        assertEquals(2512, c.pullRequest());
        assertFalse(c.breaking());
    }

    @Test
    void bangMarksBreaking() {
        assertTrue(ConventionalCommit.parse("feat!: drop the API (#1)", "").orElseThrow().breaking());
    }

    @Test
    void breakingFootersAreCollected() {
        ConventionalCommit c = ConventionalCommit.parse("feat: x (#1)",
                "Details\n\nBREAKING CHANGE: A is removed\nBREAKING CHANGE: B is renamed").orElseThrow();
        assertTrue(c.breaking());
        assertEquals(java.util.List.of("A is removed", "B is renamed"), c.breakingNotes());
    }

    @Test
    void breakingFootersAreOnlyReadForCodeChangingTypes() {
        assertFalse(ConventionalCommit.parse("docs: quote the convention (#1)",
                "BREAKING CHANGE: example in the docs").orElseThrow().breaking());
        assertEquals(java.util.List.of("next line"), ConventionalCommit.parse("fix: x (#1)",
                "BREAKING CHANGE: next line\nmore").orElseThrow().breakingNotes());
    }

    @Test
    void gitRevertMessagesAreReverts() {
        ConventionalCommit c = ConventionalCommit.parse("Revert \"feat: add b (#4)\" (#5)", "").orElseThrow();
        assertEquals("revert", c.type());
        assertEquals("feat: add b", c.subject());
        assertEquals(5, c.pullRequest());
        assertFalse(c.breaking());
        assertNull(ConventionalCommit.parse("Revert \"fix: x\"", "").orElseThrow().pullRequest());
    }

    @Test
    void withoutPullRequestNumber() {
        assertNull(ConventionalCommit.parse("docs: typo", "").orElseThrow().pullRequest());
    }

    @Test
    void nonConventionalCommitsAreIgnored() {
        assertTrue(ConventionalCommit.parse("Merge branch 'master'", "").isEmpty());
    }
}
