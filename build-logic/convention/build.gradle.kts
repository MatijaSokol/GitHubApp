import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `kotlin-dsl`
}

group = "com.matijasokol.githubapp.buildlogic"

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.java.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.java.get())
}

// JVM test suites are still @Incubating in Gradle.
@Suppress("UnstableApiUsage")
testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter(libs.versions.junitBom)
        }
    }
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(libs.versions.java.get()))
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
    compileOnly(libs.compose.stability.gradlePlugin)
    compileOnly(libs.sqldelight.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.easylauncher.gradlePlugin)

    // used for type safe access to version catalog
    compileOnly(files(libs.javaClass.superclass.protectionDomain.codeSource.location))

    testImplementation(libs.kluent)
}

gradlePlugin {
    plugins {
        register("androidApplicationPlugin") {
            id = "githubapp.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidApplicationComposePlugin") {
            id = "githubapp.android.application.compose"
            implementationClass = "AndroidApplicationComposeConventionPlugin"
        }
        register("androidLibraryPlugin") {
            id = "githubapp.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidLibraryComposePlugin") {
            id = "githubapp.android.library.compose"
            implementationClass = "AndroidLibraryComposeConventionPlugin"
        }
        register("jvmLibraryPlugin") {
            id = "githubapp.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("hiltPlugin") {
            id = "githubapp.hilt"
            implementationClass = "HiltConventionPlugin"
        }
        register("versioningPlugin") {
            id = "githubapp.versioning"
            implementationClass = "versioning.VersioningPlugin"
        }
        register("sqldelightPlugin") {
            id = "githubapp.sqldelight"
            implementationClass = "SQLDelightConventionPlugin"
        }
        register("qualityPlugin") {
            id = "githubapp.quality"
            implementationClass = "QualityConventionPlugin"
        }
        register("easyLauncherPlugin") {
            id = "githubapp.easylauncher"
            implementationClass = "EasyLauncherConventionPlugin"
        }
    }
}
