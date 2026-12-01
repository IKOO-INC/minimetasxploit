package com.fyymotion.mobile.ui

import android.app.Fragment
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.Repository
import com.fyymotion.mobile.util.Format

/** Dasbor admin: pemasukan, pengeluaran, laba, saldo kas, grafik 6 bulan. */
class DasborFragment : Fragment() {

    private var repo: Repository? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = Repository(activity!!.applicationContext)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_dasbor, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        render(view)

        view.findViewById<Button>(R.id.btnOpenAntrian).setOnClickListener {
            startActivity(Intent(activity, AntrianActivity::class.java))
        }
        view.findViewById<Button>(R.id.btnOpenKeuangan).setOnClickListener {
            startActivity(Intent(activity, KeuanganActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val view = view
        if (view != null) render(view)
    }

    private fun render(view: View) {
        val r = repo ?: return
        val income = r.incomeTotal()
        val expense = r.expenseTotal()

        view.findViewById<TextView>(R.id.tvIncome).text = Format.rupiah(income)
        view.findViewById<TextView>(R.id.tvExpense).text = Format.rupiah(expense)
        view.findViewById<TextView>(R.id.tvProfit).text = Format.rupiah(r.profitTotal())
        view.findViewById<TextView>(R.id.tvBalance).text = Format.rupiah(r.cashBalance())

        // Grafik batang 6 bulan
        val llChart = view.findViewById<LinearLayout>(R.id.llChart)
        val llLabels = view.findViewById<LinearLayout>(R.id.llChartLabels)
        llChart.removeAllViews()
        llLabels.removeAllViews()
        val data = r.chartSixMonths()
        val maxVal = data.maxOf { maxOf(it.first, it.second).coerceAtLeast(1) }
        val context = view.context

        data.forEachIndexed { i, (inc, exp) ->
            val col = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.BOTTOM
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                setPadding(6, 0, 6, 0)
            }
            val barInc = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(14, ((inc.toFloat() / maxVal) * 80f).toInt().coerceAtLeast(2))
                setBackgroundColor(context.getColor(R.color.income))
            }
            val barExp = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(14, ((exp.toFloat() / maxVal) * 80f).toInt().coerceAtLeast(2))
                setBackgroundColor(context.getColor(R.color.expense))
            }
            col.addView(barInc)
            col.addView(barExp)
            llChart.addView(col)

            llLabels.addView(TextView(context).apply {
                text = Format.bulanLabel((Format.currentMonthKey() - i + 12) % 12)
                setTextColor(context.getColor(R.color.text_secondary))
                textSize = 10f
                gravity = android.view.Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
        }

        // Ringkasan order aktif
        val activeCount = r.orders().count { it.status != "selesai" && it.status != "batal" }
        view.findViewById<TextView>(R.id.tvOrdersSummary).text =
            getString(R.string.dash_order_count, activeCount)

        view.findViewById<TextView>(R.id.tvDashEmpty).visibility =
            if (r.transactions().isEmpty()) View.VISIBLE else View.GONE
    }
}
