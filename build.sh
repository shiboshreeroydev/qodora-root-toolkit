#!/usr/bin/env bash
# Qodora Root Toolkit - reproducible APK build WITHOUT Gradle/AndroidX.
# Requirements: JDK 17 + Android SDK with build-tools 34.0.0 + platform android-34.
# Defaults point at ~/workspace/tools (see README for download links).
# Override with: JAVA_HOME=/path/to/jdk ANDROID_SDK=/path/to/sdk ./build.sh
set -euo pipefail
cd "$(dirname "$0")"

JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/jdk}"
ANDROID_SDK="${ANDROID_SDK:-$HOME/workspace/tools/android-sdk}"
BT="$ANDROID_SDK/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_SDK/platforms/android-34/android.jar"
OUT_DIR="${OUT_DIR:-$HOME/workspace/your_files/qodora-root-toolkit}"
APK_NAME="QodoraRootToolkit-1.1.1.apk"

export JAVA_HOME
export PATH="$JAVA_HOME/bin:$BT:$PATH"

for f in "$JAVA_HOME/bin/javac" "$JAVA_HOME/bin/keytool" "$BT/aapt2" "$BT/d8" \
         "$BT/zipalign" "$BT/apksigner" "$ANDROID_JAR"; do
  [ -e "$f" ] || { echo "MISSING: $f"; echo "See README.md (Toolchain setup)."; exit 1; }
done

rm -rf build
mkdir -p build/classes build/dex "$OUT_DIR"

echo "== aapt2 compile resources =="
"$BT/aapt2" compile --dir res -o build/compiled.zip

echo "== aapt2 link =="
"$BT/aapt2" link -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 3 --version-name 1.1.1 \
  -o build/unsigned.apk build/compiled.zip

echo "== javac =="
find src -name '*.java' > build/sources.txt
# NOTE: no -bootclasspath (android.jar stubs break LambdaMetafactory);
# -source/-target 8 + d8 desugaring handles lambdas for minSdk 26.
"$JAVA_HOME/bin/javac" -source 8 -target 8 -encoding UTF-8 \
  -classpath "$ANDROID_JAR" \
  -d build/classes @build/sources.txt

echo "== d8 (dex) =="
# shellcheck disable=SC2046
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output build/dex \
  $(find build/classes -name '*.class')
[ -f build/dex/classes.dex ] || { echo "d8 produced no classes.dex"; exit 1; }

echo "== package dex into APK =="
cp build/unsigned.apk build/with-dex.apk
(cd build/dex && zip -q ../with-dex.apk classes.dex)

echo "== zipalign =="
"$BT/zipalign" -f 4 build/with-dex.apk build/aligned.apk

echo "== sign (debug keystore, generated if absent) =="
# Persist the keystore OUTSIDE build/ (build/ is wiped each run) so every
# release keeps the SAME signer and upgrades install over the previous version.
KS="${KEYSTORE:-$HOME/workspace/tools/qodora-root-toolkit-debug.keystore}"
mkdir -p "$(dirname "$KS")"
if [ ! -f "$KS" ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore "$KS" -storepass android \
    -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 \
    -validity 10000 -dname "CN=Android Debug,O=Qodora,C=BD"
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey --v1-signing-enabled true --v2-signing-enabled true \
  --out "$OUT_DIR/$APK_NAME" build/aligned.apk

echo "== verify =="
"$BT/apksigner" verify --verbose "$OUT_DIR/$APK_NAME"
"$BT/aapt2" dump badging "$OUT_DIR/$APK_NAME" | awk 'NR<=8'
ls -lh "$OUT_DIR/$APK_NAME"
sha256sum "$OUT_DIR/$APK_NAME"
echo "DONE: $OUT_DIR/$APK_NAME"
