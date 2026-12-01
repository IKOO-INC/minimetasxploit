package com.fyymotion.mobile.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Penyimpanan data lokal dalam format JSON (mirror struktur database.json
 * portal web). Data tersimpan di storage internal aplikasi.
 */
object Database {

    private const val FILE_NAME = "fyymotion_db.json"

    fun file(context: Context): File = File(context.filesDir, FILE_NAME)

    fun exists(context: Context): Boolean = file(context).exists()

    /** Bersihkan data dan tulis database contoh. */
    fun reset(context: Context) {
        val seeded = SeedData.sampleDatabase(now())
        save(context, seeded)
    }

    fun load(context: Context): AppDatabase {
        val f = file(context)
        if (!f.exists()) {
            reset(context)
            return SeedData.sampleDatabase(now())
        }
        return try {
            parse(f.readText())
        } catch (_: Exception) {
            reset(context)
            SeedData.sampleDatabase(now())
        }
    }

    fun save(context: Context, db: AppDatabase) {
        try {
            file(context).writeText(toJson(db))
        } catch (_: Exception) {
            // Storage internal penuh atau I/O gagal: biarkan data di memori.
        }
    }

    fun now(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())
    }

    private fun toJson(db: AppDatabase): String {
        val root = JSONObject()
        root.put("meta", JSONObject().apply {
            put("app", db.meta.app)
            put("version", db.meta.version)
            put("created_at", db.meta.createdAt)
            put("updated_at", db.meta.updatedAt)
        })
        root.put("settings", JSONObject().apply {
            put("nama_usaha", db.settings.namaUsaha)
            put("tagline", db.settings.tagline)
            put("pemilik", db.settings.pemilik)
            put("wa_admin", db.settings.waAdmin)
            put("mata_uang", db.settings.mataUang)
        })
        root.put("accounts", JSONArray().apply {
            db.accounts.forEach { acc ->
                put(JSONObject().apply {
                    put("kode", acc.code)
                    put("nama", acc.name)
                    put("tipe", acc.type)
                    put("saldo_normal", acc.normalBalance)
                    put("is_cash", acc.isCash)
                })
            }
        })
        root.put("orders", JSONArray().apply {
            db.orders.forEach { o ->
                put(JSONObject().apply {
                    put("id", o.id)
                    put("order_code", o.orderCode)
                    put("queue_no", o.queueNo)
                    put("client_name", o.clientName)
                    put("wa_number", o.waNumber)
                    put("judul", o.title)
                    put("jenis_animasi", o.animationType)
                    put("paket", o.packageName)
                    put("durasi", o.duration)
                    put("resolusi", o.resolution)
                    put("format_output", o.formatOutput)
                    put("prioritas", o.priority)
                    put("tanggal_masuk", o.enteredDate)
                    put("deadline", o.deadline)
                    put("harga", o.price)
                    put("dp", o.dp)
                    put("status_pembayaran", o.paymentStatus)
                    put("metode_bayar", o.paymentMethod)
                    put("status", o.status)
                    put("progress", o.progress)
                    put("brief", o.brief)
                    put("script_teks", o.script)
                    put("referensi", o.reference)
                    put("catatan_revisi", o.revisionNote)
                    put("link_preview", o.linkPreview)
                    put("link_hasil", o.linkResult)
                    put("drive_assets_url", o.driveAssetsUrl)
                    put("created_at", o.id)
                    put("updated_at", o.id)
                })
            }
        })
        root.put("transactions", JSONArray().apply {
            db.transactions.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("tanggal", t.date)
                    put("keterangan", t.description)
                    put("jenis", t.type)
                    put("akun_debit", t.debitAccount)
                    put("akun_kredit", t.creditAccount)
                    put("jumlah", t.amount)
                    put("order_id", t.orderId)
                    put("metode_bayar", t.method)
                    put("bukti", t.proof)
                    put("created_at", t.id)
                })
            }
        })
        root.put("profile", profileToJson(db.profile))
        return root.toString(2)
    }

    private fun profileToJson(p: ProfileContent): JSONObject {
        val j = JSONObject()
        j.put("nav_cta_label", p.navCtaLabel)
        j.put("hero_badge", p.heroBadge)
        j.put("hero_title_prefix", p.heroTitlePrefix)
        j.put("hero_title_accent", p.heroTitleAccent)
        j.put("hero_title_suffix", p.heroTitleSuffix)
        j.put("hero_subtitle", p.heroSubtitle)
        j.put("hero_primary_label", p.heroPrimaryLabel)
        j.put("hero_secondary_label", p.heroSecondaryLabel)
        j.put("hero_note", p.heroNote)
        j.put("showreel_label", p.showreelLabel)
        j.put("showreel_title", p.showreelTitle)
        j.put("showreel_text", p.showreelText)
        j.put("trusted_label", p.trustedLabel)
        j.put("about_eyebrow", p.aboutEyebrow)
        j.put("about_title", p.aboutTitle)
        j.put("about_text", p.aboutText)
        j.put("works_eyebrow", p.worksEybrow)
        j.put("works_title", p.worksTitle)
        j.put("works_text", p.worksText)
        j.put("services_eyebrow", p.servicesEybrow)
        j.put("services_title", p.servicesTitle)
        j.put("services_text", p.servicesText)
        j.put("process_eyebrow", p.processEybrow)
        j.put("process_title", p.processTitle)
        j.put("process_text", p.processText)
        j.put("testimonial_eyebrow", p.testimonialEybrow)
        j.put("testimonial_title", p.testimonialTitle)
        j.put("cta_title", p.ctaTitle)
        j.put("cta_text", p.ctaText)
        j.put("cta_label", p.ctaLabel)
        j.put("footer_text", p.footerText)
        j.put("marquee_items", JSONArray(p.marqueeItems))
        j.put("stats", JSONArray().apply {
            p.stats.forEach { put(JSONObject().apply {
                put("value", it.title); put("label", it.description) }) }
        })
        j.put("benefits", cardArray(p.benefits))
        j.put("services", JSONArray().apply {
            p.services.forEach { s ->
                put(JSONObject().apply {
                    put("title", s.title)
                    put("description", s.description)
                    put("items", JSONArray(s.items))
                })
            }
        })
        j.put("process", JSONArray().apply {
            p.process.forEach { it2 ->
                put(JSONObject().apply {
                    put("title", it2.title)
                    put("description", it2.description)
                })
            }
        })
        j.put("portfolio", JSONArray().apply {
            p.portfolio.forEach { c ->
                put(JSONObject().apply {
                    put("title", c.title)
                    put("category", c.category)
                    put("description", c.description)
                    put("image_url", "")
                    put("link_url", c.linkUrl)
                })
            }
        })
        j.put("testimonials", JSONArray().apply {
            p.testimonials.forEach { t ->
                put(JSONObject().apply {
                    put("name", t.name)
                    put("text", t.text)
                })
            }
        })
        return j
    }

    private fun cardArray(cards: List<BenefitCard>): JSONArray =
        JSONArray().apply {
            cards.forEach { put(JSONObject().apply {
                put("title", it.title); put("description", it.description) }) }
        }

    private fun parse(json: String): AppDatabase {
        val root = JSONObject(json)
        val meta = root.optJSONObject("meta")
        val settings = root.optJSONObject("settings")

        val accounts = root.optJSONArray("accounts")?.let { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Account(
                    code = o.optString("kode", ""),
                    name = o.optString("nama", ""),
                    type = o.optString("tipe", ""),
                    normalBalance = o.optString("saldo_normal", "Debit"),
                    isCash = o.optBoolean("is_cash", false),
                )
            }
        } ?: SeedData.emptyDatabase("").accounts

        val orders = root.optJSONArray("orders")?.let { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Order(
                    id = o.optString("id", ""),
                    orderCode = o.optString("order_code", ""),
                    queueNo = o.optInt("queue_no", 0),
                    clientName = o.optString("client_name", ""),
                    waNumber = o.optString("wa_number", ""),
                    title = o.optString("judul", ""),
                    animationType = o.optString("jenis_animasi", ""),
                    packageName = o.optString("paket", ""),
                    duration = o.optString("durasi", ""),
                    resolution = o.optString("resolusi", ""),
                    formatOutput = o.optString("format_output", ""),
                    priority = o.optString("prioritas", ""),
                    enteredDate = o.optString("tanggal_masuk", ""),
                    deadline = o.optString("deadline", ""),
                    price = o.optLong("harga", 0),
                    dp = o.optLong("dp", 0),
                    paymentStatus = o.optString("status_pembayaran", "belum"),
                    paymentMethod = o.optString("metode_bayar", ""),
                    status = o.optString("status", "masuk"),
                    progress = o.optInt("progress", 0),
                    brief = o.optString("brief", ""),
                    script = o.optString("script_teks", ""),
                    reference = o.optString("referensi", ""),
                    revisionNote = o.optString("catatan_revisi", ""),
                    linkPreview = o.optString("link_preview", ""),
                    linkResult = o.optString("link_hasil", ""),
                    driveAssetsUrl = o.optString("drive_assets_url", ""),
                )
            }
        } ?: emptyList()

        val transactions = root.optJSONArray("transactions")?.let { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Transaction(
                    id = o.optString("id", ""),
                    date = o.optString("tanggal", ""),
                    description = o.optString("keterangan", ""),
                    type = o.optString("jenis", ""),
                    debitAccount = o.optString("akun_debit", ""),
                    creditAccount = o.optString("akun_kredit", ""),
                    amount = o.optLong("jumlah", 0),
                    orderId = o.optString("order_id", ""),
                    method = o.optString("metode_bayar", ""),
                    proof = o.optString("bukti", ""),
                )
            }
        } ?: emptyList()

        val profile = root.optJSONObject("profile")?.let { p ->
            ProfileContent(
                navCtaLabel = p.optString("nav_cta_label", "Mulai Project"),
                heroBadge = p.optString("hero_badge", ""),
                heroTitlePrefix = p.optString("hero_title_prefix", ""),
                heroTitleAccent = p.optString("hero_title_accent", ""),
                heroTitleSuffix = p.optString("hero_title_suffix", ""),
                heroSubtitle = p.optString("hero_subtitle", ""),
                heroPrimaryLabel = p.optString("hero_primary_label", ""),
                heroSecondaryLabel = p.optString("hero_secondary_label", ""),
                heroNote = p.optString("hero_note", ""),
                showreelLabel = p.optString("showreel_label", ""),
                showreelTitle = p.optString("showreel_title", ""),
                showreelText = p.optString("showreel_text", ""),
                trustedLabel = p.optString("trusted_label", ""),
                aboutEyebrow = p.optString("about_eyebrow", ""),
                aboutTitle = p.optString("about_title", ""),
                aboutText = p.optString("about_text", ""),
                worksEybrow = p.optString("works_eyebrow", ""),
                worksTitle = p.optString("works_title", ""),
                worksText = p.optString("works_text", ""),
                servicesEybrow = p.optString("services_eyebrow", ""),
                servicesTitle = p.optString("services_title", ""),
                servicesText = p.optString("services_text", ""),
                processEybrow = p.optString("process_eyebrow", ""),
                processTitle = p.optString("process_title", ""),
                processText = p.optString("process_text", ""),
                testimonialEybrow = p.optString("testimonial_eyebrow", ""),
                testimonialTitle = p.optString("testimonial_title", ""),
                ctaTitle = p.optString("cta_title", ""),
                ctaText = p.optString("cta_text", ""),
                ctaLabel = p.optString("cta_label", "Chat WhatsApp"),
                footerText = p.optString("footer_text", ""),
                marqueeItems = arrStrings(p.optJSONArray("marquee_items")),
                stats = benefitList(p.optJSONArray("stats")),
                benefits = benefitList(p.optJSONArray("benefits")),
                services = serviceList(p.optJSONArray("services")),
                process = processList(p.optJSONArray("process")),
                portfolio = portfolioList(p.optJSONArray("portfolio")),
                testimonials = testimonialList(p.optJSONArray("testimonials")),
            )
        } ?: SeedData.emptyDatabase("").profile

        return AppDatabase(
            meta = Meta(
                app = meta?.optString("app", "FYY MOTION Portal") ?: "FYY MOTION Portal",
                version = meta?.optInt("version", 1) ?: 1,
                createdAt = meta?.optString("created_at", "") ?: "",
                updatedAt = meta?.optString("updated_at", "") ?: "",
            ),
            settings = Settings(
                namaUsaha = settings?.optString("nama_usaha", "FYY MOTION") ?: "FYY MOTION",
                tagline = settings?.optString("tagline", "") ?: "",
                pemilik = settings?.optString("pemilik", "") ?: "",
                waAdmin = settings?.optString("wa_admin", "") ?: "",
                mataUang = settings?.optString("mata_uang", "IDR") ?: "IDR",
            ),
            accounts = accounts,
            orders = orders,
            transactions = transactions,
            profile = profile,
        )
    }

    private fun arrStrings(arr: JSONArray?): List<String> {
        return arr?.let { (0 until it.length()).map { i -> it.getString(i) } } ?: emptyList()
    }

    private fun benefitList(arr: JSONArray?): List<BenefitCard> {
        return arr?.let { (0 until it.length()).map { i ->
            val o = it.getJSONObject(i)
            BenefitCard(o.optString("value", o.optString("title", "")), o.optString("label", o.optString("description", "")))
        } } ?: emptyList()
    }

    private fun serviceList(arr: JSONArray?): List<ServiceCard> {
        return arr?.let { (0 until it.length()).map { i ->
            val o = it.getJSONObject(i)
            ServiceCard(o.optString("title", ""), o.optString("description", ""), arrStrings(o.optJSONArray("items")))
        } } ?: emptyList()
    }

    private fun processList(arr: JSONArray?): List<ProcessCard> {
        return arr?.let { (0 until it.length()).map { i ->
            val o = it.getJSONObject(i)
            ProcessCard(o.optString("title", ""), o.optString("description", ""))
        } } ?: emptyList()
    }

    private fun portfolioList(arr: JSONArray?): List<PortfolioCard> {
        return arr?.let { (0 until it.length()).map { i ->
            val o = it.getJSONObject(i)
            PortfolioCard(
                o.optString("title", ""),
                o.optString("category", ""),
                o.optString("description", ""),
                o.optString("link_url", ""),
            )
        } } ?: emptyList()
    }

    private fun testimonialList(arr: JSONArray?): List<TestimoniCard> {
        return arr?.let { (0 until it.length()).map { i ->
            val o = it.getJSONObject(i)
            TestimoniCard(o.optString("name", ""), o.optString("text", ""))
        } } ?: emptyList()
    }
}
