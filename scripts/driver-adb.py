"""Narrow launcher for reviewed external adb-mcp-bridge; no upstream code copied."""
import hashlib
import importlib.util
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parent.parent
CONFIG = {}
SERIAL = 'emulator-5580'

def adb(*args):
    p = subprocess.run([CONFIG['adb'], '-s', SERIAL, *args], capture_output=True, timeout=20)
    if p.returncode:
        raise RuntimeError(p.stderr.decode(errors='replace'))
    return p.stdout.decode(errors='replace').strip()

def authorized_emulator():
    if adb('get-state') != 'device':
        raise RuntimeError('El emulador autorizado no está preparado')
    if adb('shell', 'getprop', 'ro.build.version.sdk') != '27':
        raise RuntimeError('Se requiere API27')
    if adb('shell', 'getprop', 'ro.kernel.qemu') != '1':
        raise RuntimeError('Se requiere emulador')
    if adb('emu', 'avd', 'name').splitlines()[0].strip() != 'DriveHome_API27':
        raise RuntimeError('AVD no autorizado')
    return SERIAL

def main():
    global CONFIG
    CONFIG = json.loads((ROOT / '.driver/local.json').read_text(encoding='utf-8'))['adbMcp']
    # The executable and source tree must both be the locally reviewed revision.
    spec = importlib.util.find_spec('adb_mcp_bridge.server')
    if not spec or hashlib.sha256(Path(spec.origin).read_bytes()).hexdigest() != '078ee02a34775855421c31b792c84eb89738e5252bf8c1bff661b0abb0d40397':
        raise RuntimeError('ADB MCP source differs from reviewed revision')
    import adb_mcp_bridge.server as bridge
    bridge._discover_single_emulator = authorized_emulator
    original = bridge.subprocess.run
    def guarded_run(args, **kwargs):
        # Also constrains upstream screenshot/state subprocesses; no device enumeration.
        if args[0] == 'adb':
            if args[1:] not in (['-s', SERIAL, 'get-state'], ['-s', SERIAL, 'exec-out', 'screencap', '-p']):
                raise RuntimeError('ADB command outside read-only allowlist')
            args = [CONFIG['adb'], *args[1:]]
        return original(args, **kwargs)
    bridge.subprocess.run = guarded_run
    # Upstream uses cwd/screenshots by default. Confine even explicit output_dir.
    original_capture = bridge.take_screenshot
    # Expose only the reviewed capture function, with its output confined locally.
    from mcp.server.fastmcp import FastMCP
    server = FastMCP('drivehome-adb-readonly')
    @server.tool()
    def take_screenshot() -> dict:
        """Capture only the authorized API27 emulator; save locally, no base64."""
        return original_capture(output_dir=str(ROOT / '.driver/screenshots'), include_base64=False)
    server.run()

if __name__ == '__main__':
    main()
