#!/usr/bin/env bash
set -euo pipefail
OUT=${1:?Missing output directory}
mkdir -p "$OUT"
PKG=com.stradaos.launcher.debug
diagnostics() {
  local status=$?
  if [ "$status" -ne 0 ]; then
    adb logcat -d > "$OUT/logcat.txt" 2>&1 || true
    adb shell run-as "$PKG" cat files/fallos.txt > "$OUT/guard.txt" 2>&1 || true
    cat "$OUT/result.json" 2>/dev/null || true
  fi
}
trap diagnostics EXIT
adb shell run-as "$PKG" rm -f files/lint-checks.json
adb shell am start -W -n "$PKG/com.stradaos.launcher.Main" --es prueba lint-checks
python3 .github/scripts/opel-lint-report.py "$PKG" "$OUT/result.json"
