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
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A commit whose subject follows the Conventional Commits format, e.g. {@code feat(scope)!: title (#12)}. */
final class ConventionalCommit {
    private static final Pattern HEADER = Pattern.compile("^(\\w+)(?:\\(([^)]*)\\))?(!)?:\\s*(.+)$");
    // The default message of git revert and of the GitHub revert button
    private static final Pattern GIT_REVERT = Pattern.compile("^Revert\\s+\"(.+)\"(?:\\s+\\(#(\\d+)\\))?$");
    private static final Pattern PR_SUFFIX = Pattern.compile("\\s*\\(#(\\d+)\\)\\s*$");
    private static final Set<String> FOOTER_TYPES = Set.of("feat", "fix", "perf", "refactor");
    private static final Pattern BREAKING_FOOTER = Pattern.compile("(?m)^BREAKING[ -]CHANGE:[ \\t]*([^\\r\\n]+)");

    private final String type;
    private final String scope;
    private final boolean breaking;
    private final String subject;
    private final Integer pullRequest;
    private final List<String> breakingNotes;

    private ConventionalCommit(String type, String scope, boolean breaking, String subject,
                               Integer pullRequest, List<String> breakingNotes) {
        this.type = type;
        this.scope = scope;
        this.breaking = breaking;
        this.subject = subject;
        this.pullRequest = pullRequest;
        this.breakingNotes = breakingNotes;
    }

    /** Returns empty for commits that are not conventional (they are ignored by the release). */
    static Optional<ConventionalCommit> parse(String subjectLine, String body) {
        Matcher gitRevert = GIT_REVERT.matcher(subjectLine.trim());
        if (gitRevert.matches()) {
            String reverted = PR_SUFFIX.matcher(gitRevert.group(1)).replaceFirst("");
            Integer pr = gitRevert.group(2) == null ? null : Integer.valueOf(gitRevert.group(2));
            return Optional.of(new ConventionalCommit("revert", null, false, reverted, pr, new ArrayList<>()));
        }
        Matcher header = HEADER.matcher(subjectLine.trim());
        if (!header.matches()) {
            return Optional.empty();
        }
        String title = header.group(4).trim();
        Integer pr = null;
        Matcher prMatcher = PR_SUFFIX.matcher(title);
        if (prMatcher.find()) {
            pr = Integer.valueOf(prMatcher.group(1));
            title = title.substring(0, prMatcher.start()).trim();
        }
        List<String> notes = new ArrayList<>();
        String type = header.group(1).toLowerCase(java.util.Locale.ROOT);
        // Squash merge bodies hold the PR description, so footers only count for code-changing types
        if (FOOTER_TYPES.contains(type)) {
            Matcher footer = BREAKING_FOOTER.matcher(body == null ? "" : body);
            while (footer.find()) {
                notes.add(footer.group(1).trim());
            }
        }
        boolean breaking = header.group(3) != null || !notes.isEmpty();
        return Optional.of(new ConventionalCommit(
                type, header.group(2), breaking, title, pr, notes));
    }

    String type() {
        return type;
    }

    String scope() {
        return scope;
    }

    boolean breaking() {
        return breaking;
    }

    /** The title without the type prefix and the trailing pull request number. */
    String subject() {
        return subject;
    }

    Integer pullRequest() {
        return pullRequest;
    }

    List<String> breakingNotes() {
        return breakingNotes;
    }
}
