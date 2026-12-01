package com.fyymotion.mobile.ui

import android.app.Fragment
import android.os.Bundle
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.Repository
import com.fyymotion.mobile.data.Transaction
import com.fyymotion.mobile.util.Format

/** Daftar transaksi keuangan dengan filter pemasukan / pengeluaran. */
class TransaksiFragment : Fragment() {

    private var repo: Repository? = null
    private var filter: String = "all"   // all | income | expense
    private var query: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = Repository(activity!!.applicationContext)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_transaksi, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.btnFilterIncome).setOnClickListener {
            filter = "income"
            updateFilterButtons(view)
            renderList(view)
        }
        view.findViewById<Button>(R.id.btnFilterExpense).setOnClickListener {
            filter = "expense"
            updateFilterButtons(view)
            renderList(view)
        }

        view.findViewById<EditText>(R.id.etTrxSearch).addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString()?.trim() ?: ""
                renderList(view)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        updateFilterButtons(view)
    }

    override fun onResume() {
        super.onResume()
        val view = view
        if (view != null) {
            updateFilterButtons(view)
            renderList(view)
        }
    }

    private fun updateFilterButtons(view: View) {
        val btnIncome = view.findViewById<Button>(R.id.btnFilterIncome)
        val btnExpense = view.findViewById<Button>(R.id.btnFilterExpense)
        val alpha = 0.55f
        btnIncome.alpha = if (filter == "income") alpha else 1f
        btnExpense.alpha = if (filter == "expense") alpha else 1f
    }

    private fun renderList(view: View) {
        val r = repo ?: return
        val llList = view.findViewById<LinearLayout>(R.id.llTrxList)
        llList.removeAllViews()

        val filtered = r.transactions()
            .filter { filter == "all" || (filter == "income" && Format.isPemasukan(it.type)) ||
                (filter == "expense" && !Format.isPemasukan(it.type)) }
            .filter { query.isEmpty() || it.description.contains(query, ignoreCase = true) }
            .sortedByDescending { it.date }

        view.findViewById<TextView>(R.id.tvTrxEmpty).visibility =
            if (filtered.isEmpty()) View.VISIBLE else View.GONE

        val ctx = activity ?: return
        filtered.forEach { trx ->
            llList.addView(buildRow(trx, ctx))
        }
    }

    private fun buildRow(trx: Transaction, ctx: android.content.Context): View {
        val row = LayoutInflater.from(ctx).inflate(R.layout.item_trx_row, null)
        row.findViewById<TextView>(R.id.tvTrxDate).text = Format.shortDate(trx.date)
        row.findViewById<TextView>(R.id.tvTrxDesc).text = trx.description
        row.findViewById<TextView>(R.id.tvTrxMethod).text = trx.method
        row.findViewById<TextView>(R.id.tvTrxAmount).text = Format.rupiah(trx.amount)

        val tvType = row.findViewById<TextView>(R.id.tvTrxType)
        val isIncome = Format.isPemasukan(trx.type)
        tvType.text = if (isIncome) getString(R.string.trx_filter_income) else getString(R.string.trx_filter_expense)
        tvType.setTextColor(ctx.getColor(if (isIncome) R.color.income else R.color.expense))
        return row
    }
}
