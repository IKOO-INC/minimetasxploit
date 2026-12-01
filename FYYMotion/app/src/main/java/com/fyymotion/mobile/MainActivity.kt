package com.fyymotion.mobile

import android.app.Activity
import android.app.Fragment
import android.app.FragmentManager
import android.app.FragmentTransaction
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.fyymotion.mobile.data.Prefs
import com.fyymotion.mobile.ui.DasborFragment
import com.fyymotion.mobile.ui.LoginActivity
import com.fyymotion.mobile.ui.OrderFragment
import com.fyymotion.mobile.ui.ProfilFragment
import com.fyymotion.mobile.ui.SettingsFragment
import com.fyymotion.mobile.ui.TransaksiFragment
import com.fyymotion.mobile.util.ThemeHelper

/**
 * Activity utama dengan bottom navigation.
 * Tab Profil selalu publik; tab Dasbor / Order / Transaksi adalah ruang admin
 * dan memerlukan login. Tema mengikuti pilihan atau sistem.
 */
class MainActivity : Activity() {

    private val REQ_LOGIN = 1001

    private var currentTitle: String = ""

    private fun currentThemeMode(): Int = Prefs.themeMode(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this, currentThemeMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            showFragment(ProfilFragment::class.java, getString(R.string.tab_profil))
        }

        findViewById<LinearLayout>(R.id.navProfil).setOnClickListener {
            switchTab(ProfilFragment::class.java, getString(R.string.tab_profil), requireLogin = false)
        }
        findViewById<LinearLayout>(R.id.navDasbor).setOnClickListener {
            switchTab(DasborFragment::class.java, getString(R.string.tab_dasbor), requireLogin = true)
        }
        findViewById<LinearLayout>(R.id.navOrder).setOnClickListener {
            switchTab(OrderFragment::class.java, getString(R.string.tab_order), requireLogin = true)
        }
        findViewById<LinearLayout>(R.id.navTransaksi).setOnClickListener {
            switchTab(TransaksiFragment::class.java, getString(R.string.tab_transaksi), requireLogin = true)
        }
        findViewById<LinearLayout>(R.id.navSettings).setOnClickListener {
            switchTab(SettingsFragment::class.java, getString(R.string.tab_settings), requireLogin = false)
        }

        updateAdminBadge()
    }

    override fun onResume() {
        super.onResume()
        ThemeHelper.applyTheme(this, currentThemeMode())
        updateAdminBadge()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_LOGIN && resultCode == Activity.RESULT_OK) {
            updateAdminBadge()
            // Ulangi klik tab terakhir yang diminta login.
            retryLastTab()
        }
    }

    /** Pertahankan tab yang terakhir dicoba agar langsung terbuka setelah login. */
    private var lastTabClass: Class<*>? = null
    private var lastTabTitle: String? = null
    private var lastTabNeedLogin: Boolean = false

    private fun switchTab(cls: Class<*>, title: String, requireLogin: Boolean) {
        lastTabClass = cls
        lastTabTitle = title
        lastTabNeedLogin = requireLogin
        if (requireLogin && !Prefs.isLoggedIn(this)) {
            startLoginFlow()
            return
        }
        showFragment(cls, title)
    }

    private fun retryLastTab() {
        val cls = lastTabClass ?: return
        val title = lastTabTitle ?: return
        if (lastTabNeedLogin && Prefs.isLoggedIn(this)) {
            showFragment(cls, title)
        }
    }

    private fun startLoginFlow() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivityForResult(intent, REQ_LOGIN)
    }

    private fun showFragment(cls: Class<*>, title: String) {
        currentTitle = title
        findViewById<TextView>(R.id.tvHeaderTitle).text = title
        val fm: FragmentManager = fragmentManager
        val ft: FragmentTransaction = fm.beginTransaction()
        val existing = fm.findFragmentByTag(cls.simpleName)
        if (existing != null) {
            ft.replace(R.id.frameContainer, existing, cls.simpleName)
        } else {
            val fragment: Fragment = cls.newInstance() as Fragment
            ft.replace(R.id.frameContainer, fragment, cls.simpleName)
        }
        ft.commit()
    }

    private fun updateAdminBadge() {
        findViewById<TextView>(R.id.tvAdminBadge).visibility =
            if (Prefs.isLoggedIn(this)) View.VISIBLE else View.GONE
    }
}
