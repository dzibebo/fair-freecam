package net.xolt.freecam.model

import dev.eav.tomlkt.TomlMultilineString
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FmlModsToml(
    val modLoader: String,
    val loaderVersion: String,
    val license: String,
    val issueTrackerURL: String? = null,

    val logoFile: String? = null,

    val logoBlur: Boolean? = null,

    val mods: List<FmlModEntry> = emptyList(),
    val dependencies: Map<String, List<FmlDependencyEntry>>? = null,

    val accessTransformers: List<FmlAccessTransformerEntry>? = null,

    val mixins: List<FmlMixinEntry>? = null,
)

@Serializable
data class FmlModEntry(
    val modId: String,
    val version: String,
    val displayName: String,
    @TomlMultilineString
    val description: String? = null,
    val bannerFile: String? = null,
    val iconFile: String? = null,
    val iconBlur: Boolean? = null,
    val logoFile: String? = null,
    val logoBlur: Boolean? = null,
    val authors: String? = null,
    val credits: String? = null,
    val displayURL: String? = null,
    val updateJSONURL: String? = null,
)

@Serializable
data class FmlDependencyEntry(
    val modId: String,
    val versionRange: String,
    val ordering: String? = null,
    val side: String? = null,

    val mandatory: Boolean? = null,

    val type: FmlDependencyType? = null,
)

@Serializable
enum class FmlDependencyType {
    @SerialName("required") REQUIRED,
    @SerialName("optional") OPTIONAL,
    @SerialName("incompatible") INCOMPATIBLE,
    @SerialName("discouraged") DISCOURAGED;
}

@Serializable
data class FmlMixinEntry(

    val config: String,

    val requiredMods: List<String>? = null,
)

@Serializable
data class FmlAccessTransformerEntry(val file: String)

fun FmlModsToml.pushDownDefaults(): FmlModsToml {
    val defaultLogoFile = logoFile
    val defaultLogoBlur = logoBlur
    if (defaultLogoFile == null && defaultLogoBlur == null) return this

    return copy(
        logoFile = null,
        logoBlur = null,
        mods = mods.map { mod ->
            mod.copy(
                logoFile = mod.logoFile ?: defaultLogoFile,
                logoBlur = mod.logoBlur ?: defaultLogoBlur,
            )
        },
    )
}
