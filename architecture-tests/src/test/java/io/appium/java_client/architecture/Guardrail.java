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

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Common assertion of the guardrails: there is no violation, and there is no list of known ones to extend. */
final class Guardrail {
    private Guardrail() {
    }

    static void assertNone(Set<String> violations, String hint) {
        assertTrue(violations.isEmpty(), () -> hint + "\nViolations (fix the code):\n"
                + violations.stream().map(x -> "  " + x).collect(Collectors.joining("\n")));
    }
}
