#!/bin/bash
# Builds the app and tool/kst.jar with the Android SDK only (no Gradle).
#   ./build.sh        app/spike.apk       the free version for GitHub, with a donate page
#   ./build.sh play   app/spike-play.apk and app/spike-play.aab  the Google Play version: TV only, with a rating and without any donate link
# Signing: ~/.gradle/spike-signing.properties (storeFile, keyAlias, password). Without it, a local debug key is used.
set -euo pipefail; cd "$(dirname "$0")"; V=${1:-github}; [ -d "$V/src" ] || { echo "unknown version: $V" >&2; exit 1; }
SDK=${ANDROID_HOME:-$HOME/Library/Android/sdk}; BT=$(ls -d "$SDK"/build-tools/3[5-9]* | tail -1); AJ=$SDK/platforms/android-34/android.jar; O=$(mktemp -d); trap 'rm -rf "$O"' EXIT
mkdir -p "$O/gen" "$O/cls" "$O/kst" "$O/dex"; cp AndroidManifest.xml "$O/AndroidManifest.xml"; OUT=spike.apk; CP=$AJ; LIBS=(); RES=()
if [ "$V" = play ]; then OUT=spike-play.apk; mkdir -p libs
  # Google's rating dialog, from Google's own Maven repository, pinned by checksum
  while read -r sum path; do f=libs/$(basename "$path"); [ -f "$f" ] || curl -fsSL -o "$f" "https://dl.google.com/dl/android/maven2/com/google/android/$path"
    echo "$sum  $f" | shasum -a 256 -c - > /dev/null; n=$(basename "$f" .aar); mkdir -p "$O/aar/$n"; unzip -qo "$f" -d "$O/aar/$n"; LIBS+=("$O/aar/$n/classes.jar"); CP=$CP:$O/aar/$n/classes.jar
  done <<'L'
1602026678231dba0f7482d1244e45ff83d9ff22fc8b6d6be8961228ac7a32dd play/review/2.0.2/review-2.0.2.aar
36400824014fc61d9379b13dd1ab13f6514847fb04347c0fdfe618bace78f3ed play/core-common/2.0.4/core-common-2.0.4.aar
7f2aaa8f502068eaf54356ca92aec04271d6e7c416c52c45c0d23440fcbd1654 gms/play-services-tasks/18.2.0/play-services-tasks-18.2.0.aar
ce5c936fd66814b3602f5c6a5e929911ff973d4b05f6de9996da596bef97cad2 gms/play-services-basement/18.4.0/play-services-basement-18.4.0.aar
L
  python3 - "$O/AndroidManifest.xml" <<'P'
import sys
p=sys.argv[1]; s=open(p).read()
s=s.replace('</application>','<activity android:name="com.google.android.play.core.common.PlayCoreDialogWrapperActivity" android:exported="false" android:stateNotNeeded="true" android:theme="@style/Theme.PlayCore.Transparent"/></application><queries><package android:name="com.android.vending"/></queries>')
s=s.replace('software.leanback" android:required="false"','software.leanback" android:required="true"').replace('<category android:name="android.intent.category.LAUNCHER"/>','')
open(p,'w').write(s)
P
  "$BT/aapt2" compile --dir "$O"/aar/core-common-2.0.4/res -o "$O/lib.zip"; RES+=("$O/lib.zip")
fi
"$BT/aapt2" compile --dir res -o "$O/res.zip"; "$BT/aapt2" compile --dir "$V/res" -o "$O/v.zip"
link() { "$BT/aapt2" link "$@" -I "$AJ" -A assets $([ -d "$V/assets" ] && echo "-A $V/assets") --manifest "$O/AndroidManifest.xml" --java "$O/gen" "$O/res.zip" "$O/v.zip" ${RES[@]+"${RES[@]}"}; }
link -o "$O/a.apk"
javac --release 17 -Xlint:-options -cp "$AJ" -d "$O/kst" ../tool/*.java; "$BT/d8" --min-api 30 --lib "$AJ" --output ../tool/kst.jar $(find "$O/kst" -name '*.class')
javac --release 17 -Xlint:-options -cp "$CP" -d "$O/cls" $(find src "$V/src" "$O/gen" -name '*.java') ../tool/*.java
"$BT/d8" --release --min-api 30 --lib "$AJ" --output "$O/dex" $(find "$O/cls" -name '*.class') ${LIBS[@]+"${LIBS[@]}"} 2> "$O/d8.log" || { cat "$O/d8.log"; exit 1; }
(cd "$O/dex" && zip -q ../a.apk classes*.dex); "$BT/zipalign" -f 4 "$O/a.apk" "$O/b.apk"
P=$HOME/.gradle/spike-signing.properties; get() { sed -n "s/^$1=//p" "$P"; }
if [ -f "$P" ]; then KS=$(get storeFile); AL=$(get keyAlias); export KP="$(get password)"; else KS=debug.jks; AL=k; export KP=debugdebug; [ -f $KS ] || keytool -genkeypair -keystore $KS -storepass $KP -alias $AL -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Debug >/dev/null 2>&1; echo "signed with a debug key"; fi
"$BT/apksigner" sign --ks "$KS" --ks-key-alias "$AL" --ks-pass env:KP --out "$OUT" "$O/b.apk"; rm -f "$OUT.idsig"; "$BT/apksigner" verify "$OUT"; ls -la "$OUT"
if [ "$V" = play ]; then # the bundle that Play Console takes
  J=libs/bundletool.jar; [ -f $J ] || curl -fsSL -o $J https://github.com/google/bundletool/releases/download/1.18.3/bundletool-all-1.18.3.jar
  echo "a099cfa1543f55593bc2ed16a70a7c67fe54b1747bb7301f37fdfd6d91028e29  $J" | shasum -a 256 -c - > /dev/null
  link --proto-format -o "$O/p.zip"; mkdir -p "$O/base"; unzip -qo "$O/p.zip" -d "$O/base"; mkdir -p "$O/base/manifest" "$O/base/dex"; mv "$O/base/AndroidManifest.xml" "$O/base/manifest/"; cp "$O"/dex/*.dex "$O/base/dex/"
  (cd "$O/base" && zip -qr ../base.zip .); rm -f spike-play.aab; java -jar $J build-bundle --modules="$O/base.zip" --output=spike-play.aab
  jarsigner -keystore "$KS" -storepass:env KP -sigalg SHA256withRSA -digestalg SHA-256 spike-play.aab "$AL" > /dev/null; java -jar $J validate --bundle=spike-play.aab > /dev/null; ls -la spike-play.aab
fi
