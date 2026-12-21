import org.gradle.api.Project
import org.gradle.api.plugins.jvm.JvmTestSuite
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.withType
import org.gradle.testing.base.TestingExtension

/**
 * Run an Android module's unit tests on the JUnit Platform with JUnit Jupiter and the `test` bundle (MockK, Kluent,
 * Turbine, kotlinx-coroutines-test). Instrumented tests (`androidTest`) keep JUnit 4.
 */
internal fun Project.configureAndroidUnitTests() {
    dependencies {
        testImplementation(platform(libs.junit.bom))
        testImplementation(libs.junit.jupiter)
        testImplementation(libs.bundles.test)
        testRuntimeOnly(libs.junit.platform.launcher)
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}

/**
 * Run a Kotlin/JVM module's unit tests through the `test` JVM test suite with JUnit Jupiter, at the version of the JUnit
 * BOM, and the `test` bundle (MockK, Kluent, Turbine, kotlinx-coroutines-test). The suite also adds the JUnit Platform
 * launcher and calls `useJUnitPlatform()` on the `test` task.
 *
 * JVM test suites (`TestingExtension`, `JvmTestSuite`) are still `@Incubating` in Gradle.
 */
@Suppress("UnstableApiUsage")
internal fun Project.configureJvmUnitTests() {
    extensions.configure<TestingExtension> {
        suites.named<JvmTestSuite>("test") {
            useJUnitJupiter(libs.versions.junitBom)
            dependencies {
                implementation.bundle(libs.bundles.test)
            }
        }
    }
}
