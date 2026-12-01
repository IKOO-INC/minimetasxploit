package com.fyymotion.mobile.util

import android.app.Activity
import com.fyymotion.mobile.R

/**
 * Helper tema: cahaya (light), gelap (dark), atau otomatis mengikuti sistem.
 * Aplikasi memakai theme activity dinamis — saat berubah, activity di-recreate
 * melalui applyTheme() di setiap onResume.
 */
object ThemeHelper {
    const val MODE_AUTO = 0
    const val MODE_LIGHT = 1
    const val MODE_DARK = 2

    fun applyTheme(activity: Activity, mode: Int) {
        val themeRes = when (mode) {
            MODE_LIGHT -> R.style.Theme_FYY_Light
            MODE_DARK -> R.style.Theme_FYY_Dark
            else -> R.style.Theme_FYY_DayNight
        }
        activity.setTheme(themeRes)
    }

    fun isSystemDark(activity: Activity): Boolean {
        val uiMode = activity.resources.configuration.uiMode
        return uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
    }
}
