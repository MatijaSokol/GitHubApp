plugins {
    alias(libs.plugins.githubapp.jvm.library)
    alias(libs.plugins.githubapp.sqldelight)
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

    implementation(project.dependencies.platform(libs.ktor.bom))
    implementation(libs.bundles.ktor)

    implementation(libs.arrow.core)
    implementation(libs.arrow.coroutines)

    implementation(libs.hilt.core)
    ksp(libs.hilt.compiler)
    ksp(libs.kotlin.metadata.jvm)

    implementation(libs.javax.inject)

    testImplementation(projects.repo.datasourceTest)
    testImplementation(testFixtures(projects.test))
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.bundles.test)
    testImplementation(platform(libs.junit.bom))
    testRuntimeOnly(libs.junit.platform.launcher)
}
