import app.cash.sqldelight.gradle.SqlDelightExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * Apply SQLDelight with its coroutines extensions and verify the migrations of every database. Modules create their
 * databases with a package name in their own `sqldelight { databases { } }` block; the Android driver is added
 * separately in `app`.
 */
class SQLDelightConventionPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        with(project) {
            pluginManager.apply(libs.plugins.sqldelight)

            extensions.configure<SqlDelightExtension> {
                databases.configureEach {
                    // Snapshots of every schema version (<version>.db), next to the .sq files, that the migrations
                    // are verified against. Relative to the module directory. After changing the .sq files and adding
                    // the <version>.sqm migration, run ./gradlew :<module>:generateMain<Database>Schema and commit the
                    // new snapshot.
                    schemaOutputDirectory.set(layout.projectDirectory.dir("src/main/sqldelight/databases"))
                    // Fail the build when the migrations don't produce the schema of the .sq files.
                    verifyMigrations.set(true)
                }
            }

            dependencies {
                implementation(libs.sqldelight.coroutines)
            }
        }
    }
}
