#!/usr/bin/env bash
set -euo pipefail
sdk="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/35.0.0"
apk="${1:-app/build/outputs/apk/debug/app-debug.apk}"
"$sdk/apksigner" verify "$apk"
manifest=$("$sdk/aapt" dump xmltree "$apk" AndroidManifest.xml)
for name in action.MAIN category.HOME category.DEFAULT; do
    grep -Fq "android.intent.$name" <<<"$manifest"
done
node app/src/test/home.test.js
