package com.fyy.catatan.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

/**
 * Mengakses [NotesDatabase] di thread latar (bukan main thread),
 * lalu mengembalikan hasil di main thread.
 */
class NotesRepository(context: Context) {

    private val db = NotesDatabase(context.applicationContext)
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun getAll(onSuccess: (List<Note>) -> Unit, onError: (Throwable) -> Unit) {
        executor.execute {
            try {
                val result = db.all()
                main.post { onSuccess(result) }
            } catch (t: Throwable) {
                main.post { onError(t) }
            }
        }
    }

    fun get(id: Long, onSuccess: (Note?) -> Unit, onError: (Throwable) -> Unit) {
        executor.execute {
            try {
                val result = db.get(id)
                main.post { onSuccess(result) }
            } catch (t: Throwable) {
                main.post { onError(t) }
            }
        }
    }

    fun insert(
        judul: String,
        isi: String,
        onSuccess: (Long) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        executor.execute {
            try {
                val id = db.insert(judul, isi)
                main.post { onSuccess(id) }
            } catch (t: Throwable) {
                main.post { onError(t) }
            }
        }
    }

    fun update(
        id: Long,
        judul: String,
        isi: String,
        onSuccess: (Int) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        executor.execute {
            try {
                val rows = db.update(id, judul, isi)
                main.post { onSuccess(rows) }
            } catch (t: Throwable) {
                main.post { onError(t) }
            }
        }
    }

    fun delete(id: Long, onSuccess: (Int) -> Unit, onError: (Throwable) -> Unit) {
        executor.execute {
            try {
                val rows = db.delete(id)
                main.post { onSuccess(rows) }
            } catch (t: Throwable) {
                main.post { onError(t) }
            }
        }
    }
}
