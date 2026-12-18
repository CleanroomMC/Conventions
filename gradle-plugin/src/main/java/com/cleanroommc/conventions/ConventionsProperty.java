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

import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.provider.Provider;
import org.gradle.api.provider.ProviderFactory;

import java.util.Locale;

enum ConventionsProperty {

    JAVA_VERSION("conventions.javaMajor"),
    MOD_PUBLISHING("conventions.modPublishing"),
    REPO_URL("conventions.repoUrl"),
    CHECKSTYLE_VERSION("conventions.checkstyleVersion"),
    JUNIT_VERSION("conventions.junitVersion"),
    MOCKITO_VERSION("conventions.mockitoVersion"),
    ASSERTJ_VERSION("conventions.assertjVersion"),
    JMH_VERSION("conventions.jmhVersion"),
    BENCHMARKING("conventions.benchmarking"),
    JCSTRESS_VERSION("conventions.jcstressVersion"),
    JSPECIFY_VERSION("conventions.jspecifyVersion"),
    JETBRAINS_ANNOTATIONS_VERSION("conventions.jetbrainsAnnotationsVersion"),
    ANONE_VERSION("conventions.anoneVersion"),
    PROVISION_JAVA("conventions.provisionJava"),
    LICENSE("conventions.license");

    private final String key;

    ConventionsProperty(String key) {
        this.key = key;
    }

    static int javaMajor(Project project) {
        String value = JAVA_VERSION.get(project, ConventionsDefaults.JAVA_VERSION);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new GradleException(JAVA_VERSION + " must be a Java major version, but is '" + value + "'.", e);
        }
    }

    @Override
    public String toString() {
        return key;
    }

    Provider<String> provider(ProviderFactory providers) {
        return providers.gradleProperty(key).map(String::trim).filter(value -> !value.isEmpty());
    }

    Provider<String> provider(Project project) {
        return provider(project.getProviders());
    }

    String get(Project project, String defaultValue) {
        return provider(project).getOrElse(defaultValue);
    }

    Provider<Boolean> flag(ProviderFactory providers) {
        return provider(providers).map(value -> switch (value.toLowerCase(Locale.ROOT)) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new GradleException(key + " must be true or false, but is '" + value + "'.");
        });
    }

    boolean flag(ProviderFactory providers, boolean defaultValue) {
        return flag(providers).getOrElse(defaultValue);
    }

}
