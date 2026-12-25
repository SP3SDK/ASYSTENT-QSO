#!/bin/bash
set -eu
export JAVA_HOME=${JAVA_HOME:-/tmp/jdk}
export PATH="$JAVA_HOME/bin:$PATH"
SDK=${ANDROID_HOME:-/tmp/sdk}
BT="$SDK/build-tools/34.0.0"
LIB="$SDK/platforms/android-35/android.jar"
mkdir -p build/classes build/dex
javac --release 11 -cp "$LIB" -d build/classes $(find src -name '*.java')
java -cp "${R8_JAR:-/tmp/check11/r8.jar}" com.android.tools.r8.D8 --min-api 26 --lib "$LIB" --output build/dex $(find build/classes -name '*.class')
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -I "$LIB" -o build/unsigned.apk --manifest AndroidManifest.xml -A assets build/res.zip
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "file:$PASSFILE" --out build/Asystent-QSO-1.2.1.apk build/aligned.apk
"$BT/apksigner" verify --verbose --print-certs build/Asystent-QSO-1.2.1.apk
