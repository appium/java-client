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

import java.io.File;
import java.nio.file.Path;

/** The released version that the API of a module is compared with: the last tag of its unit. */
public final class ApiBaseline {
    private ApiBaseline() {
    }

    /**
     * @param repoDir the repository
     * @param tagPrefix the tag prefix of the unit, e.g. {@code v} or {@code mac2-driver-v}
     * @return the version of the highest tag reachable from HEAD, null if the unit was never released or there is
     *         no git history (a source archive)
     */
    public static String lastVersion(File repoDir, String tagPrefix) {
        Path dir = repoDir.toPath();
        try {
            return new GitRepo(dir).lastTag(tagPrefix).map(t -> t.substring(tagPrefix.length())).orElse(null);
        } catch (IllegalStateException e) {
            return null;
        }
    }
}
