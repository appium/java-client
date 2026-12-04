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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A commit whose subject follows the Conventional Commits format, e.g. {@code feat(scope)!: title (#12)}. */
final class ConventionalCommit {
    private static final Pattern HEADER = Pattern.compile("^(\\w+)(?:\\(([^)]*)\\))?(!)?:\\s*(.+)$");
    // The default message of git revert and of the GitHub revert button
    private static final Pattern GIT_REVERT = Pattern.compile("^Revert\\s+\"(.+)\"(?:\\s+\\(#(\\d+)\\))?$");
    private static final Pattern PR_SUFFIX = Pattern.compile("\\s*\\(#(\\d+)\\)\\s*$");
    private static final Pattern PARAGRAPH_BREAK = Pattern.compile("(?:\\r?\\n[ \\t]*){2,}");
    // A footer line: a token (BREAKING CHANGE or hyphenated word) followed by ": " or " #"
    private static final Pattern FOOTER_LINE = Pattern.compile(
            "^(?:BREAKING[ -]CHANGE|[A-Za-z][A-Za-z0-9]*(?:-[A-Za-z0-9]+)*)(?::[ \\t]|[ \\t]#)\\S.*$");
    private static final Pattern BREAKING_LINE = Pattern.compile("^BREAKING[ -]CHANGE:[ \\t]*(\\S.*)$");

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
        String type = header.group(1).toLowerCase(java.util.Locale.ROOT);
        List<String> notes = breakingNotes(body);
        boolean breaking = header.group(3) != null || !notes.isEmpty();
        return Optional.of(new ConventionalCommit(
                type, header.group(2), breaking, title, pr, notes));
    }

    /**
     * Notes of the {@code BREAKING CHANGE:} footers. The footer block is the trailing run of trailer paragraphs;
     * prose paragraphs after it are continuations of a trailer value when a {@code BREAKING CHANGE:} trailer
     * is in the same run. Anything before the block is ignored.
     */
    private static List<String> breakingNotes(String body) {
        List<String> notes = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return notes;
        }
        String[] paragraphs = PARAGRAPH_BREAK.split(body.strip());
        int first = paragraphs.length;
        int i = paragraphs.length - 1;
        while (i >= 0) {
            if (isTrailer(paragraphs[i])) {
                first = i--;
                continue;
            }
            int start = i;
            while (start >= 0 && !isTrailer(paragraphs[start])) {
                start--;
            }
            if (start < 0 || !hasBreakingTrailer(paragraphs, start)) {
                break;
            }
            first = start;
            i = start - 1;
        }
        for (int p = first; p < paragraphs.length; p++) {
            for (String line : paragraphs[p].split("\\R")) {
                Matcher m = BREAKING_LINE.matcher(line.strip());
                if (m.matches()) {
                    notes.add(m.group(1).trim());
                }
            }
        }
        return notes;
    }

    private static boolean isTrailer(String paragraph) {
        return FOOTER_LINE.matcher(paragraph.split("\\R", 2)[0]).matches();
    }

    /** Whether the run of trailer paragraphs that ends at {@code last} has a {@code BREAKING CHANGE:} line. */
    private static boolean hasBreakingTrailer(String[] paragraphs, int last) {
        for (int k = last; k >= 0 && isTrailer(paragraphs[k]); k--) {
            for (String line : paragraphs[k].split("\\R")) {
                if (BREAKING_LINE.matcher(line.strip()).matches()) {
                    return true;
                }
            }
        }
        return false;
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
