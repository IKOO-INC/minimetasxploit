package com.fyy.catatan.util

import android.app.Activity
import android.content.res.Configuration
import com.fyy.catatan.R

/**
 * Menerapkan tema (terang / gelap / mengikuti sistem) sesuai pengaturan.
 * Harus dipanggil sebelum super.onCreate().
 *
 * Catatan: framework Android tidak memiliki Theme.Material.DayNight, jadi
 * mode "otomatis" ditentukan langsung dari konfigurasi sistem (uiMode).
 */
object ThemeHelper {

    fun apply(activity: Activity) {
        when (Prefs.themeMode(activity)) {
            Prefs.THEME_LIGHT -> activity.setTheme(R.style.Theme_Catatan_Light)
            Prefs.THEME_DARK -> activity.setTheme(R.style.Theme_Catatan_Dark)
            else -> {
                val night =
                    (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                        Configuration.UI_MODE_NIGHT_YES
                activity.setTheme(
                    if (night) R.style.Theme_Catatan_Dark else R.style.Theme_Catatan_Light
                )
            }
        }
    }
}
