import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.dependencies

/**
 * Set up Hilt with its KSP processor: `hilt-android` and `hilt-android-compiler` in Android modules, `hilt-core` and
 * `hilt-compiler` in Kotlin/JVM modules. The application module also gets the Hilt Gradle plugin and Hilt for its
 * instrumented tests (`hilt-android-testing`), which `CustomTestRunner` needs.
 */
class HiltConventionPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        with(project) {
            pluginManager.apply(libs.plugins.ksp)

            pluginManager.withPlugin(libs.plugins.android.application) {
                pluginManager.apply(libs.plugins.hilt)
                addHilt(library = libs.hilt.android.asProvider(), processor = libs.hilt.android.compiler)
                dependencies {
                    androidTestImplementation(libs.hilt.android.testing)
                    kspAndroidTest(libs.hilt.android.compiler)
                    kspAndroidTest(libs.kotlin.metadata.jvm)
                }
            }
            pluginManager.withPlugin(libs.plugins.android.library) {
                addHilt(library = libs.hilt.android.asProvider(), processor = libs.hilt.android.compiler)
            }
            pluginManager.withPlugin(libs.plugins.kotlin.jvm) {
                addHilt(library = libs.hilt.core, processor = libs.hilt.compiler)
            }
        }
    }

    /**
     * Add the Hilt [library] and its KSP [processor]. Hilt 2.61 reads Kotlin metadata only up to 2.4 and rejects
     * Kotlin 2.5 classes, so every Hilt processor, including the `kspAndroidTest` one, also gets a `kotlin-metadata-jvm`
     * that matches the Kotlin version. Remove those lines once a Dagger release supports Kotlin 2.5 metadata (#289).
     */
    private fun Project.addHilt(
        library: Provider<MinimalExternalModuleDependency>,
        processor: Provider<MinimalExternalModuleDependency>,
    ) {
        dependencies {
            implementation(library)
            ksp(processor)
            ksp(libs.kotlin.metadata.jvm)
        }
    }
}
