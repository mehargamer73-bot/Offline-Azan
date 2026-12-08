package com.example.offlineazan

import android.content.Context

object AzanPrefs {
    private const val NAME = "azan_prefs"
    private const val KEY_HOUR = "hour"
    private const val KEY_MINUTE = "minute"
    private const val KEY_ENABLED = "enabled"

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun getHour(c: Context): Int = prefs(c).getInt(KEY_HOUR, 5)
    fun getMinute(c: Context): Int = prefs(c).getInt(KEY_MINUTE, 0)
    fun isEnabled(c: Context): Boolean = prefs(c).getBoolean(KEY_ENABLED, false)

    fun saveTime(c: Context, hour: Int, minute: Int) {
        prefs(c).edit().putInt(KEY_HOUR, hour).putInt(KEY_MINUTE, minute).apply()
    }

    fun setEnabled(c: Context, enabled: Boolean) {
        prefs(c).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }
}
