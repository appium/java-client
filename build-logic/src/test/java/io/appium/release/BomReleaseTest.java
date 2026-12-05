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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BomReleaseTest {
    private static Version v(String value) {
        return Version.parse(value);
    }

    private static BomRelease.Released unit(String previous, String next) {
        return new BomRelease.Released("mac2-driver", previous == null ? null : v(previous), v(next), false);
    }

    private static BomRelease.Released core(String previous, String next) {
        return new BomRelease.Released("java-client", v(previous), v(next), true);
    }

    private static Optional<String> stable(List<BomRelease.Released> released, String last, String core) {
        return BomRelease.nextVersion(Release.Channel.STABLE, Optional.ofNullable(last).map(Version::parse),
                Optional.ofNullable(last).map(Version::parse), released, v(core)).map(Version::toString);
    }

    @Test
    void theFirstBomHasTheVersionOfTheCore() {
        assertEquals(Optional.of("12.0.0"), stable(List.of(core("11.1.0", "12.0.0")), null, "12.0.0"));
    }

    @Test
    void aPatchOfAUnitIsAPatchOfTheBom() {
        assertEquals(Optional.of("12.0.1"), stable(List.of(unit("1.0.0", "1.0.1")), "12.0.0", "12.0.0"));
    }

    @Test
    void aMinorOrMajorOfADriverIsAMinorOfTheBom() {
        assertEquals(Optional.of("12.1.0"), stable(List.of(unit("1.0.0", "1.1.0")), "12.0.0", "12.0.0"));
        assertEquals(Optional.of("12.1.0"), stable(List.of(unit("1.4.0", "2.0.0")), "12.0.0", "12.0.0"));
    }

    @Test
    void aNewUnitIsAMinorOfTheBom() {
        assertEquals(Optional.of("12.1.0"), stable(List.of(unit(null, "1.0.0")), "12.0.0", "12.0.0"));
    }

    @Test
    void aMajorOfTheCoreIsAMajorOfTheBomAndTheHighestChangeWins() {
        assertEquals(Optional.of("13.0.0"),
                stable(List.of(unit("1.0.0", "1.0.1"), core("12.4.0", "13.0.0")), "12.2.1", "13.0.0"));
        assertEquals(Optional.of("12.3.0"),
                stable(List.of(unit("1.0.0", "1.0.1"), core("12.2.0", "12.3.0")), "12.2.1", "12.3.0"));
    }

    @Test
    void nothingReleasedMeansNoBom() {
        assertEquals(Optional.empty(), stable(List.of(), "12.0.0", "12.0.0"));
    }

    @Test
    void aStableRunAfterAPrereleaseOfTheBomIsRefused() {
        assertThrows(IllegalStateException.class,
                () -> stable(List.of(unit("1.0.0", "1.0.1")), "12.0.0-beta.2", "12.0.0"));
    }

    @Test
    void betaBomStartsWithTheBetaOfTheCoreThenCounts() {
        List<BomRelease.Released> released = List.of(unit("1.0.0-beta.1", "1.0.0-beta.2"));
        assertEquals(Optional.of(v("12.0.0-beta.1")), BomRelease.nextVersion(Release.Channel.BETA, Optional.empty(),
                Optional.empty(), released, v("12.0.0-beta.1")));
        assertEquals(Optional.of(v("12.0.0-beta.2")), BomRelease.nextVersion(Release.Channel.BETA,
                Optional.of(v("12.0.0-beta.1")), Optional.empty(), released, v("12.0.0-beta.3")));
    }

    @Test
    void theFirstBetaBomNeedsTheCoreInTheBetaLine() {
        assertTrue(BomRelease.nextVersion(Release.Channel.BETA, Optional.empty(), Optional.empty(),
                List.of(unit("1.0.0", "1.0.1")), v("11.1.0")).isEmpty());
    }

    @Test
    void betaAfterAStableBomIsThePrereleaseOfTheNextVersion() {
        assertEquals(Optional.of(v("12.1.0-beta.1")), BomRelease.nextVersion(Release.Channel.BETA,
                Optional.of(v("12.0.0")), Optional.of(v("12.0.0")), List.of(unit("1.0.0", "1.1.0-beta.1")),
                v("12.0.0")));
    }

    @Test
    void aBiggerChangeMidLineStartsANewBetaLine() {
        // the BOM is at 12.1.0-beta.2 (stable 12.0.0) and the core goes to 13.0.0-beta.1
        assertEquals(Optional.of(v("13.0.0-beta.1")), BomRelease.nextVersion(Release.Channel.BETA,
                Optional.of(v("12.1.0-beta.2")), Optional.of(v("12.0.0")), List.of(core("12.0.0", "13.0.0-beta.1")),
                v("13.0.0-beta.1")));
        // a patch of a unit stays in the line
        assertEquals(Optional.of(v("12.1.0-beta.3")), BomRelease.nextVersion(Release.Channel.BETA,
                Optional.of(v("12.1.0-beta.2")), Optional.of(v("12.0.0")), List.of(unit("1.0.0", "1.0.1-beta.1")),
                v("12.1.0-beta.2")));
        // graduating takes the bigger line too
        assertEquals(Optional.of(v("13.0.0")), BomRelease.nextVersion(Release.Channel.GRADUATE,
                Optional.of(v("12.1.0-beta.2")), Optional.of(v("12.0.0")), List.of(core("12.0.0", "13.0.0")),
                v("13.0.0")));
    }

    @Test
    void graduatingReleasesTheBaseOfThePrerelease() {
        assertEquals(Optional.of(v("12.0.0")), BomRelease.nextVersion(Release.Channel.GRADUATE,
                Optional.of(v("12.0.0-beta.4")), Optional.empty(), List.of(unit("1.0.0-beta.2", "1.0.0")),
                v("12.0.0")));
        assertTrue(BomRelease.nextVersion(Release.Channel.GRADUATE, Optional.of(v("12.0.0")), Optional.of(v("12.0.0")),
                List.of(unit("1.0.0-beta.2", "1.0.0")), v("12.0.0")).isEmpty());
    }
}
