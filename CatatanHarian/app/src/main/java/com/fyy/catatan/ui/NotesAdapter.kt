package com.fyy.catatan.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.fyy.catatan.R
import com.fyy.catatan.data.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotesAdapter(
    private val context: Context,
    private val formatter: SimpleDateFormat
) : BaseAdapter() {

    private val inflater = LayoutInflater.from(context)

    @Volatile
    private var items: List<Note> = emptyList()

    fun submit(newItems: List<Note>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Note = items[position]

    override fun getItemId(position: Int): Long = items[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: inflater.inflate(R.layout.item_note, parent, false)
        val note = items[position]

        val title = view.findViewById<TextView>(R.id.note_title)
        val body = view.findViewById<TextView>(R.id.note_body)
        val meta = view.findViewById<TextView>(R.id.note_meta)

        title.text = note.judul
        body.text = note.isi
        meta.text = context.getString(R.string.note_meta_prefix) + ": " +
            formatter.format(Date(note.diubah))
        return view
    }
}
