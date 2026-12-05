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

package io.appium.java_client.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Core must not name a platform, driver or browser in imports, identifiers or string literals
 * (comments are allowed). Hits are recorded per file as {@code path: identifier}.
 */
class PlatformVocabularyGuardrailTest {
    private static final Path MAIN = Paths.get("src", "main", "java");
    private static final String HEADER = "Known platform-vocabulary hits in core sources:"
            + " <file>: <identifier> x<occurrences>.\n"
            + "Removed in Phase 1 by moving the owning code to driver modules; this file must end empty.";
    // "ios" needs boundaries ("scenarios"): not after a letter (or camel-cased IOS), not before a lowercase one
    private static final Pattern VOCABULARY = Pattern.compile(
            "(?i:android|uiautomator|espresso|flutter|wincore|mac2|safari|gecko|chromium|xcuit)"
                    + "|(?:[Ww]indows|WINDOWS)(?![a-z])"
                    + "|(?:(?<![A-Za-z])[iI][oO][sS]|(?<=[a-z0-9_])IOS)(?![a-z])");
    // The host operating system (Windows quoting, executable endings) is not a driver platform
    private static final Set<String> HOST_OS_IDENTIFIERS = Set.of(
            "IS_WINDOWS", "WINDOWS", "autoQuoteCapabilitiesOnWindows");
    private static final Pattern WORD = Pattern.compile("[A-Za-z0-9_$]+");

    @Test
    void coreSourcesDoNotNameAPlatform() throws IOException {
        Map<String, Integer> counts = new TreeMap<>();
        Path root = MAIN.resolve(Packages.ROOT.replace('.', '/'));
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(x -> x.toString().endsWith(".java") && isCore(root.relativize(x)))
                    .forEach(x -> collect(MAIN.relativize(x).toString().replace('\\', '/'), read(x), counts));
        }
        Set<String> hits = new TreeSet<>();
        counts.forEach((hit, count) -> hits.add(hit + " x" + count));
        Baseline.verify("platform-vocabulary-baseline.txt", HEADER, hits,
                "Core must pass the test: could a driver for a platform that does not exist implement this unchanged?");
    }

    private static boolean isCore(Path relative) {
        return relative.getNameCount() <= 2 || !Packages.DRIVERS.equals(relative.getName(0).toString());
    }

    private static String read(Path file) {
        try {
            return stripComments(Files.readString(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void collect(String file, String code, Map<String, Integer> counts) {
        Matcher matcher = VOCABULARY.matcher(code);
        while (matcher.find()) {
            Matcher word = WORD.matcher(code);
            if (word.find(Math.max(0, wordStart(code, matcher.start())))) {
                if (!HOST_OS_IDENTIFIERS.contains(word.group())) {
                    counts.merge(file + ": " + word.group(), 1, Integer::sum);
                }
            }
        }
    }

    private static int wordStart(String code, int from) {
        int i = from;
        while (i > 0 && (Character.isLetterOrDigit(code.charAt(i - 1)) || "_$".indexOf(code.charAt(i - 1)) >= 0)) {
            i--;
        }
        return i;
    }

    /** Removes // and block comments, keeping string and char literals intact. */
    static String stripComments(String src) {
        StringBuilder out = new StringBuilder(src.length());
        int i = 0;
        while (i < src.length()) {
            char c = src.charAt(i);
            char next = i + 1 < src.length() ? src.charAt(i + 1) : '\0';
            if (c == '/' && next == '/') {
                while (i < src.length() && src.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && next == '*') {
                int end = src.indexOf("*/", i + 2);
                i = end < 0 ? src.length() : end + 2;
                out.append(' ');
            } else if (c == '"' || c == '\'') {
                int start = i++;
                while (i < src.length() && src.charAt(i) != c) {
                    i += src.charAt(i) == '\\' ? 2 : 1;
                }
                i = Math.min(i + 1, src.length());
                out.append(src, start, i);
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }
}
