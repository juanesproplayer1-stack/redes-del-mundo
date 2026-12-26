#!/usr/bin/env bash
set -euo pipefail

SDK_HOME="${ANDROID_HOME:-/opt/android-sdk}"
BT="$SDK_HOME/build-tools/35.0.0"
PLATFORM="$SDK_HOME/platforms/android-35/android.jar"
ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
WORK="$ROOT_DIR/android"
BUILD="/tmp/rdm-apk-build"
OUT="$ROOT_DIR/redes-del-mundo.apk"

rm -rf "$BUILD"
mkdir -p "$BUILD/compiled" "$BUILD/gen" "$BUILD/classes" "$BUILD/assets"
cp "$ROOT_DIR/index.html" "$BUILD/assets/index.html"

"$BT/aapt2" compile --dir "$WORK/res" -o "$BUILD/compiled/res.zip"

"$BT/aapt2" link \
  -I "$PLATFORM" \
  --manifest "$WORK/AndroidManifest.xml" \
  -A "$BUILD/assets" \
  -o "$BUILD/unsigned.apk" \
  --java "$BUILD/gen" \
  "$BUILD/compiled/res.zip"

javac --release 11 -cp "$PLATFORM" -d "$BUILD/classes" \
  "$BUILD/gen/com/redesdelmundo/app/R.java" \
  "$WORK/src/com/redesdelmundo/app/MainActivity.java"

"$BT/d8" --lib "$PLATFORM" --min-api 24 --output "$BUILD" \
  $(find "$BUILD/classes" -name '*.class')

cd "$BUILD"
zip -0 -u unsigned.apk classes.dex
"$BT/zipalign" -f -p 4 unsigned.apk aligned.apk

KS="$HOME/.android/debug.keystore"
if [ ! -f "$KS" ]; then
  mkdir -p "$HOME/.android"
  keytool -genkeypair -v -keystore "$KS" -storepass android -alias androiddebugkey \
    -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Redes del Mundo,O=OpenSource,C=AR" >/dev/null 2>&1
fi

"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey --out "$OUT" aligned.apk

"$BT/apksigner" verify --verbose "$OUT" | head -n 10
ls -lh "$OUT"
