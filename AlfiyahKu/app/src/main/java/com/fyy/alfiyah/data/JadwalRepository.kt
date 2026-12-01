package com.fyy.alfiyah.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

/**
 * Mengakses [JadwalDatabase] di thread latar, hasil dikembalikan di main thread.
 */
class JadwalRepository(context: Context) {

    private val db = JadwalDatabase(context.applicationContext)
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun getAll(onSuccess: (List<JadwalItem>) -> Unit, onError: (Throwable) -> Unit) {
        executor.execute {
            try {
                val result = db.all()
                main.post { onSuccess(result) }
            } catch (t: Throwable) {
                main.post { onError(t) }
            }
        }
    }

    fun setRemind(id: Long, enabled: Boolean, onDone: () -> Unit, onError: (Throwable) -> Unit) {
        executor.execute {
            try {
                db.setRemind(id, enabled)
                main.post { onDone() }
            } catch (t: Throwable) {
                main.post { onError(t) }
            }
        }
    }
}
