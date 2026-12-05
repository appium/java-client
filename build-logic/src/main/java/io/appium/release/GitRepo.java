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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Thin wrapper over the {@code git} command line. */
final class GitRepo {
    private static final String FIELD = "\u001f";
    private static final String RECORD = "\u001e";

    private final Path dir;

    GitRepo(Path dir) {
        this.dir = dir;
    }

    /** The highest {@code <prefix>x.y.z} tag reachable from HEAD; prerelease tags are ignored. */
    Optional<String> lastReleaseTag(String prefix) {
        return highestTag(prefix, false);
    }

    /** The highest {@code <prefix>x.y.z[-id.n]} tag reachable from HEAD, prereleases included. */
    Optional<String> lastTag(String prefix) {
        return highestTag(prefix, true);
    }

    private Optional<String> highestTag(String prefix, boolean prereleases) {
        Pattern pattern = Pattern.compile("^" + Pattern.quote(prefix)
                + "(\\d+\\.\\d+\\.\\d+" + (prereleases ? "(?:-[A-Za-z]+\\.\\d+)?" : "") + ")$");
        return lines(run("tag", "--merged", "HEAD", "--list", prefix + "*")).stream()
                .filter(t -> pattern.matcher(t).matches())
                .max((a, b) -> Version.parse(a.substring(prefix.length()))
                        .compareTo(Version.parse(b.substring(prefix.length()))));
    }

    /**
     * Conventional commits in {@code <tag>..HEAD} (everything when the tag is null) touching the paths (all when
     * empty; pathspecs like {@code :(exclude)dir} are allowed), newest first. The release commits are skipped.
     */
    List<ConventionalCommit> commitsSince(String tag, List<String> paths) {
        List<String> args = new ArrayList<>(List.of("log", "--format=%s" + FIELD + "%b" + RECORD));
        if (tag != null) {
            args.add(tag + "..HEAD");
        }
        if (!paths.isEmpty()) {
            args.add("--");
            if (paths.stream().allMatch(p -> p.startsWith(":(exclude)") || p.startsWith(":!"))) {
                args.add(".");
            }
            args.addAll(paths);
        }
        List<ConventionalCommit> result = new ArrayList<>();
        for (String record : run(args.toArray(new String[0])).split(RECORD)) {
            if (record.isBlank()) {
                continue;
            }
            String[] parts = record.strip().split(FIELD, 2);
            ConventionalCommit.parse(parts[0], parts.length > 1 ? parts[1] : "")
                    .filter(c -> !("chore".equals(c.type()) && "release".equals(c.scope())))
                    .ifPresent(result::add);
        }
        return result;
    }

    boolean isClean() {
        return run("status", "--porcelain").isBlank();
    }

    boolean hasTag(String tag) {
        return !run("tag", "--list", tag).isBlank();
    }

    void commit(String message, List<String> files) {
        List<String> add = new ArrayList<>(List.of("add", "--"));
        add.addAll(files);
        run(add.toArray(new String[0]));
        run("commit", "-m", message);
    }

    void tag(String name) {
        run("tag", name);
    }

    private static List<String> lines(String text) {
        List<String> result = new ArrayList<>();
        for (String line : text.split("\n")) {
            if (!line.isBlank()) {
                result.add(line.trim());
            }
        }
        return result;
    }

    private String run(String... args) {
        List<String> command = new ArrayList<>();
        command.add("git");
        command.addAll(List.of(args));
        try {
            Process process = new ProcessBuilder(command).directory(dir.toFile()).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (process.waitFor() != 0) {
                throw new IllegalStateException("'" + String.join(" ", command) + "' failed:\n" + output);
            }
            return output;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot run git", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted", e);
        }
    }
}
