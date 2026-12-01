# Catatan Harian

Aplikasi pencatatan sehari-hari untuk Android 11 (API 30)+. Semua data disimpan
lokal di perangkat (SQLite), tanpa internet dan tanpa izin akses luar.

- Package: `com.fyy.catatan`
- minSdk 30 / targetSdk & compileSdk 34
- Kotlin, UI XML + View kelas framework (Material theme framework)
- Dukungan tema: otomatis (ikut sistem), terang, gelap
- Ikon launcher adaptive (vector)

## Fitur
- Daftar catatan dengan pencarian (judul & isi)
- Tambah / ubah / hapus catatan
- Konfirmasi hapus & konfirmasi keluar saat ada perubahan belum disimpan
- Tema terang/gelap/otomatis di Pengaturan
- Konteks kosong (belum ada catatan) ditangani dengan pesan ramah
- Penyimpanan SQLite lokal (`catatan.db`), data tidak hilang saat aplikasi dibuka ulang

## Struktur
```
app/src/main/java/com/fyy/catatan/
├── MainActivity.kt        # Layar utama: daftar, pencarian, tambah, hapus
├── EditorActivity.kt      # Layar editor: judul + isi, simpan/hapus
├── SettingsActivity.kt    # Pengaturan: tema, info versi
├── data/                  # Note, NotesDatabase (SQLite), NotesRepository
├── ui/                    # NotesAdapter
└── util/                  # Prefs, ThemeHelper
```

## Build dengan Gradle (env biasa, ada akses Google Maven)
```bash
./gradlew :app:assembleRelease
```

## Build tanpa Gradle (script manual aapt2+kotlinc+d8)
Lingkungan yang dibutuhkan: JDK 17, kotlin-compiler, Android SDK
(build-tools 34.0.0 + platform android-34).

```bash
export JAVA_HOME=/path/to/jdk17
export KOTLIN_HOME=/path/to/kotlinc
export ANDROID_HOME=/path/to/android-sdk
bash tools/build_apk.sh
```

Hasil: `CatatanHarian-v1.0.apk` (release, tertanda tangan v1+v2+v3).

## Tanda tangan
Keystore: `catatan-harian.jks` (alias `catatan`, RSA 2048, validitas 25 tahun).
Password default: `fyycatatan2026` — simpan dengan aman agar bisa update aplikasi
nanti.

## Catatan
Aplikasi ini dibangun tanpa AndroidX (hanya API framework Android) karena
konfigurasi build sandbox tidak memiliki akses ke Google Maven. Semua
fitur tetap berfungsi penuh; tema menggunakan `Theme.Material` framework.
