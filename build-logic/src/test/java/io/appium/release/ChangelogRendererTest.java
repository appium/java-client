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

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChangelogRendererTest {
    private static ConventionalCommit c(String subject, String body) {
        return ConventionalCommit.parse(subject, body).orElseThrow();
    }

    @Test
    void rendersSectionsInTheExistingFormat() {
        String entry = new ChangelogRenderer("https://github.com/appium/java-client/").renderEntry("11.2.0", List.of(
                c("feat: add the text locator (#2512)", ""),
                c("fix(page): look up once (#2472)", ""),
                c("perf: faster lookup (#2473)", ""),
                c("revert: add b (#2475)", ""),
                c("refactor: split a class (#2474)", ""),
                c("docs: update guide (#2479)", ""),
                c("ci: tune workflow (#2480)", ""),
                c("chore: tidy the repository (#2481)", ""),
                c("feat!: remove the old API (#2461)", "BREAKING CHANGE: A is removed\nBREAKING CHANGE: B is moved")));
        assertEquals("_11.2.0_\n"
                + "- **[BREAKING CHANGE]**\n"
                + "  - A is removed [#2461](https://github.com/appium/java-client/pull/2461)\n"
                + "  - B is moved [#2461](https://github.com/appium/java-client/pull/2461)\n"
                + "- **[ENHANCEMENTS]**\n"
                + "  - Add the text locator [#2512](https://github.com/appium/java-client/pull/2512)\n"
                + "- **[BUG FIX]**\n"
                + "  - Look up once [#2472](https://github.com/appium/java-client/pull/2472)\n"
                + "  - Faster lookup [#2473](https://github.com/appium/java-client/pull/2473)\n"
                + "- **[REVERT]**\n"
                + "  - Add b [#2475](https://github.com/appium/java-client/pull/2475)\n"
                + "- **[REFACTOR]**\n"
                + "  - Split a class [#2474](https://github.com/appium/java-client/pull/2474)\n"
                + "- **[CHORE]**\n"
                + "  - Tidy the repository [#2481](https://github.com/appium/java-client/pull/2481)\n"
                + "- **[DOCUMENTATION]**\n"
                + "  - Update guide [#2479](https://github.com/appium/java-client/pull/2479)\n", entry);
    }

    @Test
    void mergesBumpsOfTheSameDependencyAndSkipsBuildTooling() {
        // newest first, as git log prints
        String sections = new ChangelogRenderer("https://github.com/appium/java-client").renderSections(List.of(
                c("build(deps): Bump org.slf4j:slf4j-api from 2.0.19 to 2.0.20 (#3)", ""),
                c("build(deps): Bump gradle/actions from 6.3.0 to 6.4.0 (#4)", ""),
                c("build(deps): Bump org.jreleaser from 1.26.0 to 1.27.0 (#5)", ""),
                c("build(deps): Bump org.slf4j:slf4j-api from 2.0.17 to 2.0.19 (#2)", ""),
                c("build(deps): Bump net.bytebuddy:byte-buddy from 1.18.8 to 1.18.14 (#1)", "")));
        assertEquals("- **[DEPENDENCY CHANGE]**\n"
                + "  - Bump org.slf4j:slf4j-api from `2.0.17` to `2.0.20` "
                + "[#3](https://github.com/appium/java-client/pull/3), "
                + "[#2](https://github.com/appium/java-client/pull/2)\n"
                + "  - Bump net.bytebuddy:byte-buddy from `1.18.8` to `1.18.14` "
                + "[#1](https://github.com/appium/java-client/pull/1)\n", sections);
    }

    @Test
    void dependencyFixIsListedOnceAndGroupedBumpsAreKept() {
        String sections = new ChangelogRenderer("https://x").renderSections(List.of(
                c("fix(deps): Bump org.foo:bar from 1.0 to 1.1 (#9)", ""),
                c("build(deps): Bump the gradle-minor group with 3 updates (#8)", "")));
        assertEquals("- **[DEPENDENCY CHANGE]**\n"
                + "  - Bump org.foo:bar from `1.0` to `1.1` [#9](https://x/pull/9)\n"
                + "  - Bump the gradle-minor group with 3 updates [#8](https://x/pull/8)\n", sections);
    }

    @Test
    void deprecationsGetTheirOwnSectionWhateverTheType() {
        String sections = new ChangelogRenderer("https://x").renderSections(List.of(
                c("chore: deprecate the old listeners (#7)", "")));
        assertEquals("- **[DEPRECATION]**\n  - Deprecate the old listeners [#7](https://x/pull/7)\n", sections);
    }

    @Test
    void emptyWhenNothingToList() {
        assertEquals("", new ChangelogRenderer("https://x").renderSections(List.of(c("ci: x", ""))));
    }
}
