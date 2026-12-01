package com.fyy.alfiyah

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import com.fyy.alfiyah.util.Prefs
import com.fyy.alfiyah.util.ThemeHelper

class SettingsActivity : Activity() {

    private lateinit var themeGroup: RadioGroup
    private lateinit var versionValue: TextView
    private lateinit var batteryStatus: TextView
    private lateinit var notifStatus: TextView
    private lateinit var btnNotif: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<android.widget.ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }

        themeGroup = findViewById(R.id.theme_group)
        versionValue = findViewById(R.id.version_value)
        batteryStatus = findViewById(R.id.battery_status)
        notifStatus = findViewById(R.id.notif_status)
        btnNotif = findViewById(R.id.btn_notif)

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

        findViewById<Button>(R.id.btn_battery).setOnClickListener {
            requestBatteryOptimization()
        }

        // Auto-start HiOS/XOS: coba intent vendor, fallback ke pengaturan
        // detail aplikasi di mana tombol Auto-start berada.
        findViewById<Button>(R.id.btn_autostart).setOnClickListener {
            try {
                val intent = Intent("com.hiost.action.AUTO_START").addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                )
                startActivity(intent)
            } catch (e: Exception) {
                openAppDetails()
            }
        }

        btnNotif.setOnClickListener {
            requestNotificationPermission()
        }
    }

    override fun onResume() {
        super.onResume()
        updateBatteryStatus()
        updateNotificationStatus()
    }

    private fun updateBatteryStatus() {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        val ignoring = pm.isIgnoringBatteryOptimizations(packageName)
        batteryStatus.text = getString(
            if (ignoring) R.string.system_battery_status_on else R.string.system_battery_status_off
        )
    }

    private fun requestBatteryOptimization() {
        try {
            val intent = Intent(
                android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } catch (e: Exception) {
            try {
                startActivity(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (e2: Exception) {
                openAppDetails()
            }
        }
    }

    private fun openAppDetails() {
        val intent = Intent(
            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$packageName")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun updateNotificationStatus() {
        if (Build.VERSION.SDK_INT < 33) {
            notifStatus.text = getString(R.string.notif_status_on)
            btnNotif.visibility = Button.GONE
            return
        }
        val granted = checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        notifStatus.text = getString(if (granted) R.string.notif_status_on else R.string.notif_status_off)
        btnNotif.visibility = if (granted) Button.GONE else Button.VISIBLE
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) return
        AlertDialog.Builder(this)
            .setTitle(R.string.permission_title)
            .setMessage(R.string.permission_msg)
            .setNegativeButton(R.string.permission_denied, null)
            .setPositiveButton(R.string.permission_allow) { _, _ ->
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    REQ_NOTIFICATION
                )
            }
            .show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQ_NOTIFICATION) return
        Prefs.setPermissionAsked(this, true)
        updateNotificationStatus()
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, R.string.permission_granted, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, R.string.permission_denied_toast, Toast.LENGTH_SHORT).show()
        }
    }

    private fun resolveVersion(): String {
        return try {
            val info = packageManager.getPackageInfo(packageName, 0)
            info.versionName ?: "1.0"
        } catch (e: PackageManager.NameNotFoundException) {
            "1.0"
        }
    }

    companion object {
        private const val REQ_NOTIFICATION = 1001
    }
}
