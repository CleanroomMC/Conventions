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
import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileCollection;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.Provider;
import org.gradle.api.services.ServiceReference;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.UntrackedTask;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Prepends the selected license header to every Java source that does not already start with it, and advances the
 * copyright year of the root {@code LICENSE} and {@code HEADER} when the year is all that differs.
 */
@UntrackedTask(because = "The task writes into its source files in place")
public abstract class ApplyLicenseHeaderTask extends DefaultTask {

    static final String NAME = "applyLicenseHeader";

    static void register(Project project, LicenseMode license) {
        ConventionsExtension conventions = ConventionsExtension.register(project);
        Provider<CopyrightNotice> rootNotice = CopyrightNotice.provider(project, project.getRootProject());
        project.getGradle()
                .getSharedServices()
                .registerIfAbsent(ExtractConventionsTask.WRITTEN_FILES_SERVICE,
                        ExtractConventionsTask.WrittenFiles.class);
        project.getTasks().register(NAME, ApplyLicenseHeaderTask.class, task -> {
            task.setGroup("formatting");
            task.setDescription("Prepends the selected license header to Java sources that lack it.");
            task.getSource().from(project.provider(() -> sources(project, conventions.getHeader())));
            task.getHeader().convention(CopyrightNotice.provider(project).map(license::javaHeader));
            task.getHeaderPattern().convention(conventions.getAuthor().map(license::javaHeaderPattern));
            task.getNoticeDirectory().convention(project.getRootProject().getLayout().getProjectDirectory());
            task.getNotices().put("LICENSE", rootNotice.map(license::licenseText));
            task.getNotices().put("HEADER", rootNotice.map(license::headerText));
            task.getNoticePatterns().put("LICENSE", conventions.getAuthor().map(license::licensePattern));
            task.getNoticePatterns().put("HEADER", conventions.getAuthor().map(license::headerPattern));
            task.getExplicitYear().convention(conventions.getBeginFrom().map(_ -> true).orElse(false));
        });
    }

    static FileCollection skipped(Project project, ConventionsExtension.HeaderExtension header) {
        FileCollection files = project.files();
        JavaPluginExtension java = project.getExtensions().findByType(JavaPluginExtension.class);
        if (java == null) {
            return files;
        }
        Path buildDirectory = project.getLayout().getBuildDirectory().get().getAsFile().toPath();
        for (SourceSet sourceSet : java.getSourceSets()) {
            files = files.plus(sourceSet.getAllJava()
                            .filter(file -> file.getName().endsWith(".java")
                                    && !file.toPath().startsWith(buildDirectory)));
        }
        return files.minus(sources(project, header));
    }

    private static FileCollection sources(Project project, ConventionsExtension.HeaderExtension header) {
        FileCollection files = project.files();
        JavaPluginExtension java = project.getExtensions().findByType(JavaPluginExtension.class);
        if (java == null) {
            return files;
        }
        List<String> selected = header.getSourceSets().get();
        Path buildDirectory = project.getLayout().getBuildDirectory().get().getAsFile().toPath();
        for (SourceSet sourceSet : java.getSourceSets()) {
            if (selected.isEmpty() || selected.contains(sourceSet.getName())) {
                files = files.plus(sourceSet.getAllJava()
                                .matching(patterns -> patterns.include(header.getIncludes().get())
                                        .exclude(header.getExcludes().get()))
                                .filter(file -> file.getName().endsWith(".java")
                                        && !file.toPath().startsWith(buildDirectory)));
            }
        }
        return files;
    }

    @Internal
    public abstract ConfigurableFileCollection getSource();

    @Input
    public abstract Property<String> getHeader();

    @Input
    public abstract Property<String> getHeaderPattern();

    @Internal
    public abstract DirectoryProperty getNoticeDirectory();

    @Input
    public abstract MapProperty<String, String> getNotices();

    @Input
    public abstract MapProperty<String, String> getNoticePatterns();

    @Input
    public abstract Property<Boolean> getExplicitYear();

    @ServiceReference(ExtractConventionsTask.WRITTEN_FILES_SERVICE)
    public abstract Property<ExtractConventionsTask.WrittenFiles> getWrittenFiles();

    @TaskAction
    public final void apply() throws IOException {
        Pattern pattern = Pattern.compile(getHeaderPattern().get(), Pattern.MULTILINE);
        String header = getHeader().get() + "\n\n";
        int applied = 0;
        for (File file : getSource()) {
            Path path = file.toPath();
            String source = Files.readString(path, StandardCharsets.UTF_8);
            if (source.startsWith("\uFEFF")) {
                source = source.substring(1);
            }
            if (!pattern.matcher(source.replace("\r\n", "\n")).lookingAt()) {
                String separated = source.contains("\r\n") ? header.replace("\n", "\r\n") : header;
                Files.writeString(path, separated + source, StandardCharsets.UTF_8);
                applied++;
            }
        }
        getLogger().lifecycle("Applied the license header to {} file(s).", applied);
        ExtractConventionsTask.WrittenFiles written = getWrittenFiles().get();
        synchronized (written) {
            advanceNotices(written);
        }
    }

    private void advanceNotices(ExtractConventionsTask.WrittenFiles written) throws IOException {
        Path directory = getNoticeDirectory().getAsFile().get().toPath().toAbsolutePath().normalize();
        Map<String, String> patterns = getNoticePatterns().get();
        for (Map.Entry<String, String> notice : getNotices().get().entrySet()) {
            Path target = directory.resolve(notice.getKey());
            if (!Files.isRegularFile(target)) {
                continue;
            }
            String actual = CheckLicenseTask.normalize(Files.readString(target, StandardCharsets.UTF_8));
            String current = notice.getValue();
            if (actual.equals(CheckLicenseTask.normalize(current))
                    || !Pattern.compile(patterns.get(notice.getKey())).matcher(actual).matches()) {
                continue;
            }
            switch (written.claim(target, new ExtractConventionsTask.WrittenFiles.Claim(getPath(), current,
                            getExplicitYear().get()))) {
                case WRITE -> {
                    Files.writeString(target, current, StandardCharsets.UTF_8);
                    getLogger().lifecycle("Advanced the copyright year in {}.", target);
                }
                case CONFLICT ->
                        throw new GradleException(written.holder(target) + " and " + getPath()
                                        + " want different contents for " + target
                                        + ". Align their license, author and " + "beginFrom.");
                default -> { }
            }
        }
    }

}
