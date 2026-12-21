plugins {
    alias(libs.plugins.githubapp.jvm.library)
}

dependencies {
    implementation(projects.core)

    implementation(libs.kotlinx.coroutines)

    implementation(libs.javax.inject)

    implementation(libs.bundles.arrow)

    testImplementation(projects.repo.datasourceTest)
    testImplementation(testFixtures(projects.test))
    testImplementation(platform(libs.ktor.bom))
    testImplementation(libs.ktor.serialization.kotlinx.json)
}
