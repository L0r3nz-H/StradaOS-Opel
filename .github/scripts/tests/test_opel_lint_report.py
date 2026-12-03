import importlib.util
from pathlib import Path
import json
import unittest

spec = importlib.util.spec_from_file_location('lint_report', Path(__file__).parents[1] / 'opel-lint-report.py')
lint = importlib.util.module_from_spec(spec)
spec.loader.exec_module(lint)


class RuntimeReportTests(unittest.TestCase):
    def wait(self, responses, timeout=3):
        values = iter(responses)
        elapsed = [0]
        def sleep(seconds):
            elapsed[0] += seconds
        return lint.await_report(lambda: next(values), timeout=timeout,
                                 clock=lambda: elapsed[0], sleep=sleep)

    def test_legacy_shell_error_output_is_not_completion(self):
        report = {'success': True, 'api': 19, **dict.fromkeys(lint.REQUIRED, True)}
        actual = self.wait([b'cat: files/lint-checks.json: No such file or directory\r\n',
                            b'', json.dumps(report).encode() + b'\r\n'])
        self.assertEqual(report, actual)
        lint.validate(actual)

    def test_failed_runtime_assertion_is_complete_and_blocks(self):
        report = {'success': False, 'api': 34, 'failure': 'AssertionError: notification pixels'}
        actual = self.wait([json.dumps(report).encode()])
        with self.assertRaises(AssertionError):
            lint.validate(actual)

    def test_missing_or_malformed_report_times_out(self):
        with self.assertRaises(TimeoutError):
            self.wait([b'', b'{"success":', b'cat: missing'])

    def test_success_without_every_gate_is_rejected(self):
        with self.assertRaises(AssertionError):
            lint.validate({'success': True, 'api': 16})


if __name__ == '__main__':
    unittest.main()
