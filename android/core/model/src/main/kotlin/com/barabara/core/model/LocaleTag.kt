package com.barabara.core.model

/**
 * A learner-interface locale. Korean sign text is intentionally not represented
 * here: it is source content and never machine-translated at runtime.
 */
class LocaleTag private constructor(
    val value: String,
    val language: String,
) {
    override fun equals(other: Any?): Boolean =
        other is LocaleTag && value == other.value && language == other.language

    override fun hashCode(): Int = 31 * value.hashCode() + language.hashCode()

    override fun toString(): String = value

    companion object {
        private val supportedLanguages = setOf("en", "ja")

        fun parse(raw: String): LocaleTag {
            val normalized = raw.trim().replace('_', '-')
            require(normalized.matches(Regex("[A-Za-z]{2,3}(-[A-Za-z0-9]{2,8})*"))) {
                "Locale must be a valid BCP-47-like tag."
            }
            val language = normalized.substringBefore('-').lowercase()
            return LocaleTag(
                value = language + normalized.substringAfter('-', missingDelimiterValue = "")
                    .let { suffix -> if (suffix.isEmpty()) "" else "-$suffix" },
                language = language,
            )
        }

        fun english(): LocaleTag = parse("en")
        fun japanese(): LocaleTag = parse("ja")
    }

    fun resolvedForContent(): LocaleTag =
        if (language in supportedLanguages) LocaleTag(language, language) else english()
}
