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
 * Package ownership used by the architecture guardrails. Everything under {@code io.appium.java_client}
 * except {@code drivers.*} (one module per driver) is core; plugins are checked by their own rules.
 */
final class Packages {
    static final String ROOT = "io.appium.java_client";

    /** The package that holds the drivers, one subpackage per driver module. */
    static final String DRIVERS = "drivers";

    /** Sideways edges that stay legal: Flutter extends the UiAutomator2 and XCUITest drivers (becomes module deps). */
    static final Map<String, Set<String>> ALLOWED_DRIVER_EDGES =
            Map.of("flutterintegration", Set.of("uiautomator2", "xcuitest"));

    private Packages() {
    }

    /**
     * Owner of a fully qualified class name: the driver (its subpackage of {@code drivers}), or "core".
     */
    static String owner(String className) {
        if (!className.startsWith(ROOT + ".")) {
            return "";
        }
        String[] rest = className.substring(ROOT.length() + 1).split("\\.");
        // a driver is a package segment only when a class follows it (drivers.<driver>.<Class>)
        return rest.length > 2 && DRIVERS.equals(rest[0]) ? rest[1] : "core";
    }
}
