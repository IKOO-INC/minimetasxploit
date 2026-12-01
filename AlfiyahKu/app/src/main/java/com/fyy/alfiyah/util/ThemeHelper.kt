package com.fyy.alfiyah.util

import android.app.Activity
import android.content.res.Configuration
import com.fyy.alfiyah.R

/**
 * Menerapkan tema (terang / gelap / mengikuti sistem) sesuai pengaturan.
 * Harus dipanggil sebelum super.onCreate().
 */
object ThemeHelper {

    fun apply(activity: Activity) {
        when (Prefs.themeMode(activity)) {
            Prefs.THEME_LIGHT -> activity.setTheme(R.style.Theme_Alfiyah_Light)
            Prefs.THEME_DARK -> activity.setTheme(R.style.Theme_Alfiyah_Dark)
            else -> {
                val night =
                    (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                        Configuration.UI_MODE_NIGHT_YES
                activity.setTheme(
                    if (night) R.style.Theme_Alfiyah_Dark else R.style.Theme_Alfiyah_Light
                )
            }
        }
    }
}
