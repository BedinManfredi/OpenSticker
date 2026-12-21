package com.bedinmanfredi.opensticker.data

import java.util.Locale

/**
 * Public pages with the privacy policy, terms of use and third-party licenses (files in the repo root).
 * Italian pages exist for privacy and terms; every other language gets the English one.
 */
object LegalLinks {
    private const val BASE = "https://github.com/BedinManfredi/OpenSticker/blob/main/"

    const val PRIVACY_EN = BASE + "PRIVACY.md"
    const val TERMS_EN = BASE + "TERMS.md"
    const val NOTICES = BASE + "NOTICES.md"

    fun privacy(locale: Locale): String = if (locale.isItalian()) BASE + "PRIVACY.it.md" else PRIVACY_EN

    fun terms(locale: Locale): String = if (locale.isItalian()) BASE + "TERMS.it.md" else TERMS_EN

    private fun Locale.isItalian() = language == "it"
}
