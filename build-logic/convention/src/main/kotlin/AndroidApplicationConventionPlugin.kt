import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.kotlin.dsl.configure
import versioning.Versioning
import versioning.readAppVersion

class AndroidApplicationConventionPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        with(project) {
            applyPlugins()
            val appVersion = readAppVersion()
            extensions.configure<ApplicationExtension> {
                configureAndroidCommon(this)
                configureAndroid(this, appVersion)
                configureProductFlavors(this)
                configureBuildTypes(this)
            }
            configureArchivesName(appVersion)
        }
    }

    private fun Project.applyPlugins() {
        with(pluginManager) {
            apply(libs.plugins.android.application)
            apply(libs.plugins.githubapp.versioning)
            apply(libs.plugins.githubapp.quality)
            apply(libs.plugins.githubapp.easylauncher)
        }
    }

    /**
     * Output files are named `<AppName>-<versionName>-<flavors>-<buildType>`,
     * e.g. `GitHubApp-1.3.0.1-prod-paid-release.apk`, so local and CI builds share one convention.
     */
    private fun Project.configureArchivesName(appVersion: Versioning.Version) {
        extensions.configure<BasePluginExtension> {
            archivesName.set("${rootProject.name}-${appVersion.versionName}")
        }
    }

    private fun Project.configureAndroid(
        applicationExtension: ApplicationExtension,
        appVersion: Versioning.Version,
    ) = applicationExtension.apply {
        buildFeatures {
            buildConfig = true
            resValues = true
        }

        defaultConfig {
            targetSdk = libs.versions.targetSdk.get().toInt()
            versionCode = appVersion.versionCode
            versionName = appVersion.versionName
            testInstrumentationRunner = "com.matijasokol.githubapp.CustomTestRunner"
        }
    }
}
