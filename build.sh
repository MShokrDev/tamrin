#!/usr/bin/env bash
# Manual APK build: aapt2 -> javac -> d8 -> zipalign -> apksigner
set -euo pipefail

export JAVA_HOME=/tmp/jdk-17.0.13+11
SDK=$HOME/android-sdk
BT=$SDK/build-tools/34.0.0
PLATFORM=$SDK/platforms/android-34/android.jar
PATH=$JAVA_HOME/bin:$PATH

PROJ=$HOME/gymapp
SRC=$PROJ/app/src/main
OUT=$PROJ/build
rm -rf "$OUT"; mkdir -p "$OUT"/{res,gen,classes,dex,obj}

echo "== aapt2 compile"
"$BT/aapt2" compile --dir "$SRC/res" -o "$OUT/res/resources.zip"

# The version is declared once, in the manifest; the build only reads it there.
APP_VERSION_NAME=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' "$SRC/AndroidManifest.xml")
APP_VERSION_CODE=$(sed -n 's/.*android:versionCode="\([^"]*\)".*/\1/p' "$SRC/AndroidManifest.xml")
echo "== version $APP_VERSION_NAME ($APP_VERSION_CODE)"
echo "== aapt2 link"
"$BT/aapt2" link \
  -o "$OUT/app-unsigned.apk" \
  -I "$PLATFORM" \
  --manifest "$SRC/AndroidManifest.xml" \
  --java "$OUT/gen" \
  --min-sdk-version 24 \
  --target-sdk-version 34 \
  --version-code "$APP_VERSION_CODE" --version-name "$APP_VERSION_NAME" \
  --auto-add-overlay \
  -A "$SRC/assets" \
  "$OUT/res/resources.zip"

echo "== javac"
find "$SRC/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
if ! "$JAVA_HOME/bin/javac" -nowarn -encoding UTF-8 -source 8 -target 8 \
  -bootclasspath "$PLATFORM" -classpath "$PLATFORM" \
  -d "$OUT/classes" @"$OUT/sources.txt" > "$OUT/javac.log" 2>&1; then
  grep -v 'bootstrap class path\|source value 8\|target value 8\|deprecat\|^Note:' "$OUT/javac.log" | head -40
  echo "JAVAC FAILED"; exit 1
fi

echo "== d8"
find "$OUT/classes" -name '*.class' > "$OUT/classlist.txt"
"$BT/d8" --lib "$PLATFORM" --min-api 24 --release \
  --output "$OUT/dex" @"$OUT/classlist.txt"

echo "== package"
cd "$OUT"
cp app-unsigned.apk app-with-dex.apk
cd "$OUT/dex" && zip -q -X "$OUT/app-with-dex.apk" classes.dex && cd "$OUT"

echo "== zipalign"
"$BT/zipalign" -f -p 4 "$OUT/app-with-dex.apk" "$OUT/app-aligned.apk"

echo "== sign"
KS=$PROJ/keystore.jks
if [ ! -f "$KS" ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -v -keystore "$KS" -storepass gymapp2026 -keypass gymapp2026 \
    -alias gym -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Gym App, OU=Dev, O=Gym, L=Cairo, S=Cairo, C=EG" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:gymapp2026 --key-pass pass:gymapp2026 \
  --min-sdk-version 24 --out "$OUT/gym.apk" "$OUT/app-aligned.apk"
"$BT/apksigner" verify --print-certs "$OUT/gym.apk" | head -3
ls -la "$OUT/gym.apk"
