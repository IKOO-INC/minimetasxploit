package com.fyy.catatan

import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.RadioGroup
import android.widget.TextView
import com.fyy.catatan.util.Prefs
import com.fyy.catatan.util.ThemeHelper

class SettingsActivity : Activity() {

    private lateinit var toolbar: android.widget.Toolbar
    private lateinit var themeGroup: RadioGroup
    private lateinit var versionValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        toolbar = findViewById(R.id.toolbar)
        toolbar.setNavigationIcon(R.drawable.ic_back)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        themeGroup = findViewById(R.id.theme_group)
        versionValue = findViewById(R.id.version_value)

        // Isi nilai saat ini, lalu pasang listener (agar tidak langsung recreate)
        val current = Prefs.themeMode(this)
        themeGroup.check(
            when (current) {
                Prefs.THEME_LIGHT -> R.id.theme_light
                Prefs.THEME_DARK -> R.id.theme_dark
                else -> R.id.theme_auto
            }
        )
        themeGroup.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.theme_light -> Prefs.THEME_LIGHT
                R.id.theme_dark -> Prefs.THEME_DARK
                else -> Prefs.THEME_AUTO
            }
            Prefs.setThemeMode(this, mode)
            recreate()
        }

        versionValue.text = resolveVersion()
    }

    private fun resolveVersion(): String {
        return try {
            val info = packageManager.getPackageInfo(packageName, 0)
            info.versionName ?: "1.0"
        } catch (e: PackageManager.NameNotFoundException) {
            "1.0"
        }
    }
}
