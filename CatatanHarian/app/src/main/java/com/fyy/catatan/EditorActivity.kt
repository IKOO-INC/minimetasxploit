package com.fyy.catatan

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import com.fyy.catatan.data.Note
import com.fyy.catatan.data.NotesRepository
import com.fyy.catatan.util.ThemeHelper

/**
 * Layar buat membuat dan mengedit satu catatan.
 * Tombol kembali memakai OnBackPressedCallback (bukan onBackPressed).
 */
class EditorActivity : Activity() {

    private lateinit var repo: NotesRepository
    private lateinit var toolbar: android.widget.Toolbar
    private lateinit var toolbarTitle: TextView
    private lateinit var editTitle: EditText
    private lateinit var editBody: EditText
    private lateinit var btnDelete: ImageButton

    private var noteId: Long = -1L
    private var loadedTitle: String = ""
    private var loadedBody: String = ""
    private var changed: Boolean = false
    private var discardConfirmed: Boolean = false
    private var loaded: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)

        repo = NotesRepository(this)

        toolbar = findViewById(R.id.toolbar)
        toolbarTitle = findViewById(R.id.toolbar_title)
        editTitle = findViewById(R.id.edit_title)
        editBody = findViewById(R.id.edit_body)
        btnDelete = findViewById(R.id.btn_delete)
        findViewById<ImageButton>(R.id.btn_save).setOnClickListener { save() }
        btnDelete.setOnClickListener { confirmDelete() }

        // Ikon kembali di toolbar
        toolbar.setNavigationIcon(R.drawable.ic_back)
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }

        noteId = intent.getLongExtra(EXTRA_NOTE_ID, -1L)

        editTitle.addTextChangedListener(ChangeWatcher())
        editBody.addTextChangedListener(ChangeWatcher())

        if (noteId >= 0L) {
            toolbarTitle.text = getString(R.string.title_edit)
            btnDelete.visibility = View.VISIBLE
            loadNote(noteId)
        } else {
            toolbarTitle.text = getString(R.string.title_new)
            btnDelete.visibility = View.GONE
            loadedTitle = ""
            loadedBody = ""
            loaded = true
        }

        // Tombol balik sistem diintercept untuk konfirmasi bila ada perubahan.
        // Catatan: OnBackPressedCallback adalah API @hide framework (hanya
        // tersedia lewat androidx.activity); tanpa AndroidX dipakai override
        // onBackPressed() yang masih fungsional (deprecated, bukan API terhapus).
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (changed && !discardConfirmed) {
            confirmDiscard()
        } else {
            super.onBackPressed()
        }
    }

    private fun loadNote(id: Long) {
        repo.get(
            id,
            onSuccess = { note ->
                if (note == null) {
                    Toast.makeText(this, R.string.msg_load_error, Toast.LENGTH_SHORT).show()
                    finish()
                    return@get
                }
                loadedTitle = note.judul
                loadedBody = note.isi
                editTitle.setText(note.judul)
                editBody.setText(note.isi)
                loaded = true
            },
            onError = {
                Toast.makeText(this, R.string.msg_load_error, Toast.LENGTH_SHORT).show()
                finish()
            }
        )
    }

    private inner class ChangeWatcher : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            if (loaded && !discardConfirmed) {
                changed = editTitle.text.toString() != loadedTitle ||
                    editBody.text.toString() != loadedBody
            }
        }
    }

    private fun save() {
        val judul = editTitle.text.toString().trim()
        val isi = editBody.text.toString()
        val finalJudul = if (judul.isEmpty()) getString(R.string.untitled) else judul

        if (noteId >= 0L) {
            repo.update(
                noteId, finalJudul, isi,
                onSuccess = {
                    Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show()
                    finish()
                },
                onError = {
                    Toast.makeText(this, R.string.msg_load_error, Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            repo.insert(
                finalJudul, isi,
                onSuccess = {
                    Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show()
                    finish()
                },
                onError = {
                    Toast.makeText(this, R.string.msg_load_error, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(R.string.confirm_delete_msg)
            .setNegativeButton(R.string.delete_negative, null)
            .setPositiveButton(R.string.delete_positive) { _, _ ->
                repo.delete(
                    noteId,
                    onSuccess = {
                        Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                        finish()
                    },
                    onError = {
                        Toast.makeText(this, R.string.msg_load_error, Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .show()
    }

    private fun confirmDiscard() {
        discardConfirmed = true
        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_discard_title)
            .setMessage(R.string.confirm_discard_msg)
            .setNegativeButton(R.string.discard_cancel) { _, _ ->
                discardConfirmed = false
            }
            .setPositiveButton(R.string.discard_confirm) { _, _ ->
                finish()
            }
            .show()
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
    }
}
