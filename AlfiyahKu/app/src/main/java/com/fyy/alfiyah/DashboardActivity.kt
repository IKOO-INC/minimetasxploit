package com.fyy.alfiyah

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.fyy.alfiyah.data.JadwalItem
import com.fyy.alfiyah.data.JadwalRepository
import com.fyy.alfiyah.ui.ScheduleAdapter
import com.fyy.alfiyah.util.Prefs
import com.fyy.alfiyah.util.ReminderScheduler
import com.fyy.alfiyah.util.ThemeHelper
import java.text.SimpleDateFormat
import java.util.LinkedHashMap
import java.util.Locale

class DashboardActivity : Activity() {

    private lateinit var repo: JadwalRepository
    private lateinit var adapter: ScheduleAdapter
    private lateinit var listView: ListView
    private lateinit var emptyView: TextView
    private lateinit var dateView: TextView

    @Volatile
    private var items: List<JadwalItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        repo = JadwalRepository(this)
        adapter = ScheduleAdapter(this) { item, enabled ->
            repo.setRemind(
                item.id, enabled,
                onDone = {
                    ReminderScheduler.scheduleAll(this, items)
                    Toast.makeText(
                        this,
                        if (enabled) R.string.permission_granted else R.string.permission_denied_toast,
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onError = {
                    Toast.makeText(this, R.string.permission_denied_toast, Toast.LENGTH_SHORT).show()
                }
            )
        }

        listView = findViewById(R.id.list)
        listView.adapter = adapter
        emptyView = findViewById(R.id.empty)
        dateView = findViewById(R.id.dash_date)

        findViewById<ImageButton>(R.id.btn_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updateDate()
        loadItems()
        ensureNotificationPermission()
    }

    private fun updateDate() {
        dateView.text = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID"))
            .format(System.currentTimeMillis())
    }

    private fun loadItems() {
        repo.getAll(
            onSuccess = { loaded ->
                items = loaded
                val rows = buildRows(loaded)
                adapter.submit(rows)
                emptyView.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
                listView.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
                ReminderScheduler.scheduleAll(this, loaded)
            },
            onError = {
                Toast.makeText(this, R.string.permission_denied_toast, Toast.LENGTH_SHORT).show()
            }
        )
    }

    /** Kelompokkan jadwal hari ini dan mendatang per tanggal. */
    private fun buildRows(loaded: List<JadwalItem>): List<ScheduleAdapter.Row> {
        val today = ReminderScheduler.todayString()
        val groups = LinkedHashMap<String, MutableList<JadwalItem>>()
        loaded.forEach { item ->
            if (item.tanggal >= today) {
                groups.getOrPut(item.tanggal) { mutableListOf() }.add(item)
            }
        }
        val rows = mutableListOf<ScheduleAdapter.Row>()
        val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID"))
        groups.forEach { (tanggal, jadwal) ->
            val header = dateFormat.format(
                SimpleDateFormat("yyyy-MM-dd", Locale("id", "ID")).parse(tanggal) ?: System.currentTimeMillis()
            )
            rows += ScheduleAdapter.Row.Section(
                if (tanggal == today) "$header · ${getString(R.string.section_today)}" else header
            )
            jadwal.forEach { rows += ScheduleAdapter.Row.Item(it) }
        }
        return rows
    }

    /**
     * Android 13+: minta izin POST_NOTIFICATIONS di runtime dengan penjelasan.
     * Aplikasi tetap berfungsi (jadwal bisa dilihat) jika izin ditolak.
     */
    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) return
        if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            ReminderScheduler.scheduleAll(this, items)
            return
        }
        if (Prefs.isPermissionAsked(this)) return

        AlertDialog.Builder(this)
            .setTitle(R.string.permission_title)
            .setMessage(R.string.permission_msg)
            .setNegativeButton(R.string.permission_denied, null)
            .setPositiveButton(R.string.permission_allow) { _, _ ->
                Prefs.setPermissionAsked(this, true)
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
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            ReminderScheduler.scheduleAll(this, items)
            Toast.makeText(this, R.string.permission_granted, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, R.string.permission_denied_toast, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val REQ_NOTIFICATION = 1001
    }
}
