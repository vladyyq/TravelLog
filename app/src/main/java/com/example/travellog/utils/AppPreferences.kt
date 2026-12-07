package com.example.travellog.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object AppPreferences {
    private const val FILE_NAME = "travel_log_preferences"
    private const val KEY_THEME = "theme"
    private const val KEY_LANGUAGE = "language"

    fun theme(context: Context): String = preferences(context).getString(KEY_THEME, "system") ?: "system"

    fun language(context: Context): String = preferences(context).getString(KEY_LANGUAGE, "ru") ?: "ru"

    fun saveTheme(context: Context, value: String) {
        preferences(context).edit().putString(KEY_THEME, value).apply()
        applyTheme(value)
    }

    fun saveLanguage(context: Context, value: String) {
        preferences(context).edit().putString(KEY_LANGUAGE, value).apply()
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(value))
    }

    fun apply(context: Context) {
        applyTheme(theme(context))
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language(context)))
    }

    private fun applyTheme(value: String) {
        val mode = when (value) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
}
