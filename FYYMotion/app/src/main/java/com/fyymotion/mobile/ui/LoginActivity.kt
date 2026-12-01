package com.fyymotion.mobile.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.Prefs

/** Ruang masuk admin FYYMOTION. Sesi disimpan lokal di perangkat. */
class LoginActivity : android.app.Activity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        tvError = findViewById(R.id.tvLoginError)

        findViewById<Button>(R.id.btnLogin).setOnClickListener { attemptLogin() }

        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }
    }

    override fun onResume() {
        super.onResume()
        if (Prefs.isLoggedIn(this)) {
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun attemptLogin() {
        val user = etUsername.text.toString().trim()
        val pass = etPassword.text.toString()
        if (user == "admin" && pass == "fyymotion123") {
            Prefs.setLoggedIn(this, true)
            setResult(RESULT_OK)
            finish()
        } else {
            tvError.visibility = View.VISIBLE
            etPassword.text?.clear()
        }
    }
}
