package com.fyymotion.mobile.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import com.fyymotion.mobile.R

/**
 * Section pembantu: menampilkan eyebrow + judul section, lalu card di dalamnya.
 * Card diisi dari data dengan [addCard].
 */
class SectionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {

    private val tvEyebrow: TextView
    private val tvTitle: TextView
    private val content: LinearLayout

    init {
        orientation = VERTICAL
        LayoutInflater.from(context).inflate(R.layout.view_section, this, true)
        tvEyebrow = findViewById(R.id.tvEyebrow)
        tvTitle = findViewById(R.id.tvTitle)
        content = findViewById(R.id.sectionContent)
    }

    fun setSection(eyebrow: String, title: String) {
        tvEyebrow.text = eyebrow
        tvTitle.text = title
    }

    /** Card sederhana: judul + deskripsi + (optional) list poin + kategori. */
    fun addCard(
        title: String,
        description: String,
        items: List<String> = emptyList(),
        category: String = "",
    ) {
        val card = LayoutInflater.from(context).inflate(R.layout.item_section_card, content, false)
        val tvCardTitle = card.findViewById<TextView>(R.id.tvCardTitle)
        val tvCardDesc = card.findViewById<TextView>(R.id.tvCardDescription)
        val llItems = card.findViewById<LinearLayout>(R.id.llCardItems)
        val tvCategory = card.findViewById<TextView>(R.id.tvCardCategory)

        tvCardTitle.text = title
        tvCardDesc.text = description

        if (items.isNotEmpty()) {
            items.forEach { item ->
                val tv = TextView(context).apply {
                    text = "• $item"
                    setTextColor(context.getColor(R.color.text_secondary))
                    textSize = 13f
                }
                llItems.addView(tv)
            }
            llItems.visibility = VISIBLE
        }

        if (category.isNotEmpty()) {
            tvCategory.text = category
            tvCategory.visibility = VISIBLE
        }
        content.addView(card)
    }
}
