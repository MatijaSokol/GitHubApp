plugins {
    alias(libs.plugins.githubapp.application)
    alias(libs.plugins.githubapp.application.compose)
}

val appId = "com.matijasokol.githubapp"

android {
    namespace = "com.matijasokol.githubapp"

    sourceSets.getByName("free") {
        java {
            directories.add("src/free/java")
        }
    }

    sourceSets.getByName("paid") {
        java {
            directories.add("src/paid/java")
        }
    }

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

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    ksp(libs.kotlin.metadata.jvm)

    implementation(libs.sqldelight.driver.android)
    implementation(libs.sqldelight.async.extensions)

    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.bundles.test)
    testRuntimeOnly(libs.junit.platform.launcher)

    androidTestImplementation(testFixtures(projects.test))
    androidTestImplementation(projects.repo.datasourceTest)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.compose.junit4)
    androidTestImplementation(platform(libs.junit.bom))
    androidTestImplementation(libs.junit.jupiter)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.android.compiler)
    kspAndroidTest(libs.kotlin.metadata.jvm)
}
