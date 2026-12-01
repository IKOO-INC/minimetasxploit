package com.fyy.alfiyah.data

/**
 * Satu baris jadwal menghafal.
 * [tanggal] format "yyyy-MM-dd", [waktu] format "HH:mm".
 */
data class JadwalItem(
    val id: Long,
    val tanggal: String,
    val waktu: String,
    val slot: String,
    val materi: String,
    val urut: Int,
    val remind: Int
)
