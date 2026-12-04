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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Renders the notes of one release in the format used by CHANGELOG.md. */
final class ChangelogRenderer {
    private static final Pattern BUMP = Pattern.compile("^Bump (\\S+) from (\\S+) to (\\S+)$");
    // Build tooling, not dependencies of the library
    private static final Pattern IGNORED_DEPENDENCY = Pattern.compile(
            "^(actions/|gradle/|gradle-wrapper$|org\\.jreleaser$|org\\.owasp\\.|com\\.gradleup\\.).*");

    private final String repoUrl;

    ChangelogRenderer(String repoUrl) {
        this.repoUrl = repoUrl.replaceAll("/+$", "");
    }

    /** The bullet sections without the version heading; empty when there is nothing to list. */
    String renderSections(List<ConventionalCommit> commits) {
        Map<String, List<String>> sections = new LinkedHashMap<>();
        sections.put("BREAKING CHANGE", new ArrayList<>());
        sections.put("ENHANCEMENTS", new ArrayList<>());
        sections.put("DEPRECATION", new ArrayList<>());
        sections.put("BUG FIX", new ArrayList<>());
        sections.put("REVERT", new ArrayList<>());
        sections.put("REFACTOR", new ArrayList<>());
        sections.put("CHORE", new ArrayList<>());
        sections.put("DOCUMENTATION", new ArrayList<>());

        for (ConventionalCommit commit : commits) {
            if (commit.breaking()) {
                sections.get("BREAKING CHANGE").addAll(breakingBullets(commit));
                continue;
            }
            if (isDependencyCommit(commit)) {
                continue; // listed under DEPENDENCY CHANGE only
            }
            String section = sectionOf(commit);
            if (section != null) {
                sections.get(section).add(bullet(commit.subject(), commit.pullRequest()));
            }
        }
        sections.put("DEPENDENCY CHANGE", dependencyBullets(commits));

        StringBuilder out = new StringBuilder();
        sections.forEach((title, bullets) -> {
            if (!bullets.isEmpty()) {
                out.append("- **[").append(title).append("]**\n");
                bullets.forEach(b -> out.append("  - ").append(b).append('\n'));
            }
        });
        return out.toString();
    }

    /** The full changelog entry: the version heading followed by the sections. */
    String renderEntry(String version, List<ConventionalCommit> commits) {
        return "_" + version + "_\n" + renderSections(commits);
    }

    private static boolean isDependencyCommit(ConventionalCommit commit) {
        return "deps".equals(commit.scope()) && !commit.breaking();
    }

    private static String sectionOf(ConventionalCommit commit) {
        if (commit.subject().toLowerCase(Locale.ROOT).startsWith("deprecate")) {
            return "DEPRECATION";
        }
        switch (commit.type()) {
            case "feat":
                return "ENHANCEMENTS";
            case "fix":
            case "perf":
                return "BUG FIX";
            case "revert":
                return "REVERT";
            case "refactor":
                return "REFACTOR";
            case "chore":
                return "CHORE";
            case "docs":
                return "DOCUMENTATION";
            default:
                return null;
        }
    }

    private List<String> breakingBullets(ConventionalCommit commit) {
        List<String> notes = commit.breakingNotes().isEmpty()
                ? List.of(commit.subject()) : commit.breakingNotes();
        return notes.stream().map(n -> bullet(n, commit.pullRequest())).collect(Collectors.toList());
    }

    /** Dependabot bumps of the same dependency are merged into one bullet: oldest "from" to newest "to". */
    private List<String> dependencyBullets(List<ConventionalCommit> commits) {
        Map<String, String[]> bumps = new LinkedHashMap<>(); // name -> {from, to}
        Map<String, List<Integer>> prs = new LinkedHashMap<>();
        List<String> others = new ArrayList<>();
        for (ConventionalCommit commit : commits) {
            if (!isDependencyCommit(commit)) {
                continue;
            }
            Matcher m = BUMP.matcher(commit.subject());
            if (!m.matches()) {
                // e.g. a grouped bump: keep it as is rather than dropping it silently
                others.add(bullet(commit.subject(), commit.pullRequest()));
                continue;
            }
            if (IGNORED_DEPENDENCY.matcher(m.group(1)).matches()) {
                continue;
            }
            // commits come newest first: keep the first "to" and keep overwriting "from"
            bumps.computeIfAbsent(m.group(1), k -> new String[] {m.group(2), m.group(3)})[0] = m.group(2);
            if (commit.pullRequest() != null) {
                prs.computeIfAbsent(m.group(1), k -> new ArrayList<>()).add(commit.pullRequest());
            }
        }
        List<String> result = new ArrayList<>();
        bumps.forEach((name, range) -> {
            StringBuilder b = new StringBuilder("Bump ").append(name)
                    .append(" from `").append(range[0]).append("` to `").append(range[1]).append('`');
            List<Integer> numbers = prs.getOrDefault(name, List.of());
            if (!numbers.isEmpty()) {
                b.append(' ').append(numbers.stream().map(this::link).collect(Collectors.joining(", ")));
            }
            result.add(b.toString());
        });
        result.addAll(others);
        return result;
    }

    private String bullet(String text, Integer pullRequest) {
        String title = capitalize(text);
        return pullRequest == null ? title : title + " " + link(pullRequest);
    }

    private String link(int pullRequest) {
        return "[#" + pullRequest + "](" + repoUrl + "/pull/" + pullRequest + ")";
    }

    private static String capitalize(String text) {
        return text.isEmpty() ? text : text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }
}
