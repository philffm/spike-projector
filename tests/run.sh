#!/bin/bash
set -euo pipefail; cd "$(dirname "$0")/.."; AJ=${ANDROID_HOME:-$HOME/Library/Android/sdk}/platforms/android-34/android.jar; O=$(mktemp -d); trap 'rm -rf "$O"' EXIT
javac --release 17 -Xlint:-options -nowarn -cp "$AJ" -d "$O" tool/*.java tests/*.java 2>&1 | grep -v '^Note' || true; java -cp "$O:$AJ" KstTest
