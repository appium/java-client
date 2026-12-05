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

import org.gradle.api.NamedDomainObjectContainer;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;

/** Settings of the {@code release} block: the root settings describe the first unit, {@link #getUnits()} adds more. */
public interface ReleaseExtension {
    /** The name of the unit that the root settings describe. */
    Property<String> getUnitName();

    /** Tag name prefix, e.g. {@code v} for {@code v11.1.0}. */
    Property<String> getTagPrefix();

    /** The property in {@link #getPropertiesFile()} that holds the version. */
    Property<String> getVersionProperty();

    Property<String> getPropertiesFile();

    Property<String> getChangelogFile();

    /** Repository URL used for pull request links in the notes. */
    Property<String> getRepoUrl();

    /** Only commits touching these paths count; empty means the whole repository. */
    ListProperty<String> getPaths();

    /** The other units; they release one after another after the root unit. */
    NamedDomainObjectContainer<ReleaseUnit> getUnits();
}
