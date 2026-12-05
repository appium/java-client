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

import java.util.Map;
import java.util.Set;

/**
 * Package ownership used by the architecture guardrails. Everything under
 * {@code io.appium.java_client} that is not a driver package is core.
 */
final class Packages {
    static final String ROOT = "io.appium.java_client";

    /** Driver package (first segment under the root) to the module it becomes. */
    static final Set<String> DRIVERS = Set.of(
            "uiautomator2", "espresso", "xcuitest", "mac", "wincore", "windows", "flutter", "safari", "gecko",
            "chromium");

    /** Sideways edges that stay legal: Flutter extends the UiAutomator2 and XCUITest drivers (becomes module deps). */
    static final Map<String, Set<String>> ALLOWED_DRIVER_EDGES =
            Map.of("flutter", Set.of("uiautomator2", "xcuitest"));

    private Packages() {
    }

    /** Owner of a fully qualified class name: a driver package name, or "core". */
    static String owner(String className) {
        if (!className.startsWith(ROOT + ".")) {
            return "";
        }
        String[] rest = className.substring(ROOT.length() + 1).split("\\.");
        // rest[0] is a package segment only when more segments follow (a top-level class is core)
        return rest.length > 1 && DRIVERS.contains(rest[0]) ? rest[0] : "core";
    }
}
