/*
 * Copyright (c) 2021-2026 CleanroomMC contributors
 *
 * This file is licensed under the CleanroomMC License Version 1.0.
 * See the applicable LICENSE file in this directory or a parent directory
 * for the full licence terms.
 *
 * This is visible-source software and is not open-source software.
 */

package com.cleanroommc.conventions;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

@CacheableTask
public abstract class GenerateCheckstyleConfigTask extends DefaultTask {

    static final String NAME = "generateConventionsCheckstyleConfig";

    @Input
    public abstract Property<String> getContents();

    @Internal
    public abstract ConfigurableFileCollection getHeaderExempt();

    @Internal
    public abstract DirectoryProperty getProjectDirectory();

    @Input
    public SortedSet<String> getHeaderExemptPaths() {
        Path projectDirectory = getProjectDirectory().getAsFile().get().toPath();
        return getHeaderExempt()
                .getFiles()
                .stream()
                .map(file -> projectDirectory.relativize(file.toPath()).toString().replace(File.separatorChar, '/'))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    @OutputFile
    public abstract RegularFileProperty getOutputFile();

    @TaskAction
    public final void generate() throws IOException {
        Path output = getOutputFile().getAsFile().get().toPath();
        Files.createDirectories(output.getParent());
        Files.writeString(output, ConventionsFile.exemptFromHeader(getContents().get(), getHeaderExemptPaths()),
                StandardCharsets.UTF_8);
    }

}
