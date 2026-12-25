# Conventions
Cleanroom's Conventions. Here you can find how a Cleanroom's project is to behave.

Contains the following conventional files.

- `LICENSE`
- `HEADER`
- `licenses/free/LICENSE`, `licenses/free/HEADER` (MIT variant)
- `licenses/open/LICENSE`, `licenses/open/HEADER` (LGPLv3 variant)
- `checkstyle.xml`
- `formatj.toml`
- `cliff.toml`
- `.editorconfig`
- `.gitattributes`
- `.gitignore`

## Gradle Plugin

Published plugin IDs:

| Plugin ID                                  | Purpose                                                        |
|--------------------------------------------|----------------------------------------------------------------|
| `com.cleanroommc.conventions.settings`     | Settings plugin: repositories and optional Foojay              |
| `com.cleanroommc.conventions`              | Applies every project convention plugin                        |
| `com.cleanroommc.conventions.base`         | Versioning, Java, encoding, & reproducible archive conventions |
| `com.cleanroommc.conventions.license`      | Requires LICENSE to match the selected license conventions    |
| `com.cleanroommc.conventions.style`        | Code formatting & Checkstyle conventions                       |
| `com.cleanroommc.conventions.annotations`  | JSpecify, JetBrains Annotations & AnoNe conventions            |
| `com.cleanroommc.conventions.testing`      | JUnit, AssertJ & Mockito conventions                           |
| `com.cleanroommc.conventions.benchmarking` | JMH and JCStress suites in an isolated `benchmark` source set  |
| `com.cleanroommc.conventions.publishing`   | Maven & Gradle Plugin Portal publishing conventions            |
| `com.cleanroommc.conventions.mod`          | CurseForge & Modrinth publishing conventions                   |

```groovy filename="settings.gradle"
pluginManagement {
    repositories {
        maven {
            url = 'https://maven.cleanroommc.com'
        }
        gradlePluginPortal()
    }
}

plugins {
    id 'com.cleanroommc.conventions.settings' version '1.0.0'
}
```

```groovy filename="build.gradle"
plugins {
    id 'java'
    id 'com.cleanroommc.conventions'
}
```

The aggregate plugin also applies [Token Envoy](https://github.com/CleanroomMC/GradleTokenEnvoy) 3.0.0.
Configure its `tokenEnvoy` extension to replace `@{NAME}` tokens during Java compilation and resource processing without rewriting source files.
The Token Envoy version is pinned by each Conventions release and cannot be overridden per project.
Its `@{NAME}` syntax is unrelated to the `@YEAR@` and `@LICENSE_HEADER@` placeholders used by license templating.

A `repositories { }` block in `build.gradle` is allowed and only appends. It cannot replace Maven Central, the Plugin Portal, or Cleanroom Maven.

### Configuration

These values are read before the project DSL, so they remain Gradle properties. The
license mode in particular is resolved while plugins apply, before the `conventions { }`
extension block below evaluates.

| Property                        | Default    | Behaviour                                         |
|---------------------------------|------------|---------------------------------------------------|
| `conventions.license`           | `visible`  | `free` (MIT), `open` (LGPLv3), `visible`, `none`  |
| `conventions.javaMajor`         | `25`       | Java toolchain language version                   |
| `conventions.provisionJava`     | `false`    | Settings plugin applies Foojay toolchain resolver |
| `conventions.modPublishing`     | detected   | Forces the mod conventions on or off              |
| `conventions.benchmarking`      | `false`    | Applies the benchmarking conventions              |
| `conventions.checkstyleVersion` | `14.3.0`   | Checkstyle version                                |

Project-level dependency, publishing and copyright values belong to the managed `conventions` extension:

```groovy filename="build.gradle"
conventions {
    beginFrom = 2021
    repositoryUrl = 'https://github.com/CleanroomMC/example'
    junitVersion = '6.1.3'
    mockitoVersion = '5.23.0'
    assertjVersion = '3.27.7'
    jmhVersion = '1.37'
    jcstressVersion = '0.16'
    jspecifyVersion = '1.0.1'
    jetbrainsAnnotationsVersion = '26.1.0'
    anoneVersion = '1.0.0'
}
```

The existing `conventions.repoUrl`, `conventions.junitVersion`, `conventions.mockitoVersion`, `conventions.assertjVersion`, `conventions.jmhVersion`, `conventions.jcstressVersion`, `conventions.jspecifyVersion`, `conventions.jetbrainsAnnotationsVersion` and `conventions.anoneVersion` Gradle properties remain supported as defaults for compatibility and CI overrides. An extension value takes precedence.

> [!IMPORTANT]
> Cleanroom Versioning 3 is applied by the base conventions and computes `project.version` from Git tags, so a
> consuming project must not declare `version` in `gradle.properties` or the build script, and it needs a Git
> repository with at least one commit. The stage (one of `alpha`, `beta`, `rc`, `release`) comes from a suffix on
> the tag, such as `1.2.0-beta`. Untagged, it is inherited from the highest staged tag in the same major version,
> else `beta` below `1.0.0` and `release` from there on. Setting `versioning.stage` from Gradle is deprecated.

### Extraction

Gradle reads `checkstyle.xml`, `formatj.toml`, `cliff.toml`, the selected `LICENSE`, and its `HEADER` from the plugin jar.
Git, editors and git-cliff still need files on disk.
`checkLicense` also reads `LICENSE` from the project directory or a parent directory up to the Git worktree root, and every Java file has to start with `HEADER`.
A `LICENSE` that differs only in its copyright year passes with a warning. `applyLicenseHeader` or `extractConventions` advances it.
`extractConventions` writes them into the root project directory. In a multi-project build every project applying the
base or style conventions registers its own copy of the task, all writing the same root directory:

- `LICENSE`, `HEADER`
- `checkstyle.xml`, `formatj.toml`, `cliff.toml`
- `.editorconfig`, `.gitattributes`
- `.gitignore` (replaces the `# >>> cleanroom-conventions` region, keeps anything outside it, and fails if the region is opened but never closed)

The first task to run writes each file. A project with an explicit `beginFrom` takes over a file that differs only in its year from one written with the year read from `HEADER`. Otherwise the build fails, naming both tasks, when two projects want different contents for the same file, such as from two different `beginFrom` values or a different `author`.

It is a manual task. Hook it from a project-specific setup task if you want it on a known name:

```groovy filename="build.gradle"
tasks.register('setup') {
    dependsOn 'extractConventions'
}
```

### Settings Conventions

Applied from `settings.gradle`.

- Maven Central, the Gradle Plugin Portal, and [Cleanroom Maven](https://maven.cleanroommc.com) are injected before the project buildscript runs, so a later `repositories { }` only appends.
  - `com.cleanroommc`, `top.outlands`, `zone.rong`, `net.minecraftforge`, `de.oceanlabs.mcp` resolve from Cleanroom Maven.
  - They go into the settings repositories instead when `dependencyResolutionManagement { }` declares any repository, or sets `repositoriesMode` to `PREFER_SETTINGS` or `FAIL_ON_PROJECT_REPOS`.
- Foojay toolchain resolver, only when `conventions.provisionJava = true`.

### Base Conventions

- Applies `com.cleanroommc.versioning` gradle plugin, pinned at 3.4.0.
  - Configures projects to follow Cleanroom's Versioning Conventions.
  - `project.version` comes from the Git tags, `./gradlew -q printVersion` prints it.
- Default `group` is `com.cleanroommc` when the project has not set one.
- Force UTF-8 encoding on ALL `JavaCompile`, `Javadoc` and `Test` tasks.
- Mutes Javadoc's `missing` warnings, everything else in `-Xdoclint` stays on.
- Java toolchain from `conventions.javaMajor`.
- IDEA module downloads sources and Javadoc.
- Jar manifest `Implementation-*` and `Specification-*` match the POM identity (name, version, CleanroomMC).
- Verifiable rebuilding of artifacts
- Registers `extractConventions`. It is not attached to `build`, `check` or `assemble`.

### License Conventions

Set one license mode in `gradle.properties`:

| `conventions.license` value | License                                      | SPDX identifier  |
|-----------------------------|----------------------------------------------|------------------|
| `free`                      | MIT License                                  | `MIT`            |
| `open`                      | GNU Lesser General Public License version 3  | `LGPL-3.0-only`  |
| `visible`                   | CleanroomMC License Version 1.0              | Custom           |
| `none`                      | No license                                   | None             |

`visible` is the default. The selected mode controls `checkLicense`, `extractConventions`, the Java header required by Checkstyle, and Maven POM license metadata. The license conventions apply `lifecycle-base`, so `checkLicense` is attached to `check` even without the `java` plugin, and it accepts a matching `LICENSE` in the project directory or a parent directory up to the Git worktree root.

`none` turns licensing off. `checkLicense` and `applyLicenseHeader` are not registered, Checkstyle requires no header, `extractConventions` writes no `LICENSE` or `HEADER`, and the Maven POM declares no license.

`conventions.beginFrom` optionally sets the first copyright year. The generated notice uses only the current year when it is unset and no existing notice is present. With an earlier starting year, it uses `StartingYear-CurrentYear`, for example `2021-2026`. When the year changes, `extractConventions` reads the starting year already stored in `HEADER` or `LICENSE`, preserves it, and advances the ending year. An explicit `beginFrom` value takes precedence. In `open` mode only `HEADER` carries the year: the LGPL license body is the unmodified FSF text and holds no project copyright line. Year preservation only matches notices naming the configured `conventions.author`; renaming the holder starts a new range from the current year.

`conventions.author` optionally sets the copyright holder written into `LICENSE`, `HEADER` and the Java header Checkstyle requires. It defaults to `CleanroomMC contributors`.

```groovy
conventions {
    author = 'Jane Doe'
}
```

### Style Conventions

- Applies [ClearSkies](https://github.com/Rongmario/ClearSkies), which expands star imports. No configuration.
- Applies [FormatJ](https://github.com/Rongmario/FormatJ) with `formatj.toml`.
- Applies Checkstyle with `checkstyle.xml`.
  - Checkstyle needs Java 21, so a lower `conventions.javaMajor` runs it on a Java 25 toolchain.
  - Checkstyle skips every source under the build directory, since those are generated.

The three run in a fixed order, since each one judges what the previous one wrote:
- ClearSkies > FormatJ > Checkstyle

Checkstyle requires the selected license header from `HEADER` as a Java block comment at the top of every `.java` file.
It is matched line by line as a regular expression, with the copyright year left as a pattern, so a new year never
invalidates the header already written into every source file.

`applyLicenseHeader` prepends that header to every Java source that does not already start with it. It never removes
an existing comment, and it skips the build directory. It also advances the copyright year of the root `LICENSE` and `HEADER` when the
year is all that differs, and leaves any other edit alone. Checkstyle does not require the header on any file the task
skips, and still runs every other check on it. Select what the task covers the same way FormatJ does:

```groovy
conventions {
    header {
        sourceSets('main', 'test')          // default: every source set
        include('com/example/**')           // relative to the source directories, default: every file
        exclude('**/vendor/**')
    }
}
```

The `checkstyle.xml` on disk holds an `@LICENSE_HEADER@` placeholder rather than a
usable header. The plugin generates the resolved configuration at
`build/conventions/checkstyle.xml`; point IDE Checkstyle integrations at the generated file.

Checkstyle warns when an imported `Nullable`, `NonNull`, `Nonnull`, `NotNull` or `CheckForNull` annotation does not come from `org.jspecify.annotations`. The advisory stays at import level so legacy or generated fully-qualified references do not block a build.

> [!NOTE]
> FormatJ ships an IntelliJ plugin that reads `formatj.toml`.
>
> Run `extractConventions` (or copy [this file](formatj.toml) to the project root) and use the plugin to perform native formatting.

### Annotations Conventions

Added as `compileOnly` on every source set, so none of them reach a consumer's runtime classpath:

- `org.jspecify:jspecify` for nullness
- `org.jetbrains:annotations`
- `com.cleanroommc:anone`

### Testing Conventions

- `org.junit:junit-bom`, `junit-jupiter` and `junit-platform-launcher`.
  - JUnit 6 needs Java 17. Below that, the default is JUnit 5.14.4.
- `mockito-core` and `mockito-junit-jupiter`.
  - Mockito 5 needs Java 11. Below that, the default is Mockito 4.11.0.
- `org.assertj:assertj-bom`, `assertj-core` and `assertj-guava`.
- `useJUnitPlatform()` on every `Test`.
- Test logging prints passed, skipped and failed, with full exception traces.

### Benchmarking Conventions

Disabled by default. Enable it through the aggregate plugin in `gradle.properties`:

```properties filename="gradle.properties"
conventions.benchmarking = true
```

You can also apply `com.cleanroommc.conventions.benchmarking` directly. It creates an isolated `benchmark` source set rooted at `src/benchmark/java` and `src/benchmark/resources`, with OpenJDK JMH and JCStress on its implementation and annotation processor classpaths. Its compile and runtime classpaths include `main` output and dependencies. It does not inherit from `test` or run as part of `test`, `check` or `build`. A `benchmark` source set the build already declares is configured in place, and an existing `benchmark` or `jcstress` task fails the build.

Put JMH benchmarks and JCStress tests under `src/benchmark/java` and add any benchmark-only libraries to `benchmarkImplementation`:

```groovy filename="build.gradle"
dependencies {
    benchmarkImplementation 'org.example:benchmark-fixtures:1.0.0'
}
```

Run all benchmarks:

```shell
./gradlew benchmark
```

Pass standard JMH arguments through the `JavaExec` task. For example:

```shell
./gradlew benchmark --args='MyBenchmark -wi 3 -i 5 -f 2'
```

Run all JCStress tests:

```shell
./gradlew jcstress
```

The task runs in `build/jcstress`, where JCStress writes its `results` report. Pass standard JCStress arguments through the `JavaExec` task. For example:

```shell
./gradlew jcstress --args='-t MyStress -m quick'
```

### Publishing Conventions

- Adds the `Cleanroom` Maven repository (`https://maven.cleanroommc.com`)
  - Authenticate with `CleanroomUsername` and `CleanroomPassword`.
- Adds a `sources` jar and a `javadoc` jar.
- Fills in POM defaults on every Maven publication:
  - Name
  - Description
  - Url
  - CleanroomMC organization
  - Selected license name and URL
  - `scm` connections.
    - Repository URL comes from `conventions.repositoryUrl`, then the git upstream remote
    - `gradlePlugin.vcsUrl` for plugin projects.
- Creates a `maven` publication from the `java` component (if there is no existing `maven` publication)
  - Unless the project applies `java-gradle-plugin` (which brings its own `pluginMaven` publication)
- For `java-gradle-plugin` projects: applies `com.gradle.plugin-publish`.
- Signs every Maven publication when both `signingKey` and `signingPassword` are set.
  - If either property is missing, signing is left off and publish tasks still run.

- Nothing here writes `cliff.toml`. Only the `git-cliff` CLI reads it, so the release workflow fetches it from this repository at the ref the workflow was called at, unless the project ships its own.

### Mod Publishing

Applied on its own when the project uses a mod toolchain, namely
- `com.cleanroommc.cleanroomgradle`
- `net.minecraftforge.gradle`
- `com.gtnewhorizons.retrofuturagradle`
- `top.outlands.gradle`

Set the property to force it either way, which a toolchain that is not on that list needs:

```properties filename="gradle.properties"
conventions.modPublishing = true
```

This exposes the [mod-publish-plugin's](https://modmuss50.github.io/mod-publish-plugin/) `publishMods` extension. Add either or both distributions:

> [!NOTE]
> The following properties have been applied:
> - Minecraft Version: "1.12.2"
> - Mod Loader: "forge" ("cleanroom" if/when distributions support it)
> - File: the jar output of the "reobfJar" task where the toolchain produces one, otherwise "jar". More than one jar output fails, so set `publishMods.file` yourself in that case
> - Max Retries: 5
> - Version: `project.version`
> - Version Type: (Alpha/Beta/Stable) applied via Cleanroom's Versioning module
> - CurseForge Access Token: `CURSEFORGE_TOKEN` environment variable
> - CurseForge Sides: `client` and `server` are both `true`. A client-only mod sets `server = false`, a server-only mod sets `client = false`
> - Modrinth Access Token: `MODRINTH_TOKEN` environment variable
> - Changelog: contents of the file named by the `CHANGELOG_FILE` environment variable, otherwise `RELEASE_NOTES.md` in the project directory, and empty when the file does not exist. The release workflow points it at its git-cliff release notes

> [!TIP]
> Any value can be overridden through the upstream DSL. A distribution is only configured when it is named here. Check out the [plugin's wiki](https://modmuss50.github.io/mod-publish-plugin/)

```groovy filename="build.gradle"
conventions {
    mods {
        curseforge = '123456'
        modrinth = 'abcdef'

        // curseforge {
        //     server = false // client-only mod
        // }
        // modrinth { }
        // To configure the upstream DSLs
    }
}
```

## Branches

| Branch                    | Purpose                                        | Version                      | CI                                 |
|---------------------------|------------------------------------------------|------------------------------|------------------------------------|
| `master`                  | The release line. Every tag is cut here        | `1.1.2-dev.3+run.24`         | Builds on push, publishes on a tag |
| `develop/<major>.<minor>` | A development line for the version it leads to | `1.4.0-dev.7+run.26`         | Builds on push                     |
| `feature/<slug>`          | New work, merged back through a pull request   | `1.4.0-feature-foo.3+run.28` | Builds on its pull request         |
| `fix/<slug>`              | A fix, merged back through a pull request      | `1.1.2-fix-crash.1+run.29`   | Builds on its pull request         |

The branch prefix matches the commit type the work carries, so a `feature/` branch lands `feat` commits and a `fix/` branch lands `fix` commits, the two types `cliff.toml` puts at the top of a changelog. Any other prefix behaves exactly like those two, so `docs/`, `refactor/` and `chore/` need no extra setup.

`feature/` and `fix/` branches take their number from the line they were cut from and count their commits under their own label, so a branch cut from `develop/1.4` reads `1.4.0-feature-foo.3` and the same branch cut from `master` reads `1.1.2-feature-foo.3`. Only tags on `master` publish. Nothing built from a working branch or a development branch reaches a repository unless a workflow is written to do it.

The version column describes [Cleanroom Versioning](https://github.com/CleanroomMC/CleanroomVersioning) 3.x, which the conventions plugin pins at 3.4.0.

Delete a working branch once it is merged. Delete or rename a development branch once its version is tagged, since a development branch that has been released fails the build by design.

## GitHub Actions

Reusable workflows live in this repository. Pin the `@` ref to a tag (or a commit), which can be better than pinning to `@master` which tracks whatever is latest.

This repository's own wrappers are [`.github/workflows/ci.yml`](.github/workflows/ci.yml) and [`.github/workflows/publish.yml`](.github/workflows/publish.yml). Other CleanroomMC projects should call the reusable files below.

### Build

[`.github/workflows/build.yml`](.github/workflows/build.yml) compiles, tests and uploads `**/build/libs`.

```yaml filename=".github/workflows/ci.yml"
name: CI

on:
  push:
    branches:
      - master
      - 'develop/**'
  pull_request:
    types: [opened, synchronize, reopened, ready_for_review, review_requested]
  workflow_dispatch:

permissions:
  contents: read

jobs:
  build:
    uses: CleanroomMC/Conventions/.github/workflows/build.yml@master
    # with:
    #   working-directory: gradle-plugin
    #   java-version: |
    #     8
    #     25
```

| Input                | Default         | Purpose                                                                |
|----------------------|-----------------|------------------------------------------------------------------------|
| `working-directory`  | `.`             | Directory that contains `gradlew`, or a unique wrapper two levels down |
| `artifact-path`      | `**/build/libs` | Paths uploaded after a successful build                                |
| `if-no-files-found`  | `warn`          | `warn`, `error` or `ignore` when nothing matches                       |
| `java-version`       | `8` and `25`    | Temurin JDKs to install, one per line. The last one launches Gradle    |
| `submodules`         | `true`          | `true`, `recursive` or `false`, passed to `actions/checkout`           |
| `release-branch`     | `master`        | Branch merges are skipped on, matching `versioning.releaseBranch`      |
| `timeout-minutes`    | `15`            | Job timeout                                                            |
| `cache-provider`     | `enhanced`      | `basic` (MIT) or `enhanced` (Gradle Terms of Use)                      |
| `build-scan-publish` | `true`          | Publish build scans to `scans.gradle.com`                              |

The workflow runs `./gradlew build`. It checks out the full history and tags, which Versioning reads, and the run number reaches the version through the Actions environment. Draft PRs are skipped until they are marked ready for review.

The push filter keeps `feature/` and `fix/` branches from building twice for one commit, once for the push and once for the pull request. Drop it to build every pushed branch, at the cost of that duplicate run.

A guard job skips a merge commit pushed to `release-branch`. It sits between the merge and the release tag, so it computes the next patch of the previous tag, a number that will never ship. Merges into a development branch still build, since that branch pins its own number.

### Release

[`.github/workflows/release.yml`](.github/workflows/release.yml) builds the tag, generates release notes and `CHANGELOG.md` through git-cliff, then optionally publishes. For tags on the default branch, the generated `CHANGELOG.md` is committed there after the release. A tag build fails before it builds when another tag names the same number, so `0.5.0-beta` cannot follow `0.5.0-alpha`.

```yaml filename=".github/workflows/publish.yml"
name: Publish

on:
  push:
    tags:
      - '[0-9]+.[0-9]+.[0-9]+'
      - '[0-9]+.[0-9]+.[0-9]+-*'
  workflow_dispatch:

permissions:
  contents: write
  issues: read
  pull-requests: read

jobs:
  release:
    uses: CleanroomMC/Conventions/.github/workflows/release.yml@master
    with:
      publish-maven: true
      publish-plugin-portal: false
      publish-mods: false
    secrets:
      MAVEN_NAME: ${{ secrets.MAVEN_NAME }}
      MAVEN_PASSWORD: ${{ secrets.MAVEN_PASSWORD }}
      # CURSEFORGE_TOKEN: ${{ secrets.CURSEFORGE_TOKEN }}
      # MODRINTH_TOKEN: ${{ secrets.MODRINTH_TOKEN }}
      # CHANGELOG_TOKEN: ${{ secrets.CHANGELOG_TOKEN }}
```

Pass each secret the enabled inputs need, as listed in the second table below. `secrets: inherit` only reaches a reusable workflow in the same organisation or enterprise, so a caller outside CleanroomMC would receive none of them.

A library typically enables `publish-maven`. A Gradle plugin also sets `publish-plugin-portal: true`. A mod sets `publish-mods: true` here, and Gradle picks the mod conventions up from the toolchain.

| Input                   | Default               | Purpose                                                                   |
|-------------------------|-----------------------|---------------------------------------------------------------------------|
| `working-directory`     | `.`                   | Directory that contains `gradlew`                                         |
| `artifact-path`         | `**/build/libs/*.jar` | Jars attached to the GitHub Release                                       |
| `submodules`            | `true`                | `true`, `recursive` or `false`, passed to `actions/checkout`              |
| `cliff-config`          | `cliff.toml`          | Local override. If missing, the workflow fetches this repo's `cliff.toml` |
| `java-version`          | `8` and `25`          | Temurin JDKs to install, one per line. The last one launches Gradle       |
| `timeout-minutes`       | `30`                  | Job timeout                                                               |
| `cache-provider`        | `basic`               | Gradle User Home cache                                                    |
| `publish-maven`         | `true`                | `publishAllPublicationsToCleanroomRepository`                             |
| `publish-plugin-portal` | `false`               | `publishPlugins`                                                          |
| `publish-mods`          | `false`               | `publishMods` (CurseForge / Modrinth)                                     |

| Secret                  | Used when                |
|-------------------------|--------------------------|
| `MAVEN_NAME`            | `publish-maven`          |
| `MAVEN_PASSWORD`        | `publish-maven`          |
| `GRADLE_PUBLISH_KEY`    | `publish-plugin-portal`  |
| `GRADLE_PUBLISH_SECRET` | `publish-plugin-portal`  |
| `SIGNING_KEY`           | `publish-plugin-portal`  |
| `SIGNING_PASSWORD`      | `publish-plugin-portal`  |
| `CURSEFORGE_TOKEN`      | `publish-mods`           |
| `MODRINTH_TOKEN`        | `publish-mods`           |
| `CHANGELOG_TOKEN`       | Protected default branch |

`publish-mods` needs at least one of the two store tokens. A tag always creates a GitHub Release with the matched jars, even when every publish input is false. The generated `CHANGELOG.md` is committed to the default branch when the tag is on that branch.
The commit is pushed with `CHANGELOG_TOKEN` when it is set, otherwise with `GITHUB_TOKEN`.

> [!IMPORTANT]
> `CHANGELOG_TOKEN` must be set when the default branch is protected, since `GITHUB_TOKEN` cannot push past required reviews or push restrictions. Use a token whose owner may push to that branch, or the changelog commit fails after the release has already published.

git-cliff uses the first of: the path in `cliff-config`, that file at the repository root, then `cliff.toml` from this Conventions ref.
