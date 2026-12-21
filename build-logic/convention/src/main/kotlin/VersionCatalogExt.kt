import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.api.plugins.PluginManager
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.the
import org.gradle.plugin.use.PluginDependency

internal val Project.libs get() = the<LibrariesForLibs>()

internal val Provider<PluginDependency>.pluginId: String get() = get().pluginId

internal fun PluginManager.apply(plugin: Provider<PluginDependency>) {
    apply(plugin.pluginId)
}

/** Runs [action] once [plugin] is applied, right away if it already is. */
internal fun PluginManager.withPlugin(plugin: Provider<PluginDependency>, action: () -> Unit) {
    withPlugin(plugin.pluginId) { action() }
}
