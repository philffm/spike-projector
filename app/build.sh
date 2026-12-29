#!/bin/bash
# Builds app/spike.apk and tool/kst.jar with the Android SDK only (no Gradle).
# Signing: ~/.gradle/spike-signing.properties (storeFile, keyAlias, password). Without it, a local debug key is used.
set -euo pipefail; cd "$(dirname "$0")"
SDK=${ANDROID_HOME:-$HOME/Library/Android/sdk}; BT=$(ls -d "$SDK"/build-tools/3[5-9]* | tail -1); AJ=$SDK/platforms/android-34/android.jar; O=$(mktemp -d); trap 'rm -rf "$O"' EXIT
mkdir -p "$O/gen" "$O/cls" "$O/kst" "$O/dex"
"$BT/aapt2" compile --dir res -o "$O/res.zip"; "$BT/aapt2" link -I "$AJ" -A assets --manifest AndroidManifest.xml --java "$O/gen" -o "$O/a.apk" "$O/res.zip"
javac --release 17 -Xlint:-options -cp "$AJ" -d "$O/kst" ../tool/*.java; "$BT/d8" --min-api 30 --lib "$AJ" --output ../tool/kst.jar "$O"/kst/*.class
javac --release 17 -Xlint:-options -cp "$AJ" -d "$O/cls" $(find src "$O/gen" -name '*.java') ../tool/*.java
"$BT/d8" --min-api 30 --lib "$AJ" --output "$O/dex" $(find "$O/cls" -name '*.class'); (cd "$O/dex" && zip -q ../a.apk classes.dex)
"$BT/zipalign" -f 4 "$O/a.apk" "$O/b.apk"
P=$HOME/.gradle/spike-signing.properties; get() { sed -n "s/^$1=//p" "$P"; }
if [ -f "$P" ]; then KS=$(get storeFile); AL=$(get keyAlias); export KP="$(get password)"; else KS=debug.jks; AL=k; export KP=debugdebug; [ -f $KS ] || keytool -genkeypair -keystore $KS -storepass $KP -alias $AL -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Debug >/dev/null 2>&1; echo "signed with a debug key"; fi
"$BT/apksigner" sign --ks "$KS" --ks-key-alias "$AL" --ks-pass env:KP --out spike.apk "$O/b.apk"; rm -f spike.apk.idsig; "$BT/apksigner" verify spike.apk; ls -la spike.apk
