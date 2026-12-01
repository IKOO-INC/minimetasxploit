#!/usr/bin/env bash
#
# Build APK tanpa Gradle (manual pipeline):
#   aapt2 (resource) -> javac (R.java) -> kotlinc (Kotlin) -> d8 (dex)
#   -> zip -> zipalign -> apksigner (v1+v2+v3)
#
# Variabel lingkungan yang bisa diatur:
#   JAVA_HOME    JDK 17
#   KOTLIN_HOME  direktori kotlin-compiler (berisi bin/kotlinc)
#   ANDROID_HOME Android SDK (memuat build-tools/34.0.0 + platforms/android-34)
#   MIN_SDK      minSdkVersion (default: 24 — Android 7 Nougat ke atas)
#   KS_FILE      keystore (default: fyymotion.jks di root proyek)
#   KS_ALIAS     alias key (default: fyymotion)
#   KS_PASS      password keystore (default: fyymotion2026)
#   KEY_PASS     password kunci (default: sama dengan KS_PASS)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/app/src/main"
RES="$SRC/res"
MANIFEST="$SRC/AndroidManifest.xml"
OUT="$ROOT/build"
APK="$ROOT/FYYMotion-v1.0.apk"
MIN_SDK="${MIN_SDK:-24}"

: "${JAVA_HOME:?Harus atur JAVA_HOME (JDK 17)}"
: "${KOTLIN_HOME:?Harus atur KOTLIN_HOME (direktori kotlin-compiler)}"
: "${ANDROID_HOME:?Harus atur ANDROID_HOME (Android SDK)}"

AAPT2="$ANDROID_HOME/build-tools/34.0.0/aapt2"
D8="$ANDROID_HOME/build-tools/34.0.0/d8"
ZIPALIGN="$ANDROID_HOME/build-tools/34.0.0/zipalign"
APKSIGNER="$ANDROID_HOME/build-tools/34.0.0/apksigner"
ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"
# Runtime Kotlin (kotlin-stdlib) wajib ikut di-dex, tanpanya aplikasi
# force close (NoClassDefFoundError: kotlin/jvm/internal/*) saat dibuka.
KOTLIN_STDLIB="$KOTLIN_HOME/lib/kotlin-stdlib.jar"

KS_FILE="${KS_FILE:-$ROOT/fyymotion.jks}"
KS_ALIAS="${KS_ALIAS:-fyymotion}"
KS_PASS="${KS_PASS:-fyymotion2026}"
KEY_PASS="${KEY_PASS:-$KS_PASS}"

export PATH="$JAVA_HOME/bin:$PATH"

echo ">> Hapus output lama"
rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/app_classes" "$OUT/gen" "$OUT/dex"

echo ">> Kompilasi resource (aapt2 compile)"
"$AAPT2" compile --dir "$RES" -o "$OUT/res.zip"

echo ">> Link resource + manifest -> base.apk (aapt2 link)"
"$AAPT2" link \
    -o "$OUT/base.apk" \
    --manifest "$MANIFEST" \
    --java "$OUT/gen" \
    --auto-add-overlay \
    --min-sdk-version "$MIN_SDK" \
    --target-sdk-version 34 \
    --version-code 1 \
    --version-name 1.0 \
    -I "$ANDROID_JAR" \
    -R "$OUT/res.zip"

echo ">> Kompilasi R.java (javac)"
find "$OUT/gen" -name '*.java' > "$OUT/r-sources.txt"
javac -d "$OUT/classes" @"$OUT/r-sources.txt"

echo ">> Kompilasi Kotlin (kotlinc)"
find "$SRC/java" -name '*.kt' > "$OUT/kt-sources.txt"
"$KOTLIN_HOME/bin/kotlinc" \
    -cp "$ANDROID_JAR:$OUT/classes" \
    -d "$OUT/app_classes" \
    @"$OUT/kt-sources.txt"

echo ">> Dexing (d8)"
# d8 menolak direktori yang mengandung file non-class (misal META-INF),
# jadi diberikan file .class secara eksplisit. Kotlin stdlib (runtime Kotlin)
# ikut di-dex agar aplikasi tidak force close saat dibuka.
mapfile -t DEX_INPUTS < <(find "$OUT/classes" "$OUT/app_classes" -name '*.class')
DEX_INPUTS+=("$KOTLIN_STDLIB")
"$D8" --release --min-api "$MIN_SDK" --lib "$ANDROID_JAR" \
    --output "$OUT/dex" \
    "${DEX_INPUTS[@]}"

echo ">> Masukkan classes.dex ke APK"
(cd "$OUT" && zip -q -j base.apk dex/classes.dex)

echo ">> zipalign"
"$ZIPALIGN" -p -f 4 "$OUT/base.apk" "$OUT/aligned.apk"

if [ ! -f "$KS_FILE" ]; then
    echo ">> Kunci keystore belum ada, buat baru (RSA 2048, 25 tahun)"
    keytool -genkeypair -v \
        -alias "$KS_ALIAS" \
        -keyalg RSA -keysize 2048 \
        -validity 9460 \
        -keystore "$KS_FILE" \
        -storepass "$KS_PASS" -keypass "$KEY_PASS" \
        -dname "CN=FYYMOTION Mobile, OU=App, O=Fyy, L=Jakarta, ST=Jakarta, C=ID"
fi

echo ">> Tanda tangan APK (signature v1+v2+v3)"
"$APKSIGNER" sign \
    --ks "$KS_FILE" \
    --ks-key-alias "$KS_ALIAS" \
    --ks-pass "pass:$KS_PASS" \
    --key-pass "pass:$KEY_PASS" \
    --out "$APK" \
    "$OUT/aligned.apk"

echo ">> Verifikasi signature"
"$APKSIGNER" verify --verbose --print-certs "$APK" | tail -6

echo ">> Verifikasi badging"
"$AAPT2" dump badging "$APK" | grep -E "package:|sdkVersion:|targetSdkVersion:|launchable-activity:|application-label:"

echo ""
echo "SUDAH SELESAI: $APK"
