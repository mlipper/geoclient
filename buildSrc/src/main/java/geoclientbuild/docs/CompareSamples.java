/*
 * Copyright 2013-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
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
package geoclientbuild.docs;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

/**
 * Logs a prominent warning if the structure of newly generated samples differs
 * from the samples committed to the repository. Differences are not errors, so
 * the build does not fail. Values are ignored; see {@link SampleStructure}.
 * <p>
 * The following are reported: committed samples which are no longer generated,
 * generated samples which are not committed, and fields which are missing from
 * or new in the generated version of a committed sample. The committed samples
 * are never modified; use the <code>refreshSamples</code> task for that.
 * <p>
 * The generated samples are the output of the <code>generateSamples</code> task,
 * so Geosupport is only needed when that task actually has to generate them. This
 * task has no up-to-date check so the warning is repeated on every run.
 *
 * @see DocumentationPlugin
 */
abstract public class CompareSamples extends DefaultTask {

    /** The committed samples. */
    @InputDirectory
    @PathSensitive(PathSensitivity.RELATIVE)
    abstract public DirectoryProperty getExpected();

    /** The newly generated samples. */
    @InputDirectory
    @PathSensitive(PathSensitivity.RELATIVE)
    abstract public DirectoryProperty getActual();

    /**
     * If set, the differences are written to this file, which is created empty if
     * there are none. Lets CI report differences outside of the build log.
     */
    @Optional
    @OutputFile
    abstract public RegularFileProperty getReportFile();

    public CompareSamples() {
        // Differences are only warned about, so the task must run every time to repeat the warning.
        getOutputs().upToDateWhen(task -> false);
    }

    @TaskAction
    public void compare() {
        Path expectedDir = getExpected().get().getAsFile().toPath();
        Path actualDir = getActual().get().getAsFile().toPath();
        Set<String> expectedNames = fileNames(expectedDir);
        Set<String> actualNames = fileNames(actualDir);
        List<String> problems = new ArrayList<>();
        for (String name : expectedNames) {
            if (!actualNames.contains(name)) {
                problems.add(name + ": no longer generated");
            }
        }
        for (String name : actualNames) {
            if (!expectedNames.contains(name)) {
                problems.add(name + ": not committed");
            }
            else {
                for (String difference : SampleStructure.differences(read(expectedDir.resolve(name)),
                    read(actualDir.resolve(name)))) {
                    problems.add(name + ": " + difference);
                }
            }
        }
        writeReport(problems);
        if (!problems.isEmpty()) {
            String banner = "*".repeat(78);
            getLogger().warn(
                "\n{}\n*** WARNING: the committed samples in {} are out of date.\n"
                        + "*** Run the refreshSamples task, review the changes and commit the result.\n{}\n{}\n",
                banner, expectedDir, problems.stream().map(p -> "  " + p).collect(Collectors.joining("\n")), banner);
        }
    }

    private void writeReport(List<String> problems) {
        if (!getReportFile().isPresent()) {
            return;
        }
        Path report = getReportFile().get().getAsFile().toPath();
        try {
            Files.createDirectories(report.getParent());
            Files.write(report, problems, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Set<String> fileNames(Path dir) {
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(Files::isRegularFile).map(p -> p.getFileName().toString()).collect(
                Collectors.toCollection(TreeSet::new));
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
