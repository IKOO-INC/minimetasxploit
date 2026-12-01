package com.fyymotion.mobile.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.Order
import com.fyymotion.mobile.data.Repository
import com.fyymotion.mobile.util.Format

/** Detail lengkap satu order: data client, teknis, pembayaran, brief, script. */
class OrderDetailActivity : android.app.Activity() {

    companion object {
        const val EXTRA_ORDER_ID = "extra_order_id"
    }

    private lateinit var repo: Repository
    private var orderId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = Repository(applicationContext)
        orderId = intent.getStringExtra(EXTRA_ORDER_ID) ?: ""
        setContentView(R.layout.activity_order_detail)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        render()

        findViewById<Button>(R.id.btnChangeStatus).setOnClickListener { showStatusDialog() }
        findViewById<Button>(R.id.btnChatWa).setOnClickListener { openWhatsApp() }
        findViewById<Button>(R.id.btnChatWa).setOnLongClickListener {
            val order = repo.orderById(orderId)
            if (order != null && order.waNumber.isNotEmpty()) {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("wa_number", order.waNumber))
                Toast.makeText(this, R.string.order_copy_done, Toast.LENGTH_SHORT).show()
            }
            true
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val order: Order = repo.orderById(orderId) ?: run {
            finish()
            return@render
        }

        findViewById<TextView>(R.id.tvDetailCode).text = order.orderCode
        findViewById<TextView>(R.id.tvDetailJudul).text = order.title

        val badge = findViewById<TextView>(R.id.tvDetailStatusBadge)
        badge.text = Format.statusLabel(order.status)
        badge.setTextColor(getColor(Format.statusColorRes(order.status)))

        findViewById<TextView>(R.id.tvDetailClient).text = order.clientName
        findViewById<TextView>(R.id.tvDetailQueue).text = "#${order.queueNo}"

        val payBadge = findViewById<TextView>(R.id.tvDetailPay)
        payBadge.text = Format.paymentLabel(order.paymentStatus)
        payBadge.setTextColor(
            getColor(
                when (order.paymentStatus) {
                    "lunas" -> R.color.bg_status_selesai
                    "dp" -> R.color.bg_status_antrian
                    else -> R.color.bg_status_batal
                }
            )
        )

        findViewById<ProgressBar>(R.id.pbDetailProgress).progress = order.progress
        findViewById<TextView>(R.id.tvDetailProgress).text = "${order.progress}%"

        findViewById<TextView>(R.id.tvDetailType).text = order.animationType
        findViewById<TextView>(R.id.tvDetailPackage).text = order.packageName
        findViewById<TextView>(R.id.tvDetailDuration).text = order.duration
        findViewById<TextView>(R.id.tvDetailResolution).text = order.resolution
        findViewById<TextView>(R.id.tvDetailFormat).text = order.formatOutput
        findViewById<TextView>(R.id.tvDetailPriority).text = order.priority
        findViewById<TextView>(R.id.tvDetailEntered).text = Format.shortDate(order.enteredDate)
        findViewById<TextView>(R.id.tvDetailDeadline).text = Format.shortDate(order.deadline)

        findViewById<TextView>(R.id.tvDetailPrice).text = Format.rupiah(order.price)
        findViewById<TextView>(R.id.tvDetailDp).text = Format.rupiah(order.dp)
        findViewById<TextView>(R.id.tvDetailMethod).text = order.paymentMethod

        findViewById<TextView>(R.id.tvDetailBrief).text = order.brief
        findViewById<TextView>(R.id.tvDetailScript).text = order.script
        findViewById<TextView>(R.id.tvDetailReference).text = order.reference
        findViewById<TextView>(R.id.tvDetailRevisionNote).text = order.revisionNote

        // Link jika ada
        val llLinks = findViewById<LinearLayout>(R.id.llDetailLinks)
        llLinks.removeAllViews()
        val links = listOf(
            Pair(order.linkPreview, getString(R.string.order_link_preview)),
            Pair(order.linkResult, getString(R.string.order_link_result)),
            Pair(order.driveAssetsUrl, getString(R.string.order_link_drive)),
        )
        var hasLink = false
        links.forEach { (url, label) ->
            if (url.isNotEmpty()) {
                hasLink = true
                val btn = Button(this).apply {
                    text = label
                    textSize = 14f
                    setTextColor(getColor(R.color.brand_dark))
                    setBackgroundResource(R.drawable.bg_btn_primary)
                    setPadding(14, 10, 14, 10)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                    ).apply { bottomMargin = 8 }
                }
                btn.setOnClickListener { openBrowser(url) }
                llLinks.addView(btn)
            }
        }
        llLinks.visibility = if (hasLink) View.VISIBLE else View.GONE
    }

    private fun showStatusDialog() {
        val order: Order = repo.orderById(orderId) ?: return
        val options = listOf(
            Format.statusLabel("masuk"),
            Format.statusLabel("antrian"),
            Format.statusLabel("proses"),
            Format.statusLabel("revisi"),
            Format.statusLabel("selesai"),
            Format.statusLabel("batal"),
        )
        val statuses = listOf("masuk", "antrian", "proses", "revisi", "selesai", "batal")
        android.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.order_change_status))
            .setSingleChoiceItems(options.toTypedArray(), statuses.indexOf(order.status)) { dialog, which ->
                val newStatus = statuses[which]
                repo.updateOrderStatus(order.id, newStatus)
                Toast.makeText(this, R.string.order_status_updated, Toast.LENGTH_SHORT).show()
                render()
            }
            .setNegativeButton(R.string.back, null)
            .show()
    }

    private fun openWhatsApp() {
        val order = repo.orderById(orderId) ?: return
        if (order.waNumber.isEmpty()) {
            Toast.makeText(this, R.string.order_wa_not_set, Toast.LENGTH_SHORT).show()
            return
        }
        val uri = Uri.parse("https://wa.me/${order.waNumber.trimStart('+')}")
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    private fun openBrowser(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
