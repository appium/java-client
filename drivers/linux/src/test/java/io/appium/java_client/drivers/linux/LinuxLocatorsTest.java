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

package io.appium.java_client.drivers.linux;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LinuxLocatorsTest {
    private static void assertStrategy(By by, String using, String value) {
        var parameters = ((By.Remotable) by).getRemoteParameters();
        assertEquals(using, parameters.using());
        assertEquals(value, parameters.value());
    }

    @Test
    void usesTheStrategiesOfTheDriver() {
        assertStrategy(LinuxLocators.linuxPredicateString("p"), "-linux predicate string", "p");
        assertStrategy(LinuxLocators.linuxClassChain("c"), "-linux class chain", "c");
    }

    @Test
    void rejectsAnEmptyValue() {
        assertThrows(IllegalArgumentException.class, () -> LinuxLocators.linuxPredicateString(""));
        assertThrows(IllegalArgumentException.class, () -> LinuxLocators.linuxClassChain(""));
    }
}
