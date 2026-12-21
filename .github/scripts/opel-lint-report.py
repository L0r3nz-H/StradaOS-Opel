#!/usr/bin/env python3
"""Wait for a complete runtime report, including on legacy adb shell protocols."""
import json
from pathlib import Path
import subprocess
import sys
import time

REQUIRED = {'handle_click_tap_swipe_cancel', 'card_native_click', 'physical_sides_and_rtl',
            'kernel_entropy_and_stable_license_id', 'monochrome_notification', 'legacy_document_guards',
            'obd_bar_native_click_tap_cancel', 'obd_unit_conversions', 'obd_bar_accessibility_description', 'legacy_map_window_guards'}


def await_report(read, timeout=30, clock=time.monotonic, sleep=time.sleep):
    deadline = clock() + timeout
    while clock() < deadline:
        # Old adbd can return host status 0 even when remote cat failed. Conversely,
        # a JSON report containing success:false is complete and must fail promptly.
        raw = read()
        try:
            report = json.loads(raw)
        except (ValueError, UnicodeError):
            report = None
        if isinstance(report, dict) and isinstance(report.get('success'), bool):
            return report
        sleep(1)
    raise TimeoutError('Lint runtime hook produced no JSON report within the deadline')


def validate(report):
    if report.get('success') is not True or not all(report.get(name) is True for name in REQUIRED):
        raise AssertionError(report)


def main(package, output):
    def read():
        result = subprocess.run(['adb', 'shell', 'run-as', package, 'cat',
                                 'files/lint-checks.json'], capture_output=True, timeout=10)
        return result.stdout
    report = await_report(read)
    Path(output).write_text(json.dumps(report, indent=2) + '\n')
    validate(report)
    print('PASS lint regression checks on Android API', report['api'])


if __name__ == '__main__':
    main(*sys.argv[1:])
