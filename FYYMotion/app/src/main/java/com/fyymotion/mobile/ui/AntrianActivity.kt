package com.fyymotion.mobile.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.Order
import com.fyymotion.mobile.data.Repository
import com.fyymotion.mobile.util.Format

/** Antrian kerja: urutan order berdasarkan nomor antrian. */
class AntrianActivity : android.app.Activity() {

    private lateinit var repo: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = Repository(applicationContext)
        setContentView(R.layout.activity_antrian)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        render()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val queued: List<Order> = repo.queuedOrders()
        val tvFront = findViewById<TextView>(R.id.tvFrontQueue)
        tvFront.text = if (queued.isEmpty()) "—" else "#${queued.first().queueNo}"

        val llList = findViewById<LinearLayout>(R.id.llQueueList)
        llList.removeAllViews()
        findViewById<TextView>(R.id.tvAntrianEmpty).visibility = if (queued.isEmpty()) View.VISIBLE else View.GONE

        queued.forEach { order ->
            val row = LayoutInflater.from(this).inflate(R.layout.item_queue_row, null)
            row.findViewById<TextView>(R.id.tvQueueNo).text = "#${order.queueNo}"
            row.findViewById<TextView>(R.id.tvQueueJudul).text = order.title
            row.findViewById<TextView>(R.id.tvQueueClient).text = order.clientName
            val badge = row.findViewById<TextView>(R.id.tvQueueStatus)
            badge.text = Format.statusLabel(order.status)
            badge.setTextColor(getColor(Format.statusColorRes(order.status)))
            row.setOnClickListener {
                val intent = Intent(this, OrderDetailActivity::class.java)
                intent.putExtra(OrderDetailActivity.EXTRA_ORDER_ID, order.id)
                startActivity(intent)
            }
            llList.addView(row)
        }
    }
}
