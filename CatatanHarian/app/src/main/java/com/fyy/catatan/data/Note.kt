package com.fyy.catatan.data

/**
 * Satu catatan. [dibuat] dan [diubah] adalah epoch millis.
 */
data class Note(
    val id: Long,
    val judul: String,
    val isi: String,
    val dibuat: Long,
    val diubah: Long
)
