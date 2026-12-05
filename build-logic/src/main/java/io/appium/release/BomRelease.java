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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The release of the BOM: no commits of its own, its version follows the units of the run (docs/release.md, "BOM"). */
final class BomRelease {
    static final String UNIT = "bom";
    static final String TAG_PREFIX = "bom-v";

    /** A unit that a run released: its version before (null for its first release) and after. */
    static final class Released {
        final String unit;
        final Version previous;
        final Version next;
        final boolean core;

        Released(String unit, Version previous, Version next, boolean core) {
            this.unit = unit;
            this.previous = previous;
            this.next = next;
            this.core = core;
        }

        Version.Bump bump() {
            if (previous == null) {
                return Version.Bump.MINOR;
            }
            Version from = previous.base();
            Version to = next.base();
            if (!from.bump(Version.Bump.MAJOR).equals(to.bump(Version.Bump.MAJOR))) {
                return core ? Version.Bump.MAJOR : Version.Bump.MINOR;
            }
            return from.bump(Version.Bump.MINOR).equals(to.bump(Version.Bump.MINOR))
                    ? Version.Bump.PATCH : Version.Bump.MINOR;
        }
    }

    private BomRelease() {
    }

    /**
     * @param channel the kind of version of the run
     * @param lastTag the highest {@code bom-v*} tag version, prereleases included
     * @param lastStableTag the highest stable one
     * @param released the units of this run
     * @param core the version of the core after the run
     * @return the version of the BOM, empty when the run releases no BOM
     */
    static Optional<Version> nextVersion(Release.Channel channel, Optional<Version> lastTag,
                                         Optional<Version> lastStableTag, List<Released> released, Version core) {
        if (released.isEmpty()) {
            return Optional.empty();
        }
        switch (channel) {
            case GRADUATE:
                return lastTag.filter(Version::isPrerelease)
                        .map(last -> max(last.base(), target(lastStableTag, last, released)));
            case BETA:
                if (lastTag.isEmpty()) {
                    // the first BOM is the version of the core: it needs the core to be in the beta line
                    return core.isPrerelease() ? Optional.of(core) : Optional.empty();
                }
                Version target = target(lastStableTag, lastTag.get(), released);
                // a bigger change than the line of the last prerelease starts a new line, as for the units
                if (lastTag.get().isPrerelease() && lastTag.get().base().compareTo(target) >= 0) {
                    return Optional.of(lastTag.get().nextPrerelease());
                }
                return Optional.of(target.firstPrerelease("beta"));
            default:
                if (lastTag.isPresent() && lastTag.get().isPrerelease()) {
                    throw new IllegalStateException("The last tag of the BOM is a prerelease: graduate it (--graduate)");
                }
                return Optional.of(lastTag.map(v -> v.bump(highest(released))).orElse(core));
        }
    }

    /** The version that the changes of the run call for: the last stable BOM bumped, or the line of the last tag if none. */
    private static Version target(Optional<Version> lastStableTag, Version lastTag, List<Released> released) {
        return lastStableTag.map(stable -> stable.bump(highest(released))).orElse(lastTag.base());
    }

    private static Version max(Version a, Version b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    private static Version.Bump highest(List<Released> released) {
        Version.Bump result = Version.Bump.PATCH;
        for (Released unit : released) {
            if (unit.bump().compareTo(result) > 0) {
                result = unit.bump();
            }
        }
        return result;
    }

    /** The notes of the BOM release: the coordinates it holds. */
    static String notes(List<String> modules) {
        List<String> lines = new ArrayList<>();
        lines.add("The versions of the modules that were tested together:");
        lines.add("");
        modules.forEach(m -> lines.add("- " + m));
        return String.join("\n", lines) + "\n";
    }
}
