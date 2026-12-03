#!/usr/bin/env bash
set -euo pipefail
OUT=${1:?Missing output directory}
mkdir -p "$OUT"
PKG=com.stradaos.launcher.debug
adb shell run-as "$PKG" rm -f files/lint-checks.json
adb shell am start -W -n "$PKG/com.stradaos.launcher.Main" --es prueba lint-checks
sleep 4
adb shell run-as "$PKG" cat files/lint-checks.json > "$OUT/result.json"
python3 - "$OUT/result.json" <<'PY'
import json, sys
report = json.load(open(sys.argv[1]))
required = {'handle_click_tap_swipe_cancel', 'card_native_click', 'physical_sides_and_rtl',
            'kernel_entropy_and_stable_license_id', 'monochrome_notification'}
assert all(report.get(name) is True for name in required), report
print('PASS lint regression checks on Android API', report['api'])
PY
