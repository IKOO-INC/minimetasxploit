package com.fyy.alfiyah

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.fyy.alfiyah.util.ReminderScheduler

/**
 * Menerima alarm dan menampilkan notifikasi peringatan jadwal.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION) return

        val id = intent.getLongExtra(ReminderScheduler.EXTRA_ID, -1L)
        val tanggal = intent.getStringExtra(ReminderScheduler.EXTRA_TANGGAL) ?: return
        val waktu = intent.getStringExtra(ReminderScheduler.EXTRA_WAKTU) ?: return
        val slot = intent.getStringExtra(ReminderScheduler.EXTRA_SLOT) ?: ""
        val materi = intent.getStringExtra(ReminderScheduler.EXTRA_MATERI) ?: ""

        // Jadwal lampau: matikan alarm dan notifikasi agar tidak berbunyi tiap hari.
        if (tanggal != ReminderScheduler.todayString()) {
            ReminderScheduler.cancel(context, id)
            return
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(context, nm)

        val contentIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, DashboardActivity::class.java),
            if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_IMMUTABLE
            else PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notif_title))
            .setContentText("$slot · $materi")
            .setSubText(waktu)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setWhen(System.currentTimeMillis())
            .build()

        nm.notify(id.toInt(), notification)
    }

    companion object {
        const val CHANNEL_ID = "alfiyah_reminders"

        private fun ensureChannel(context: Context, nm: NotificationManager) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
                enableVibration(false)
            }
            nm.createNotificationChannel(channel)
        }
    }
}
