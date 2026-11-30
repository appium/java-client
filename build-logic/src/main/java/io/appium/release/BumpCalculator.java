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

import java.util.List;
import java.util.Optional;

/** Derives the version bump from the commits: breaking -> major, feat -> minor, fix/perf/revert/refactor/chore -> patch. */
final class BumpCalculator {
    private BumpCalculator() {
    }

    /** Empty when no commit is worth a release (docs, dependency bumps, CI, tests, ...). */
    static Optional<Version.Bump> calculate(List<ConventionalCommit> commits) {
        Version.Bump result = null;
        for (ConventionalCommit commit : commits) {
            Version.Bump bump = bumpOf(commit);
            if (bump != null && (result == null || bump.compareTo(result) > 0)) {
                result = bump;
            }
        }
        return Optional.ofNullable(result);
    }

    private static Version.Bump bumpOf(ConventionalCommit commit) {
        if (commit.breaking()) {
            return Version.Bump.MAJOR;
        }
        switch (commit.type()) {
            case "feat":
                return Version.Bump.MINOR;
            case "fix":
            case "perf":
            case "revert":
            case "refactor":
            case "chore":
                return Version.Bump.PATCH;
            default:
                return null;
        }
    }
}
