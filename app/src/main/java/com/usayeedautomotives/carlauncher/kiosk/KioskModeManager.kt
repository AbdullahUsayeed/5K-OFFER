package com.usayeedautomotives.carlauncher.kiosk

import android.content.Context

object KioskModeManager {
    private const val PREFS_NAME = "car_launcher_debug"
    private const val KEY_KIOSK_DEBUG = "kiosk_debug_enabled"

    private fun prefs(context: Context) = context
        .createDeviceProtectedStorageContext()
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isEnabled(context: Context): Boolean {
        return prefs(context)
            .getBoolean(KEY_KIOSK_DEBUG, false)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context)
            .edit()
            .putBoolean(KEY_KIOSK_DEBUG, enabled)
            .apply()
    }
}
