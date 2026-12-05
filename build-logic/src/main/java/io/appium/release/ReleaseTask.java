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
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.UntrackedTask;
import org.gradle.api.tasks.options.Option;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Calculates the next version of every unit from the conventional commits since its last tag, updates the version
 * and the changelog, commits and tags. Pushing and publishing is left to the caller (the release workflow).
 * The result is in {@code build/release}: {@code units.txt} lists {@code unit, version, tag, root} per released unit
 * (tab separated, root is true for the unit of the root settings), {@code <unit>/notes.md} holds the notes.
 */
@UntrackedTask(because = "Changes the git repository")
public abstract class ReleaseTask extends DefaultTask {
    private boolean preview;
    private boolean graduate;
    private String prerelease;
    private List<String> units = new ArrayList<>();

    @Option(option = "preview", description = "Print the next versions and notes without changing anything")
    public void setPreview(boolean preview) {
        this.preview = preview;
    }

    @Option(option = "prerelease", description = "Release the next prerelease of the given kind (only 'beta')")
    public void setPrerelease(String prerelease) {
        this.prerelease = prerelease;
    }

    @Option(option = "graduate", description = "Release the stable version of the current prerelease line")
    public void setGraduate(boolean graduate) {
        this.graduate = graduate;
    }

    @Option(option = "unit", description = "Release only this unit (repeatable); all units by default")
    public void setUnit(List<String> units) {
        this.units = units;
    }

    @Internal
    public abstract Property<ReleaseExtension> getExtension();

    @TaskAction
    public void release() throws IOException {
        if (graduate && prerelease != null) {
            throw new GradleException("--graduate and --prerelease cannot be combined");
        }
        if (prerelease != null && !"beta".equals(prerelease)) {
            throw new GradleException("Only --prerelease=beta is supported, got '" + prerelease + "'");
        }
        Release.Channel channel = graduate ? Release.Channel.GRADUATE
                : prerelease != null ? Release.Channel.BETA : Release.Channel.STABLE;

        List<ReleaseConfig> configs = configs();
        for (String name : units) {
            if (configs.stream().noneMatch(c -> c.unit.equals(name))) {
                throw new GradleException("Unknown unit '" + name + "', known: "
                        + configs.stream().map(c -> c.unit).collect(java.util.stream.Collectors.joining(", ")));
            }
        }
        Path outDir = getProject().getLayout().getBuildDirectory().dir("release").get().getAsFile().toPath();
        Files.createDirectories(outDir);
        Files.deleteIfExists(outDir.resolve("units.txt"));

        StringBuilder summary = new StringBuilder();
        for (ReleaseConfig config : configs) {
            if (!units.isEmpty() && !units.contains(config.unit)) {
                continue;
            }
            Optional<Release.Result> result;
            try {
                Release release = new Release(config);
                if (channel == Release.Channel.STABLE && units.isEmpty() && release.onPrerelease()) {
                    getLogger().warn("{}: skipped, the last tag is a prerelease: graduate it (--graduate) or release "
                            + "it alone (--unit={})", config.unit, config.unit);
                    continue;
                }
                result = release.run(preview, channel);
            } catch (IllegalStateException | IllegalArgumentException e) {
                throw new GradleException(config.unit + ": " + e.getMessage(), e);
            }
            if (result.isEmpty()) {
                getLogger().lifecycle("{}: nothing to release", config.unit);
                continue;
            }
            Release.Result r = result.get();
            Path unitDir = outDir.resolve(config.unit);
            Files.createDirectories(unitDir);
            Files.writeString(unitDir.resolve("notes.md"), r.notes, StandardCharsets.UTF_8);
            summary.append(config.unit).append('\t').append(r.version).append('\t').append(r.tag).append('\t')
                    .append(config == configs.get(0)).append('\n');
            getLogger().lifecycle("{} {} {}\n\n{}", config.unit, r.applied ? "released" : "next release (preview):",
                    r.tag, r.notes);
        }
        if (summary.length() > 0) {
            Files.writeString(outDir.resolve("units.txt"), summary.toString(), StandardCharsets.UTF_8);
        }
    }

    private List<ReleaseConfig> configs() {
        ReleaseExtension ext = getExtension().get();
        Path dir = getProject().getProjectDir().toPath();
        String repoUrl = ext.getRepoUrl().get();
        List<ReleaseConfig> result = new ArrayList<>();
        List<List<String>> unitPaths = new ArrayList<>();
        ext.getUnits().forEach(u -> unitPaths.add(u.getPaths().getOrElse(List.of())));
        // the changes of the other units are not changes of the root unit
        result.add(new ReleaseConfig(dir, ext.getUnitName().get(), ext.getTagPrefix().get(),
                ext.getVersionProperty().get(), ext.getPropertiesFile().get(), ext.getChangelogFile().get(), repoUrl,
                ReleaseConfig.withExclusions(ext.getPaths().getOrElse(List.of()), unitPaths)));
        ext.getUnits().forEach(u -> result.add(new ReleaseConfig(dir, u.getName(), u.getTagPrefix().get(),
                u.getVersionProperty().get(), u.getPropertiesFile().get(), u.getChangelogFile().get(), repoUrl,
                u.getPaths().getOrElse(List.of()))));
        return result;
    }
}
