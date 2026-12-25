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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ConventionsPluginFunctionalTest {

    private static final List<String> GITHUB_ENVIRONMENT = List.of("GITHUB_ACTIONS", "GITHUB_REF_TYPE",
            "GITHUB_REF_NAME", "GITHUB_HEAD_REF", "GITHUB_RUN_NUMBER");

    @TempDir Path projectDir;

    private static String javaSource(String body) {
        return javaSource(LicenseMode.VISIBLE, body);
    }

    private static String javaSource(LicenseMode license, String body) {
        return javaSource(license, CopyrightNotice.current(), body);
    }

    private static String javaSource(LicenseMode license, CopyrightNotice notice, String body) {
        return license.javaHeader(notice) + "\n\n" + body;
    }

    private static String printToolchain() {
        return """
               tasks.register('printToolchain') {
                   def version = java.toolchain.languageVersion.get().asInt()
                   doLast { println "toolchain=$version" }
               }
               """;
    }

    private static String printTestDependencies() {
        return """
               tasks.register('printTestDependencies') {
                   def coordinates = configurations.testImplementation.dependencies.collect {
                       [it.group, it.name, it.version].findAll { part -> part != null }.join(':')
                   }
                   doLast { coordinates.each { println "dependency=$it" } }
               }
               """;
    }

    private static String printBenchmarking() {
        return """
               tasks.register('printBenchmarking') {
                   def sourceSet = sourceSets.findByName('benchmark')
                   def tasksPresent = ['benchmark', 'jcstress'].every { tasks.findByName(it) != null }
                   def present = sourceSet != null && tasksPresent ? 'present' : 'absent'
                   doLast { println "benchmarking=$present" }
               }
               """;
    }

    private static String printBenchmarkDependencies() {
        return """
               tasks.register('printBenchmarkDependencies') {
                   def implementation = configurations.benchmarkImplementation.dependencies
                   def annotationProcessor = configurations.benchmarkAnnotationProcessor.dependencies
                   def coordinates = (implementation + annotationProcessor).collect {
                       [it.group, it.name, it.version].findAll { part -> part != null }.join(':')
                   }
                   doLast { coordinates.each { println "dependency=$it" } }
               }
               """;
    }

    private static String printPublications() {
        return """
               tasks.register('printPublications') {
                   def names = publishing.publications.names.join(',')
                   doLast { println "publications=[$names]" }
               }
               """;
    }

    private static String printMods() {
        return """
               tasks.register('printMods') {
                   def present = conventions.extensions.findByName('mods') != null ? 'present' : 'absent'
                   doLast { println "mods=$present" }
               }
               """;
    }

    private static String printModFile() {
        return """
               tasks.register('printModFile') {
                   def file = publishMods.file
                   // The real publish task takes the file as an input, which is what carries the producing task with it.
                   inputs.files(file)
                   doLast { println "modFile=${file.get().asFile.name}" }
               }
               """;
    }

    private static String printChangelog() {
        return """
               tasks.register('printChangelog') {
                   def changelog = publishMods.changelog
                   doLast { println "changelog=${changelog.get()}" }
               }
               """;
    }

    private static String printGroup() {
        return """
               tasks.register('printGroup') {
                   def value = project.group
                   doLast { println "group=$value" }
               }
               """;
    }

    private static String printCompileOnly() {
        return """
               tasks.register('printCompileOnly') {
                   def coordinates = configurations.compileOnly.dependencies.collect {
                       [it.group, it.name, it.version].findAll { part -> part != null }.join(':')
                   }
                   doLast { coordinates.each { println "dependency=$it" } }
               }
               """;
    }

    private static String printManifest() {
        return """
               tasks.named('jar').configure {
                   doLast {
                       def file = archiveFile.get().asFile
                       def attrs = new java.util.jar.JarFile(file).manifest.mainAttributes
                       println "title=${attrs.getValue('Implementation-Title')}"
                       println "version=${attrs.getValue('Implementation-Version')}"
                       println "vendor=${attrs.getValue('Implementation-Vendor')}"
                       println "vendorId=${attrs.getValue('Implementation-Vendor-Id')}"
                       println "specVendor=${attrs.getValue('Specification-Vendor')}"
                   }
               }
               """;
    }

    private static String printSettings(String what) {
        return """
               plugins {
                   id 'com.cleanroommc.conventions.settings'
               }
               rootProject.name = 'conventions-under-test'
               gradle.settingsEvaluated { s ->
                   if ('foojay'.equals('%s')) {
                       println "foojay=${s.pluginManager.hasPlugin('org.gradle.toolchains.foojay-resolver-convention')}"
                   }
               }
               """.formatted(what);
    }

    @Test
    void formatJRunsFromThePackedStyleWithoutAnyFileOnDisk() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'", "");
        Path source = projectDir.resolve("src/main/java/example/Example.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source,
                "package example;\n\npublic class Example {\n            void run() {\n            }\n}\n");

        run("formatJavaApply");

        assertThat(Files.readString(source)).contains("\n    void run() {");
        assertThat(projectDir.resolve("formatj.toml")).doesNotExist();
    }

    @Test
    void aFullBuildLeavesTheProjectDirectoryAlone() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");

        run("assemble");

        assertThat(projectDir.resolve("checkstyle.xml")).doesNotExist();
        assertThat(projectDir.resolve("formatj.toml")).doesNotExist();
        assertThat(projectDir.resolve("cliff.toml")).doesNotExist();
        assertThat(projectDir.resolve("LICENSE")).doesNotExist();
        assertThat(projectDir.resolve("HEADER")).doesNotExist();
        assertThat(projectDir.resolve(".editorconfig")).doesNotExist();
        assertThat(projectDir.resolve(".gitattributes")).doesNotExist();
        assertThat(projectDir.resolve(".gitignore")).doesNotExist();
    }

    @Test
    void aggregatePluginAppliesTokenEnvoy() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'",
                """
                tokenEnvoy {
                    set 'VERSION', '1.2.3'
                }
                """);
        Path resource = projectDir.resolve("src/main/resources/version.txt");
        Files.createDirectories(resource.getParent());
        Files.writeString(resource, "version=@{VERSION}\n");

        run("processResources");

        assertThat(Files.readString(
                projectDir.resolve("build/resources/main/version.txt"))).isEqualTo("version=1.2.3\n");
    }

    @Test
    void tokenEnvoyReplacesTokensInCompiledClasses() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'",
                """
                tokenEnvoy {
                    set 'VERSION', '1.2.3'
                }
                """);
        javaFile("src/main/java/example/Example.java",
                "package example;\n\npublic class Example {\n\n"
                        + "    public static final String VERSION = \"@{VERSION}\";\n\n}\n");

        run("compileJava");

        assertThat(Files.readAllBytes(projectDir.resolve("build/classes/java/main/example/Example.class")))
                .asString(StandardCharsets.ISO_8859_1)
                .contains("1.2.3")
                .doesNotContain("@{VERSION}");
    }

    @Test
    void java8ProjectsCompileTestAndCheckWithTokenEnvoy() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'",
                """
                tokenEnvoy {
                    set 'VERSION', '1.2.3'
                }
                """
                        + printTestDependencies());
        property("conventions.javaMajor = 8");
        javaFile("src/main/java/example/Example.java",
                "package example;\n\npublic final class Example {\n\n"
                        + "    public static final String VERSION = \"@{VERSION}\";\n\n    private Example() { }\n\n"
                        + "}\n");
        javaFile("src/test/java/example/ExampleTest.java",
                """
                package example;

                import org.junit.jupiter.api.Test;

                import static org.assertj.core.api.Assertions.assertThat;

                class ExampleTest {

                    @Test
                    void replacesTheToken() {
                        assertThat(Example.VERSION).isEqualTo("1.2.3");
                    }

                }
                """);

        String output = run("printTestDependencies", "test", "checkstyleMain", "checkstyleTest").getOutput();

        assertThat(output).contains("org.junit:junit-bom:5.14.4", "org.mockito:mockito-core:4.11.0");
        byte[] example = Files.readAllBytes(projectDir.resolve("build/classes/java/main/example/Example.class"));
        assertThat((example[6] & 255) << 8 | example[7] & 255).isEqualTo(52);
    }

    @Test
    void extractConventionsWritesPackedFiles() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        Files.writeString(projectDir.resolve(".gitignore"),
                "# >>> cleanroom-conventions\nold/\n# <<< cleanroom-conventions\nmine.iml\n");

        run("extractConventions");

        assertThat(projectDir.resolve("checkstyle.xml")).exists();
        assertThat(projectDir.resolve("formatj.toml")).exists();
        assertThat(projectDir.resolve("cliff.toml")).exists();
        assertThat(Files.readString(projectDir.resolve("LICENSE"))).contains("CleanroomMC License");
        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("CleanroomMC License Version 1.0");
        assertThat(projectDir.resolve(".editorconfig")).exists();
        assertThat(projectDir.resolve(".gitattributes")).exists();
        String gitignore = Files.readString(projectDir.resolve(".gitignore"));
        assertThat(gitignore).contains("# >>> cleanroom-conventions");
        assertThat(gitignore).contains("mine.iml");
        assertThat(gitignore).contains(".gradle/");
        assertThat(gitignore).doesNotContain("old/");
        assertThat(run("assemble").getOutput()).doesNotContain("extractConventions");
    }

    @ParameterizedTest
    @EnumSource(value = LicenseMode.class, mode = EnumSource.Mode.EXCLUDE, names = "NONE")
    void extractConventionsWritesTheSelectedLicense(LicenseMode license) throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        property("conventions.license = " + license.propertyValue());

        run("extractConventions");

        CopyrightNotice notice = CopyrightNotice.current();
        assertThat(Files.readString(projectDir.resolve("LICENSE"))).isEqualTo(license.licenseText(notice));
        assertThat(Files.readString(projectDir.resolve("HEADER"))).isEqualTo(license.headerText(notice));
        assertThat(Files.readString(projectDir.resolve("LICENSE"))).doesNotContain("@YEAR@");
        assertThat(Files.readString(projectDir.resolve("HEADER"))).doesNotContain("@YEAR@");
        assertThat(Files.readString(projectDir.resolve("checkstyle.xml"))).doesNotContain("@LICENSE_HEADER@");
    }

    @Test
    void beginFromSetsTheCopyrightYearRange() throws IOException {
        int current = Year.now().getValue();
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "conventions { beginFrom = 2001 }");

        run("extractConventions");

        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("Copyright (c) 2001-" + current
                        + " CleanroomMC contributors");
        assertThat(Files.readString(projectDir.resolve("LICENSE"))).contains("Copyright © 2001-" + current
                        + " CleanroomMC contributors");
    }

    @Test
    void authorSetsTheCopyrightHolder() throws IOException {
        int current = Year.now().getValue();
        int previous = current - 1;
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "conventions { author = 'Jane Doe (jane.doe)' }");
        Files.writeString(projectDir.resolve("HEADER"), "Copyright (c) " + previous + " Jane Doe (jane.doe)\n");

        run("extractConventions");

        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("Copyright (c) " + previous + "-" + current
                        + " Jane Doe (jane.doe)");
        assertThat(Files.readString(projectDir.resolve("LICENSE"))).contains("Copyright © " + previous + "-" + current
                        + " Jane Doe (jane.doe)");
        assertThat(Files.readString(projectDir.resolve("checkstyle.xml"))).contains("Jane Doe \\(jane\\.doe\\)");
    }

    @Test
    void extractionPreservesThePreviousYearAsTheBeginning() throws IOException {
        int current = Year.now().getValue();
        int previous = current - 1;
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        Files.writeString(projectDir.resolve("HEADER"), LicenseMode.VISIBLE.headerText(CopyrightNotice.of(previous,
                        previous)));

        run("extractConventions");

        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("Copyright (c) " + previous + "-" + current
                        + " CleanroomMC contributors");
        assertThat(Files.readString(projectDir.resolve("LICENSE"))).contains("Copyright © " + previous + "-" + current
                        + " CleanroomMC contributors");
    }

    @Test
    void extractionFindsTheBeginningYearInAParentDirectory() throws IOException {
        int current = Year.now().getValue();
        int begin = current - 2;
        Path parent = projectDir;
        projectDir = Files.createDirectory(parent.resolve("consumer"));
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        Files.move(projectDir.resolve(".git"), parent.resolve(".git"));
        Files.writeString(parent.resolve("HEADER"), LicenseMode.VISIBLE.headerText(CopyrightNotice.of(begin,
                        current - 1)));

        run("extractConventions");

        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("Copyright (c) " + begin + "-" + current
                        + " CleanroomMC contributors");
    }

    @Test
    void editingTheHeaderYearOutlivesTheConfigurationCache() throws IOException {
        int current = Year.now().getValue();
        int begin = current - 3;
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        run("--configuration-cache", "extractConventions");
        Files.writeString(projectDir.resolve("HEADER"), LicenseMode.VISIBLE.headerText(CopyrightNotice.of(begin,
                        begin)));

        BuildResult second = run("--configuration-cache", "extractConventions");

        assertThat(second.getOutput()).contains("Reusing configuration cache.");
        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("Copyright (c) " + begin + "-" + current
                        + " CleanroomMC contributors");
    }

    @Test
    void beginFromRejectsAFutureYear() throws IOException {
        int future = Year.now().getValue() + 1;
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "conventions { beginFrom = " + future + " }");
        assertThat(runAndFail("extractConventions").getOutput()).contains("beginFrom must not be later than the "
                        + "current year");
    }

    @Test
    void groupDefaultsToCleanroomMc() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.base'", printGroup());
        assertThat(run("printGroup").getOutput()).contains("group=com.cleanroommc");
    }

    @Test
    void groupCanBeOverriddenAfterThePlugin() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.base'", "group = 'zone.rong'\n\n" + printGroup());
        assertThat(run("printGroup").getOutput()).contains("group=zone.rong");
    }

    @Test
    void annotationLibrariesAreCompileOnly() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.annotations'", printCompileOnly());
        String output = run("printCompileOnly").getOutput();
        assertThat(output).contains("org.jspecify:jspecify:1.0.1");
        assertThat(output).contains("org.jetbrains:annotations:26.1.0");
        assertThat(output).contains("com.cleanroommc:anone:1.0.0");
    }

    @Test
    void anoneCanBeDisabledThroughTheExtension() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.annotations'",
                "conventions { anoneVersion = '' }\n\n" + printCompileOnly());
        assertThat(run("printCompileOnly").getOutput()).doesNotContain("com.cleanroommc:anone");
    }

    @Test
    void annotationVersionsCanBeConfiguredThroughTheExtension() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.annotations'",
                "conventions {\n    jspecifyVersion = '0.3.0'\n    jetbrainsAnnotationsVersion = '26.0.2'\n"
                        + "    anoneVersion = '0.9.0'\n}\n\n" + printCompileOnly());
        String output = run("printCompileOnly").getOutput();
        assertThat(output).contains("org.jspecify:jspecify:0.3.0");
        assertThat(output).contains("org.jetbrains:annotations:26.0.2");
        assertThat(output).contains("com.cleanroommc:anone:0.9.0");
    }

    @Test
    void baseConventionsDoNotAddAnnotationLibraries() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.base'", printCompileOnly());
        assertThat(run("printCompileOnly").getOutput()).doesNotContain("org.jspecify:jspecify");
    }

    @Test
    void jarManifestMatchesThePomIdentity() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.base'", printManifest());
        String output = run("jar").getOutput();
        assertThat(output).contains("title=conventions-under-test");
        assertThat(output).contains("vendor=CleanroomMC");
        assertThat(output).contains("vendorId=com.cleanroommc");
        assertThat(output).contains("specVendor=CleanroomMC");
    }

    @Test
    void signingStaysOffWithoutKeys() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.publishing'", "");
        String output = run("tasks", "--all").getOutput();
        assertThat(output).doesNotContain("signMavenPublication");
    }

    @Test
    void signingRegistersWhenKeysArePresent() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.publishing'", "");
        property("signingKey = not-a-real-key");
        property("signingPassword = not-a-real-password");
        assertThat(run("tasks", "--all").getOutput()).contains("signMavenPublication");
    }

    @Test
    void settingsPluginKeepsConventionRepositoriesWhenTheProjectAddsMore() throws IOException {
        settingsProject("""
                        plugins {
                            id 'com.cleanroommc.conventions.settings'
                        }
                        rootProject.name = 'conventions-under-test'
                        """,
                """
                plugins { id 'java' }
                repositories {
                    maven {
                        name = 'Extra'
                        url = 'https://example.invalid'
                    }
                }
                tasks.register('printRepos') {
                    def names = repositories.collect { it.name }.join(',')
                    doLast { println "repos=[$names]" }
                }
                """);
        String output = run("printRepos").getOutput();
        assertThat(output).contains("MavenRepo");
        assertThat(output).contains("Cleanroom");
        assertThat(output).contains("Extra");
        assertThat(output.indexOf("MavenRepo")).isLessThan(output.indexOf("Extra"));
        assertThat(output.indexOf("Cleanroom")).isLessThan(output.indexOf("Extra"));
    }

    @Test
    void settingsPluginMovesRepositoriesToSettingsWhenProjectRepositoriesAreRefused() throws IOException {
        settingsProject("""
                        plugins {
                            id 'com.cleanroommc.conventions.settings'
                        }
                        rootProject.name = 'conventions-under-test'
                        dependencyResolutionManagement {
                            repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
                        }
                        gradle.settingsEvaluated { s ->
                            println "settingsRepos=${s.dependencyResolutionManagement.repositories.names}"
                        }
                        """,
                """
                plugins { id 'java' }
                tasks.register('printRepos') {
                    def names = repositories.names
                    doLast { println "projectRepos=$names" }
                }
                """);
        String output = run("printRepos").getOutput();
        assertThat(output).contains("settingsRepos=[Cleanroom, Gradle Central Plugin Repository, MavenRepo]");
        assertThat(output).contains("projectRepos=[]");
    }

    @Test
    void settingsPluginJoinsRepositoriesDeclaredInSettings() throws IOException {
        settingsProject("""
                        plugins {
                            id 'com.cleanroommc.conventions.settings'
                        }
                        rootProject.name = 'conventions-under-test'
                        dependencyResolutionManagement {
                            repositories {
                                maven {
                                    name = 'Extra'
                                    url = 'https://example.invalid'
                                }
                            }
                        }
                        gradle.settingsEvaluated { s ->
                            println "settingsRepos=${s.dependencyResolutionManagement.repositories.names}"
                        }
                        """,
                """
                plugins { id 'java' }
                tasks.register('printRepos') {
                    def names = repositories.names
                    doLast { println "projectRepos=$names" }
                }
                """);
        String output = run("printRepos").getOutput();
        assertThat(output).contains("settingsRepos=[Cleanroom, Extra, Gradle Central Plugin Repository, MavenRepo]");
        assertThat(output).contains("projectRepos=[]");
    }

    @Test
    void settingsPluginDoesNotApplyFoojayByDefault() throws IOException {
        settingsProject(printSettings("foojay"), "plugins { id 'java' }\n");
        assertThat(run("help").getOutput()).contains("foojay=false");
    }

    @Test
    void settingsPluginAppliesFoojayWhenProvisionJavaIsOn() throws IOException {
        settingsProject(printSettings("foojay"), "plugins { id 'java' }\n");
        Files.writeString(projectDir.resolve("gradle.properties"), "conventions.provisionJava = true\n");
        assertThat(run("help").getOutput()).contains("foojay=true");
    }

    @Test
    void checkstyleWarnsAboutImportedForeignNullness() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'",
                """
                dependencies {
                    compileOnly 'com.google.code.findbugs:jsr305:3.0.2'
                }
                """);
        Path source = projectDir.resolve("src/main/java/example/Example.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source,
                javaSource("""
                           package example;

                           %s

                           public class Example {

                               @Nullable
                               public String name() {
                                   return null;
                               }

                           }
                           """.formatted("import javax.annotation.Nullable;")));
        String output = run("checkstyleMain").getOutput();
        assertThat(output).contains("Prefer org.jspecify.annotations for nullness");
        assertThat(output).contains("BUILD SUCCESSFUL");
    }

    @Test
    void checkstyleAllowsJSpecifyNullness() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        Path source = projectDir.resolve("src/main/java/example/Example.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source,
                javaSource("""
                           package example;

                           import org.jspecify.annotations.Nullable;

                           public class Example {

                               @Nullable
                               public String name() {
                                   return null;
                               }

                           }
                           """));
        assertThat(run("checkstyleMain").getOutput()).contains("BUILD SUCCESSFUL");
    }

    @Test
    void checkstyleWarnsAboutAnEmptyCatchBlock() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        javaFile("src/main/java/example/Example.java",
                """
                package example;

                public class Example {

                    public void run() {
                        try {
                            run();
                        } catch (RuntimeException e) {
                        }
                    }

                }
                """);
        String output = run("checkstyleMain").getOutput();
        assertThat(output).contains("Empty catch block");
        assertThat(output).contains("BUILD SUCCESSFUL");
    }

    @Test
    void checkstyleLeavesNativeBindingNamesAlone() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        javaFile("src/main/java/com/sun/jna/Library.java", "package com.sun.jna;\n\npublic interface Library {}\n");
        javaFile("src/main/java/example/DwmApi.java",
                """
                package example;

                import com.sun.jna.Library;

                public interface DwmApi extends Library {

                    int DwmSetWindowAttribute(long hwnd, int DwAttribute);

                    enum DWM_SYSTEMBACKDROP_TYPE {
                        DWMSBT_AUTO
                    }

                }
                """);
        javaFile("src/main/java/example/Jni.java",
                """
                package example;

                public final class Jni {

                    private Jni() {}

                    public static native int Native_call(int Value);

                }
                """);
        assertThat(run("checkstyleMain").getOutput()).contains("BUILD SUCCESSFUL");
    }

    @Test
    void checkstyleStillNamesOrdinaryCodeBesideNativeBindings() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        javaFile("src/main/java/com/sun/jna/Library.java", "package com.sun.jna;\n\npublic interface Library {}\n");
        javaFile("src/main/java/example/Caller.java",
                """
                package example;

                import com.sun.jna.Library;

                public final class Caller {

                    private Caller() {}

                    public static void Bad_name(Library library) {}

                }
                """);
        assertThat(runAndFail("checkstyleMain").getOutput()).contains("Bad_name");
    }

    @Test
    void toolchainDefaultsTo25() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.base'", printToolchain());
        assertThat(run("printToolchain").getOutput()).contains("toolchain=25");
    }

    @Test
    void toolchainHonoursTheJavaMajorProperty() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.base'", printToolchain());
        property("conventions.javaMajor = 21");
        assertThat(run("printToolchain").getOutput()).contains("toolchain=21");
    }

    @Test
    void anInvalidJavaMajorNamesTheProperty() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.base'", "");
        property("conventions.javaMajor = java21");
        assertThat(runAndFail("help").getOutput()).contains("conventions.javaMajor must be a Java major version");
    }

    @Test
    void aMisspelledFlagFailsInsteadOfTurningOff() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        property("conventions.benchmarking = ture");
        assertThat(runAndFail("help").getOutput()).contains("conventions.benchmarking must be true or false, but is "
                        + "'ture'");
    }

    @Test
    void aBlankVersionFallsBackToTheDefault() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.testing'", printTestDependencies());
        property("conventions.mockitoVersion =");
        assertThat(run("printTestDependencies").getOutput()).contains("org.mockito:mockito-core:"
                        + ConventionsDefaults.MOCKITO_VERSION);
    }

    @Test
    void testingAddsJUnitMockitoAndAssertJ() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.testing'", printTestDependencies());

        String output = run("printTestDependencies").getOutput();

        assertThat(output).contains("org.junit:junit-bom:6.1.3");
        assertThat(output).contains("org.junit.jupiter:junit-jupiter");
        assertThat(output).contains("org.mockito:mockito-core:5.24.0");
        assertThat(output).contains("org.assertj:assertj-bom:3.27.7");
        assertThat(output).contains("org.assertj:assertj-core");
        assertThat(output).contains("org.assertj:assertj-guava");
    }

    @Test
    void testingVersionsCanBeConfiguredThroughTheExtension() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.testing'",
                """
                conventions {
                    junitVersion = '5.11.4'
                    mockitoVersion = '5.14.2'
                    assertjVersion = '3.26.3'
                }

                """
                        + printTestDependencies());
        String output = run("printTestDependencies").getOutput();
        assertThat(output).contains("org.junit:junit-bom:5.11.4");
        assertThat(output).contains("org.mockito:mockito-core:5.14.2");
        assertThat(output).contains("org.assertj:assertj-bom:3.26.3");
    }

    @Test
    void benchmarkingIsOptIn() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", printBenchmarking());
        assertThat(run("printBenchmarking").getOutput()).contains("benchmarking=absent");
    }

    @Test
    void benchmarkingCanBeEnabledFromTheAggregatePlugin() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", printBenchmarking());
        property("conventions.benchmarking = true");
        assertThat(run("printBenchmarking").getOutput()).contains("benchmarking=present");
    }

    @Test
    void benchmarkingConfiguresAnExistingBenchmarkSourceSet() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.benchmarking' apply false",
                "sourceSets { benchmark }\napply plugin: 'com.cleanroommc.conventions.benchmarking'\n\n"
                        + printBenchmarking() + printBenchmarkDependencies());
        String output = run("printBenchmarking", "printBenchmarkDependencies").getOutput();
        assertThat(output).contains("benchmarking=present", "org.openjdk.jmh:jmh-core:");
    }

    @Test
    void benchmarkingFailsWhenABenchmarkTaskAlreadyExists() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.benchmarking' apply false",
                "tasks.register('jcstress')\napply plugin: 'com.cleanroommc.conventions.benchmarking'\n");
        assertThat(runAndFail("help").getOutput()).contains("Task 'jcstress' already exists");
    }

    @Test
    void jmhVersionCanBeConfiguredThroughTheExtension() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.benchmarking'",
                "conventions { jmhVersion = '1.36' }\n\n" + printBenchmarkDependencies());
        String output = run("printBenchmarkDependencies").getOutput();
        assertThat(output).contains("org.openjdk.jmh:jmh-core:1.36");
        assertThat(output).contains("org.openjdk.jmh:jmh-generator-annprocess:1.36");
    }

    @Test
    void benchmarkRunsJmhWithoutCompilingTests() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.benchmarking'",
                """
                tasks.named('benchmark') {
                    args 'example.BenchmarkSmoke', '-wi', '0', '-i', '1', '-f', '1', '-r', '10ms'
                }
                """);
        javaFile("src/main/java/example/Subject.java",
                """
                package example;

                public final class Subject {

                    public static int value() {
                        return 42;
                    }

                }
                """);
        javaFile("src/benchmark/java/example/BenchmarkSmoke.java",
                """
                package example;

                import org.openjdk.jmh.annotations.Benchmark;

                public class BenchmarkSmoke {

                    @Benchmark
                    public int measure() {
                        return Subject.value();
                    }

                }
                """);
        javaFile("src/test/java/example/BrokenTest.java",
                """
                package example;

                public class BrokenTest {
                    this deliberately does not compile
                }
                """);

        String output = run("--configuration-cache", "benchmark").getOutput();

        assertThat(output).contains("example.BenchmarkSmoke.measure");
        assertThat(output).doesNotContain(":compileTestJava");
        assertThat(output).doesNotContain(":test");
        assertThat(output).contains("Configuration cache entry stored.");
    }

    @Test
    void jcstressVersionCanBeConfiguredThroughTheExtension() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.benchmarking'",
                "conventions { jcstressVersion = '0.15' }\n\n" + printBenchmarkDependencies());
        String output = run("printBenchmarkDependencies").getOutput();
        assertThat(output).contains("org.openjdk.jcstress:jcstress-core:0.15");
    }

    @Test
    void jmhAndJcstressShareTheBenchmarkSourceSet() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.benchmarking'",
                """
                tasks.named('benchmark') {
                    args '-wi', '0', '-i', '1', '-f', '1', '-r', '10ms'
                }
                tasks.named('jcstress') {
                    args '-m', 'sanity', '-f', '1'
                }
                """);
        javaFile("src/main/java/example/Subject.java",
                """
                package example;

                public final class Subject {

                    public static int value() {
                        return 42;
                    }

                }
                """);
        javaFile("src/benchmark/java/example/StressSmoke.java",
                """
                package example;

                import org.openjdk.jcstress.annotations.Actor;
                import org.openjdk.jcstress.annotations.Expect;
                import org.openjdk.jcstress.annotations.JCStressTest;
                import org.openjdk.jcstress.annotations.Outcome;
                import org.openjdk.jcstress.annotations.State;
                import org.openjdk.jcstress.infra.results.I_Result;

                @JCStressTest
                @Outcome(id = "42", expect = Expect.ACCEPTABLE)
                @State
                public class StressSmoke {

                    @Actor
                    public void actor(I_Result result) {
                        result.r1 = Subject.value();
                    }

                }
                """);
        javaFile("src/benchmark/java/example/BenchmarkSmoke.java",
                """
                package example;

                import org.openjdk.jmh.annotations.Benchmark;

                public class BenchmarkSmoke {

                    @Benchmark
                    public int measure() {
                        return Subject.value();
                    }

                }
                """);

        String output = run("--configuration-cache", "benchmark", "jcstress").getOutput();

        assertThat(output).contains("example.BenchmarkSmoke.measure");
        assertThat(output).doesNotContain("example.StressSmoke.actor");
        assertThat(output).contains("1 matching test results");
        assertThat(output).doesNotContain("NullPointerException");
        assertThat(output).contains("Configuration cache entry stored.");
        assertThat(projectDir.resolve("build/jcstress/results/index.html")).exists();
    }

    @Test
    void publishingCreatesAMavenPublicationForAPlainJavaProject() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.publishing'", printPublications());
        assertThat(run("printPublications").getOutput()).contains("publications=[maven]");
    }

    @Test
    void repositoryUrlCanBeConfiguredThroughTheExtension() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.publishing'",
                "conventions { repositoryUrl = 'https://example.com/cleanroom/project' }");
        run("generatePomFileForMavenPublication");
        String pom = Files.readString(projectDir.resolve("build/publications/maven/pom-default.xml"));
        assertThat(pom).contains("<url>https://example.com/cleanroom/project</url>");
        assertThat(pom).contains("<connection>scm:git:https://example.com/cleanroom/project.git</connection>");
    }

    @Test
    void publishingSkipsTheMavenPublicationForAGradlePluginProject() throws IOException {
        project("id 'java-gradle-plugin'\n    id 'com.cleanroommc.conventions.publishing'", printPublications());
        assertThat(run("printPublications").getOutput()).doesNotContain("maven]");
    }

    @Test
    void publishingSkipsTheMavenPublicationWhenTheGradlePluginIsAppliedAfterTheConventions() throws IOException {
        project("id 'com.cleanroommc.conventions.publishing'\n    id 'java-gradle-plugin'", printPublications());
        assertThat(run("printPublications").getOutput()).contains("publications=[pluginMaven]");
    }

    @Test
    void modPublishingIsOptIn() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", printMods());
        assertThat(run("printMods").getOutput()).contains("mods=absent");
    }

    @Test
    void modPublishingExposesTheModsExtensionWhenEnabled() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", printMods());
        property("conventions.modPublishing = true");
        assertThat(run("printMods").getOutput()).contains("mods=present");
    }

    @Test
    void readingTheModsExtensionRegistersNoPlatform() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'",
                """
                conventions.mods { }

                tasks.register('printPlatforms') {
                    def platforms = publishMods.platforms.names.join(',')
                    doLast { println "platforms=[$platforms]" }
                }
                """);
        assertThat(run("printPlatforms").getOutput()).contains("platforms=[]");
    }

    @Test
    void configuresTheCurseforgePlatformFromTheDsl() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'",
                """
                conventions.mods {
                    curseforge = '123456'
                }

                tasks.register('printPlatforms') {
                    def platforms = publishMods.platforms.names.join(',')
                    doLast { println "platforms=[$platforms]" }
                }
                """);
        assertThat(run("printPlatforms").getOutput()).contains("platforms=[curseforge]");
    }

    @Test
    void defaultsBothCurseforgeSidesAndLetsAModOverrideOne() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'",
                """
                conventions.mods {
                    curseforge = '123456'
                    curseforge {
                        server = false
                    }
                }

                tasks.register('printSides') {
                    def curseforge = publishMods.platforms.getByName('curseforge')
                    def client = curseforge.client
                    def server = curseforge.server
                    doLast { println "client=${client.get()} server=${server.get()}" }
                }
                """);
        assertThat(run("printSides").getOutput()).contains("client=true server=false");
    }

    @Test
    void publishesTheReobfuscatedArchiveWhenTheToolchainDeclaresOne() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'",
                """
                tasks.register('reobfJar') {
                    outputs.file(layout.buildDirectory.file('reobf/example-srg.jar'))
                }
                """
                        + printModFile());
        assertThat(run("printModFile").getOutput()).contains("modFile=example-srg.jar");
    }

    @Test
    void publishesTheReobfuscatedJarAmongOtherOutputs() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'",
                """
                tasks.register('reobfJar') {
                    outputs.file(layout.buildDirectory.file('reobf/example-srg.jar'))
                    outputs.file(layout.buildDirectory.file('reobf/mappings.srg'))
                }
                """
                        + printModFile());
        assertThat(run("printModFile").getOutput()).contains("modFile=example-srg.jar");
    }

    @Test
    void failsWhenReobfuscationOutputsMoreThanOneJar() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'",
                """
                tasks.register('reobfJar') {
                    outputs.file(layout.buildDirectory.file('reobf/a.jar'))
                    outputs.file(layout.buildDirectory.file('reobf/b.jar'))
                }
                """
                        + printModFile());
        assertThat(runAndFail("printModFile").getOutput()).contains("reobfJar in root project "
                        + "'conventions-under-test' outputs more than one jar");
    }

    @Test
    void publishesTheJarWhenReobfuscationRenamesItInPlace() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'",
                "tasks.register('reobfJar') { }\n\n" + printModFile());
        assertThat(run("printModFile").getOutput()).contains("modFile=conventions-under-test");
    }

    @Test
    void readsTheChangelogFromTheReleaseNotesByDefault() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'", printChangelog());
        Files.writeString(projectDir.resolve("RELEASE_NOTES.md"), "Fixed a bug");
        assertThat(run("printChangelog").getOutput()).contains("changelog=Fixed a bug");
    }

    @Test
    void leavesTheChangelogEmptyWithoutReleaseNotes() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'", printChangelog());
        assertThat(run("printChangelog").getOutput()).containsPattern("(?m)^changelog=$");
    }

    @Test
    void readsTheChangelogFromTheFileNamedByTheEnvironment() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'", printChangelog());
        Files.writeString(projectDir.resolve("NOTES.md"), "Fixed a bug");
        String output = runner(Map.of("CHANGELOG_FILE", "NOTES.md"), "printChangelog").build().getOutput();
        assertThat(output).contains("changelog=Fixed a bug");
    }

    @Test
    void readsTheReleaseNotesWhenTheEnvironmentNamesNoFile() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.mod'", printChangelog());
        Files.writeString(projectDir.resolve("RELEASE_NOTES.md"), "Fixed a bug");
        String output = runner(Map.of("CHANGELOG_FILE", " "), "printChangelog").build().getOutput();
        assertThat(output).contains("changelog=Fixed a bug");
    }

    @Test
    void modPublishingFollowsAModToolchainPlugin() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'\n    id 'com.gtnewhorizons.retrofuturagradle'",
                printMods());
        modToolchainPlugin("com.gtnewhorizons.retrofuturagradle");
        assertThat(run("printMods").getOutput()).contains("mods=present");
    }

    @Test
    void anExplicitOptOutBeatsTheModToolchainScan() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'\n    id 'com.gtnewhorizons.retrofuturagradle'",
                printMods());
        modToolchainPlugin("com.gtnewhorizons.retrofuturagradle");
        property("conventions.modPublishing = false");
        assertThat(run("printMods").getOutput()).contains("mods=absent");
    }

    @Test
    void checkstyleRejectsAJavaFileWithoutTheHeader() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'", "");
        Path source = projectDir.resolve("src/main/java/example/Example.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source, "package example;\n\npublic class Example {\n}\n");
        assertThat(runAndFail("checkstyleMain").getOutput()).contains("Missing a header");
    }

    @Test
    void checkstyleSkipsSourcesUnderTheBuildDirectory() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'",
                """
                def generate = tasks.register('generate') {
                    def directory = layout.buildDirectory.dir('generated')
                    outputs.dir(directory)
                    doLast {
                        def file = directory.get().file('example/Bad_name.java').asFile
                        file.parentFile.mkdirs()
                        file.text = 'package example;\\r\\n\\r\\npublic class Bad_name {\\r\\n}'
                    }
                }
                sourceSets.main.java.srcDir(layout.buildDirectory.dir('generated'))
                tasks.named('compileJava') { dependsOn(generate) }
                """);
        javaFile("src/main/java/example/Example.java", "package example;\n\npublic class Example {\n}\n");

        run("--configuration-cache", "checkstyleMain");
        assertThat(run("--configuration-cache", "checkstyleMain").getOutput()).contains("Reusing configuration cache.");
    }

    @Test
    void checkstyleAcceptsThePackedLicenseHeader() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'", "");
        Path source = projectDir.resolve("src/main/java/example/Example.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source, javaSource("package example;\n\npublic class Example {\n}\n"));
        assertThat(run("checkstyleMain").getOutput()).contains("BUILD SUCCESSFUL");
    }

    @Test
    void applyLicenseHeaderStampsOnlyTheSelectedSources() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'",
                "conventions {\n    header {\n        sourceSets('main')\n        exclude('**/vendor/**')\n    }\n}\n");
        String body = "package example;\n\npublic class Example {\n}\n";
        Path stamped = projectDir.resolve("src/main/java/example/Example.java");
        Path excluded = projectDir.resolve("src/main/java/example/vendor/Example.java");
        Path otherSourceSet = projectDir.resolve("src/test/java/example/Example.java");
        for (Path source : List.of(stamped, excluded, otherSourceSet)) {
            Files.createDirectories(source.getParent());
            Files.writeString(source, body);
        }
        run("applyLicenseHeader");
        // A second run finds the header in place and leaves the file alone.
        run("applyLicenseHeader");
        assertThat(stamped).hasContent(javaSource(body));
        assertThat(excluded).hasContent(body);
        assertThat(otherSourceSet).hasContent(body);
    }

    @Test
    void applyLicenseHeaderKeepsLineEndingsAndDropsTheByteOrderMark() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'", "");
        String body = "package example;\r\n\r\npublic class Example {\r\n}\r\n";
        Path source = projectDir.resolve("src/main/java/example/Example.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source, "\uFEFF" + body);

        run("applyLicenseHeader");

        assertThat(Files.readString(source)).isEqualTo(javaSource("").replace("\n", "\r\n") + body);
    }

    @Test
    void applyLicenseHeaderAdvancesTheCopyrightYear() throws IOException {
        int current = Year.now().getValue();
        int begin = current - 3;
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'", "");
        CopyrightNotice outdated = CopyrightNotice.of(begin, current - 1);
        Files.writeString(projectDir.resolve("LICENSE"), LicenseMode.VISIBLE.licenseText(outdated));
        Files.writeString(projectDir.resolve("HEADER"), LicenseMode.VISIBLE.headerText(outdated));

        run("applyLicenseHeader");

        CopyrightNotice advanced = CopyrightNotice.of(begin, current);
        assertThat(projectDir.resolve("LICENSE")).hasContent(LicenseMode.VISIBLE.licenseText(advanced));
        assertThat(projectDir.resolve("HEADER")).hasContent(LicenseMode.VISIBLE.headerText(advanced));
    }

    @Test
    void applyLicenseHeaderLeavesAnEditedLicenseAlone() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'", "");
        String edited = LicenseMode.VISIBLE.licenseText(CopyrightNotice.of(2021, 2022)) + "Extra terms.\n";
        Files.writeString(projectDir.resolve("LICENSE"), edited);

        run("applyLicenseHeader");

        assertThat(projectDir.resolve("LICENSE")).hasContent(edited);
    }

    @Test
    void checkstyleExemptsTheSourcesTheHeaderFilterSkips() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'",
                "conventions {\n    header {\n        exclude('**/vendor/**')\n    }\n}\n");
        Path vendor = Files.createDirectories(projectDir.resolve("src/main/java/example/vendor"));
        Files.writeString(vendor.resolve("Example.java"), "package example.vendor;\n\npublic class Example {\n}\n");
        run("--configuration-cache", "checkstyleMain");

        // A file added after the configuration cache entry was stored is still exempt.
        Files.writeString(vendor.resolve("Other.java"), "package example.vendor;\n\npublic class Other {\n}\n");
        assertThat(run("--configuration-cache", "checkstyleMain").getOutput()).contains("Reusing configuration cache.",
                "BUILD SUCCESSFUL");

        Files.writeString(vendor.resolveSibling("Bare.java"), "package example;\n\npublic class Bare {\n}\n");
        assertThat(runAndFail("checkstyleMain").getOutput()).contains("Bare.java", "Missing a header");
    }

    @Test
    void checkstyleAcceptsAHeaderFromAnotherYear() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'", "");
        Path source = projectDir.resolve("src/main/java/example/Example.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source, javaSource(LicenseMode.VISIBLE, CopyrightNotice.of(2021, 2022),
                        "package example;\n\npublic class Example {\n}\n"));
        assertThat(run("checkstyleMain").getOutput()).contains("BUILD SUCCESSFUL");
    }

    @Test
    void checkstyleConfigurationHoldsNoAbsolutePath() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.style'",
                "conventions {\n    header {\n        exclude('**/vendor/**')\n    }\n}\n");
        Path vendor = Files.createDirectories(projectDir.resolve("src/main/java/example/vendor"));
        Files.writeString(vendor.resolve("Example.java"), "package example.vendor;\n\npublic class Example {\n}\n");
        run("generateConventionsCheckstyleConfig");
        assertThat(projectDir.resolve("build/conventions/checkstyle.xml"))
                .content()
                .contains("example\\E[\\\\/]\\Qvendor")
                .doesNotContain(projectDir.toString());
    }

    @Test
    void conventionTasksFailOnATaskOfTheSameNameAndAnotherType() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.license' apply false",
                "tasks.register('checkLicense')\napply plugin: 'com.cleanroommc.conventions.license'\n");
        assertThat(runAndFail("help").getOutput()).contains("Task 'checkLicense' in root project "
                        + "'conventions-under-test' is not a com.cleanroommc.conventions.CheckLicenseTask");

        project("id 'java'\n    id 'com.cleanroommc.conventions.style' apply false",
                "tasks.register('extractConventions')\napply plugin: 'com.cleanroommc.conventions.style'\n");
        assertThat(runAndFail("help").getOutput()).contains("Task 'extractConventions' in root project "
                        + "'conventions-under-test' is not an com.cleanroommc.conventions.ExtractConventionsTask");
    }

    @Test
    void checkLicenseFailsWhenTheFileIsMissing() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.license'", "");
        assertThat(runAndFail("checkLicense").getOutput()).contains("Missing LICENSE");
    }

    @Test
    void checkLicensePassesWhenTheFileMatches() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.license'", "");
        Files.writeString(projectDir.resolve("LICENSE"), LicenseMode.VISIBLE.licenseText(CopyrightNotice.current()));
        assertThat(run("checkLicense").getOutput()).contains("BUILD SUCCESSFUL");
    }

    @Test
    void checkLicenseFailsWhenTheFileDiffers() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.license'", "");
        Files.writeString(projectDir.resolve("LICENSE"), "MIT\n");
        assertThat(runAndFail("checkLicense").getOutput()).contains("does not match CleanroomMC License Version 1.0");
    }

    @Test
    void checkLicenseWarnsAboutAnOutdatedYear() throws IOException {
        int previous = Year.now().getValue() - 1;
        project("id 'java'\n    id 'com.cleanroommc.conventions.license'", "");
        Files.writeString(projectDir.resolve("LICENSE"), LicenseMode.VISIBLE.licenseText(CopyrightNotice.of(previous
                                - 1,
                        previous)));
        assertThat(run("checkLicense").getOutput()).contains("outdated copyright year");
    }

    @Test
    void checkLicenseIgnoresALicenseOutsideTheWorktree() throws IOException {
        Path parent = projectDir;
        projectDir = Files.createDirectory(parent.resolve("consumer"));
        project("id 'java'\n    id 'com.cleanroommc.conventions.license'", "");
        Files.writeString(parent.resolve("LICENSE"), LicenseMode.VISIBLE.licenseText(CopyrightNotice.current()));
        assertThat(runAndFail("checkLicense").getOutput()).contains("Missing LICENSE");
    }

    @Test
    void checkLicenseUsesAChildLicenseBeforeTheRoot() throws IOException {
        int current = Year.now().getValue();
        int begin = current - 5;
        project("id 'java'", "");
        Path child = childProject("id 'java'\n    id 'com.cleanroommc.conventions.license'", "");
        Files.writeString(child.resolve("LICENSE"), LicenseMode.VISIBLE.licenseText(CopyrightNotice.of(begin,
                        current)));

        assertThat(projectDir.resolve("LICENSE")).doesNotExist();
        assertThat(run(":child:checkLicense").getOutput()).contains("BUILD SUCCESSFUL");
    }

    @Test
    void checkLicenseDoesNotAcceptTheRootWhenTheChildLicenseDiffers() throws IOException {
        project("id 'java'", "");
        Path child = childProject("id 'java'\n    id 'com.cleanroommc.conventions.license'", "");
        Files.writeString(projectDir.resolve("LICENSE"), LicenseMode.VISIBLE.licenseText(CopyrightNotice.current()));
        Files.writeString(child.resolve("LICENSE"), "MIT\n");

        BuildResult result = runAndFail(":child:checkLicense");

        assertThat(result.getOutput()).contains(child.resolve("LICENSE").toString());
    }

    @Test
    void childExtractionHonorsItsExplicitBeginFrom() throws IOException {
        int current = Year.now().getValue();
        project("id 'java'", "");
        childProject("id 'java'\n    id 'com.cleanroommc.conventions'", "conventions { beginFrom = 2001 }");

        run(":child:extractConventions");

        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("Copyright (c) 2001-" + current
                        + " CleanroomMC contributors");
        assertThat(Files.readString(projectDir.resolve("LICENSE"))).contains("Copyright © 2001-" + current
                        + " CleanroomMC contributors");
    }

    @Test
    void extractionFailsWhenProjectsDisagreeOnARootFile() throws IOException {
        project("id 'java'", "");
        childProject("id 'java'\n    id 'com.cleanroommc.conventions'", "conventions { beginFrom = 2001 }");
        Files.writeString(projectDir.resolve("build.gradle"),
                "plugins {\n    id 'java'\n    id 'com.cleanroommc.conventions'\n}\n\n"
                        + "conventions { beginFrom = 2010 }\n");

        String output = runAndFail("--parallel", "extractConventions").getOutput();

        assertThat(output).contains("HEADER");
        assertThat(output).contains(":extractConventions");
        assertThat(output).contains(":child:extractConventions");
    }

    @Test
    void anExplicitBeginFromWinsOverTheYearInHeader() throws IOException {
        int current = Year.now().getValue();
        project("id 'java'", "");
        childProject("id 'java'\n    id 'com.cleanroommc.conventions'", "conventions { beginFrom = 2001 }");
        Files.writeString(projectDir.resolve("build.gradle"),
                "plugins {\n    id 'java'\n    id 'com.cleanroommc.conventions'\n}\n");

        run("--parallel", "extractConventions");

        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("Copyright (c) 2001-" + current
                        + " CleanroomMC contributors");
        assertThat(Files.readString(projectDir.resolve("LICENSE"))).contains("Copyright © 2001-" + current
                        + " CleanroomMC contributors");
    }

    @Test
    void extractionToleratesProjectsThatAgreeOnRootFiles() throws IOException {
        project("id 'java'", "");
        childProject("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        Files.writeString(projectDir.resolve("build.gradle"),
                "plugins {\n    id 'java'\n    id 'com.cleanroommc.conventions'\n}\n");

        run("--parallel", "extractConventions");

        assertThat(Files.readString(projectDir.resolve("LICENSE"))).contains("CleanroomMC License");
    }

    @Test
    void childExtractionKeepsTheRootYearWhenBeginFromIsImplicit() throws IOException {
        int current = Year.now().getValue();
        int rootBegin = current - 5;
        int childBegin = current - 2;
        project("id 'java'", "");
        Path child = childProject("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        Files.writeString(projectDir.resolve("HEADER"), LicenseMode.VISIBLE.headerText(CopyrightNotice.of(rootBegin,
                        current - 1)));
        Files.writeString(child.resolve("HEADER"), LicenseMode.VISIBLE.headerText(CopyrightNotice.of(childBegin,
                        childBegin)));

        run(":child:extractConventions");

        assertThat(Files.readString(projectDir.resolve("HEADER"))).contains("Copyright (c) " + rootBegin + "-" + current
                        + " CleanroomMC contributors");
        assertThat(Files.readString(projectDir.resolve("HEADER"))).doesNotContain("Copyright (c) " + childBegin + "-"
                        + current + " CleanroomMC contributors");
    }

    @Test
    void publishingDeclaresTheSelectedLicense() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.publishing'", "");
        run("generatePomFileForMavenPublication");
        String pom = Files.readString(projectDir.resolve("build/publications/maven/pom-default.xml"));
        assertThat(pom).contains(LicenseMode.VISIBLE.displayName());
        assertThat(pom).contains(LicenseMode.VISIBLE.url());
        assertThat(pom).contains(LicenseMode.VISIBLE.comments());
    }

    @Test
    void theNoneLicenseModeTurnsLicensingOff() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");
        property("conventions.license = none");
        Path source = projectDir.resolve("src/main/java/example/Example.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source, "package example;\n\npublic class Example {\n}\n");

        String output = run("checkstyleMain", "extractConventions", "generatePomFileForMavenPublication", "tasks",
                "--all").getOutput();

        assertThat(output).doesNotContain(CheckLicenseTask.NAME, ApplyLicenseHeaderTask.NAME);
        assertThat(projectDir.resolve("LICENSE")).doesNotExist();
        assertThat(projectDir.resolve("HEADER")).doesNotExist();
        assertThat(projectDir.resolve("checkstyle.xml")).content().doesNotContain("RegexpHeader");
        assertThat(projectDir.resolve("build/publications/maven/pom-default.xml"))
                .content()
                .doesNotContain("<licenses>");
    }

    @Test
    void unknownLicenseModeFailsConfiguration() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions.license'", "");
        property("conventions.license = proprietary");
        assertThat(runAndFail("help").getOutput()).contains("Expected free, open, visible or none");
    }

    @Test
    void theConfigurationCacheIsReusedAcrossBuilds() throws IOException {
        project("id 'java'\n    id 'com.cleanroommc.conventions'", "");

        run("--configuration-cache", "assemble");
        BuildResult second = run("--configuration-cache", "assemble");

        assertThat(second.getOutput()).contains("Reusing configuration cache.");
    }

    private void project(String plugins, String body) throws IOException {
        Files.writeString(projectDir.resolve("settings.gradle"),
                """
                plugins {
                    id 'com.cleanroommc.conventions.settings'
                }
                rootProject.name = 'conventions-under-test'
                """);
        Files.writeString(projectDir.resolve("build.gradle"), "plugins {\n    " + plugins + "\n}\n\n" + body);
        Files.writeString(projectDir.resolve("gradle.properties"), "");
        initRepository();
    }

    private Path childProject(String plugins, String body) throws IOException {
        Files.writeString(projectDir.resolve("settings.gradle"),
                """
                plugins {
                    id 'com.cleanroommc.conventions.settings'
                }
                rootProject.name = 'conventions-under-test'
                include 'child'
                """);
        Files.writeString(projectDir.resolve("build.gradle"), "");
        Path child = Files.createDirectories(projectDir.resolve("child"));
        Files.writeString(child.resolve("build.gradle"), "plugins {\n    " + plugins + "\n}\n\n" + body);
        return child;
    }

    // Cleanroom Versioning computes the version from Git, so every conventions consumer needs a repository with a commit.
    private void initRepository() throws IOException {
        git("init", "-b", "master");
        // Everything the build writes stays untracked and excluded, so the worktree never flips dirty mid-test
        // and the version stays a stable configuration cache input.
        Files.writeString(projectDir.resolve(".git/info/exclude"), "*\n");
        git("-c", "user.email=conventions@example.com", "-c", "user.name=Conventions", "commit", "--allow-empty",
                "--no-gpg-sign", "-m", "conventions");
    }

    // A plugin id only comes from a real plugin marker, so the toolchain stands in as a buildSrc plugin.
    private void modToolchainPlugin(String id) throws IOException {
        Path buildSrc = Files.createDirectories(projectDir.resolve("buildSrc"));
        Files.writeString(buildSrc.resolve("settings.gradle"), "rootProject.name = 'stub-toolchain'\n");
        Files.writeString(buildSrc.resolve("build.gradle"),
                """
                plugins {
                    id 'java-gradle-plugin'
                }

                gradlePlugin {
                    plugins {
                        stub {
                            id = '%s'
                            implementationClass = 'StubToolchain'
                        }
                    }
                }
                """.formatted(id));
        Path source = buildSrc.resolve("src/main/java/StubToolchain.java");
        Files.createDirectories(source.getParent());
        Files.writeString(source,
                "public class StubToolchain implements org.gradle.api.Plugin<org.gradle.api.Project> {\n\n"
                        + "    @Override\n    public void apply(org.gradle.api.Project project) { }\n\n}\n");
    }

    private void git(String... arguments) throws IOException {
        List<String> command = new ArrayList<>();
        command.add("git");
        command.addAll(List.of(arguments));
        try {
            Process process = new ProcessBuilder(command)
                    .directory(projectDir.toFile())
                    .redirectErrorStream(true)
                    .start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (process.waitFor() != 0) {
                throw new IOException("git " + String.join(" ", arguments) + " failed: " + output);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(e);
        }
    }

    private void settingsProject(String settings, String body) throws IOException {
        Files.writeString(projectDir.resolve("settings.gradle"), settings);
        Files.writeString(projectDir.resolve("build.gradle"), body);
    }

    private void property(String line) throws IOException {
        Path properties = projectDir.resolve("gradle.properties");
        Files.writeString(properties, Files.readString(properties) + line + "\n");
    }

    private void javaFile(String relativePath, String body) throws IOException {
        Path source = projectDir.resolve(relativePath);
        Files.createDirectories(source.getParent());
        Files.writeString(source, javaSource(body));
    }

    private BuildResult run(String... arguments) {
        return runner(arguments).build();
    }

    private BuildResult runAndFail(String... arguments) {
        return runner(arguments).buildAndFail();
    }

    private GradleRunner runner(String... arguments) {
        return runner(Map.of(), arguments);
    }

    private GradleRunner runner(Map<String, String> extraEnvironment, String... arguments) {
        // Under Actions the test project would be versioned as the outer repository's branch or release tag
        Map<String, String> environment = new HashMap<>(System.getenv());
        GITHUB_ENVIRONMENT.forEach(environment::remove);
        environment.putAll(extraEnvironment);
        return GradleRunner.create()
                .withProjectDir(projectDir.toFile())
                .withPluginClasspath()
                .withArguments(arguments)
                .withEnvironment(environment)
                .forwardOutput();
    }

}
