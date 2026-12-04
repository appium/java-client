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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A reviewed list of known violations, one per line. A guardrail fails on violations
 * that are not listed (new ones) and on listed lines that no longer occur (stale ones),
 * so the baseline can only shrink. Regenerate with {@code -Darchitecture.updateBaseline=true}.
 */
final class Baseline {
    private static final String UPDATE_PROPERTY = "architecture.updateBaseline";
    private static final Path RESOURCES = Paths.get("src", "test", "resources", "architecture");

    private Baseline() {
    }

    static void verify(String fileName, String header, Set<String> actual, String hint) {
        Path file = RESOURCES.resolve(fileName);
        if (Boolean.getBoolean(UPDATE_PROPERTY)) {
            write(file, header, actual);
            return;
        }
        assertTrue(Files.exists(file), () -> String.format(
                "%s not found (run from the project root; to create it use -D%s=true)", file, UPDATE_PROPERTY));
        Set<String> expected = read(file);
        Set<String> added = new TreeSet<>(actual);
        added.removeAll(expected);
        Set<String> stale = new TreeSet<>(expected);
        stale.removeAll(actual);
        assertTrue(added.isEmpty() && stale.isEmpty(), () -> String.format(
                "%s%nNew violations (fix the code, do not baseline them):%n%s%n"
                        + "Stale baseline lines (remove them from %s):%n%s",
                hint, lines(added), file, lines(stale)));
    }

    private static String lines(Set<String> values) {
        return values.isEmpty() ? "  (none)" : values.stream().map(x -> "  " + x).collect(Collectors.joining("\n"));
    }

    private static Set<String> read(Path file) {
        try {
            List<String> all = Files.readAllLines(file);
            return all.stream()
                    .map(String::trim)
                    .filter(x -> !x.isEmpty() && !x.startsWith("#"))
                    .collect(Collectors.toCollection(TreeSet::new));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void write(Path file, String header, Set<String> actual) {
        StringBuilder sb = new StringBuilder();
        header.lines().forEach(x -> sb.append("# ").append(x).append('\n'));
        new TreeSet<>(actual).forEach(x -> sb.append(x).append('\n'));
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, sb.toString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
