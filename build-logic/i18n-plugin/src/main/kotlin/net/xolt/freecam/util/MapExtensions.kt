package net.xolt.freecam.util

internal infix fun <K, V> Map<K, V>.mergeWith(other: Map<K, V>) = mergeMaps(this, other)

internal fun <K, V> mergeMaps(original: Map<K, V>, other: Map<K, V>) = buildMap {
    putAll(original)

    other.forEach { (key, value) ->
        when (val existing = original[key]) {
            null -> put(key, value)
            value -> {  }
            else -> error(sequenceOf(
                "Conflicting translation for key '$key':",
                "  '$existing'",
                "  '$value'",
            ).joinToString("\n"))
        }
    }
}
