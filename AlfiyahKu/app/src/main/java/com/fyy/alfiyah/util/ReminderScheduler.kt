package com.fyy.alfiyah.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.fyy.alfiyah.ReminderReceiver
import com.fyy.alfiyah.data.JadwalItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Mendaftarkan alarm harian untuk setiap jadwal yang peringatannya aktif.
 * Alarm berulang tiap hari pada waktu slot; jadwal yang tanggalnya sudah
 * lewat tidak didaftarkan (dan alarm lama dimatikan).
 */
object ReminderScheduler {

    const val ACTION = "com.fyy.alfiyah.ACTION_REMIND"

    const val EXTRA_ID = "extra_id"
    const val EXTRA_TANGGAL = "extra_tanggal"
    const val EXTRA_WAKTU = "extra_waktu"
    const val EXTRA_SLOT = "extra_slot"
    const val EXTRA_MATERI = "extra_materi"

    fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale("id", "ID")).format(System.currentTimeMillis())

    fun scheduleAll(context: Context, items: List<JadwalItem>) {
        val today = todayString()
        items.forEach { item ->
            cancel(context, item.id)
            if (item.remind == 1 && item.tanggal >= today) {
                scheduleOne(context, item)
            }
        }
    }

    private fun scheduleOne(context: Context, item: JadwalItem) {
        val am = alarmManager(context)
        val cal = Calendar.getInstance()
        val parts = item.waktu.split(":")
        cal.set(Calendar.HOUR_OF_DAY, parts.getOrNull(0)?.toIntOrNull() ?: 0)
        cal.set(Calendar.MINUTE, parts.getOrNull(1)?.toIntOrNull() ?: 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        // Jika waktu hari ini sudah lewat, jadwalkan esok hari.
        if (cal.timeInMillis <= System.currentTimeMillis() + 60_000) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        val intent = reminderIntent(context, item)
        val flags = if (Build.VERSION.SDK_INT >= 31)
            PendingIntent.FLAG_IMMUTABLE
        else
            PendingIntent.FLAG_UPDATE_CURRENT
        val pi = PendingIntent.getBroadcast(context, item.id.toInt(), intent, flags)
        am.setRepeating(
            AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi
        )
    }

    fun cancel(context: Context, itemId: Long) {
        val am = alarmManager(context)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION
        }
        val flags = if (Build.VERSION.SDK_INT >= 31)
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        else
            PendingIntent.FLAG_NO_CREATE
        PendingIntent.getBroadcast(context, itemId.toInt(), intent, flags)?.cancel()
        am.cancel(
            PendingIntent.getBroadcast(
                context, itemId.toInt(), intent,
                if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_IMMUTABLE else 0
            )
        )
    }

    private fun reminderIntent(context: Context, item: JadwalItem): Intent =
        Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION
            putExtra(EXTRA_ID, item.id)
            putExtra(EXTRA_TANGGAL, item.tanggal)
            putExtra(EXTRA_WAKTU, item.waktu)
            putExtra(EXTRA_SLOT, item.slot)
            putExtra(EXTRA_MATERI, item.materi)
        }

    private fun alarmManager(context: Context) =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
}
