import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/**
 * Configure a Compose module: the Compose BOM and libraries, the Compose UI test dependencies, the Compose and Coil
 * opt-ins, and the optional Compose compiler reports.
 */
internal fun Project.configureAndroidCompose() {
    dependencies {
        val bom = libs.compose.bom
        implementation(platform(bom))
        implementation(libs.bundles.compose)
        debugImplementation(libs.bundles.compose.debug)
        // Hosts the empty activity that createComposeRule() launches in instrumented tests.
        debugImplementation(libs.compose.ui.test.manifest)
        androidTestImplementation(platform(bom))
        androidTestImplementation(libs.compose.junit4)
    }

    kotlinCompilerOptions.optIn.addAll(
        "androidx.compose.animation.ExperimentalSharedTransitionApi",
        "androidx.compose.foundation.ExperimentalFoundationApi",
        "androidx.compose.material3.ExperimentalMaterial3Api",
        "androidx.compose.runtime.ExperimentalComposeApi",
        "androidx.compose.ui.ExperimentalComposeUiApi",
        "coil3.annotation.ExperimentalCoilApi",
    )

    configureComposeCompilerReports()
}

/**
 * Write the Compose compiler reports and metrics to `<module>/build/compose_metrics` when the build runs with
 * `-Pgithubapp.enableComposeCompilerReports=true`, e.g.
 * `./gradlew :repo:list:assembleRelease -Pgithubapp.enableComposeCompilerReports=true`. Without the property the
 * destinations stay unset, so the compiler writes no reports.
 */
private fun Project.configureComposeCompilerReports() {
    val reportsEnabled = providers.gradleProperty("githubapp.enableComposeCompilerReports")
        .map(String::toBoolean)
        .getOrElse(false)
    if (!reportsEnabled) return

    val reportsDirectory = layout.buildDirectory.dir("compose_metrics")
    extensions.configure<ComposeCompilerGradlePluginExtension> {
        reportsDestination.set(reportsDirectory)
        metricsDestination.set(reportsDirectory)
    }

    // The reports are neither inputs nor outputs of the compile tasks, so an up-to-date or cached compilation would
    // write none. Compile every time the reports are requested.
    tasks.withType<KotlinJvmCompile>().configureEach {
        outputs.upToDateWhen { false }
        outputs.doNotCacheIf("Compose compiler reports are requested") { true }
    }
}
