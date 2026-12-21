import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.PluginManager
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.the
import org.gradle.plugin.use.PluginDependency
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

internal val Project.libs get() = the<LibrariesForLibs>()

/** Java source and target compatibility of every module, from the `java` catalog version. */
internal val Project.javaVersion: JavaVersion get() = JavaVersion.toVersion(libs.versions.java.get())

/** Kotlin JVM bytecode target of every module, from the `java` catalog version. */
internal val Project.jvmTarget: JvmTarget get() = JvmTarget.fromTarget(libs.versions.java.get())

internal val Provider<PluginDependency>.pluginId: String get() = get().pluginId

internal fun PluginManager.apply(plugin: Provider<PluginDependency>) {
    apply(plugin.pluginId)
}

/** Runs [action] once [plugin] is applied, right away if it already is. */
internal fun PluginManager.withPlugin(plugin: Provider<PluginDependency>, action: () -> Unit) {
    withPlugin(plugin.pluginId) { action() }
}
