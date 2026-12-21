plugins {
    alias(libs.plugins.githubapp.application)
    alias(libs.plugins.githubapp.application.compose)
    alias(libs.plugins.githubapp.hilt)
}

android {
    namespace = "com.matijasokol.githubapp"
}

dependencies {
    implementation(projects.core)
    implementation(projects.coreUi)
    implementation(projects.repo.domain)
    implementation(projects.repo.datasource)
    implementation(projects.repo.list)
    implementation(projects.repo.detail)

    implementation(libs.coreKtx)
    implementation(libs.appcompat)
    implementation(libs.lifecycle.viewmodel)

    implementation(libs.coil.compose)
    implementation(libs.coil.network)

    implementation(libs.activity.compose)
    implementation(libs.compose.hilt.navigation)
    implementation(libs.lifecycle.viewmodel.navigation3)

    implementation(libs.splash)

    implementation(libs.arrow.core)
    implementation(libs.kotlinx.coroutines)

    implementation(libs.timber)

    implementation(libs.sqldelight.driver.android)
    implementation(libs.sqldelight.async.extensions)

    androidTestImplementation(testFixtures(projects.test))
    androidTestImplementation(projects.repo.datasourceTest)
    androidTestImplementation(libs.test.runner)
}
