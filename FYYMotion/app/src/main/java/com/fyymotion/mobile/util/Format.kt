package com.fyymotion.mobile.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Format bantuan untuk menampilkan uang, tanggal, dan progress. */
object Format {

    private val groupFmt = DecimalFormat("#,##0")

    /** 1500000 -> "Rp1.500.000" */
    fun rupiah(value: Long): String {
        return "Rp${angka(value)}"
    }

    /** 1500000 -> "1.500.000" (tanpa simbol) */
    fun angka(value: Long): String {
        return groupFmt.format(value).replace(",", ".")
    }

    fun statusLabel(status: String): String {
        return when (status) {
            "masuk" -> "Order Masuk"
            "antrian" -> "Dalam Antrian"
            "proses" -> "Sedang Diproses"
            "revisi" -> "Minta Revisi"
            "selesai" -> "Selesai"
            "batal" -> "Batal"
            else -> status
        }
    }

    fun paymentLabel(pay: String): String {
        return when (pay) {
            "belum" -> "Belum Bayar"
            "dp" -> "DP"
            "lunas" -> "Lunas"
            else -> pay
        }
    }

    fun statusColorRes(status: String): Int {
        return when (status) {
            "masuk" -> com.fyymotion.mobile.R.color.bg_status_masuk
            "antrian" -> com.fyymotion.mobile.R.color.bg_status_antrian
            "proses" -> com.fyymotion.mobile.R.color.bg_status_proses
            "revisi" -> com.fyymotion.mobile.R.color.bg_status_revisi
            "selesai" -> com.fyymotion.mobile.R.color.bg_status_selesai
            "batal" -> com.fyymotion.mobile.R.color.bg_status_batal
            else -> com.fyymotion.mobile.R.color.bg_status_masuk
        }
    }

    fun isPemasukan(type: String): Boolean {
        return type.startsWith("pemasukan") || type == "modal_masuk"
    }

    /** Nama bulan Indonesia singkat untuk label grafik. */
    fun bulanLabel(monthIndex: Int): String {
        val names = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agt", "Sep", "Okt", "Nov", "Des")
        return names[monthIndex.coerceIn(0, 11)]
    }

    /** Bulan (0-based) dari string "2026-10-09". */
    fun monthOf(dateStr: String): Int? {
        val parts = dateStr.split("-")
        if (parts.size < 2) return null
        return parts[1].toIntOrNull()?.minus(1)
    }

    fun currentMonthKey(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.MONTH)
    }

    fun shortDate(dateStr: String): String {
        val sdf = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        val d = parse(dateStr) ?: return dateStr
        return sdf.format(d)
    }

    private fun parse(dateStr: String): Date? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.parse(dateStr)
        } catch (_: Exception) {
            null
        }
    }

    fun today(): String {
        val c = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(c.time)
    }
}
