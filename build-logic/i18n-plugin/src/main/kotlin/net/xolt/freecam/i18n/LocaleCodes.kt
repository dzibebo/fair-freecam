package net.xolt.freecam.i18n

private val ISO_LOCALE_CODE = "[a-z]{2,3}[-_][A-Z]{2,3}".toRegex()

internal val String.isLocaleCode: Boolean
    get() = matches(ISO_LOCALE_CODE)

internal val String.asMinecraftLocale: String get() {
    require(isLocaleCode) {
        "Invalid ISO locale code: $this"
    }
    return lowercase().replace('-', '_')
}
