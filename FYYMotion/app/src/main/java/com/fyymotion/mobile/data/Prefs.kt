package com.fyymotion.mobile.data

import android.content.Context
import com.fyymotion.mobile.util.ThemeHelper

/** Preferensi aplikasi: sesi admin dan mode tema. */
object Prefs {
    private const val KEY_LOGGED_IN = "logged_in"
    private const val KEY_THEME = "theme_mode"

    fun isLoggedIn(context: Context): Boolean =
        context.getSharedPreferences("fyymotion", Context.MODE_PRIVATE).getBoolean(KEY_LOGGED_IN, false)

    fun setLoggedIn(context: Context, value: Boolean) {
        context.getSharedPreferences("fyymotion", Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_LOGGED_IN, value).apply()
    }

    fun themeMode(context: Context): Int =
        context.getSharedPreferences("fyymotion", Context.MODE_PRIVATE).getInt(KEY_THEME, ThemeHelper.MODE_AUTO)

    fun setThemeMode(context: Context, mode: Int) {
        context.getSharedPreferences("fyymotion", Context.MODE_PRIVATE)
            .edit().putInt(KEY_THEME, mode).apply()
    }
}
