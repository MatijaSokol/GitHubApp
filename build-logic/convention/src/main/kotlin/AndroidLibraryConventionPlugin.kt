import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        with(project) {
            applyPlugins()
            extensions.configure<LibraryExtension> {
                configureAndroidCommon(this)
                configureAndroid(this)
            }
        }
    }

    private fun Project.applyPlugins() {
        with(pluginManager) {
            apply(libs.plugins.android.library)
            apply(libs.plugins.githubapp.quality)
        }
    }

    private fun configureAndroid(libraryExtension: LibraryExtension) = libraryExtension.apply {
        buildFeatures {
            resValues = true
        }

        defaultConfig {
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
}
