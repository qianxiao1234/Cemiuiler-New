#!/usr/bin/env bash
# Fast build helper for Cemiuiler-New.
#
#   ./b.sh          incremental release build + install to device
#   ./b.sh c        compile only (Kotlin/Java, no packaging) - fastest inner loop
#   ./b.sh d        release build only (no install)
#   ./b.sh clean    clean build (slow)
#
# Key speedups vs the naive `gradle --no-daemon :app:assembleRelease`:
#   - daemon is reused (no JVM cold start each build)
#   - incremental: only changed tasks re-run
#   - parallel + build cache enabled in gradle.properties
set -euo pipefail

cd "$(dirname "$0")"
export ANDROID_HOME="D:/tools/android-sdk"
export ANDROID_SDK_ROOT="D:/tools/android-sdk"
GRADLE="/d/tools/gradle-8.11.1/bin/gradle.bat"
APK="app/build/outputs/apk/release/Cemiuiler_1.3.130_20261206(130)_release.apk"

case "${1:-all}" in
  c)      exec "$GRADLE" :app:compileReleaseKotlin ;;
  d)      exec "$GRADLE" :app:assembleRelease ;;
  clean)  exec "$GRADLE" clean :app:assembleRelease ;;
  *)
    "$GRADLE" :app:assembleRelease
    ls -lh "$APK"
    adb install -r "$APK"
    echo "installed: $APK"
    ;;
esac
