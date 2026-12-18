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

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class ConventionsPublishingPluginTest {

    @ParameterizedTest
    @CsvSource({
                    "https://github.com/CleanroomMC/Conventions, https://github.com/CleanroomMC/Conventions",
                    "https://github.com/CleanroomMC/Conventions.git, https://github.com/CleanroomMC/Conventions",
                    "https://github.com/CleanroomMC/Conventions.git/, https://github.com/CleanroomMC/Conventions",
                    "https://user:token@github.com/CleanroomMC/Conventions.git, https://github.com/CleanroomMC/Conventions",
                    "https://x-access-token@github.com/CleanroomMC/Conventions, https://github.com/CleanroomMC/Conventions",
                    "https://git.example.com:8443/team/project.git, https://git.example.com:8443/team/project",
                    "git@github.com:CleanroomMC/Conventions.git, https://github.com/CleanroomMC/Conventions",
                    "git@gitlab.com:group/subgroup/project.git, https://gitlab.com/group/subgroup/project",
                    "org-123@bitbucket.org:team/project.git, https://bitbucket.org/team/project",
                    "ssh://git@github.com/CleanroomMC/Conventions.git, https://github.com/CleanroomMC/Conventions",
                    "ssh://git@git.example.com:2222/team/project.git, https://git.example.com/team/project",
                    "git+ssh://git@github.com/CleanroomMC/Conventions.git, https://github.com/CleanroomMC/Conventions",
                    "git://github.com/CleanroomMC/Conventions.git, https://github.com/CleanroomMC/Conventions",
                    "/srv/git/project.git, /srv/git/project",
            })
    void canonicalHttpUrlNormalizesRemotes(String remote, String expected) {
        assertThat(ConventionsPublishingPlugin.canonicalHttpUrl(remote)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
                    "https://github.com/CleanroomMC/Conventions, scm:git:git@github.com:CleanroomMC/Conventions.git",
                    "https://git.example.com:8443/team/project, scm:git:git@git.example.com:team/project.git",
            })
    void scmDeveloperConnectionUsesSsh(String url, String expected) {
        assertThat(ConventionsPublishingPlugin.scmDeveloperConnection(url)).isEqualTo(expected);
    }

}
