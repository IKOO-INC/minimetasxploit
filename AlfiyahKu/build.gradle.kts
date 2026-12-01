// Top-level build file.
// Build sandbox (tanpa akses dl.google.com / maven) memakai tools/build_apk.sh
// (aapt2 + kotlinc + d8 + apksigner secara manual). Konfigurasi Gradle ini
// standar agar proyek juga bisa dibuild dengan Gradle biasa jika akses
// Google Maven tersedia.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
}
