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
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Encodes the allowed edges of the modular architecture: a driver or a plugin depends on core only
 * (Flutter may also use the UiAutomator2 and XCUITest drivers), and core never depends on them.
 */
class ModuleDependencyGuardrailTest {
    private static final String HEADER = "Known dependency violations: <from> -> <to>, top-level classes.\n"
            + "core -> driver and driver -> other driver edges are removed in Phase 1; this file must end empty.";

    private static final Pattern IMPORT = Pattern.compile(
            "^import\\s+(?:static\\s+)?(io\\.appium\\.java_client\\.[\\w.]+);");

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
                "Allowed edges: driver -> core, plugin -> core, flutterintegration -> uiautomator2|xcuitest. "
                        + "Nothing else.");
    }

    @Test
    void coreModuleHoldsNoDriverAndNoPlugin() throws IOException {
        Path base = Packages.coreSourceRoot().resolve(Packages.ROOT.replace('.', '/'));
        for (String module : new String[] {Packages.DRIVERS, Packages.PLUGINS}) {
            Path dir = base.resolve(module);
            if (!Files.exists(dir)) {
                continue;
            }
            try (Stream<Path> files = Files.walk(dir)) {
                assertTrue(files.noneMatch(x -> x.toString().endsWith(".java")),
                        () -> "The core module must not contain sources of the " + module
                                + " package: each driver and plugin has a module of its own");
            }
        }
    }

    /** Bytecode misses imports used only in Javadoc or for inlined constants; read them from sources. */
    private static Set<String> importViolations() throws IOException {
        Set<String> result = new TreeSet<>();
        for (Packages.Source source : Packages.sources()) {
            String name = source.className();
            String from = Packages.owner(name);
            for (String line : Files.readAllLines(source.file)) {
                Matcher matcher = IMPORT.matcher(line);
                if (!matcher.find()) {
                    continue;
                }
                String target = topLevelName(matcher.group(1));
                String to = Packages.owner(target);
                if (isViolation(from, to)) {
                    result.add(String.format("%s -> %s [%s -> %s]", name, target, from, to));
                }
            }
        }
        return result;
    }

    /** Cuts a nested type or a static member off an imported name: the first capitalised segment ends it. */
    private static String topLevelName(String imported) {
        StringJoiner name = new StringJoiner(".");
        for (String segment : imported.split("\\.")) {
            name.add(segment);
            if (Character.isUpperCase(segment.charAt(0))) {
                break;
            }
        }
        return name.toString();
    }

    private static boolean isViolation(String from, String to) {
        if (from.isEmpty() || to.isEmpty() || from.equals(to) || "core".equals(to)) {
            return false;
        }
        // to is a driver or a plugin here: core -> module is never allowed, module -> module only for the whitelist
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
