import org.gradle.api.tasks.testing.Test

plugins {
    alias(libs.plugins.githubapp.jvm.library)
}

dependencies {
    testImplementation(libs.konsist)
}

tasks.withType<Test>().configureEach {
    // These tests inspect production sources across modules, which Gradle would not otherwise track as this module's inputs.
    outputs.upToDateWhen { false }
}
