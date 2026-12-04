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

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Encodes the allowed edges of the modular architecture: a driver depends on core only
 * (Flutter may also use Android and iOS), and core never depends on a driver.
 */
class ModuleDependencyGuardrailTest {
    private static final String HEADER = "Known dependency violations: <from> -> <to>, top-level classes.\n"
            + "core -> driver and driver -> other driver edges are removed in Phase 1; this file must end empty.";

    private static final Pattern IMPORT = Pattern.compile(
            "^import\\s+(static\\s+)?(io\\.appium\\.java_client\\.[\\w.]+);");

    @Test
    void dependenciesFollowTheModuleLayout() throws IOException {
        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(Packages.ROOT);
        Set<String> violations = new TreeSet<>();
        for (JavaClass origin : classes) {
            String from = Packages.owner(origin.getName());
            for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
                String to = Packages.owner(dependency.getTargetClass().getName());
                if (isViolation(from, to)) {
                    violations.add(String.format("%s -> %s [%s -> %s]",
                            topLevel(origin), topLevel(dependency.getTargetClass()), from, to));
                }
            }
        }
        violations.addAll(importViolations());
        Baseline.verify("dependency-baseline.txt", HEADER, violations,
                "Allowed edges: driver -> core, flutter -> android|ios. Nothing else.");
    }

    /** Bytecode misses imports used only in Javadoc or for inlined constants; read them from sources. */
    private static Set<String> importViolations() throws IOException {
        Path root = Paths.get("src", "main", "java");
        Set<String> result = new TreeSet<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : (Iterable<Path>) files.filter(x -> x.toString().endsWith(".java"))::iterator) {
                String name = root.relativize(file).toString().replace('/', '.').replaceAll("\\.java$", "");
                String from = Packages.owner(name);
                for (String line : Files.readAllLines(file)) {
                    Matcher matcher = IMPORT.matcher(line);
                    if (!matcher.find()) {
                        continue;
                    }
                    String target = matcher.group(2);
                    String to = Packages.owner(target);
                    if (isViolation(from, to)) {
                        // static imports name a member after the class
                        String type = matcher.group(1) == null
                                ? target : target.substring(0, target.lastIndexOf('.'));
                        result.add(String.format("%s -> %s [%s -> %s]", name, type, from, to));
                    }
                }
            }
        }
        return result;
    }

    private static boolean isViolation(String from, String to) {
        if (from.isEmpty() || to.isEmpty() || from.equals(to) || "core".equals(to)) {
            return false;
        }
        // to is a driver here: core -> driver is never allowed, driver -> driver only for the whitelist
        return "core".equals(from) || !Packages.ALLOWED_DRIVER_EDGES.getOrDefault(from, Set.of()).contains(to);
    }

    private static String topLevel(JavaClass type) {
        JavaClass top = type;
        while (top.getEnclosingClass().isPresent()) {
            top = top.getEnclosingClass().get();
        }
        return top.getName();
    }
}
