import com.android.build.api.dsl.ApplicationExtension

/**
 * Configure the `environment` (`dev`, `prod`) and `mode` (`free`, `paid`) flavor dimensions. `free` adds the `.free`
 * application ID suffix, so both modes can be installed side by side.
 */
internal fun configureProductFlavors(applicationExtension: ApplicationExtension) {
    applicationExtension.apply {
        flavorDimensions += listOf("environment", "mode")

        productFlavors {
            create("dev") {
                dimension = "environment"
            }

            create("prod") {
                dimension = "environment"
            }

            create("free") {
                dimension = "mode"
                resValue("string", "app_name", "GitHub App Free")
                applicationIdSuffix = ".free"
            }
            create("paid") {
                dimension = "mode"
                resValue("string", "app_name", "GitHub App")
            }
        }
    }
}
