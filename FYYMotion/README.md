# FYYMOTION — Versi Mobile

Versi mobile (native, Kotlin) dari **FYYMOTION**, portal order & keuangan jasa
animasi motion graphic. Aplikasi ini **bukan aplikasi embed URL** — semua
tampilan, data, dan navigasi dibangun native dengan Kotlin, data tersimpan
lokal di perangkat.

## Informasi Aplikasi

| Proyek | Nilai |
| --- | --- |
| Package | `com.fyymotion.mobile` |
| Versi | 1.0 (versionCode 1) |
| minSdk | **24** (Android 7 Nougat ke atas) |
| targetSdk / compileSdk | 34 |
| Format | APK universal (armeabi-v7a / arm64-v8a / x86 / x86_64) |
| Bahasa UI | Bahasa Indonesia |
| Tema | Terang / Gelap / Otomatis (ikut sistem) |
| Orientasi | Portrait |
| Izin aplikasi | Tidak ada izin tambahan (tidak butuh akses jaringan/internet) |

## Fitur

### Profil publik (tab Profil — tanpa login)
- Hero dengan judul, subtitle, badge, CTA konsultasi/WhatsApp
- Marquee layanan motion graphic
- Showreel, keunggulan, layanan lengkap, proses kerja
- Portofolio pilihan dan testimoni client
- CTA Chat WhatsApp dan footer kontak

### Ruang admin (login `admin` / `fyymotion123`)
- **Dasbor**: pemasukan, pengeluaran, laba bersih, saldo kas,
  grafik batang pemasukan vs pengeluaran 6 bulan terakhir, ringkasan order aktif
- **Order**: daftar order dengan filter status (Order Masuk, Dalam Antrian,
  Sedang Diproses, Minta Revisi, Selesai) dan pencarian kode/client/WA
- **Detail order**: semua data client, teknis (paket, durasi, resolusi, format),
  pembayaran (harga/DP/status/metode), brief, script, referensi, catatan
  revisi, link preview/hasil/Drive, chat WhatsApp, dan **ubah status order**
- **Antrian kerja**: urutan order berdasarkan nomor antrian (#1, #2, ...)
- **Transaksi**: daftar transaksi keuangan dengan filter pemasukan/pengeluaran
- **Keuangan**: Jurnal Umum dan Neraca Saldo per akun
- **Settings**: tema (terang/gelap/otomatis), logout, info versi

## Kontrol kompatibel
- **Android 7 (Nougat, API 24) ke atas**, termasuk **Android 10 ke atas**
- **BlueStacks emulator** — APK universal tanpa batasan ABI

## Build

Manual pipeline (tanpa Gradle), lihat `tools/build_apk.sh`:

```bash
JAVA_HOME=/tmp/androidbuild/jdk \
KOTLIN_HOME=/tmp/androidbuild/kotlinc1924 \
ANDROID_HOME=/tmp/androidbuild/sdk \
bash tools/build_apk.sh
```

Produk: `FYYMotion-v1.0.apk`.

Catatan: konfigurasi Gradle standar juga disertakan (`settings.gradle.kts`,
`app/build.gradle.kts`) untuk build dengan Gradle jika akses Google Maven
tersedia. Menonaktifkan R8 (minify) agar tidak ada crash karena shrinking.

## Struktur

```
app/src/main/
├── AndroidManifest.xml
├── java/com/fyymotion/mobile/
│   ├── MainActivity.kt        # host + bottom nav + gating login
│   ├── data/                  # model, seed data, persistence JSON, repository
│   ├── ui/                    # fragment + activity (profil, dasbor, order,
│   │                          #   transaksi, antrian, keuangan, login, settings)
│   └── util/                  # format uang/tanggal + helper tema
└── res/                      # layout, drawable vektor, adaptive launcher icon
```

## Data

Data contoh (order, transaksi, akun, konten profil) mirror dari
`database.json` portal web FYYMOTION dan tersimpan lokal di storage internal
aplikasi (`fyymotion_db.json`). Data tetap dapat dikelola dari ruang admin web.

## Keystore

- File: `fyymotion.jks`
- Alias: `fyymotion`
- Password keystore: `fyymotion2026`
- Password kunci: `fyymotion2026`

> Simpan keystore dan password dengan aman. Jika kehilangan, APK yang
> sudah diterbitkan tidak bisa diperbarui dengan signature yang sama.
