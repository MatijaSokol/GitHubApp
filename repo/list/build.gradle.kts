plugins {
    alias(libs.plugins.githubapp.library)
    alias(libs.plugins.githubapp.library.compose)
}

android {
    namespace = "com.matijasokol.repo.list"

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            merges += "META-INF/LICENSE.md"
            merges += "META-INF/LICENSE-notice.md"
        }
    }
}

dependencies {
    implementation(projects.core)
    implementation(projects.coreUi)
    implementation(projects.repo.domain)

    implementation(libs.kotlinx.collections)

    implementation(libs.backdrop)

    implementation(libs.coil.compose)
    implementation(libs.coil.network)

    implementation(libs.arrow.core)
    implementation(libs.arrow.coroutines)

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    ksp(libs.kotlin.metadata.jvm)

    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(testFixtures(projects.test))
    testImplementation(projects.repo.datasource)
    testImplementation(projects.repo.datasourceTest)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.bundles.test)
    testRuntimeOnly(libs.junit.platform.launcher)

    androidTestImplementation(testFixtures(projects.test))
    androidTestImplementation(projects.repo.datasourceTest)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.compose.junit4)
    androidTestImplementation(platform(libs.junit.bom))
    androidTestImplementation(libs.junit.jupiter)
}
