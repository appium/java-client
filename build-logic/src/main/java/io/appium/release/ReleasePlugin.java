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

import org.gradle.api.Plugin;
import org.gradle.api.Project;

/** Adds the {@code release} task and extension to the root project. */
public class ReleasePlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        ReleaseExtension ext = project.getExtensions().create("release", ReleaseExtension.class);
        ext.getTagPrefix().convention("v");
        ext.getPropertiesFile().convention("gradle.properties");
        ext.getChangelogFile().convention("CHANGELOG.md");

        project.getTasks().register("release", ReleaseTask.class, task -> {
            task.setGroup("release");
            task.setDescription("Calculates the next version from the commits, updates the changelog, commits and tags");
            task.getTagPrefix().set(ext.getTagPrefix());
            task.getVersionProperty().set(ext.getVersionProperty());
            task.getPropertiesFile().set(ext.getPropertiesFile());
            task.getChangelogFile().set(ext.getChangelogFile());
            task.getRepoUrl().set(ext.getRepoUrl());
            task.getPaths().set(ext.getPaths());
        });
    }
}
