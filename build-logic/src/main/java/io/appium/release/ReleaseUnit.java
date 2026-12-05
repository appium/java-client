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

import org.gradle.api.Named;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;

/** One independently versioned unit of the build, e.g. a driver module; the name is the unit name. */
public interface ReleaseUnit extends Named {
    /** Tag name prefix, e.g. {@code mac2-driver-v} for {@code mac2-driver-v1.0.0}. */
    Property<String> getTagPrefix();

    /** The property in the properties file that holds the version of the unit. */
    Property<String> getVersionProperty();

    Property<String> getPropertiesFile();

    Property<String> getChangelogFile();

    /** Only commits touching these paths count; pathspecs like {@code :(exclude)dir} are allowed. */
    ListProperty<String> getPaths();
}
