import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Project

/**
 * Configure the debug and release build types and their signing configs. The keystores are in the repository's
 * `release` directory; the release keystore passwords come from the `GITHUBAPP_STORE_PASSWORD` and
 * `GITHUBAPP_KEY_PASSWORD` environment variables. Release builds are shrunk and obfuscated with R8.
 */
internal fun Project.configureBuildTypes(applicationExtension: ApplicationExtension) {
    val keystoreDir = rootDir.resolve("release")

    applicationExtension.apply {
        signingConfigs {
            getByName("debug") {
                storeFile = keystoreDir.resolve("debug.keystore")
                keyAlias = "androiddebugkey"
                storePassword = "android"
                keyPassword = "android"
            }

            create("release") {
                storeFile = keystoreDir.resolve("release.keystore")
                keyAlias = "githubapp"
                storePassword = providers.environmentVariable("GITHUBAPP_STORE_PASSWORD").orNull
                keyPassword = providers.environmentVariable("GITHUBAPP_KEY_PASSWORD").orNull
            }
        }

        buildTypes {
            debug {
                isDebuggable = true
            }
            release {
                signingConfig = signingConfigs.getByName("release")
                isMinifyEnabled = true
                isShrinkResources = true
                proguardFiles(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro",
                )
            }
        }
    }
}
