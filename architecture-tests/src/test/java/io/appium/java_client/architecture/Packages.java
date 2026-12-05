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

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Package ownership used by the architecture guardrails. Everything under {@code io.appium.java_client}
 * except {@code drivers.*} and {@code plugins.*} (one module per driver or plugin) is core.
 */
final class Packages {
    static final String ROOT = "io.appium.java_client";

    /** The package that holds the drivers, one subpackage per driver module. */
    static final String DRIVERS = "drivers";

    /** The package that holds the plugins, one subpackage per plugin module. */
    static final String PLUGINS = "plugins";

    /** Sideways edges that stay legal: Flutter extends the UiAutomator2 and XCUITest drivers (module dependencies). */
    static final Map<String, Set<String>> ALLOWED_DRIVER_EDGES =
            Map.of("flutterintegration", Set.of("uiautomator2", "xcuitest"));

    private Packages() {
    }

    /**
     * The {@code src/main/java} directories of all checked modules (set by the build).
     */
    static List<Path> sourceRoots() {
        String roots = System.getProperty("architecture.sourceRoots", "");
        return Arrays.stream(roots.split(File.pathSeparator)).filter(x -> !x.isEmpty()).map(Paths::get)
                .collect(Collectors.toList());
    }

    /**
     * The {@code src/main/java} directory of the core module (set by the build).
     */
    static Path coreSourceRoot() {
        String root = System.getProperty("architecture.coreSourceRoot", "");
        if (root.isEmpty()) {
            throw new IllegalStateException("architecture.coreSourceRoot is not set: run the tests with Gradle");
        }
        return Paths.get(root);
    }

    /**
     * The {@code src/test/java} directory of the core module (set by the build).
     */
    static Path coreTestSourceRoot() {
        String root = System.getProperty("architecture.coreTestSourceRoot", "");
        if (root.isEmpty()) {
            throw new IllegalStateException("architecture.coreTestSourceRoot is not set: run the tests with Gradle");
        }
        return Paths.get(root);
    }

    /** All Java sources of the checked modules: the file and its relative path in the source root. */
    static List<Source> sources() throws IOException {
        List<Source> result = new ArrayList<>();
        List<Path> roots = sourceRoots();
        if (roots.isEmpty()) {
            throw new IllegalStateException("architecture.sourceRoots is not set: run the tests with Gradle");
        }
        for (Path root : roots) {
            try (Stream<Path> files = Files.walk(root)) {
                files.filter(x -> x.toString().endsWith(".java"))
                        .forEach(x -> result.add(new Source(x, root.relativize(x))));
            }
        }
        if (result.isEmpty()) {
            throw new IllegalStateException("No sources found in " + roots);
        }
        return result;
    }

    /**
     * Owner of a fully qualified class name: the driver (its subpackage of {@code drivers}), {@code plugin:<name>}
     * for a plugin (its subpackage of {@code plugins}), or "core".
     */
    static String owner(String className) {
        if (!className.startsWith(ROOT + ".")) {
            return "";
        }
        String[] rest = className.substring(ROOT.length() + 1).split("\\.");
        // a driver or a plugin is a package segment only when a class follows it (drivers.<driver>.<Class>)
        if (rest.length > 2 && DRIVERS.equals(rest[0])) {
            return rest[1];
        }
        return rest.length > 2 && PLUGINS.equals(rest[0]) ? "plugin:" + rest[1] : "core";
    }

    /** A source file with its path relative to the source root. */
    static final class Source {
        final Path file;
        final Path relative;

        private Source(Path file, Path relative) {
            this.file = file;
            this.relative = relative;
        }

        /**
         * The fully qualified name of the top-level type, e.g. {@code io.appium.java_client.AppiumDriver}.
         */
        String className() {
            StringJoiner name = new StringJoiner(".");
            relative.forEach(x -> name.add(x.toString()));
            return name.toString().replaceAll("\\.java$", "");
        }
    }
}
