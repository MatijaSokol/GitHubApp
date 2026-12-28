# GitHub App

[![PR checks](https://github.com/MatijaSokol/GitHubApp/actions/workflows/pr_checks.yml/badge.svg?branch=develop)](https://github.com/MatijaSokol/GitHubApp/actions/workflows/pr_checks.yml?query=branch%3Adevelop)
[![Kotlin](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2FMatijaSokol%2FGitHubApp%2Fdevelop%2Fgradle%2Flibs.versions.toml&query=%24.versions.kotlin&label=Kotlin&color=7F52FF&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Min SDK](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2FMatijaSokol%2FGitHubApp%2Fdevelop%2Fgradle%2Flibs.versions.toml&query=%24.versions.minSdk&label=Min%20SDK&color=3DDC84&logo=android&logoColor=white)](gradle/libs.versions.toml)
[![Target SDK](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2FMatijaSokol%2FGitHubApp%2Fdevelop%2Fgradle%2Flibs.versions.toml&query=%24.versions.targetSdk&label=Target%20SDK&color=3DDC84&logo=android&logoColor=white)](gradle/libs.versions.toml)
[![Release](https://img.shields.io/github/v/release/MatijaSokol/GitHubApp?label=Release&display_name=release)](https://github.com/MatijaSokol/GitHubApp/releases/latest)

GitHub App is a Kotlin Android application for searching and browsing GitHub repositories. It is built with
Jetpack Compose, Navigation 3, Hilt, Ktor, SQLDelight, and a clean multi-module architecture.

Users can search repositories, paginate through results, sort by stars,
forks, or last update date, open author profiles in the browser, and view repository details in the paid variant.

## Features

- Repository search powered by the GitHub REST API.
- Infinite pagination with refresh and append error states.
- Sort options for stars, forks, and update date.
- Repository detail screen with author, topic, stats, language, description, and external repository/profile links.
- Free and paid app modes. The free variant blocks the detail screen; the paid variant enables it.
- Light and dark theme that follows the system setting, with Material You dynamic color from the wallpaper on
  Android 12+. Older versions use the static brand palettes.
- Themed (monochrome) launcher icon on Android 13+ that follows the wallpaper colors when themed icons are enabled.
- Shared element transitions between list and detail surfaces.
- Predictive back gesture support.
- SQLDelight database layer and datasource test fakes. Offline/local persistence is still a work in progress.
- Unit, Android, and Compose UI test coverage around domain logic, navigation, list, and detail flows.

## Screenshots

<table width="100%">
  <tr>
    <td width="33%" align="center"><b>List screen (light)</b></td>
    <td width="33%" align="center"><b>Details screen (light)</b></td>
    <td width="33%" align="center"><b>Shared element transition (light)</b></td>
  </tr>
  <tr>
    <td width="33%" align="center">
      <img src="previews/screenshot_list_light.png" width="240" alt="Repository list screen in light theme"/>
    </td>
    <td width="33%" align="center">
      <img src="previews/screenshot_details_light.png" width="240" alt="Repository detail screen in light theme"/>
    </td>
    <td width="33%" align="center">
      <img src="previews/shared_element_transition_light.gif" width="240" alt="Shared element transition from the repository list to the detail screen and back in light theme"/>
    </td>
  </tr>
  <tr>
    <td width="33%" align="center"><b>List screen (dark)</b></td>
    <td width="33%" align="center"><b>Details screen (dark)</b></td>
    <td width="33%" align="center"><b>Shared element transition (dark)</b></td>
  </tr>
  <tr>
    <td width="33%" align="center">
      <img src="previews/screenshot_list_dark.png" width="240" alt="Repository list screen in dark theme"/>
    </td>
    <td width="33%" align="center">
      <img src="previews/screenshot_details_dark.png" width="240" alt="Repository detail screen in dark theme"/>
    </td>
    <td width="33%" align="center">
      <img src="previews/shared_element_transition_dark.gif" width="240" alt="Shared element transition from the repository list to the detail screen and back in dark theme"/>
    </td>
  </tr>
</table>

## Architecture

The project uses a multi-module setup with a small application module and feature/domain/data modules under `repo`.

```text
app/                     Application entry point, app-level Hilt setup, mode-specific sources, navigation
core/                    Shared Kotlin utilities, errors, app mode, logging contract, build config (pure Kotlin/JVM)
core-ui/                 Shared Compose components, UiText, navigation destination types, UI helpers
repo/                    Empty container project for the repository feature (`:repo`, no build file of its own)
  domain/                Repository models, contracts, paginator contract, use cases (pure Kotlin/JVM)
  datasource/            Ktor GitHub API client, network mapping, paginator, SQLDelight cache (Kotlin/JVM)
  datasource-test/       Fakes and JSON fixtures for tests
  list/                  Repository list screen, ViewModel, UI tests
  detail/                Repository detail screen, ViewModel, UI tests
konsist/                 Project-wide Konsist architecture and naming tests
test/                    Shared test fixtures
quality/                 detekt.yml, plus the `:quality` project that runs ktlint and detekt on build-logic
build-logic/             Gradle convention plugins, quality setup, versioning tasks
```

Domain modules stay free of Android dependencies. Datasource modules implement domain contracts and can own DI
bindings for their implementations when the binding fits the module's platform and Hilt component. UI modules depend
on domain and shared UI helpers. Application-level setup, Android context providers, Android-specific Hilt components,
and composition decisions stay in `app`.

The diagrams below show the same structure visually:

- [Module dependency graph](#module-dependency-graph) — how Gradle modules depend on each other
- [Layered architecture](#layered-architecture) — presentation, domain, and data layers
- [Feature module structure](#feature-module-structure) — the MVI pieces inside a feature module

The build setup behind these modules is described in [Gradle Configuration](#gradle-configuration).

### Module Dependency Graph

Production `implementation` dependencies between Gradle modules, as declared in each module's `build.gradle.kts`.
Test-support modules (`repo:datasource-test`, `test`, `konsist`) and the `quality` project (static analysis for
`build-logic`, no sources or dependencies) are left out, as they are in the Konsist layer rule.
Arrows point from the consumer to the dependency. Shapes mark the module type: stadium = Android application,
rectangle = Android library, hexagon = pure Kotlin/JVM library.

```mermaid
flowchart TD
    app(["app<br/>Android application"])

    subgraph feature["Feature UI"]
        list["repo:list<br/>Android library + Compose"]
        detail["repo:detail<br/>Android library + Compose"]
    end

    datasource{{"repo:datasource<br/>Kotlin/JVM + SQLDelight"}}
    domain{{"repo:domain<br/>Kotlin/JVM"}}
    coreUi["core-ui<br/>Android library + Compose"]
    core{{"core<br/>Kotlin/JVM"}}

    app --> list
    app --> detail
    app --> datasource
    app --> domain
    app --> coreUi
    app --> core

    list --> coreUi
    list --> domain
    list --> core
    detail --> coreUi
    detail --> domain
    detail --> core

    datasource --> domain
    datasource --> core
    domain --> core
    coreUi --> core
```

The same graph is enforced at package level by Konsist (`package layers have correct dependencies` in
`ArchitectureKonsistTest`), so a new production dependency has to be added in both places.

### Layered Architecture

The repository feature is split into three layers. Presentation and data both depend on the domain layer, and the
domain layer depends on nothing but `core`. The data layer plugs in by implementing domain contracts, and Hilt wires
the implementations together; the bindings live in the modules listed below the diagram.

```mermaid
flowchart TB
    subgraph presentation["Presentation · repo:list, repo:detail · Android"]
        listVm["RepoListViewModel"]
        detailVm["RepoDetailViewModel"]
    end

    subgraph data["Data · repo:datasource · Kotlin/JVM"]
        serviceImpl["RepoServiceImpl<br/>Ktor → api.github.com"]
        paginatorImpl["BasicPaginator"]
        cacheImpl["RepoCacheImpl<br/>SQLDelight (work in progress)"]
    end

    subgraph domainLayer["Domain · repo:domain · pure Kotlin/JVM"]
        useCases["Use cases<br/>SortReposUseCase · GetRepoDetailsUseCase"]
        contracts["Contracts<br/>RepoService · Paginator · RepoCache"]
        models["Models<br/>Repo · Author · RepoSortType"]
    end

    listVm -- depends on --> useCases
    listVm -- depends on --> contracts
    detailVm -- depends on --> useCases
    useCases --> contracts
    contracts --> models

    serviceImpl -. implements .-> contracts
    paginatorImpl -. implements .-> contracts
    cacheImpl -. implements .-> contracts
```

- `RepoService` and `RepoCache` are bound to their implementations in `repo:datasource`
  (`DataSourceModule`), because the choice is not app-specific.
- `Paginator` is bound to `BasicPaginator` in `app` (`ViewModelModule`), because the binding uses the Android-only
  `ViewModelComponent`.
- The `SqlDriver` that `RepoDatabase` needs is provided in `app` (`CacheModule`), because `AndroidSqliteDriver` needs
  an Android `Context`.
- `AppLogger` (from `core`) is bound to `TimberLogger` in `app` (`LoggingModule`).
- `AppBuildConfig` (from `core`) is provided in `app` (`BuildConfigModule`), because only `app` has a generated
  `BuildConfig`. Other modules inject it, e.g. `repo:datasource`'s `NetworkModule` turns on HTTP logging when
  `isDebug` is `true`.
- `AppDispatchers` (from `core`) is provided in `app` (`DispatchersModule`), the only place that may use
  `Dispatchers.*`. Composables read it from `LocalAppDispatchers`, which `AppContent` provides.
- `RepoCache` is implemented and bound, but not yet used by any screen; offline/local persistence is work in progress.

## Presentation Pattern

Feature screens follow an MVI-style structure:

- `*State` holds stable UI state, using immutable collections where lists are exposed to Compose.
- `*Event` models user input sent to a ViewModel through `onEvent`.
- `*Action` models one-shot effects such as navigation, browser launches, scroll requests, or messages.
- `*ViewModel` exposes state through `StateFlow` and actions through a `Channel.receiveAsFlow()`.
- `*UiMapper` maps domain/loading/error data into UI state, retaining resource-backed text as unresolved `UiText`.

### Feature Module Structure

How the MVI pieces of one feature module fit together. The screen composable lives in the feature module; the
navigation entry that collects state and handles actions (`RepoListEntry`, `RepoDetailEntry`) lives in `app`'s
`AppContent`.

```mermaid
flowchart LR
    subgraph appModule["app"]
        entry["Nav entry<br/>e.g. RepoListEntry"]
    end

    subgraph featureModule["Feature module, e.g. repo:list"]
        screen["Screen composable<br/>e.g. RepoList"]
        vm["*ViewModel<br/>onEvent(event)"]
        mapper["*UiMapper<br/>domain → *State<br/>text kept as UiText"]
        state["state: StateFlow of *State"]
        actions["actions: Flow of *Action<br/>Channel.receiveAsFlow()"]
    end

    subgraph domainModule["repo:domain"]
        domainApi["Use cases and contracts<br/>e.g. SortReposUseCase, Paginator"]
    end

    screen -- "*Event" --> vm
    vm -- calls --> domainApi
    domainApi -- "domain models" --> vm
    vm -- "combine(...)" --> mapper
    mapper --> state
    vm -- "send(*Action)" --> actions
    state -- "collectAsStateWithLifecycle()" --> entry
    actions -- "ObserveAsEvent" --> entry
    entry -- "state + onEvent" --> screen
```

## Tech Stack

| Category             | Technology                                                                                                 |
|----------------------|------------------------------------------------------------------------------------------------------------|
| Language             | Kotlin                                                                                                     |
| Background work      | Coroutines, Flow                                                                                           |
| UI                   | Jetpack Compose, Material 3, Backdrop                                                                      |
| Navigation           | Navigation 3, Shared element transitions                                                                   |
| Networking           | Ktor, Kotlinx Serialization                                                                                |
| Local storage        | SQLDelight (offline/local persistence is work in progress)                                                 |
| Images               | Coil                                                                                                       |
| Dependency injection | Hilt                                                                                                       |
| Error handling       | Arrow                                                                                                      |
| Logging              | `AppLogger` abstraction backed by Timber (debug builds only)                                               |
| Testing              | JUnit, MockK, Turbine, Kluent, Compose UI tests                                                            |
| Quality              | Ktlint, Detekt, Compose Detekt rules, Compose Stability Analyzer, Android Lint, Konsist architecture tests |
| Build                | AGP, Gradle, convention plugins, version catalog, Kotlin DSL                                               |

## Requirements

- Android Studio with JDK 21 configured.
- Minimum supported Android version: API 24.
- Compile SDK: API 37.2 (API 37 with minor API level 2; install the `Android SDK Platform 37.2` package).
- Target SDK: API 37.

The Gradle wrapper is checked in, so local builds should use `./gradlew`.

## Build Variants

The application has two flavor dimensions:

| Dimension   | Flavors        |
|-------------|----------------|
| Environment | `dev`, `prod`  |
| Mode        | `free`, `paid` |

Gradle combines dimensions in environment-then-mode order, producing variants such as:

- `devFreeDebug`
- `prodFreeRelease`
- `devPaidDebug`
- `prodPaidRelease`

Mode behavior:

- `free` uses `com.matijasokol.githubapp.free`, shows the app name `GitHub App Free`, and blocks repository details.
- `paid` uses `com.matijasokol.githubapp`, shows the app name `GitHub App`, and enables repository details.

### Debug launcher ribbon

Debug builds of every flavor combination share one launcher icon, and `dev` and `prod` builds of the same mode share an
application ID, so installing one replaces the other. To show which variant is installed, debug builds get a dark red
ribbon across the bottom of the icon that names the flavor, e.g. `devFree` or `prodPaid`. Release builds keep the
original icon.

<table>
  <tr>
    <td align="center"><b>Release</b></td>
    <td align="center"><b>devFreeDebug</b></td>
    <td align="center"><b>devPaidDebug</b></td>
    <td align="center"><b>prodFreeDebug</b></td>
    <td align="center"><b>prodPaidDebug</b></td>
  </tr>
  <tr>
    <td align="center"><img src="previews/icon_release.png" width="96" alt="Release launcher icon without a ribbon"/></td>
    <td align="center"><img src="previews/icon_dev_free_debug.png" width="96" alt="devFree debug launcher icon"/></td>
    <td align="center"><img src="previews/icon_dev_paid_debug.png" width="96" alt="devPaid debug launcher icon"/></td>
    <td align="center"><img src="previews/icon_prod_free_debug.png" width="96" alt="prodFree debug launcher icon"/></td>
    <td align="center"><img src="previews/icon_prod_paid_debug.png" width="96" alt="prodPaid debug launcher icon"/></td>
  </tr>
</table>

The images above are documentation only. They were rendered with the plugin's ribbon filter from the round
`mipmap-xxxhdpi` icon. The build never reads them.

- The ribbon comes from the [Easylauncher](https://github.com/usefulness/easylauncher-gradle-plugin) Gradle plugin,
  configured in the `githubapp.easylauncher` convention plugin.
- Icons are badged only at build time. The source artwork is never modified, and no badged images are committed.
- The debug splash screen and the Android 13+ themed icon show the ribbon too.

## Build and Run

Clone the repository and open it in Android Studio:

```bash
git clone https://github.com/MatijaSokol/GitHubApp.git
cd GitHubApp
```

Then sync Gradle and run one of the debug variants, for example `devPaidDebug` or `prodFreeDebug`.

Debug variants build without any extra setup. Release builds use the signing config in `release/` and need these
environment variables:

```bash
export GITHUBAPP_STORE_PASSWORD=...
export GITHUBAPP_KEY_PASSWORD=...
```

Release builds run R8 with code minification, obfuscation and resource shrinking, configured by the
`githubapp.android.application` convention plugin
([`ConfigureBuildTypes.kt`](build-logic/convention/src/main/kotlin/ConfigureBuildTypes.kt)).
`app/proguard-rules.pro` only adds rules that the libraries' bundled consumer rules don't cover, currently keeping line
numbers (with source file names hidden) for crash reports. Each release build writes
`app/build/outputs/mapping/<variant>/mapping.txt`; keep it to retrace obfuscated stack traces.

Common Gradle commands:

```bash
# Build all debug variants
./gradlew assembleDebug

# Build release variants (requires the signing environment variables above)
./gradlew assembleRelease

# Build the same release variants used by CI
./gradlew assembleProdFreeRelease
./gradlew assembleProdPaidRelease

# Run unit tests for every module and variant, including Konsist
./gradlew test

# Run app and feature unit tests explicitly
./gradlew app:test repo:domain:test repo:datasource:test repo:list:test repo:detail:test konsist:test

# Run Konsist architecture tests
./gradlew konsist:test

# Instrumented / Compose UI tests (needs a running device or emulator; not run in CI)
./gradlew app:connectedDevPaidDebugAndroidTest
./gradlew repo:list:connectedDebugAndroidTest repo:detail:connectedDebugAndroidTest

# Static analysis and formatting checks (all modules and the build-logic included build)
./gradlew ktlintCheck detekt

# Static analysis for build-logic only (run by the :quality project)
./gradlew :quality:ktlintCheck :quality:detekt

# XML formatting check (indentation in multiples of 4, a tab counts as 4; no trailing whitespace; newline at end of file)
./gradlew xmlFormatCheck

# Tests for the build-logic convention plugins (e.g. the XML format checker)
./gradlew :build-logic:convention:test

# Verify the SQLDelight migrations against the committed schema snapshots
./gradlew verifySqlDelightMigration

# Compare the stability of all composables with the committed baselines
./gradlew devFreeDebugStabilityCheck debugStabilityCheck

# Update the stability baselines (only for intentional changes)
./gradlew devFreeDebugStabilityDump debugStabilityDump

# Android Lint (fails only on issues not in the module's lint-baseline.xml)
./gradlew lint

# Regenerate the Android Lint baselines
./gradlew updateLintBaseline

# Format Kotlin sources (all modules and build-logic)
./gradlew ktlintFormat

# Generate Compose compiler stability reports/metrics (output: <module>/build/compose_metrics)
./gradlew repo:list:assembleRelease -Pgithubapp.enableComposeCompilerReports=true
```

### Inspecting network traffic

Debug builds trust user-installed CA certificates, so HTTPS traffic can be inspected with Charles Proxy, Proxyman or
mitmproxy. Install the proxy's root CA on the device or emulator, point its proxy setting at your machine, and run any
debug variant. Release builds keep Android's default trust, so they fail TLS through a proxy.

## Gradle Configuration

Module build files stay short: shared setup lives in convention plugins under `build-logic/convention`, versions live
in the version catalog, and modules reference each other through type-safe project accessors.

### Convention Plugins

`build-logic` is an included build (`pluginManagement { includeBuild("build-logic") }` in `settings.gradle.kts`).
Plugins are registered in [`build-logic/convention/build.gradle.kts`](build-logic/convention/build.gradle.kts) and
exposed to modules through `githubapp-*` aliases in the `[plugins]` table of the version catalog.

Modules apply the rounded plugins; an arrow means that a plugin applies another one. `githubapp.quality` is also
applied directly by the `:quality` project.

```mermaid
flowchart LR
    application(["githubapp.android.application"]) --> versioning["githubapp.versioning"]
    application --> quality["githubapp.quality"]
    application --> easylauncher["githubapp.easylauncher"]
    library(["githubapp.android.library"]) --> quality
    jvm(["githubapp.jvm.library"]) --> quality
    applicationCompose(["githubapp.android.application.compose"])
    libraryCompose(["githubapp.android.library.compose"])
    hilt(["githubapp.hilt"])
    sqldelight(["githubapp.sqldelight"])
```

- **`githubapp.android.application`** (`app`): the shared Android setup (below), target SDK, version code and name,
  `buildConfig`, `CustomTestRunner`, the `environment` × `mode` flavors
  ([`ConfigureProductFlavors.kt`](build-logic/convention/src/main/kotlin/ConfigureProductFlavors.kt)), build types,
  signing and R8 ([`ConfigureBuildTypes.kt`](build-logic/convention/src/main/kotlin/ConfigureBuildTypes.kt)), and the
  output file name.
- **`githubapp.android.library`** (`core-ui`, `repo:list`, `repo:detail`): the shared Android setup and
  `AndroidJUnitRunner`.
- **`githubapp.android.application.compose`** and **`githubapp.android.library.compose`** (`app`, `core-ui`,
  `repo:list`, `repo:detail`): the Compose compiler plugin, the Compose BOM and libraries, the Compose UI test
  dependencies (`ui-test-junit4` for `androidTest`, `ui-test-manifest` for debug), the Compose and Coil opt-ins, the
  optional compiler reports, and the [Compose stability check](#compose-stability-check)
  ([`ConfigureComposeStability.kt`](build-logic/convention/src/main/kotlin/ConfigureComposeStability.kt)).
- **`githubapp.jvm.library`** (`core`, `repo:domain`, `repo:datasource`, `repo:datasource-test`, `test`, `konsist`): the
  Kotlin JVM plugin, Java compatibility, the shared Kotlin compiler options and JUnit Jupiter unit tests.
- **`githubapp.hilt`** (`app`, `repo:datasource`, `repo:list`, `repo:detail`): KSP, and Hilt with its KSP processor
  (`hilt-android` + `hilt-android-compiler` in Android modules, `hilt-core` + `hilt-compiler` in Kotlin/JVM modules). In
  `app` it also applies the Hilt Gradle plugin and adds `hilt-android-testing` with its processor for instrumented
  tests. It is the only place with the `kotlin-metadata-jvm` workaround for Hilt
  ([#289](https://github.com/MatijaSokol/GitHubApp/issues/289)).
- **`githubapp.sqldelight`** (`repo:datasource`): SQLDelight with its coroutines extensions, and `verifyMigrations` and
  `schemaOutputDirectory` for every database. The module creates `RepoDatabase` with its package name (see
  [Data Notes](#data-notes)).
- **`githubapp.versioning`**, **`githubapp.quality`** and **`githubapp.easylauncher`**: applied through the other
  conventions; see [Versioning](#versioning), the checks below, and the [debug launcher ribbon](#debug-launcher-ribbon).

The application and library conventions share one setup on AGP's `CommonExtension`
([`ConfigureAndroid.kt`](build-logic/convention/src/main/kotlin/ConfigureAndroid.kt)): compile SDK 37.2 and minimum SDK
from the version catalog, Java compatibility, the packaging excludes and merges for license files, Android Lint
([`ConfigureLint.kt`](build-logic/convention/src/main/kotlin/ConfigureLint.kt)), unit tests and the Kotlin compiler
options. Shared logic lives in internal `Project.configure*` functions; the plugin classes only apply plugins and call
them. Modules apply the `kotlinx.serialization` plugin through its catalog alias only where they declare `@Serializable`
types (`core-ui`, `repo:datasource`).

Unit tests are set up by the conventions
([`ConfigureTests.kt`](build-logic/convention/src/main/kotlin/ConfigureTests.kt)), so module build files only add their
own test dependencies (`testFixtures(projects.test)`, `repo:datasource-test`, Konsist, the Ktor mock engine):

- Android modules get the JUnit BOM, `junit-jupiter`, the `test` bundle (MockK, Kluent, Turbine,
  kotlinx-coroutines-test) and `junit-platform-launcher`, and every `Test` task runs on the JUnit Platform.
- Kotlin/JVM modules use the `test` [JVM test suite](https://docs.gradle.org/current/userguide/jvm_test_suite_plugin.html)
  with `useJUnitJupiter(libs.versions.junitBom)`, which adds JUnit Jupiter and the launcher, plus the `test` bundle.
- `build-logic` uses a JVM test suite of its own, with Kluent.
- Instrumented tests (`androidTest`) use JUnit 4 and get no Jupiter dependency.

`githubapp.quality` applies the static analysis and formatting checks to every module that uses it:

- **Detekt**, configured with `quality/detekt.yml`, plus the `detekt-formatting` and Compose
  (`io.nlopez.compose.rules`, rule set `Compose`) rule sets; HTML, TXT and XML reports. It analyses Kotlin files and
  scripts (`*.kt`, `*.kts`) in every source set under the module's `src/` (flavors, flavor tests, `androidTest`,
  `testFixtures`); test-only rule excludes match any `src/test*` or `src/androidTest*` folder
- **ktlint**: covers the same `*.kt`/`*.kts` files; `ktlintCheck` (with an HTML report in `build/reports/ktlint.html`)
  and `ktlintFormat`
- **`xmlFormatCheck`** (task in [`quality/`](build-logic/convention/src/main/kotlin/quality)): checks XML under the
  module's `src/` for indentation in multiples of 4 (a tab counts as 4), trailing whitespace and a final newline, and
  writes `build/reports/xml-format.txt`. It is wired into `check` wherever the module has one.

`build-logic` can't apply its own convention plugin, so the `:quality` project
([`quality/build.gradle.kts`](quality/build.gradle.kts)) applies `githubapp.quality` to the `build-logic` sources through
`githubappQuality { kotlinSources.setFrom(...) }`. The usual `ktlintCheck`, `ktlintFormat` and `detekt` commands cover it
too, with reports in `quality/build/reports`.

### Compose Stability Check

The [Compose Stability Analyzer](https://github.com/skydoves/compose-stability-analyzer) compares the stability of every
composable with the baseline committed in `<module>/stability`. The build fails on any stability change (improvements
too), on an added or removed composable, on a missing baseline, and when the checked variant (`devFreeDebug` for `app`,
`debug` for the libraries) no longer exists.

```bash
# Compare with the baselines (app, then the libraries)
./gradlew devFreeDebugStabilityCheck debugStabilityCheck

# Update the baselines
./gradlew devFreeDebugStabilityDump debugStabilityDump
```

Fix regressions instead of updating the baselines. For intentional changes, commit the new baselines and explain why in
the PR. The analyzer works only with the exact Kotlin version it was built for, so update the two together.

### Type-Safe Project Accessors

`settings.gradle.kts` enables `TYPESAFE_PROJECT_ACCESSORS`, so modules depend on each other through generated
`projects.*` accessors instead of string paths. Path segments become properties, and kebab-case names become
camelCase:

```kotlin
dependencies {
    implementation(projects.core)                       // :core
    implementation(projects.coreUi)                     // :core-ui
    implementation(projects.repo.domain)                // :repo:domain
    testImplementation(projects.repo.datasourceTest)    // :repo:datasource-test
    testImplementation(testFixtures(projects.test))     // test fixtures of :test
}
```

A misspelled or removed module fails at compile time of the build script rather than at dependency resolution.

### Java and JVM Version

The Java/JVM version is set once, as the `java` version in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).
[`VersionCatalogExt.kt`](build-logic/convention/src/main/kotlin/VersionCatalogExt.kt) reads it as `javaVersion` and
`jvmTarget`, and the convention plugins apply it to:

- Android `compileOptions` (`sourceCompatibility` / `targetCompatibility`) in application and library modules
- the `java` extension in Kotlin/JVM modules
- `jvmTarget` of every Kotlin JVM compile task

[`ConfigureKotlin.kt`](build-logic/convention/src/main/kotlin/ConfigureKotlin.kt) sets the other compiler options on
every module's `kotlin` extension: `allWarningsAsErrors`, `-Xreturn-value-checker=full`, and the coroutines opt-ins
(`ExperimentalCoroutinesApi`, `FlowPreview`) through `compilerOptions.optIn`. A Kotlin warning in any module or source
set fails the build. Fix the cause, or suppress it on the smallest declaration with a short reason, never for a whole
module.

`build-logic/convention/build.gradle.kts` reads the same `java` catalog version and sets `allWarningsAsErrors` for
compiling the plugins themselves. Builds need JDK 21 (see [Requirements](#requirements)).

### Build Performance

The root `gradle.properties` enables parallel builds, the local build cache and the
[configuration cache](https://docs.gradle.org/current/userguide/configuration_cache.html). Configuration cache problems
fail the build; fix them instead of turning them into warnings. In build logic, prefer `providers` for reading files and
environment variables at configuration time, and don't use `Project` inside task actions.

## Data Notes

Network calls target `https://api.github.com` through Ktor. The current client does not attach a GitHub token,
so local usage is subject to GitHub's unauthenticated API rate limits. If list loading starts returning errors
after repeated searches, wait for the limit to reset or add authenticated API support before heavy testing.

Debug builds log every GitHub API request and response, headers and bodies included, under the `Network` Logcat tag
(filter with `tag:Network`). `Authorization`, `Proxy-Authorization`, `Cookie`, and `Set-Cookie` values are logged as
`***`. Release builds don't install Ktor's logging plugin. Large search responses are split across several consecutive
`Network` entries, because Logcat caps a single entry at about 4 KB.

The SQLDelight local database layer is present, but offline/local persistence behavior is still being built out.
`repo:datasource` keeps a snapshot of every `RepoDatabase` schema version (`<version>.db`) in
`repo/datasource/src/main/sqldelight/databases`, and `verifySqlDelightMigration` (run by the PR checks) applies the
`.sqm` migrations to each snapshot and compares the result with the `.sq` files. To change the schema, edit the `.sq`
files, add `<version>.sqm` that migrates the latest snapshot's version to the next one, run
`./gradlew :repo:datasource:generateMainRepoDatabaseSchema`, and commit the new snapshot.

### Backup

Local data is excluded from Auto Backup and device transfer (`app/src/main/res/xml/data_extraction_rules.xml`,
`backup_rules.xml`): it's a re-downloadable cache, and a restored copy could be stale. Back up a file only once it holds
data the user would miss, like settings or favorites.

## Versioning

App version values live in `release/version.properties` and are read by the custom `githubapp.versioning`
convention plugin. The build fails if the file or any of its values is missing or invalid.

The version name is also part of every build output's file name: `<rootProject.name>-<versionName>-<flavors>-<buildType>`,
e.g. `app/build/outputs/apk/prodFree/release/GitHubApp-1.3.0.1-prod-free-release.apk`.

The versioning tasks are in the `versioning` group, so `./gradlew tasks --group versioning` lists them:

```bash
./gradlew printVersion        # prints version name and version code
./gradlew printVersionName    # prints version name only (used by CI)
./gradlew incrementMajor      # X+1.0.0.1
./gradlew incrementMinor      # X.Y+1.0.1
./gradlew incrementPatch      # X.Y.Z+1.1
./gradlew incrementBuild      # X.Y.Z.B+1
```

## GitHub Actions

All workflows run on `ubuntu-latest`. All except `claude.yml` share the JDK 21 + Gradle setup in
`.github/actions/setup-build`.
Every job has a timeout, so a stuck one stops early: 30 minutes for `claude.yml`, 15 minutes for the rest.

| Workflow                                   | Runs on                                           | What it does                                                                                  |
|--------------------------------------------|---------------------------------------------------|-----------------------------------------------------------------------------------------------|
| `pr_checks.yml`                            | PRs and pushes to `master`, `develop`, `release*` | Static analysis, release builds and tests (see below)                                         |
| `claude.yml`                               | `@claude` mention in an issue or PR               | Claude Code assistant                                                                         |
| `claude-code-review.yml`                   | PR opened or updated                              | Automatic Claude review based on `AGENTS.md` (skips fork and Dependabot PRs)                  |
| `distribute_release_prod_apk_artifact.yml` | Manual (choose `free` or `paid`)                  | Builds the selected release APK with the version in its name and uploads its R8 `mapping.txt` |
| `increment_version.yml`                    | Manual                                            | Bumps the app version and opens a PR into `develop`                                           |

A new push to a PR cancels the older `pr_checks.yml` run of that PR. Pushes to `master`, `develop` and `release*` don't
cancel each other, so every push gets a full check result.

`pr_checks.yml` jobs run in parallel and upload their reports even when they fail:

| Job               | Command                                                                                                                                | Artifact                                    |
|-------------------|----------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------|
| `static-analysis` | `./gradlew ktlintCheck detekt lint xmlFormatCheck verifySqlDelightMigration devFreeDebugStabilityCheck debugStabilityCheck --continue` | `static-analysis-reports`                   |
| `build-free`      | `./gradlew assembleProdFreeRelease`                                                                                                    | `GitHubApp-prod-free-release` (kept 2 days) |
| `build-paid`      | `./gradlew assembleProdPaidRelease`                                                                                                    | `GitHubApp-prod-paid-release` (kept 2 days) |
| `unit-test`       | `./gradlew test :build-logic:convention:test` (includes Konsist)                                                                       | `unit-test-reports`                         |

`static-analysis` also runs ktlint and Detekt for `build-logic` (through the `:quality` project's `ktlintCheck` and
`detekt` tasks), and its reports are part of `static-analysis-reports`.

Android Lint fails only on issues missing from the module's `lint-baseline.xml`. Regenerate the baselines with
`./gradlew updateLintBaseline` only when intentionally accepting existing issues. The
[Compose stability check](#compose-stability-check) compares the composables with the committed baselines.

Dependabot checks Gradle and GitHub Actions dependencies monthly and proposes only versions released at least 7 days ago.
`androidx.*` and `com.android.*` skip that wait, because Google Maven has no release dates for most versions and
Dependabot ignores versions without a date.
Compose updates are grouped into one PR, and so are Kotlin, KSP, Hilt/Dagger and Compose Stability Analyzer updates.
Its PRs are labelled `dependencies` (GitHub Actions PRs also get `Github Actions`); both labels must exist in the
repository, since Dependabot skips missing ones. Review requests come from `.github/CODEOWNERS`, which assigns
`gradle/libs.versions.toml`, `gradle/wrapper/`, `.github/workflows/` and `.github/actions/` to `@MatijaSokol`.

Required repository secrets:

- `GITHUBAPP_STORE_PASSWORD`, `GITHUBAPP_KEY_PASSWORD`: release signing (also add them as Dependabot secrets).
- `CLAUDE_CODE_OAUTH_TOKEN`: Claude workflows. Generate it with `claude setup-token` and install the
  [Claude GitHub app](https://github.com/apps/claude) on the repository.

## Project Conventions

- Build configuration belongs in `build-logic/convention/`.
- Dependency versions belong in `gradle/libs.versions.toml`.
- Inter-module dependencies should use `projects.*` type-safe accessors.
- When adding or removing a module or an inter-module dependency, update the
  [module dependency graph](#module-dependency-graph) and the Konsist layer rule in the same PR.
- Represent resource-backed visible, formatted, accessibility, and one-shot message text as `UiText` in UI state or
  actions. The flow is `strings.xml` → `UiText.StringResource` → state/action → UI-boundary resolution.
- Resolve `UiText` with the active Compose configuration immediately before rendering, or with current `Resources` for
  non-Compose consumers such as Toasts. Mappers and ViewModels must not resolve or cache localized strings. Dynamic
  values such as queries, URLs, repository names, and navigation arguments remain ordinary values.
- Feature code must not call `stringResource` directly; `stringResource` is confined to `UiText`. Direct
  `Resources` access is limited to `UiText` and the app-level one-shot message boundary in `AppContent`.
- At the screen boundary, pass child composables individual strings when they need up to three text values. Components
  needing more than three may receive the relevant text state/model, but should not receive the entire screen state.
- Let Compose infer stability for immutable state and UI models. Use `@Stable` only when inference is insufficient and
  the type genuinely satisfies the stability contract.
- Wrap Compose previews in `GitHubAppPreviewContent` from `core-ui`. Use a direct `@Preview` with a
  `PreviewParameterProvider` for screen state variants, and the shared device, theme, and large-font annotations for
  focused configuration checks rather than combining every state and configuration. Keep preview functions private,
  suffix their names with `Preview`, and use deterministic feature-owned fixtures instead of ViewModels, navigation,
  network access, or runtime services.
- `GitHubAppTheme` (`core-ui`) uses dynamic color on Android 12+ and the static palettes in `Color.kt` otherwise.
  Style UI with `MaterialTheme.colorScheme` roles instead of hard-coded colors so it follows the wallpaper. Previews
  (`GitHubAppPreviewContent`) and Compose UI / end-to-end tests use `GitHubAppTheme(dynamicColor = false)` so they don't
  depend on the device wallpaper.
- Domain modules should remain pure Kotlin/JVM and free of Android, datasource, and UI dependencies.

## Konsist Architecture Checks

Konsist architecture tests live in `konsist/src/test/kotlin/com/matijasokol/githubapp/konsist`. Architecture and
naming rules inspect production sources with `Konsist.scopeFromProduction()`; hygiene and test rules inspect the whole
project, tests included, with `Konsist.scopeFromProject()`. The current rules cover package layer dependencies, domain
and datasource boundaries, datasource contract implementations, package naming and path matching, use case conventions
(`UseCase` suffix, `operator fun invoke` as the single public declaration, constructor parameters named after their
type), ViewModel conventions (single constructor, no `Navigator` dependency, `onEvent` as the only public entry point,
constructor parameters named after their type except Hilt `@Assisted` ones), MVI companion declarations, UI model
immutable collections, datasource DTO naming/serialization, Compose placement, `UiText`-only resource resolution,
`Color(0x...)` only in `core-ui`'s theme package, data class immutability, and wildcard imports.

They also enforce test coverage and hygiene: every ViewModel and use case has a `<ClassUnderTest>Test` class with a
class-level `sut` property, unit-test source sets use JUnit Jupiter instead of JUnit 4 (`androidTest` is exempt), and
the codebase has no `m`-prefixed fields, no `android.util.Log` imports, no Timber imports outside `app`'s logging setup
(log through `AppLogger` instead), no `Dispatchers.*` outside `app`'s `DispatchersModule`, and no empty `.kt` files.

When adding or changing a rule, prefer a focused test class and avoid checks that duplicate ktlint or detekt unless
Konsist adds project-specific value. Run `./gradlew konsist:test` locally, or `./gradlew test` to include Konsist with
the rest of the unit test lifecycle.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for the branch and pull request workflow and the checks to run before pushing.
Report bugs with the bug report issue template, and vulnerabilities privately as described in
[SECURITY.md](SECURITY.md).

In Claude Code, `/verify` ([`.claude/skills/verify/SKILL.md`](.claude/skills/verify/SKILL.md)) runs the `pr_checks.yml`
checks locally, with debug builds instead of release ones, and reports each result. The shared `.claude/settings.json`
allows only the Gradle commands it needs; personal settings go in `.claude/settings.local.json`, which is git-ignored.

## Download

Release APKs are published from GitHub Actions artifacts and may also be available on the
[latest GitHub release](https://github.com/MatijaSokol/GitHubApp/releases/latest).

## License

This project is for educational and demo purposes.
