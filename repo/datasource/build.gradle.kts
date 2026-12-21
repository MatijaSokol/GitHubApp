plugins {
    alias(libs.plugins.githubapp.jvm.library)
    alias(libs.plugins.githubapp.hilt)
    alias(libs.plugins.githubapp.sqldelight)
    alias(libs.plugins.kotlinx.serialization)
}

sqldelight {
    databases {
        create("RepoDatabase") {
            packageName.set("com.matijasokol.repo.datasource.cache")
            // Generate suspending query methods for asynchronous drivers.
            generateAsync.set(true)
        }
    }
}

dependencies {
    implementation(projects.core)
    implementation(projects.repo.domain)

    implementation(platform(libs.ktor.bom))
    implementation(libs.bundles.ktor)

    implementation(libs.bundles.arrow)

    implementation(libs.javax.inject)

    testImplementation(projects.repo.datasourceTest)
    testImplementation(testFixtures(projects.test))
    testImplementation(libs.ktor.client.mock)
}
