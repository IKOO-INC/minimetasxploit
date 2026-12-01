package com.fyy.alfiyah.util

import android.content.Context

/**
 * Penyimpanan pengaturan ringan (SharedPreferences app-specific).
 */
object Prefs {

    private const val FILE = "alfiyah_prefs"
    const val KEY_THEME_MODE = "theme_mode"
    const val KEY_PERM_ASKED = "perm_notif_asked"

    const val THEME_AUTO = "auto"
    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun themeMode(context: Context): String =
        prefs(context).getString(KEY_THEME_MODE, THEME_AUTO) ?: THEME_AUTO

    fun setThemeMode(context: Context, mode: String) {
        prefs(context).edit().putString(KEY_THEME_MODE, mode).apply()
    }

    fun isPermissionAsked(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PERM_ASKED, false)

    fun setPermissionAsked(context: Context, asked: Boolean) {
        prefs(context).edit().putBoolean(KEY_PERM_ASKED, asked).apply()
    }
}
