plugins {
    alias(libs.plugins.githubapp.library)
    alias(libs.plugins.githubapp.library.compose)
    alias(libs.plugins.githubapp.hilt)
}

android {
    namespace = "com.matijasokol.repo.detail"
}

dependencies {
    implementation(projects.core)
    implementation(projects.coreUi)
    implementation(projects.repo.domain)

    implementation(libs.activity.compose)

    implementation(libs.kotlinx.collections)

    implementation(libs.coil.compose)
    implementation(libs.coil.network)

    implementation(libs.bundles.arrow)

    testImplementation(testFixtures(projects.test))
    testImplementation(projects.repo.datasourceTest)

    androidTestImplementation(testFixtures(projects.test))
    androidTestImplementation(projects.repo.datasourceTest)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
