package com.fyy.catatan

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.fyy.catatan.data.Note
import com.fyy.catatan.data.NotesRepository
import com.fyy.catatan.ui.NotesAdapter
import com.fyy.catatan.util.ThemeHelper
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : android.app.Activity() {

    private lateinit var repo: NotesRepository
    private lateinit var adapter: NotesAdapter
    private val allNotes: MutableList<Note> = mutableListOf()

    private lateinit var toolbar: android.widget.Toolbar
    private lateinit var listView: ListView
    private lateinit var search: android.widget.EditText
    private lateinit var emptyView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repo = NotesRepository(this)
        adapter = NotesAdapter(
            this,
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        )

        toolbar = findViewById(R.id.toolbar)
        toolbar.title = getString(R.string.app_name)

        // Ikon pengaturan di toolbar
        val settingsBtn = ImageButton(this).apply {
            setImageResource(R.drawable.ic_settings)
            contentDescription = getString(R.string.action_settings)
            background = resources.getDrawable(
                android.R.attr.selectableItemBackgroundBorderless, theme
            )
            setOnClickListener {
                startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
            }
        }
        toolbar.addView(settingsBtn)

        listView = findViewById(R.id.list)
        listView.adapter = adapter
        listView.emptyView = emptyView.also { emptyView = it }

        search = findViewById(R.id.search)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilter(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<ImageButton>(R.id.fab).setOnClickListener {
            openEditor(-1L)
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            openEditor(adapter.getItem(position).id)
        }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            confirmDelete(adapter.getItem(position))
            true
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    private fun loadNotes() {
        repo.getAll(
            onSuccess = { notes ->
                allNotes.clear()
                allNotes.addAll(notes)
                applyFilter(search.text?.toString().orEmpty())
            },
            onError = {
                Toast.makeText(this, R.string.msg_load_error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun applyFilter(query: String) {
        val filtered = if (query.isBlank()) {
            allNotes
        } else {
            val q = query.lowercase(Locale.getDefault())
            allNotes.filter {
                it.judul.lowercase(Locale.getDefault()).contains(q) ||
                    it.isi.lowercase(Locale.getDefault()).contains(q)
            }
        }
        adapter.submit(filtered)
        updateEmptyState(filtered.isEmpty())
    }

    private fun updateEmptyState(show: Boolean) {
        emptyView.visibility = if (show) View.VISIBLE else View.GONE
        listView.visibility = if (show) View.GONE else View.VISIBLE
    }

    private fun openEditor(noteId: Long) {
        val intent = Intent(this, EditorActivity::class.java).apply {
            putExtra(EditorActivity.EXTRA_NOTE_ID, noteId)
        }
        startActivity(intent)
    }

    private fun confirmDelete(note: Note) {
        android.app.AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(R.string.confirm_delete_msg)
            .setNegativeButton(R.string.delete_negative, null)
            .setPositiveButton(R.string.delete_positive) { _, _ ->
                repo.delete(
                    note.id,
                    onSuccess = {
                        Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                        loadNotes()
                    },
                    onError = {
                        Toast.makeText(this, R.string.msg_load_error, Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .show()
    }
}
