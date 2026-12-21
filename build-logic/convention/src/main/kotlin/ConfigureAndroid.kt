import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project

/**
 * Configure what Android application and library modules share: the compile and minimum SDK from the version catalog,
 * Java source and target compatibility from the `java` catalog version, the packaging excludes and merges, Android Lint,
 * unit tests and the Kotlin compiler options.
 *
 * AGP 9 still has the non-generic [CommonExtension] that both `ApplicationExtension` and `LibraryExtension` extend, so
 * one function covers both.
 */
internal fun Project.configureAndroidCommon(commonExtension: CommonExtension) {
    val apiLevel = libs.versions.compileSdk.get().toInt()
    val minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
    val sourceTarget = javaVersion

    commonExtension.apply {
        compileSdk {
            version = release(apiLevel) { this.minorApiLevel = minorApiLevel }
        }

        defaultConfig.minSdk = libs.versions.minSdk.get().toInt()

        compileOptions.apply {
            sourceCompatibility = sourceTarget
            targetCompatibility = sourceTarget
        }

        packaging.resources.apply {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            merges += "META-INF/LICENSE.md"
            merges += "META-INF/LICENSE-notice.md"
        }

        configureLint(lint)
    }

    configureAndroidUnitTests()
    configureKotlinCompilerOptions()
}
