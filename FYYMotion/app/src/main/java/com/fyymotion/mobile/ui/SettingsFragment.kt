package com.fyymotion.mobile.ui

import android.app.AlertDialog
import android.app.Fragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.Prefs
import com.fyymotion.mobile.util.ThemeHelper

/** Settings: tema, sesi admin, informasi aplikasi. */
class SettingsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ctx = activity ?: return

        view.findViewById<Button>(R.id.btnThemeAuto).setOnClickListener {
            Prefs.setThemeMode(ctx, ThemeHelper.MODE_AUTO)
            ctx.recreate()
        }
        view.findViewById<Button>(R.id.btnThemeLight).setOnClickListener {
            Prefs.setThemeMode(ctx, ThemeHelper.MODE_LIGHT)
            ctx.recreate()
        }
        view.findViewById<Button>(R.id.btnThemeDark).setOnClickListener {
            Prefs.setThemeMode(ctx, ThemeHelper.MODE_DARK)
            ctx.recreate()
        }
        highlightTheme(view)

        view.findViewById<Button>(R.id.btnLogout).setOnClickListener {
            AlertDialog.Builder(ctx)
                .setTitle(getString(R.string.logout_msg))
                .setPositiveButton(R.string.logout_button) { _, _ ->
                    Prefs.setLoggedIn(ctx, false)
                    ctx.recreate()
                }
                .setNegativeButton(R.string.back, null)
                .show()
        }

        view.findViewById<TextView>(R.id.tvVersion).text =
            getString(R.string.about_version) + " 1.0"
    }

    override fun onResume() {
        super.onResume()
        view?.let { highlightTheme(it) }
    }

    private fun highlightTheme(view: View) {
        val mode = Prefs.themeMode(activity ?: return)
        view.findViewById<Button>(R.id.btnThemeAuto).alpha = if (mode == ThemeHelper.MODE_AUTO) 0.55f else 1f
        view.findViewById<Button>(R.id.btnThemeLight).alpha = if (mode == ThemeHelper.MODE_LIGHT) 0.55f else 1f
        view.findViewById<Button>(R.id.btnThemeDark).alpha = if (mode == ThemeHelper.MODE_DARK) 0.55f else 1f
    }
}
