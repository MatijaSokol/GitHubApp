import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidApplicationComposeConventionPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        with(project) {
            applyPlugins()
            configureAndroidCompose()
            configureComposeStability(checkedVariant = "devFreeDebug")
        }
    }

    private fun Project.applyPlugins() {
        with(pluginManager) {
            apply(libs.plugins.android.application)
            apply(libs.plugins.kotlin.compose.compiler)
            apply(libs.plugins.compose.stability.analyzer)
        }
    }
}
