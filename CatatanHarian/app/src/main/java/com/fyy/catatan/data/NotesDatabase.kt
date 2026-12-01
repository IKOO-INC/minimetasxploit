package com.fyy.catatan.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Penyimpanan lokal menggunakan SQLite framework (tanpa AndroidX).
 */
class NotesDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, NAME, null, VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_NOTES (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "judul TEXT NOT NULL, " +
                "isi TEXT NOT NULL, " +
                "dibuat INTEGER NOT NULL, " +
                "diubah INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun all(): List<Note> {
        val notes = mutableListOf<Note>()
        readableDatabase.query(
            TABLE_NOTES, null, null, null, null, null,
            "diubah DESC", null
        ).use { cursor ->
            val idIdx = cursor.getColumnIndex("id")
            val judulIdx = cursor.getColumnIndex("judul")
            val isiIdx = cursor.getColumnIndex("isi")
            val dibuatIdx = cursor.getColumnIndex("dibuat")
            val diubahIdx = cursor.getColumnIndex("diubah")
            while (cursor.moveToNext()) {
                notes += Note(
                    id = cursor.getLong(idIdx),
                    judul = cursor.getString(judulIdx),
                    isi = cursor.getString(isiIdx),
                    dibuat = cursor.getLong(dibuatIdx),
                    diubah = cursor.getLong(diubahIdx)
                )
            }
        }
        return notes
    }

    fun get(id: Long): Note? {
        readableDatabase.query(
            TABLE_NOTES, null, "id = ?", arrayOf(id.toString()),
            null, null, null, "1"
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return Note(
                id = cursor.getLong(cursor.getColumnIndex("id")),
                judul = cursor.getString(cursor.getColumnIndex("judul")),
                isi = cursor.getString(cursor.getColumnIndex("isi")),
                dibuat = cursor.getLong(cursor.getColumnIndex("dibuat")),
                diubah = cursor.getLong(cursor.getColumnIndex("diubah"))
            )
        }
    }

    fun insert(judul: String, isi: String): Long {
        val now = System.currentTimeMillis()
        val rowId = writableDatabase.insert(
            TABLE_NOTES, null, contentValues(judul, isi, now, now)
        )
        if (rowId == -1L) throw IllegalStateException("Insert catatan gagal")
        return rowId
    }

    fun update(id: Long, judul: String, isi: String): Int {
        val now = System.currentTimeMillis()
        return writableDatabase.update(
            TABLE_NOTES, contentValues(judul, isi, 0, now),
            "id = ?", arrayOf(id.toString())
        )
    }

    fun delete(id: Long): Int {
        return writableDatabase.delete(TABLE_NOTES, "id = ?", arrayOf(id.toString()))
    }

    private fun contentValues(
        judul: String,
        isi: String,
        dibuat: Long,
        diubah: Long
    ): android.content.ContentValues =
        android.content.ContentValues().apply {
            put("judul", judul)
            put("isi", isi)
            put("dibuat", dibuat)
            put("diubah", diubah)
        }

    companion object {
        const val NAME = "catatan.db"
        const val VERSION = 1
        const val TABLE_NOTES = "catatan"
    }
}
