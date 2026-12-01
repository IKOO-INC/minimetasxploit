package com.fyymotion.mobile.ui

import android.app.Fragment
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.Order
import com.fyymotion.mobile.data.Repository
import com.fyymotion.mobile.util.Format

/** Daftar order dengan filter status dan pencarian. */
class OrderFragment : Fragment() {

    private var repo: Repository? = null
    private var filterStatus: String = "all"
    private var query: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = Repository(activity!!.applicationContext)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_order, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val filters = listOf(
            Pair("all", getString(R.string.order_filter_all)),
            Pair("masuk", getString(R.string.status_masuk)),
            Pair("antrian", getString(R.string.status_antrian)),
            Pair("proses", getString(R.string.status_proses)),
            Pair("revisi", getString(R.string.status_revisi)),
            Pair("selesai", getString(R.string.status_selesai)),
        )
        val llFilters = view.findViewById<LinearLayout>(R.id.llOrderFilters)
        filters.forEach { (key, label) ->
            val btn = Button(activity).apply {
                text = label
                textSize = 13f
                setTextColor(activity.getColor(R.color.brand_dark))
                setBackgroundResource(R.drawable.bg_btn_primary)
                setPadding(14, 8, 14, 8)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply { marginEnd = 8 }
            }
            if (key == filterStatus) {
                btn.alpha = 0.55f
            }
            btn.setOnClickListener {
                filterStatus = key
                renderFilters(llFilters, filters)
                renderList(view)
            }
            llFilters.addView(btn)
        }

        view.findViewById<EditText>(R.id.etOrderSearch).addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString()?.trim() ?: ""
                renderList(view)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        val view = view
        if (view != null) renderList(view)
    }

    private fun renderFilters(llFilters: LinearLayout, filters: List<Pair<String, String>>) {
        var i = 0
        while (i < llFilters.childCount) {
            val key = filters[i].first
            val btn = llFilters.getChildAt(i) as Button
            btn.alpha = if (key == filterStatus) 0.55f else 1f
            i++
        }
    }

    private fun renderList(view: View) {
        val r = repo ?: return
        val llList = view.findViewById<LinearLayout>(R.id.llOrderList)
        llList.removeAllViews()

        val filtered = r.orders()
            .filter { filterStatus == "all" || it.status == filterStatus }
            .filter { query.isEmpty() ||
                it.orderCode.contains(query, ignoreCase = true) ||
                it.clientName.contains(query, ignoreCase = true) ||
                it.waNumber.contains(query, ignoreCase = true) }
            .sortedByDescending { it.queueNo }

        view.findViewById<TextView>(R.id.tvOrderEmpty).visibility =
            if (filtered.isEmpty()) View.VISIBLE else View.GONE

        filtered.forEach { order ->
            llList.addView(buildRow(order))
        }
    }

    private fun buildRow(order: Order): View {
        val ctx = activity ?: return View(context)
        val row = LayoutInflater.from(ctx).inflate(R.layout.item_card_row, null)
        row.findViewById<TextView>(R.id.tvRowCode).text = order.orderCode
        row.findViewById<TextView>(R.id.tvRowJudul).text = order.title
        row.findViewById<TextView>(R.id.tvRowClient).text =
            "${order.clientName}  •  WA ${order.waNumber.trimStart('+')}"
        val badge = row.findViewById<TextView>(R.id.tvRowStatusBadge)
        badge.text = Format.statusLabel(order.status)
        badge.setBackgroundResource(R.drawable.bg_chip)
        badge.setTextColor(ctx.getColor(Format.statusColorRes(order.status)))

        val pb = row.findViewById<ProgressBar>(R.id.pbRowProgress)
        pb.progress = order.progress
        row.findViewById<TextView>(R.id.tvRowProgress).text = "${order.progress}%"

        row.setOnClickListener {
            val intent = Intent(ctx, OrderDetailActivity::class.java)
            intent.putExtra(OrderDetailActivity.EXTRA_ORDER_ID, order.id)
            startActivity(intent)
        }
        return row
    }
}
