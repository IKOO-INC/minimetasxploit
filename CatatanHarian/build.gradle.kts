// Top-level build file.
// Catatan: build sandbox (tanpa akses ke dl.google.com / maven) menggunakan
// tools/build_apk.sh yang memakai kotlinc + aapt2 + d8 secara manual.
// File Gradle ini adalah konfigurasi standar agar proyek juga bisa dibuild
// dengan Gradle biasa jika akses ke Google Maven tersedia.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
}
