package com.fyy.alfiyah.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Penyimpanan jadwal lokal menggunakan SQLite framework (tanpa AndroidX).
 * Data awal disematkan dari SeedData (rencana 500 bait).
 */
class JadwalDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, NAME, null, VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_JADWAL (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tanggal TEXT NOT NULL, " +
                "waktu TEXT NOT NULL, " +
                "slot TEXT NOT NULL, " +
                "materi TEXT NOT NULL, " +
                "urut INTEGER NOT NULL, " +
                "remind INTEGER NOT NULL DEFAULT 1)"
        )
        if (db.rawQuery("SELECT COUNT(*) FROM $TABLE_JADWAL", null).use {
                it.moveToFirst() && it.getInt(0) == 0
            }) {
            SeedData.rows().forEachIndexed { urut, row ->
                db.execSQL(
                    "INSERT INTO $TABLE_JADWAL (tanggal, waktu, slot, materi, urut, remind) " +
                        "VALUES (?, ?, ?, ?, ?, 1)",
                    arrayOf(row.tanggal, row.waktu, row.slot, row.materi, urut)
                )
            }
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_JADWAL")
        onCreate(db)
    }

    fun all(): List<JadwalItem> {
        val items = mutableListOf<JadwalItem>()
        readableDatabase.query(
            TABLE_JADWAL, null, null, null, null, null,
            "tanggal ASC, urut ASC", null
        ).use { cursor ->
            val idIdx = cursor.getColumnIndex("id")
            val tglIdx = cursor.getColumnIndex("tanggal")
            val wktIdx = cursor.getColumnIndex("waktu")
            val slotIdx = cursor.getColumnIndex("slot")
            val matIdx = cursor.getColumnIndex("materi")
            val urutIdx = cursor.getColumnIndex("urut")
            val remIdx = cursor.getColumnIndex("remind")
            while (cursor.moveToNext()) {
                items += JadwalItem(
                    id = cursor.getLong(idIdx),
                    tanggal = cursor.getString(tglIdx),
                    waktu = cursor.getString(wktIdx),
                    slot = cursor.getString(slotIdx),
                    materi = cursor.getString(matIdx),
                    urut = cursor.getInt(urutIdx),
                    remind = cursor.getInt(remIdx)
                )
            }
        }
        return items
    }

    fun setRemind(id: Long, enabled: Boolean) {
        writableDatabase.update(
            TABLE_JADWAL,
            android.content.ContentValues().apply { put("remind", if (enabled) 1 else 0) },
            "id = ?",
            arrayOf(id.toString())
        )
    }

    companion object {
        const val NAME = "alfiyah.db"
        const val VERSION = 1
        const val TABLE_JADWAL = "jadwal"
    }
}
