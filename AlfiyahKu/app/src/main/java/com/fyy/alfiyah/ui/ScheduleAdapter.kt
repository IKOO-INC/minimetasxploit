package com.fyy.alfiyah.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Switch
import android.widget.TextView
import com.fyy.alfiyah.R
import com.fyy.alfiyah.data.JadwalItem

/**
 * Daftar berkelompok: baris section (tanggal) lalu baris jadwal.
 */
class ScheduleAdapter(
    private val context: Context,
    private val onRemindToggled: (JadwalItem, Boolean) -> Unit
) : BaseAdapter() {

    private val inflater = LayoutInflater.from(context)

    sealed class Row {
        data class Section(val text: String) : Row()
        data class Item(val jadwal: JadwalItem) : Row()
    }

    @Volatile
    private var rows: List<Row> = emptyList()

    fun submit(newRows: List<Row>) {
        rows = newRows
        notifyDataSetChanged()
    }

    override fun getCount(): Int = rows.size

    override fun getItem(position: Int): Row = rows[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = rows[position]
        return when (row) {
            is Row.Section -> {
                val view = convertView ?: inflater.inflate(R.layout.item_section, parent, false)
                view.findViewById<TextView>(R.id.section_text).text = row.text
                view
            }
            is Row.Item -> {
                val view = convertView ?: inflater.inflate(R.layout.item_schedule, parent, false)
                val item = row.jadwal
                view.findViewById<TextView>(R.id.item_time).text = item.waktu
                view.findViewById<TextView>(R.id.item_slot).text = item.slot
                view.findViewById<TextView>(R.id.item_materi).text = item.materi
                val sw = view.findViewById<Switch>(R.id.item_switch)
                // Hindari trigger saat bind
                sw.setOnCheckedChangeListener(null)
                sw.isChecked = item.remind == 1
                sw.setOnCheckedChangeListener { _, isChecked ->
                    onRemindToggled(item, isChecked)
                }
                view
            }
        }
    }
}
