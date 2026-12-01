# AlfiyahKu

Aplikasi jadwal menghafal dengan notifikasi peringatan untuk Android 11 (API 30)+.
Tanpa login — masuk langsung ke dasbor setelah splash. Semua data lokal di perangkat.

- Package: `com.fyy.alfiyah`
- minSdk 30 / targetSdk & compileSdk 34
- Kotlin, UI XML + View framework (gaya minimal Apple HIG), tema terang/gelap/otomatis
- Ikon launcher adaptive: bulan sabit + bintang (Islamic), hijau

## Fitur
- Splash → dasbor langsung (tanpa login)
- Dasbor: jadwal menghafal kelompok per tanggal, hari ini ditandai,
  menampilkan waktu, slot, dan materi (bait / murajaah / simulasi / setoran)
- Notifikasi peringatan per waktu slot (AlarmManager harian, channel notifikasi)
- Toggle peringatan per jadwal
- Izin POST_NOTIFICATIONS diminta di runtime (Android 13+) dengan penjelasan;
  jadwal tetap bisa dilihat jika izin ditolak
- Layar "Agar Tidak Dimatikan Sistem": permintaan pengecualian optimasi baterai
  dan pengaturan Auto-start (dengan fallback ke pengaturan detail aplikasi) —
  penting untuk HiOS/XOS yang agresif mematikan latar belakang
- Alarm mendaftar ulang otomatis setelah perangkat menyala (BOOT_COMPLETED)

## Data jadwal
Jadwal awal disematkan dari rencana tracker hafalan "500 bait" (29 Nov–12 Des 2026):
20 bait baru/hari (5 bait per slot utama), murajaah 1–310 dalam 10 bagian,
simulasi 9–11 Des, setoran 12 Des pukul 20.00. Data dapat disesuaikan di
`SeedData.kt` lalu rebuild.

## Struktur
```
app/src/main/java/com/fyy/alfiyah/
├── SplashActivity.kt        # Splash → dasbor
├── DashboardActivity.kt     # Dasbor jadwal + izin notifikasi
├── SettingsActivity.kt      # Tema, notifikasi, baterai/Auto-start, tentang
├── ReminderReceiver.kt      # Menampilkan notifikasi peringatan
├── data/                    # JadwalItem, JadwalDatabase (SQLite), JadwalRepository, SeedData
├── ui/                      # ScheduleAdapter
└── util/                    # Prefs, ThemeHelper, ReminderScheduler
```

## Build dengan Gradle (env biasa, ada akses Google Maven)
```bash
./gradlew :app:assembleRelease
```

## Build tanpa Gradle (script manual aapt2+kotlinc+d8)
```bash
export JAVA_HOME=/path/to/jdk17
export KOTLIN_HOME=/path/to/kotlinc
export ANDROID_HOME=/path/to/android-sdk
bash tools/build_apk.sh
```

Hasil: `AlfiyahKu-v1.0.apk` (release, tertanda tangan v1+v2+v3).

## Tanda tangan
Keystore: `alfiyah-ku.jks` (alias `alfiyah`, RSA 2048, validitas 25 tahun).
Password default: `alfiyah2026` — simpan dengan aman agar bisa update aplikasi
nanti.

## Catatan
Tanpa AndroidX (hanya API framework) karena konfigurasi build sandbox tidak
punya akses ke Google Maven. Semua fitur tetap berfungsi penuh.
