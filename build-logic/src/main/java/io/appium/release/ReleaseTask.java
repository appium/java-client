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
        if (channel == Release.Channel.STABLE) {
            // the units would go out without a BOM to name them
            new GitRepo(configs.get(0).projectDir).lastTag(BomRelease.TAG_PREFIX)
                    .filter(t -> Version.parse(t.substring(BomRelease.TAG_PREFIX.length())).isPrerelease())
                    .ifPresent(t -> {
                        throw new GradleException("The last tag of the BOM is " + t + ", a prerelease: graduate it "
                                + "(--graduate on master) before a stable release");
                    });
        }
        Path outDir = getProject().getLayout().getBuildDirectory().dir("release").get().getAsFile().toPath();
        Files.createDirectories(outDir);
        Files.deleteIfExists(outDir.resolve("units.txt"));

        StringBuilder summary = new StringBuilder();
        List<BomRelease.Released> released = new ArrayList<>();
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
            released.add(new BomRelease.Released(config.unit, r.previous == null ? null : Version.parse(r.previous),
                    Version.parse(r.version), config == configs.get(0)));
            Path unitDir = outDir.resolve(config.unit);
            Files.createDirectories(unitDir);
            Files.writeString(unitDir.resolve("notes.md"), r.notes, StandardCharsets.UTF_8);
            summary.append(config.unit).append('\t').append(r.version).append('\t').append(r.tag).append('\t')
                    .append(config == configs.get(0)).append('\n');
            getLogger().lifecycle("{} {} {}\n\n{}", config.unit, r.applied ? "released" : "next release (preview):",
                    r.tag, r.notes);
        }
        if (!released.isEmpty()) {
            releaseBom(configs, released, channel, outDir, summary);
        }
        if (summary.length() > 0) {
            Files.writeString(outDir.resolve("units.txt"), summary.toString(), StandardCharsets.UTF_8);
        }
    }

    /** The BOM follows the units of the run: it has no commit, only a tag (and the notes with its modules). */
    private void releaseBom(List<ReleaseConfig> configs, List<BomRelease.Released> released, Release.Channel channel,
                            Path outDir, StringBuilder summary) throws IOException {
        GitRepo git = new GitRepo(configs.get(0).projectDir);
        Optional<Version> lastTag = git.lastTag(BomRelease.TAG_PREFIX)
                .map(t -> Version.parse(t.substring(BomRelease.TAG_PREFIX.length())));
        Optional<Version> lastStable = git.lastReleaseTag(BomRelease.TAG_PREFIX)
                .map(t -> Version.parse(t.substring(BomRelease.TAG_PREFIX.length())));
        List<String> modules = new ArrayList<>();
        Version core = null;
        for (ReleaseConfig config : configs) {
            Version version = released.stream().filter(r -> r.unit.equals(config.unit)).map(r -> r.next).findFirst()
                    .orElseGet(() -> Version.parse(new Release(config).currentVersion()));
            if (config == configs.get(0)) {
                core = version;
                modules.add("io.appium:java-client:" + version);
                modules.add("io.appium:java-client-selenium-bridge:" + version);
            } else {
                modules.add("io.appium:" + config.unit + ":" + version);
            }
        }
        Optional<Version> next = BomRelease.nextVersion(channel, lastTag, lastStable, released, core);
        if (next.isEmpty()) {
            getLogger().lifecycle("{}: nothing to release", BomRelease.UNIT);
            return;
        }
        String tag = BomRelease.TAG_PREFIX + next.get();
        if (git.hasTag(tag)) {
            throw new GradleException(BomRelease.UNIT + ": The tag " + tag + " already exists");
        }
        String notes = BomRelease.notes(modules);
        Path unitDir = outDir.resolve(BomRelease.UNIT);
        Files.createDirectories(unitDir);
        Files.writeString(unitDir.resolve("notes.md"), notes, StandardCharsets.UTF_8);
        if (!preview) {
            git.tag(tag);
        }
        summary.append(BomRelease.UNIT).append('\t').append(next.get()).append('\t').append(tag).append('\t')
                .append(false).append('\n');
        getLogger().lifecycle("{} {} {}\n\n{}", BomRelease.UNIT, preview ? "next release (preview):" : "released",
                tag, notes);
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
