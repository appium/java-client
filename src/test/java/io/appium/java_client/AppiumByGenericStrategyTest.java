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

package io.appium.java_client;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppiumByGenericStrategyTest {

    @Test
    void carriesStrategyAndValueToTheServer() {
        By by = AppiumBy.by("-my strategy", "value");

        assertTrue(by instanceof By.Remotable);
        By.Remotable.Parameters parameters = ((By.Remotable) by).getRemoteParameters();
        assertEquals("-my strategy", parameters.using());
        assertEquals("value", parameters.value());
    }

    @Test
    void usesTheStrategyAsDefaultNameInToString() {
        assertEquals("AppiumBy.-my strategy: value", AppiumBy.by("-my strategy", "value").toString());
    }

    @Test
    void usesTheGivenNameInToString() {
        assertEquals("AppiumBy.custom: value", AppiumBy.by("-my strategy", "value", "custom").toString());
    }

    @Test
    void comparesByStrategyAndValue() {
        assertEquals(AppiumBy.by("-a", "v"), AppiumBy.by("-a", "v"));
        assertNotEquals(AppiumBy.by("-a", "v"), AppiumBy.by("-b", "v"));
        assertNotEquals(AppiumBy.by("-a", "v"), AppiumBy.by("-a", "w"));
    }

    @Test
    void rejectsEmptyStrategyAndValue() {
        assertThrows(IllegalArgumentException.class, () -> AppiumBy.by("", "v"));
        assertThrows(IllegalArgumentException.class, () -> AppiumBy.by(null, "v"));
        assertThrows(IllegalArgumentException.class, () -> AppiumBy.by("-a", ""));
        assertThrows(IllegalArgumentException.class, () -> AppiumBy.by("-a", null));
    }
}
