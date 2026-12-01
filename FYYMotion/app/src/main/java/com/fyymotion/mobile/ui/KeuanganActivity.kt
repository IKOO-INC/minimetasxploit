package com.fyymotion.mobile.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.Repository
import com.fyymotion.mobile.util.Format

/** Keuangan: Jurnal Umum dan Neraca Saldo. */
class KeuanganActivity : android.app.Activity() {

    private lateinit var repo: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = Repository(applicationContext)
        setContentView(R.layout.activity_keuangan)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnJournalTab).setOnClickListener {
            showJournal(true)
        }
        findViewById<Button>(R.id.btnNeracaTab).setOnClickListener {
            showJournal(false)
        }
        showJournal(true)
    }

    override fun onResume() {
        super.onResume()
        showJournal(currentIsJournal)
    }

    private var currentIsJournal = true

    private fun showJournal(isJournal: Boolean) {
        currentIsJournal = isJournal
        val btnJournal = findViewById<Button>(R.id.btnJournalTab)
        val btnNeraca = findViewById<Button>(R.id.btnNeracaTab)
        if (isJournal) {
            btnJournal.alpha = 0.55f
            btnNeraca.alpha = 1f
        } else {
            btnJournal.alpha = 1f
            btnNeraca.alpha = 0.55f
        }
        btnJournal.setTextColor(getColor(if (isJournal) R.color.brand_dark else R.color.text_secondary))
        btnNeraca.setTextColor(getColor(if (isJournal) R.color.text_secondary else R.color.brand_dark))

        val llContent = findViewById<LinearLayout>(R.id.llKeuanganContent)
        llContent.removeAllViews()

        if (isJournal) {
            renderJournal(llContent)
        } else {
            renderNeraca(llContent)
        }
    }

    private fun renderJournal(ll: LinearLayout) {
        val entries = repo.journalEntries()
        if (entries.isEmpty()) {
            ll.addView(emptyView())
            return
        }
        entries.forEach { trx ->
            val row = LayoutInflater.from(this).inflate(R.layout.item_journal_row, null)
            row.findViewById<TextView>(R.id.tvJrnDate).text = Format.shortDate(trx.date)
            row.findViewById<TextView>(R.id.tvJrnDesc).text = trx.description
            row.findViewById<TextView>(R.id.tvJrnAccounts).text =
                "${repo.accountName(trx.debitAccount)}  →  ${repo.accountName(trx.creditAccount)}"
            row.findViewById<TextView>(R.id.tvJrnDebit).text =
                if (trx.debitAccount.isNotEmpty()) Format.rupiah(trx.amount) else "—"
            row.findViewById<TextView>(R.id.tvJrnCredit).text =
                if (trx.creditAccount.isNotEmpty()) Format.rupiah(trx.amount) else "—"
            ll.addView(row)
        }
    }

    private fun renderNeraca(ll: LinearLayout) {
        val rows = repo.neracaSaldo()
        rows.filter { it.debit != 0L || it.credit != 0L }.forEach { row ->
            val view = LayoutInflater.from(this).inflate(R.layout.item_neraca_row, null)
            view.findViewById<TextView>(R.id.tvAccCode).text = row.code
            view.findViewById<TextView>(R.id.tvAccName).text = row.name
            view.findViewById<TextView>(R.id.tvAccTipe).text = row.type
            view.findViewById<TextView>(R.id.tvAccDebit).text =
                if (row.debit == 0L) "—" else Format.rupiah(row.debit)
            view.findViewById<TextView>(R.id.tvAccCredit).text =
                if (row.credit == 0L) "—" else Format.rupiah(row.credit)
            view.findViewById<TextView>(R.id.tvAccSaldo).text = Format.rupiah(row.saldo)
            ll.addView(view)
        }
    }

    private fun emptyView(): View {
        return TextView(this).apply {
            text = getString(R.string.keuangan_empty)
            setTextColor(getColor(R.color.text_secondary))
            textSize = 14f
            gravity = android.view.Gravity.CENTER
            setPadding(40, 40, 40, 40)
        }
    }
}
