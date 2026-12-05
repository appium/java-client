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
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.appium.java_client.annotations.Internal;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Driver and plugin packages become separate modules, so they may only use the documented API of core:
 * the private {@code io.appium.java_client.internal} package and everything marked {@link Internal} are off
 * limits for them.
 */
class InternalApiGuardrailTest {
    private static final String INTERNAL = Packages.ROOT + ".internal.";
    private static final String PLUGINS = Packages.ROOT + ".plugins.";
    private static final Pattern IMPORT = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+(?:\\.\\*)?);");

    @Test
    void driversAndPluginsDoNotUseInternalPackages() throws IOException {
        Set<String> violations = new TreeSet<>();
        for (JavaClass origin : new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(Packages.ROOT)) {
            if (!isModuleCode(origin.getName())) {
                continue;
            }
            for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
                if (isInternal(dependency.getTargetClass())) {
                    violations.add(origin.getName() + " -> " + dependency.getTargetClass().getName());
                }
            }
        }
        violations.addAll(importViolations());
        assertTrue(violations.isEmpty(), () -> "Drivers and plugins must not use io.appium.java_client.internal "
                + "or code marked @Internal; mark what they need @ExtensionApi or avoid the dependency:\n  "
                + String.join("\n  ", violations));
    }

    private static boolean isInternal(JavaClass target) {
        return target.getName().startsWith(INTERNAL)
                || target.isAnnotatedWith(Internal.class)
                || target.getPackage().isAnnotatedWith(Internal.class);
    }

    private static boolean isModuleCode(String className) {
        return !Packages.owner(className).equals("core") || className.startsWith(PLUGINS);
    }

    /** Bytecode misses imports used only in Javadoc or for inlined constants; read them from sources. */
    private static Set<String> importViolations() throws IOException {
        Path root = Paths.get("src", "main", "java");
        Set<String> result = new TreeSet<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : (Iterable<Path>) files.filter(x -> x.toString().endsWith(".java"))::iterator) {
                StringJoiner joiner = new StringJoiner(".");
                root.relativize(file).forEach(x -> joiner.add(x.toString()));
                String name = joiner.toString().replaceAll("\\.java$", "");
                if (!isModuleCode(name)) {
                    continue;
                }
                for (String line : Files.readAllLines(file)) {
                    Matcher matcher = IMPORT.matcher(line);
                    if (matcher.find() && matcher.group(1).startsWith(INTERNAL)) {
                        result.add(name + " -> " + matcher.group(1));
                    }
                }
            }
        }
        return result;
    }
}
