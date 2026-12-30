#!/usr/bin/env bash
# 屏幕水印 · 一键打包脚本（不依赖 Gradle）
# 用法：
#   ANDROID_SDK_ROOT=~/android-sdk ./build.sh
# 需要的 SDK 组件：build-tools（含 aapt2/d8/zipalign/apksigner）+ platform android-34 的 android.jar
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
APP="$ROOT/app/src/main"
OUT="$ROOT/out"
VERSION_NAME="1.3.5"
VERSION_CODE="10"

: "${ANDROID_SDK_ROOT:=${ANDROID_HOME:-$HOME/android-sdk}}"
: "${BUILD_TOOLS:=$ANDROID_SDK_ROOT/build-tools/34.0.0}"
: "${ANDROID_JAR:=$ANDROID_SDK_ROOT/platforms/android-34/android.jar}"

AAPT2="$BUILD_TOOLS/aapt2"
D8="$BUILD_TOOLS/d8"
ZIPALIGN="$BUILD_TOOLS/zipalign"
APKSIGNER="$BUILD_TOOLS/apksigner"

command -v javac >/dev/null || { echo "缺少 javac，请先安装 JDK 11+ 或设置 JAVA_HOME"; exit 1; }

for tool in "$AAPT2" "$D8" "$ZIPALIGN" "$APKSIGNER" "$ANDROID_JAR"; do
  [ -e "$tool" ] || { echo "缺少：$tool（请设置 ANDROID_SDK_ROOT / BUILD_TOOLS / ANDROID_JAR）"; exit 1; }
done

echo "==> 清理"
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "==> 编译资源"
"$AAPT2" compile --dir "$APP/res" -o "$OUT/res.zip"

echo "==> 链接资源与清单"
"$AAPT2" link \
  -o "$OUT/base.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$APP/AndroidManifest.xml" \
  -R "$OUT/res.zip" \
  --java "$OUT/gen" \
  --min-sdk-version 26 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  --auto-add-overlay

echo "==> 编译 Java"
find "$APP/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 --release 11 -nowarn \
  -classpath "$ANDROID_JAR" \
  -d "$OUT/classes" \
  @"$OUT/sources.txt"

echo "==> dex"
find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$D8" --release --min-api 26 --lib "$ANDROID_JAR" \
  --output "$OUT/dex" @"$OUT/classes.txt"

echo "==> 组装"
cp "$OUT/base.apk" "$OUT/unsigned.apk"
( cd "$OUT/dex" && zip -q -X "$OUT/unsigned.apk" classes.dex )

"$ZIPALIGN" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

echo "==> 签名"
KEYSTORE="$ROOT/keystore/screen-watermark.jks"
if [ ! -f "$KEYSTORE" ]; then
  mkdir -p "$ROOT/keystore"
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" -storepass screenwm -keypass screenwm \
    -alias screen-watermark -keyalg RSA -keysize 2048 -validity 10950 \
    -dname "CN=Screen Watermark, O=Screen Watermark, C=CN" >/dev/null
  echo "    已新建签名证书：keystore/screen-watermark.jks（口令 screenwm）"
fi

FINAL="$ROOT/屏幕水印-$VERSION_NAME.apk"
"$APKSIGNER" sign \
  --ks "$KEYSTORE" --ks-key-alias screen-watermark \
  --ks-pass pass:screenwm --key-pass pass:screenwm \
  --out "$FINAL" "$OUT/aligned.apk"

"$APKSIGNER" verify --print-certs "$FINAL" | head -5
echo "==> 完成：$FINAL"
ls -lh "$FINAL"
