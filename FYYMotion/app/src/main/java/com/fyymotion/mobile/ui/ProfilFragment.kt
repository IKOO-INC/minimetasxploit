package com.fyymotion.mobile.ui

import android.app.Fragment
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.fyymotion.mobile.R
import com.fyymotion.mobile.data.ProfileContent
import com.fyymotion.mobile.data.Repository

/** Halaman profil publik FYYMOTION: hero, showreel, layanan, proses, portofolio. */
class ProfilFragment : Fragment() {

    private var repo: Repository? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = Repository(activity!!.applicationContext)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_profil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val p = repo?.profile() ?: return
        render(view, p)
    }

    override fun onResume() {
        super.onResume()
        // Data profil bisa berubah dari ruang admin web; muat ulang.
        val view = view
        if (view != null) {
            repo = Repository(activity!!.applicationContext)
            render(view, repo?.profile() ?: return)
        }
    }

    private fun render(view: View, p: ProfileContent) {
        view.findViewById<TextView>(R.id.tvHeroBadge).text = p.heroBadge
        view.findViewById<TextView>(R.id.tvHeroTitle).text =
            "${p.heroTitlePrefix} ${p.heroTitleAccent} ${p.heroTitleSuffix}"
        view.findViewById<TextView>(R.id.tvHeroSubtitle).text = p.heroSubtitle
        view.findViewById<TextView>(R.id.tvHeroNote).text = p.heroNote

        val btnHero = view.findViewById<Button>(R.id.btnHeroPrimary)
        btnHero.text = p.heroPrimaryLabel.ifEmpty { getString(R.string.cta_chat) }
        btnHero.setOnClickListener { openWhatsApp(p) }

        // Marquee layanan
        val llMarquee = view.findViewById<LinearLayout>(R.id.llMarquee)
        llMarquee.removeAllViews()
        p.marqueeItems.forEachIndexed { i, item ->
            val tv = TextView(activity).apply {
                text = item
                setTextColor(view.context.getColor(R.color.brand))
                textSize = 13f
                setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply {
                    marginEnd = if (i == p.marqueeItems.lastIndex) 0 else 12
                }
            }
            llMarquee.addView(tv)
        }

        // Showreel
        view.findViewById<TextView>(R.id.tvShowreelLabel).text = p.showreelLabel
        view.findViewById<TextView>(R.id.tvShowreelTitle).text = p.showreelTitle
        view.findViewById<TextView>(R.id.tvShowreelText).text = p.showreelText

        // Keunggulan
        val keunggulan = view.findViewById<SectionView>(R.id.sectionKeunggulan)
        keunggulan.setSection(p.aboutEyebrow, p.aboutTitle)
        keunggulan.findViewById<LinearLayout>(R.id.sectionContent).removeAllViews()
        p.stats.forEach { it2 ->
            keunggulan.addCard(it2.title, it2.description)
        }
        p.benefits.forEach { it2 ->
            keunggulan.addCard(it2.title, it2.description)
        }

        // Layanan
        val layanan = view.findViewById<SectionView>(R.id.sectionLayanan)
        layanan.setSection(p.servicesEybrow, p.servicesTitle)
        layanan.findViewById<LinearLayout>(R.id.sectionContent).removeAllViews()
        p.services.forEach { s ->
            layanan.addCard(s.title, s.description, s.items)
        }

        // Proses
        val proses = view.findViewById<SectionView>(R.id.sectionProses)
        proses.setSection(p.processEybrow, p.processTitle)
        proses.findViewById<LinearLayout>(R.id.sectionContent).removeAllViews()
        p.process.forEachIndexed { i, step ->
            proses.addCard("${i + 1}. ${step.title}", step.description)
        }

        // Portofolio
        val portofolio = view.findViewById<SectionView>(R.id.sectionPortofolio)
        portofolio.setSection(p.worksEybrow, p.worksTitle)
        portofolio.findViewById<LinearLayout>(R.id.sectionContent).removeAllViews()
        p.portfolio.forEach { c ->
            portofolio.addCard(c.title, c.description, category = c.category)
        }

        // Testimoni
        val testimoni = view.findViewById<SectionView>(R.id.sectionTestimoni)
        testimoni.setSection(p.testimonialEybrow, p.testimonialTitle)
        testimoni.findViewById<LinearLayout>(R.id.sectionContent).removeAllViews()
        if (p.testimonials.isEmpty()) {
            testimoni.addCard("", getString(R.string.testmoni_empty))
        } else {
            p.testimonials.forEach { t ->
                testimoni.addCard(t.name, t.text)
            }
        }

        // CTA
        view.findViewById<TextView>(R.id.tvCtaTitle).text = p.ctaTitle
        view.findViewById<TextView>(R.id.tvCtaText).text = p.ctaText
        view.findViewById<Button>(R.id.btnCta).setOnClickListener { openWhatsApp(p) }

        view.findViewById<TextView>(R.id.tvFooter).text = p.footerText
    }

    private fun openWhatsApp(p: ProfileContent) {
        val wa = if (p.ctaLabel.isNotEmpty()) p.ctaLabel else getString(R.string.cta_chat)
        val target = if (p.heroPrimaryLabel.isNotEmpty()) p.heroPrimaryLabel else wa
        // Mencoba buka wa.me jika ada nomor WA admin, kalau tidak buka halaman WA.
        val repoNow = repo
        val waAdmin = repoNow?.snapshot()?.settings?.waAdmin ?: ""
        if (waAdmin.isNotEmpty()) {
            val uri = Uri.parse("https://wa.me/${waAdmin.trimStart('+')}")
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } else {
            // Fallback: buka halaman FYYMOTION di browser (tanpa izin jaringan di app).
            val uri = Uri.parse("https://wa.me/")
            startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
