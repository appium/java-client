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

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.UntrackedTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Checks the reports of the {@code japicmp} tasks of the modules: a unit whose API changed incompatibly since its last
 * stable release needs a breaking commit, otherwise the release would be a minor or a patch that breaks its users.
 */
@UntrackedTask(because = "Reads the git history and the reports of other tasks")
public abstract class ApiCompatibilityTask extends DefaultTask {
    @Internal
    public abstract Property<ReleaseExtension> getExtension();

    @TaskAction
    public void check() throws IOException {
        Project root = getProject();
        List<ReleaseConfig> configs = ReleaseConfig.all(root.getProjectDir().toPath(), getExtension().get());
        List<String> problems = new ArrayList<>();
        for (ReleaseConfig config : configs) {
            GitRepo git = new GitRepo(config.projectDir);
            Optional<String> lastTag = git.lastTag(config.tagPrefix);
            if (lastTag.isEmpty()) {
                getLogger().lifecycle("{}: never released, nothing to compare with", config.unit);
                continue;
            }
            List<String> incompatible = new ArrayList<>();
            for (Project module : modulesOf(root, config, configs)) {
                File report = module.getLayout().getBuildDirectory().file("reports/japicmp/japicmp.xml").get()
                        .getAsFile();
                if (report.exists()) {
                    incompatible.addAll(ApiCompatibility.incompatibleClasses(report));
                } else {
                    getLogger().warn("{}: no japicmp report in {}, not compared", config.unit, module.getPath());
                }
            }
            if (incompatible.isEmpty()) {
                getLogger().lifecycle("{}: the API is compatible with {}", config.unit, lastTag.get());
                continue;
            }
            Version last = Version.parse(lastTag.get().substring(config.tagPrefix.length()));
            Optional<String> why = ApiCompatibility.undeclared(last, git.commitsSince(lastTag.get(), config.paths));
            String classes = incompatible.size() + " classes, e.g. " + String.join(", ",
                    incompatible.subList(0, Math.min(5, incompatible.size())));
            if (why.isPresent()) {
                problems.add(config.unit + ": incompatible changes (" + classes + ") but " + why.get());
            } else {
                getLogger().lifecycle("{}: incompatible changes ({}) are announced", config.unit, classes);
            }
        }
        if (!problems.isEmpty()) {
            throw new GradleException("Undeclared API changes:\n  " + String.join("\n  ", problems));
        }
    }

    /** The project of a unit: the root unit is the core and its Selenium bridge, any other one is a module. */
    private static List<Project> modulesOf(Project root, ReleaseConfig config, List<ReleaseConfig> configs) {
        if (config == configs.get(0)) {
            List<Project> result = new ArrayList<>(List.of(root));
            Project bridge = root.findProject(":selenium-bridge");
            if (bridge != null) {
                result.add(bridge);
            }
            return result;
        }
        Project module = root.findProject(":" + config.unit);
        if (module == null) {
            root.getLogger().warn("{}: no project of this name, not compared", config.unit);
            return List.of();
        }
        return List.of(module);
    }
}
