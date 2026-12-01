package com.fyy.alfiyah.data

/**
 * Data jadwal awal, diambil dari rencana tracker hafalan "500 bait" di
 * spreadsheet (Ringkasan sheet: 29 Nov–12 Des 2026, 20 bait baru/hari,
 * 5 bait per slot utama, murajaah 1–310 dalam 10 bagian, simulasi
 * 9–11 Des, setoran 12 Des pukul 20.00).
 *
 * Waktu slot adalah default yang dapat disesuaikan.
 */
object SeedData {

    internal data class Row(
        val tanggal: String,
        val waktu: String,
        val slot: String,
        val materi: String
    )

    internal fun rows(): List<Row> {
        val out = mutableListOf<Row>()

        // 29 Nov – 8 Des: hafalan baru bait 311–500 (20/hari, 8 Des: 10)
        // + murajaah lama bagian ke-(i+1) setiap malam.
        for (i in 0..9) {
            val date = dateOf(2026, 11, 29).plusDays(i)
            val start = 311 + i * 20
            val isLast = i == 9

            out += Row(date, "05:30", "Pagi",
                "Hafalan baru — bait ${start}–${start + 4}")
            if (isLast) {
                out += Row(date, "12:00", "Siang",
                    "Ulang pagi — bait ${start}–${start + 4}")
            } else {
                out += Row(date, "12:00", "Siang",
                    "Hafalan baru — bait ${start + 5}–${start + 9}")
            }
            if (isLast) {
                out += Row(date, "16:30", "Sore",
                    "Hafalan baru — bait 496–500")
            } else {
                out += Row(date, "16:30", "Sore",
                    "Hafalan baru — bait ${start + 10}–${start + 14}")
            }
            val murajaahA = i * 31 + 1
            val murajaahB = (i + 1) * 31
            if (isLast) {
                out += Row(date, "20:00", "Malam",
                    "Ulang sore — bait 496–500 · Murajaah — bait $murajaahA–$murajaahB")
            } else {
                out += Row(date, "20:00", "Malam",
                    "Hafalan baru — bait ${start + 15}–${start + 19} · " +
                        "Murajaah — bait $murajaahA–$murajaahB")
            }
        }

        // 9 Des (H-3): simulasi penuh pertama
        out += Row("2026-12-09", "05:30", "Pagi", "Murajaah — bait 280–310")
        out += Row("2026-12-09", "19:00", "Malam", "Simulasi penuh pertama")

        // 10 Des (H-2): simulasi kedua & perbaikan
        out += Row("2026-12-10", "05:30", "Pagi", "Murajaah — bait 249–280")
        out += Row("2026-12-10", "19:00", "Malam", "Simulasi kedua & perbaikan")

        // 11 Des (H-1): pemantapan ringan
        out += Row("2026-12-11", "05:30", "Pagi", "Murajaah — bait 218–248")
        out += Row("2026-12-11", "19:00", "Malam", "Pemantapan ringan")

        // 12 Des: setoran 500 bait
        out += Row("2026-12-12", "20:00", "Malam", "Setoran 500 bait")

        return out
    }

    private fun dateOf(year: Int, month: Int, day: Int): String {
        val cal = java.util.Calendar.getInstance()
        cal.set(year, month - 1, day, 0, 0, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale("id", "ID"))
            .format(cal.time)
    }

    private fun String.plusDays(days: Int): String {
        val cal = java.util.Calendar.getInstance()
        cal.time = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale("id", "ID"))
            .parse(this) ?: return this
        cal.add(java.util.Calendar.DAY_OF_YEAR, days)
        return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale("id", "ID"))
            .format(cal.time)
    }
}
