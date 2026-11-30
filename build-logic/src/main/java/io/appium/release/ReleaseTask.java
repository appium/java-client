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
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.UntrackedTask;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.options.Option;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Calculates the next version from the conventional commits since the last tag, updates the version and the
 * changelog, commits and tags. Pushing and publishing is left to the caller (the release workflow).
 */
@UntrackedTask(because = "Changes the git repository")
public abstract class ReleaseTask extends DefaultTask {
    private boolean preview;
    private String releaseVersion;

    @Option(option = "preview", description = "Print the next version and notes without changing anything")
    public void setPreview(boolean preview) {
        this.preview = preview;
    }

    @Input
    public boolean isPreview() {
        return preview;
    }

    @Option(option = "release-version", description = "Release this version instead of the calculated one")
    public void setReleaseVersion(String releaseVersion) {
        this.releaseVersion = releaseVersion;
    }

    @Input
    @Optional
    public String getReleaseVersion() {
        return releaseVersion;
    }

    @Input
    public abstract Property<String> getTagPrefix();

    @Input
    public abstract Property<String> getVersionProperty();

    @Input
    public abstract Property<String> getPropertiesFile();

    @Input
    public abstract Property<String> getChangelogFile();

    @Input
    public abstract Property<String> getRepoUrl();

    @Input
    public abstract ListProperty<String> getPaths();

    @TaskAction
    public void release() throws IOException {
        ReleaseConfig config = new ReleaseConfig(getProject().getProjectDir().toPath(), getTagPrefix().get(),
                getVersionProperty().get(), getPropertiesFile().get(), getChangelogFile().get(),
                getRepoUrl().get(), getPaths().getOrElse(List.of()));
        java.util.Optional<Release.Result> result;
        try {
            result = new Release(config).run(preview, releaseVersion);
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new GradleException(e.getMessage(), e);
        }
        Path outDir = getProject().getLayout().getBuildDirectory().dir("release").get().getAsFile().toPath();
        Files.createDirectories(outDir);
        Files.deleteIfExists(outDir.resolve("version.txt"));
        if (result.isEmpty()) {
            getLogger().lifecycle("Nothing to release: no feat, fix, perf or breaking commits since the last tag.");
            return;
        }
        Release.Result r = result.get();
        Files.writeString(outDir.resolve("notes.md"), r.notes, StandardCharsets.UTF_8);
        Files.writeString(outDir.resolve("version.txt"), r.version, StandardCharsets.UTF_8);
        getLogger().lifecycle("{} {}\n\n{}", r.applied ? "Released" : "Next release (preview):", r.tag, r.notes);
    }
}
