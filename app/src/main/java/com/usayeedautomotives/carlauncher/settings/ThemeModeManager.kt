package com.usayeedautomotives.carlauncher.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

object ThemeModeManager {
    private const val PREFS_NAME = "car_launcher_theme"
    private const val KEY_THEME_MODE = "theme_mode"

    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set

    private fun prefs(context: Context) = context
        .createDeviceProtectedStorageContext()
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context) {
        val saved = prefs(context)
            .getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)

        themeMode = ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        themeMode = mode
        prefs(context)
            .edit()
            .putString(KEY_THEME_MODE, mode.name)
            .apply()
    }
}
