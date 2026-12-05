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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A package lives in one module only: two jars with the same package break the Java module system (the modules
 * name themselves with Automatic-Module-Name) and make the classpath order matter.
 */
class SplitPackageGuardrailTest {

    @Test
    void noPackageIsInTwoModules() throws IOException {
        Map<String, Set<String>> modulesOfPackage = new TreeMap<>();
        for (Path root : Packages.sourceRoots()) {
            for (String pkg : packagesOf(root)) {
                modulesOfPackage.computeIfAbsent(pkg, x -> new TreeSet<>()).add(moduleOf(root));
            }
        }
        Map<String, Set<String>> split = new HashMap<>();
        modulesOfPackage.forEach((pkg, modules) -> {
            if (modules.size() > 1) {
                split.put(pkg, modules);
            }
        });
        assertTrue(split.isEmpty(), () -> "Packages found in more than one module: " + new TreeMap<>(split));
    }

    private static Set<String> packagesOf(Path root) throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            return files.filter(x -> x.toString().endsWith(".java"))
                    .map(x -> root.relativize(x).getParent())
                    .filter(x -> x != null)
                    .map(x -> x.toString().replace(root.getFileSystem().getSeparator(), "."))
                    .collect(Collectors.toCollection(TreeSet::new));
        }
    }

    /**
     * The folder of the module that owns a {@code <module>/src/main/java} root.
     */
    private static String moduleOf(Path root) {
        return root.getParent().getParent().getParent().getFileName().toString();
    }
}
