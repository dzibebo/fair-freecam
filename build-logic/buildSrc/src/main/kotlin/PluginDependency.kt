import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderConvertible
import org.gradle.plugin.use.PluginDependency

val PluginDependency.coords: String
    get() = "$pluginId:$pluginId.gradle.plugin:$version"

val Provider<PluginDependency>.coords: Provider<String>
    get() = map { it.coords }

val ProviderConvertible<PluginDependency>.coords: Provider<String>
    get() = asProvider().coords
