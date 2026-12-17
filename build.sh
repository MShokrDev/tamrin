#!/usr/bin/env bash
# Builds the APK without Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.
# Needs only a JDK 17 and an Android SDK with build-tools 34 and platform 34.
#
#   ANDROID_HOME=~/android-sdk ./build.sh
#
# The APK is signed with a throwaway debug key kept in your home folder, never in
# this repository. To sign with your own key, set TAMRIN_KEYSTORE, TAMRIN_KEY_ALIAS,
# TAMRIN_STORE_PASSWORD and TAMRIN_KEY_PASSWORD; see the README.
set -euo pipefail

PROJ=$(cd "$(dirname "$0")" && pwd)
SRC=$PROJ/app/src/main
OUT=$PROJ/build

SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}
BT=$SDK/build-tools/34.0.0
PLATFORM=$SDK/platforms/android-34/android.jar
if [ ! -x "$BT/aapt2" ] || [ ! -f "$PLATFORM" ]; then
  echo "Android SDK not found. Set ANDROID_HOME to an SDK with build-tools 34.0.0 and platform 34." >&2
  exit 1
fi

if [ -n "${JAVA_HOME:-}" ]; then JAVA=$JAVA_HOME/bin/java; JAVAC=$JAVA_HOME/bin/javac; KEYTOOL=$JAVA_HOME/bin/keytool
else JAVA=java; JAVAC=javac; KEYTOOL=keytool; fi

rm -rf "$OUT"; mkdir -p "$OUT"/res "$OUT"/gen "$OUT"/classes "$OUT"/dex

echo "== aapt2 compile"
"$BT/aapt2" compile --dir "$SRC/res" -o "$OUT/res/resources.zip"

# Gradle reads the package from build.gradle's namespace, aapt2 wants it in the
# manifest. The committed manifest stays Gradle-clean and the build injects it here.
MANIFEST="$OUT/AndroidManifest.xml"
sed 's|<manifest |<manifest package="com.mahamad.gym" |' "$SRC/AndroidManifest.xml" > "$MANIFEST"

echo "== aapt2 link"
# aapt2 wants the package in the manifest; the Gradle plugin wants it in build.gradle and
# rejects it here, so the manual build adds it to a copy.
sed 's|<manifest |<manifest package="com.mahamad.gym" |' \
  "$SRC/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"
"$BT/aapt2" link \
  -o "$OUT/app-unsigned.apk" \
  -I "$PLATFORM" \
  --manifest "$OUT/AndroidManifest.xml" \
  --java "$OUT/gen" \
  --min-sdk-version 24 --target-sdk-version 34 \
  --auto-add-overlay \
  -A "$SRC/assets" \
  "$OUT/res/resources.zip"

echo "== javac"
find "$SRC/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVAC" -nowarn -encoding UTF-8 -source 8 -target 8 \
  -bootclasspath "$PLATFORM" -classpath "$PLATFORM" \
  -d "$OUT/classes" @"$OUT/sources.txt" 2>&1 | grep -v 'bootstrap class path\|source value 8\|target value 8\|deprecat\|^Note:' || true
if [ ! -d "$OUT/classes/com" ]; then echo "JAVAC FAILED" >&2; exit 1; fi

echo "== d8"
find "$OUT/classes" -name '*.class' > "$OUT/classlist.txt"
"$BT/d8" --lib "$PLATFORM" --min-api 24 --release --output "$OUT/dex" @"$OUT/classlist.txt"

echo "== package"
cp "$OUT/app-unsigned.apk" "$OUT/app-with-dex.apk"
( cd "$OUT/dex" && zip -q -X "$OUT/app-with-dex.apk" classes.dex )

echo "== zipalign"
"$BT/zipalign" -f -p 4 "$OUT/app-with-dex.apk" "$OUT/app-aligned.apk"

echo "== sign"
if [ -n "${TAMRIN_KEYSTORE:-}" ]; then
  KS=$TAMRIN_KEYSTORE
  ALIAS=${TAMRIN_KEY_ALIAS:-release}
  STORE_PASS=${TAMRIN_STORE_PASSWORD:?set TAMRIN_STORE_PASSWORD}
  KEY_PASS=${TAMRIN_KEY_PASSWORD:-$STORE_PASS}
else
  KS=${TAMRIN_DEBUG_KEYSTORE:-$HOME/.tamrin-debug.jks}
  ALIAS=debug
  if [ -f "$KS" ]; then
    STORE_PASS=$(cat "$KS.pass")
  else
    STORE_PASS=$(head -c 24 /dev/urandom | base64 | tr -d '\n/=+' | cut -c1-20)
    "$KEYTOOL" -genkeypair -keystore "$KS" -storepass "$STORE_PASS" -keypass "$STORE_PASS" \
      -alias debug -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=Tamrin Debug, O=Tamrin, C=EG" >/dev/null 2>&1
    printf '%s' "$STORE_PASS" > "$KS.pass"; chmod 600 "$KS" "$KS.pass"
  fi
  KEY_PASS=$STORE_PASS
fi
"$BT/apksigner" sign --ks "$KS" --ks-key-alias "$ALIAS" \
  --ks-pass "pass:$STORE_PASS" --key-pass "pass:$KEY_PASS" \
  --min-sdk-version 24 --out "$OUT/tamrin.apk" "$OUT/app-aligned.apk"
"$BT/apksigner" verify --print-certs "$OUT/tamrin.apk" | head -2
ls -la "$OUT/tamrin.apk"
