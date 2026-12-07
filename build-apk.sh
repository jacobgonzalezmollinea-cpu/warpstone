#!/usr/bin/env bash
# Compila el APK de Bloques (sin Gradle: aapt2 + javac + d8 + apksigner).
set -euo pipefail

export JAVA_HOME="${JAVA_HOME:-$HOME/toolchain/jdk17}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-$HOME/android-sdk}"
BT="$SDK/build-tools/34.0.0"
PLAT="$SDK/platforms/android-34/android.jar"

cd "$(dirname "$0")"

echo "==> 0/6 Preparando la plantilla de exportación (lanzador .exe + APK base)"
bash tools/build-lanzador.sh
bash tools/build-plantilla.sh
node tools/preparar-firma.mjs

echo "==> 1/6 Empaquetando el editor web"
node web-src/build.mjs

echo "==> 2/6 Compilando recursos"
rm -rf build out
mkdir -p build/compiled build/classes build/dex out
"$BT/aapt2" compile --dir android/res -o build/compiled/res.zip

echo "==> 3/6 Enlazando recursos y assets"
"$BT/aapt2" link \
  -o build/base.apk \
  -I "$PLAT" \
  --manifest android/AndroidManifest.xml \
  -A android/assets \
  --min-sdk-version 21 \
  --target-sdk-version 34 \
  --version-code 7 \
  --version-name "1.6" \
  build/compiled/res.zip

echo "==> 4/6 Compilando Java"
find android/java -name '*.java' > build/fuentes.txt
javac -nowarn -source 8 -target 8 -bootclasspath "$PLAT" -classpath "$PLAT" \
  -d build/classes @build/fuentes.txt 2>&1 | grep -v "bootstrap class path" || true

echo "==> 5/6 Generando classes.dex"
"$BT/d8" --release --min-api 21 --lib "$PLAT" --output build/dex \
  $(find build/classes -name '*.class')
cp build/base.apk build/condex.apk
python3 - <<'PY'
import zipfile, shutil
shutil.copyfile('build/condex.apk', 'build/unaligned.apk')
with zipfile.ZipFile('build/unaligned.apk', 'a', zipfile.ZIP_DEFLATED) as z:
    z.write('build/dex/classes.dex', 'classes.dex')
PY

echo "==> 6/6 Alineando y firmando"
"$BT/zipalign" -f 4 build/unaligned.apk build/alineado.apk

# La clave vive fuera de build/ (que se borra en cada compilación) para que
# todas las versiones de la app se firmen igual y se puedan actualizar encima.
KEYSTORE="firma/bloques.keystore"
mkdir -p firma
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -v -keystore "$KEYSTORE" -storepass android \
    -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
    -validity 10950 -dname "CN=Bloques,O=Bloques,C=MX" >/dev/null 2>&1
fi

"$BT/apksigner" sign \
  --ks "$KEYSTORE" --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey \
  --min-sdk-version 21 \
  --out out/warpstone.apk build/alineado.apk

"$BT/apksigner" verify --print-certs out/warpstone.apk | head -5
echo
ls -lh out/warpstone.apk
"$BT/aapt2" dump badging out/warpstone.apk | grep -E "^(package|application-label|sdkVersion|targetSdkVersion|native-code)" || true
