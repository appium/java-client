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

package io.appium.release;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionTest {
    @Test
    void parsesAndPrintsPrereleases() {
        assertEquals("12.0.0-beta.3", Version.parse("12.0.0-beta.3").toString());
        assertTrue(Version.parse("12.0.0-beta.3").isPrerelease());
        assertEquals("12.0.0", Version.parse("12.0.0-beta.3").base().toString());
    }

    @Test
    void ordersPrereleasesBeforeTheStableVersion() {
        assertTrue(Version.parse("12.0.0-beta.9").compareTo(Version.parse("12.0.0")) < 0);
        assertTrue(Version.parse("12.0.0-beta.2").compareTo(Version.parse("12.0.0-beta.10")) < 0);
        assertTrue(Version.parse("11.9.9").compareTo(Version.parse("12.0.0-beta.1")) < 0);
    }

    @Test
    void bumpsFromTheBase() {
        assertEquals("12.0.0", Version.parse("11.1.0").bump(Version.Bump.MAJOR).toString());
        assertEquals("12.0.1", Version.parse("12.0.0-beta.2").bump(Version.Bump.PATCH).toString());
        assertEquals("1.0.0-beta.1", Version.parse("1.0.0").firstPrerelease("beta").toString());
        assertEquals("1.0.0-beta.2", Version.parse("1.0.0-beta.1").nextPrerelease().toString());
    }

    @Test
    void rejectsOtherFormats() {
        assertThrows(IllegalArgumentException.class, () -> Version.parse("12.0"));
        assertThrows(IllegalArgumentException.class, () -> Version.parse("12.0.0-beta"));
        assertThrows(IllegalStateException.class, () -> Version.parse("12.0.0").nextPrerelease());
    }
}
