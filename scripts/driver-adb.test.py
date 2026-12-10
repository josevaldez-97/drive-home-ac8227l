"""Safety checks with fake subprocesses only; no ADB execution or SDK needed."""
import importlib.util
from pathlib import Path
import subprocess
import unittest
from unittest.mock import patch

spec = importlib.util.spec_from_file_location('driver_adb', Path(__file__).with_name('driver-adb.py'))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

class EmulatorBoundary(unittest.TestCase):
    def test_all_queries_pin_serial_and_runtime(self):
        module.CONFIG = {'adb': '/existing/platform-tools/adb'}
        values = [b'device', b'27', b'1', b'DriveHome_API27\nOK']
        with patch.object(module.subprocess, 'run', side_effect=[subprocess.CompletedProcess([], 0, v, b'') for v in values]) as run:
            self.assertEqual(module.authorized_emulator(), 'emulator-5580')
            for call in run.call_args_list:
                self.assertEqual(call.args[0][:3], ['/existing/platform-tools/adb', '-s', 'emulator-5580'])
                self.assertNotIn('devices', call.args[0])
    def test_wrong_state_api_hardware_or_avd_fail_closed(self):
        for values in [['offline'], ['device','34'], ['device','27','0'], ['device','27','1','apkstart\nOK']]:
            with self.subTest(values=values), patch.object(module, 'adb', side_effect=values):
                with self.assertRaises(RuntimeError): module.authorized_emulator()
    def test_failed_adb_does_not_continue(self):
        module.CONFIG = {'adb': '/existing/adb'}
        with patch.object(module.subprocess,'run', return_value=subprocess.CompletedProcess([],1,b'',b'offline')) as run:
            with self.assertRaises(RuntimeError): module.authorized_emulator()
            self.assertEqual(run.call_count,1)

if __name__ == '__main__': unittest.main()
