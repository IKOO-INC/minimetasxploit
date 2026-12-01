package com.fyymotion.mobile.data

// Model data aplikasi FYYMOTION (mirror dari struktur data portal web).

data class Order(
    val id: String,
    val orderCode: String,
    val queueNo: Int,
    val clientName: String,
    val waNumber: String,
    val title: String,
    val animationType: String,
    val packageName: String,
    val duration: String,
    val resolution: String,
    val formatOutput: String,
    val priority: String,
    val enteredDate: String,
    val deadline: String,
    val price: Long,
    val dp: Long,
    val paymentStatus: String,   // belum | dp | lunas
    val paymentMethod: String,
    val status: String,          // masuk | antrian | proses | revisi | selesai | batal
    val progress: Int,
    val brief: String,
    val script: String,
    val reference: String,
    val revisionNote: String,
    val linkPreview: String,
    val linkResult: String,
    val driveAssetsUrl: String,
)

data class Transaction(
    val id: String,
    val date: String,
    val description: String,
    val type: String,   // pemasukan_order | pemasukan_lain | dp_order | beban_* | modal_masuk ...
    val debitAccount: String,
    val creditAccount: String,
    val amount: Long,
    val orderId: String,
    val method: String,
    val proof: String,
)

data class Account(
    val code: String,
    val name: String,
    val type: String,
    val normalBalance: String,  // Debit | Kredit
    val isCash: Boolean,
)

data class ServiceCard(
    val title: String,
    val description: String,
    val items: List<String>,
)

data class ProcessCard(
    val title: String,
    val description: String,
)

data class PortfolioCard(
    val title: String,
    val category: String,
    val description: String,
    val linkUrl: String,
)

data class BenefitCard(
    val title: String,
    val description: String,
)

data class TestimoniCard(
    val name: String,
    val text: String,
)

/** Konten profil publik, dapat diubah dari ruang admin web. */
data class ProfileContent(
    val navCtaLabel: String,
    val heroBadge: String,
    val heroTitlePrefix: String,
    val heroTitleAccent: String,
    val heroTitleSuffix: String,
    val heroSubtitle: String,
    val heroPrimaryLabel: String,
    val heroSecondaryLabel: String,
    val heroNote: String,
    val showreelLabel: String,
    val showreelTitle: String,
    val showreelText: String,
    val trustedLabel: String,
    val aboutEyebrow: String,
    val aboutTitle: String,
    val aboutText: String,
    val worksEybrow: String,
    val worksTitle: String,
    val worksText: String,
    val servicesEybrow: String,
    val servicesTitle: String,
    val servicesText: String,
    val processEybrow: String,
    val processTitle: String,
    val processText: String,
    val testimonialEybrow: String,
    val testimonialTitle: String,
    val ctaTitle: String,
    val ctaText: String,
    val ctaLabel: String,
    val footerText: String,
    val marqueeItems: List<String>,
    val stats: List<BenefitCard>,
    val benefits: List<BenefitCard>,
    val services: List<ServiceCard>,
    val process: List<ProcessCard>,
    val portfolio: List<PortfolioCard>,
    val testimonials: List<TestimoniCard>,
)

data class AppDatabase(
    val meta: Meta,
    val settings: Settings,
    val accounts: List<Account>,
    val orders: List<Order>,
    val transactions: List<Transaction>,
    val profile: ProfileContent,
)

data class Meta(
    val app: String,
    val version: Int,
    val createdAt: String,
    val updatedAt: String,
)

data class Settings(
    val namaUsaha: String,
    val tagline: String,
    val pemilik: String,
    val waAdmin: String,
    val mataUang: String,
)
