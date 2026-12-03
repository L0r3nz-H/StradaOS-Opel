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
python3 - "$PKG" <<'PY'
import subprocess, sys, time
deadline = time.monotonic() + 30
while time.monotonic() < deadline:
    ready = subprocess.run(['adb', 'shell', 'run-as', sys.argv[1], 'test', '-s',
                            'files/lint-checks.json'], capture_output=True, timeout=10)
    if ready.returncode == 0:
        break
    time.sleep(1)
else:
    raise SystemExit('Lint runtime hook produced no report within 30 seconds')
PY
adb shell run-as "$PKG" cat files/lint-checks.json > "$OUT/result.json"
python3 - "$OUT/result.json" <<'PY'
import json, sys
report = json.load(open(sys.argv[1]))
required = {'handle_click_tap_swipe_cancel', 'card_native_click', 'physical_sides_and_rtl',
            'kernel_entropy_and_stable_license_id', 'monochrome_notification'}
assert report.get('success') is True and all(report.get(name) is True for name in required), report
print('PASS lint regression checks on Android API', report['api'])
PY
