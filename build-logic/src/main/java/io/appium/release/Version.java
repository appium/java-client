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

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A {@code major.minor.patch} version with an optional {@code -<id>.<number>} prerelease, e.g. {@code 12.0.0-beta.3}. */
final class Version implements Comparable<Version> {
    enum Bump { PATCH, MINOR, MAJOR }

    private static final Pattern PATTERN = Pattern.compile("^(\\d+)\\.(\\d+)\\.(\\d+)(?:-([A-Za-z]+)\\.(\\d+))?$");

    private final int major;
    private final int minor;
    private final int patch;
    private final String preId;
    private final int preNumber;

    private Version(int major, int minor, int patch, String preId, int preNumber) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.preId = preId;
        this.preNumber = preNumber;
    }

    static Version parse(String value) {
        Matcher m = PATTERN.matcher(value.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Not a major.minor.patch[-id.number] version: '" + value + "'");
        }
        return new Version(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)),
                m.group(4), m.group(4) == null ? 0 : Integer.parseInt(m.group(5)));
    }

    boolean isPrerelease() {
        return preId != null;
    }

    String preId() {
        return preId;
    }

    /** The version without the prerelease part. */
    Version base() {
        return new Version(major, minor, patch, null, 0);
    }

    /** The stable version bumped by the given level; a prerelease part is dropped first. */
    Version bump(Bump bump) {
        switch (bump) {
            case MAJOR:
                return new Version(major + 1, 0, 0, null, 0);
            case MINOR:
                return new Version(major, minor + 1, 0, null, 0);
            default:
                return new Version(major, minor, patch + 1, null, 0);
        }
    }

    /** The first prerelease of this version's base, e.g. {@code 12.0.0-beta.1}. */
    Version firstPrerelease(String id) {
        return new Version(major, minor, patch, id, 1);
    }

    /** The next prerelease with the same id, e.g. {@code 12.0.0-beta.4} after {@code 12.0.0-beta.3}. */
    Version nextPrerelease() {
        if (!isPrerelease()) {
            throw new IllegalStateException(this + " is not a prerelease");
        }
        return new Version(major, minor, patch, preId, preNumber + 1);
    }

    @Override
    public int compareTo(Version other) {
        if (major != other.major) {
            return Integer.compare(major, other.major);
        }
        if (minor != other.minor) {
            return Integer.compare(minor, other.minor);
        }
        if (patch != other.patch) {
            return Integer.compare(patch, other.patch);
        }
        if (isPrerelease() != other.isPrerelease()) {
            return isPrerelease() ? -1 : 1; // 12.0.0-beta.1 < 12.0.0
        }
        if (!isPrerelease()) {
            return 0;
        }
        int byId = preId.compareTo(other.preId);
        return byId != 0 ? byId : Integer.compare(preNumber, other.preNumber);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Version && compareTo((Version) o) == 0;
    }

    @Override
    public int hashCode() {
        return ((major * 1_000_003 + minor * 1009 + patch) * 31 + (preId == null ? 0 : preId.hashCode())) * 31
                + preNumber;
    }

    @Override
    public String toString() {
        String base = major + "." + minor + "." + patch;
        return isPrerelease() ? base + "-" + preId + "." + preNumber : base;
    }
}
