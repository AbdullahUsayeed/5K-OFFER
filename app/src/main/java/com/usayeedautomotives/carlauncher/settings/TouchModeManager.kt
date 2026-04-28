package com.usayeedautomotives.carlauncher.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object TouchModeManager {
    private const val PREFS_NAME = "car_launcher_accessibility"
    private const val KEY_MAX_TOUCH_MODE = "max_touch_mode"

    var isMaxTouchModeEnabled by mutableStateOf(false)
        private set

    private fun prefs(context: Context) = context
        .createDeviceProtectedStorageContext()
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context) {
        isMaxTouchModeEnabled = prefs(context)
            .getBoolean(KEY_MAX_TOUCH_MODE, false)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        isMaxTouchModeEnabled = enabled
        prefs(context)
            .edit()
            .putBoolean(KEY_MAX_TOUCH_MODE, enabled)
            .apply()
    }
}
