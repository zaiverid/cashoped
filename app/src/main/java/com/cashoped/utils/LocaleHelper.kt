package com.cashoped.utils

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * Manages runtime in-app language switching (English & Indonesian) via AndroidX AppCompat.
 */
object LocaleHelper {

    const val LANG_EN = "en"
    const val LANG_IN = "in"

    fun setLanguage(languageCode: String) {
        val normalized = if (languageCode == "id" || languageCode == LANG_IN) LANG_IN else LANG_EN
        val appLocales = LocaleListCompat.forLanguageTags(normalized)
        AppCompatDelegate.setApplicationLocales(appLocales)
    }

    fun getCurrentLanguageCode(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        val tag = if (!locales.isEmpty) {
            locales[0]?.language ?: Locale.getDefault().language
        } else {
            Locale.getDefault().language
        }
        return if (tag == "id" || tag == LANG_IN) LANG_IN else LANG_EN
    }
}
