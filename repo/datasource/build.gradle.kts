plugins {
    alias(libs.plugins.githubapp.jvm.library)
    alias(libs.plugins.githubapp.sqldelight)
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
