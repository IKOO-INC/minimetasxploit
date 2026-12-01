package com.fyymotion.mobile.data

import android.content.Context
import com.fyymotion.mobile.util.Format

/** Repository: akses data aplikasi, pembaruan status order, agregat keuangan. */
class Repository(private val context: Context) {

    private var db: AppDatabase = Database.load(context)

    fun snapshot(): AppDatabase = db

    fun orders(): List<Order> = db.orders

    fun transactions(): List<Transaction> = db.transactions

    fun accounts(): List<Account> = db.accounts

    fun profile(): ProfileContent = db.profile

    fun orderById(id: String): Order? = db.orders.firstOrNull { it.id == id }

    /** Perubahan status order: hanya status yang valid dari portal web. */
    fun updateOrderStatus(id: String, status: String, progress: Int? = null): Boolean {
        val idx = db.orders.indexOfFirst { it.id == id }
        if (idx < 0) return false
        db = db.copy(
            orders = db.orders.toMutableList().apply {
                set(idx, this[idx].copy(status = status, progress = progress ?: this[idx].progress))
            },
            meta = db.meta.copy(updatedAt = Database.now()),
        )
        Database.save(context, db)
        return true
    }

    /** Semua pemasukan (pemasukan_order, pemasukan_lain, modal_masuk). */
    fun incomeTotal(): Long = db.transactions.filter { Format.isPemasukan(it.type) }.sumOf { it.amount }

    /** Semua pengeluaran (beban_*). */
    fun expenseTotal(): Long = db.transactions.filter { it.type.startsWith("beban") }.sumOf { it.amount }

    fun profitTotal(): Long = incomeTotal() - expenseTotal()

    /** Saldo kas: total debit minus kredit pada akun kas (is_cash). */
    fun cashBalance(): Long {
        var total = 0L
        db.transactions.forEach { trx ->
            db.accounts.forEach { acc ->
                if (acc.code == trx.debitAccount && acc.isCash) total += trx.amount
                if (acc.code == trx.creditAccount && acc.isCash) total -= trx.amount
            }
        }
        return total
    }

    fun accountName(code: String): String {
        return db.accounts.firstOrNull { it.code == code }?.name ?: code
    }

    /** Data grafik 6 bulan terakhir: [pemasukan, pengeluaran] per bulan. */
    fun chartSixMonths(): List<Pair<Long, Long>> {
        val current = Format.currentMonthKey()
        val buckets = MutableList(6) { LongArray(2) }
        db.transactions.forEach { trx ->
            val month = Format.monthOf(trx.date)
            if (month == null) return@forEach
            val idx = ((month - current) % 12 + 12) % 12
            // offset 0 = bulan ini, offset 5 = 5 bulan lalu
            val pos = 5 - idx
            if (pos in 0 until 6) {
                if (Format.isPemasukan(trx.type)) buckets[pos][0] += trx.amount
                else buckets[pos][1] += trx.amount
            }
        }
        return buckets.map { Pair(it[0], it[1]) }
    }

    /** Urutan antrian berdasarkan nomor antrian. */
    fun queuedOrders(): List<Order> = db.orders.filter { it.status != "batal" }
        .sortedBy { it.queueNo }

    /** Jurnal umum: transaksi terbaru dulu. */
    fun journalEntries(): List<Transaction> = db.transactions.sortedByDescending { it.date }

    data class NeracaRow(
        val code: String,
        val name: String,
        val type: String,
        val debit: Long,
        val credit: Long,
        val saldo: Long,
    )

    /** Neraca saldo per akun. */
    fun neracaSaldo(): List<NeracaRow> {
        return db.accounts.map { acc ->
            var debit = 0L
            var credit = 0L
            db.transactions.forEach { trx ->
                if (trx.debitAccount == acc.code) debit += trx.amount
                if (trx.creditAccount == acc.code) credit += trx.amount
            }
            val saldo = if (acc.normalBalance == "Debit") debit - credit else credit - debit
            NeracaRow(acc.code, acc.name, acc.type, debit, credit, saldo)
        }
    }
}
