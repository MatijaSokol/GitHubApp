import com.skydoves.compose.stability.gradle.StabilityAnalyzerExtension
import com.skydoves.compose.stability.gradle.StabilityCheckTask
import com.skydoves.compose.stability.gradle.StabilityDumpTask
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.exclude
import org.gradle.kotlin.dsl.withType

/**
 * Configure the Compose Stability Analyzer, which compares the stability of the module's composables with the
 * committed baseline, `<module>/stability/<module>-<checkedVariant>.stability`.
 *
 * Composables are the same in every variant, so only [checkedVariant] has a baseline: the variant Android Lint
 * analyses by default, which CI therefore compiles anyway. The tasks of the other variants are disabled, and the build
 * fails if [checkedVariant] has no tasks, so renaming a variant can't disable the check unnoticed.
 */
internal fun Project.configureComposeStability(checkedVariant: String) {
    extensions.configure<StabilityAnalyzerExtension> {
        stabilityValidation {
            // Without this, a module with no baseline skips the check and passes. Compare it with an empty baseline
            // instead, so all its composables are reported as new and the check fails.
            allowMissingBaseline.set(true)
        }
    }

    // The plugin adds its recomposition tracing library to every variant, with R8 rules that keep it in release builds.
    // The stability check doesn't need it. Remove this to use @TraceRecomposition or @IgnoreStabilityReport.
    configurations.configureEach {
        exclude(group = "com.github.skydoves", module = "compose-stability-runtime")
    }

    val checkedTasks = setOf("${checkedVariant}StabilityDump", "${checkedVariant}StabilityCheck")
    tasks.withType<StabilityDumpTask>().configureEach { enabled = name in checkedTasks }
    tasks.withType<StabilityCheckTask>().configureEach { enabled = name in checkedTasks }

    // Gradle also accepts abbreviated task names, so `devFreeDebugStabilityCheck` would run a renamed, disabled
    // `developFreeDebugStabilityCheck` and pass. The plugin adds its tasks when AGP creates the variants, which happens
    // in an earlier afterEvaluate.
    afterEvaluate {
        val missingTasks = checkedTasks - tasks.names
        check(missingTasks.isEmpty()) {
            "The Compose stability check of $path is disabled, because these tasks don't exist: $missingTasks. " +
                "Update checkedVariant in the Compose convention plugins, the baselines and the CI command."
        }
    }
}
