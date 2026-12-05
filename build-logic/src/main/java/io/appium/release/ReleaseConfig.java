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

import java.nio.file.Path;
import java.util.List;

/** Where the release data lives; one instance describes one release unit. */
final class ReleaseConfig {
    final Path projectDir;
    /** The unit name used in the release commit message. */
    final String unit;
    final String tagPrefix;
    final String versionProperty;
    final String propertiesFile;
    final String changelogFile;
    final String repoUrl;
    /** Only commits touching these paths count for the unit; empty means the whole repository. */
    final List<String> paths;

    ReleaseConfig(Path projectDir, String unit, String tagPrefix, String versionProperty, String propertiesFile,
                  String changelogFile, String repoUrl, List<String> paths) {
        this.projectDir = projectDir;
        this.unit = unit;
        this.tagPrefix = tagPrefix;
        this.versionProperty = versionProperty;
        this.propertiesFile = propertiesFile;
        this.changelogFile = changelogFile;
        this.repoUrl = repoUrl;
        this.paths = paths;
    }

    /** The paths of a unit plus the exclusion of the paths of the other units (their commits are not its changes). */
    static List<String> withExclusions(List<String> own, List<List<String>> others) {
        List<String> result = new java.util.ArrayList<>(own);
        for (List<String> paths : others) {
            for (String path : paths) {
                if (!path.startsWith(":")) {
                    result.add(":(exclude)" + path);
                }
            }
        }
        return result;
    }
}
