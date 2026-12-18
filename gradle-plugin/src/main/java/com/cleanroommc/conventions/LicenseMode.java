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

import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

enum LicenseMode {

    FREE("free", "licenses/free/LICENSE", "licenses/free/HEADER", "MIT License", "https://opensource.org/licenses/MIT",
            ""),
    OPEN("open", "licenses/open/LICENSE", "licenses/open/HEADER", "GNU Lesser General Public License v3.0 only",
            "https://www.gnu.org/licenses/lgpl-3.0.html", ""),
    VISIBLE("visible", "LICENSE", "HEADER", ConventionsDefaults.LICENSE_NAME, ConventionsDefaults.LICENSE_URL,
            ConventionsDefaults.LICENSE_COMMENTS),
    // Carries no license, so callers skip every license feature instead of reading its resources.
    NONE("none", null, null, "", "", "");

    private final String propertyValue;
    private final String licenseResource;
    private final String headerResource;
    private final String displayName;
    private final String url;
    private final String comments;

    LicenseMode(String propertyValue, String licenseResource, String headerResource, String displayName, String url,
            String comments) {
        this.propertyValue = propertyValue;
        this.licenseResource = licenseResource;
        this.headerResource = headerResource;
        this.displayName = displayName;
        this.url = url;
        this.comments = comments;
    }

    static LicenseMode from(Project project) {
        return from(ConventionsProperty.LICENSE.provider(project).getOrElse(VISIBLE.propertyValue));
    }

    static LicenseMode from(String value) {
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (LicenseMode mode : values()) {
            if (mode.propertyValue.equals(normalized)) {
                return mode;
            }
        }
        throw new GradleException("Unknown license mode '" + value + "'. Expected free, open, visible or none.");
    }

    private static String textPattern(String resource, String author) {
        String template = CheckLicenseTask.normalize(ConventionsFile.readResource(resource)
                        .replace(CopyrightNotice.AUTHOR_TOKEN, author));
        return Arrays.stream(template.split(Pattern.quote(CopyrightNotice.YEAR_TOKEN), -1))
                .map(Pattern::quote)
                .collect(Collectors.joining(ConventionsFile.YEAR_PATTERN));
    }

    String propertyValue() {
        return propertyValue;
    }

    String licenseText(CopyrightNotice notice) {
        return notice.apply(ConventionsFile.readResource(licenseResource));
    }

    String licensePattern(String author) {
        return textPattern(licenseResource, author);
    }

    String headerPattern(String author) {
        return textPattern(headerResource, author);
    }

    String headerText(CopyrightNotice notice) {
        return notice.apply(ConventionsFile.readResource(headerResource));
    }

    String javaHeader(CopyrightNotice notice) {
        return ConventionsFile.toJavaBlockComment(headerText(notice));
    }

    String javaHeaderPattern(String author) {
        return ConventionsFile.toJavaBlockCommentPattern(ConventionsFile.readResource(headerResource)
                        .replace(CopyrightNotice.AUTHOR_TOKEN, author));
    }

    String displayName() {
        return displayName;
    }

    String url() {
        return url;
    }

    String comments() {
        return comments;
    }

}
