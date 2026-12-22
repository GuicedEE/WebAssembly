"""Check WASI preopen confinement independently of the Java filesystem bridge."""
import json
import platform
import subprocess
import tempfile
from pathlib import Path

from wasi_sdk_tool import install as sdk
from wasmtime_tool import ROOT, install as wasmtime


def main():
    evidence = ROOT / 'target/evidence/project-preopen'
    evidence.mkdir(parents=True, exist_ok=True)
    (evidence / 'result.json').unlink(missing_ok=True)
    clang = sdk() / 'bin' / ('clang.exe' if platform.system() == 'Windows' else 'clang')
    wasm = evidence / 'probe.wasm'
    subprocess.run([str(clang), str(ROOT / 'compiler-tests/ProjectPreopenProbe.c'), '-o', str(wasm)], check=True)
    with tempfile.TemporaryDirectory(prefix='wasi-project-') as temp:
        project = Path(temp) / 'project'
        project.mkdir()
        command = [str(wasmtime()), 'run', '--dir', str(project) + '::/project', str(wasm)]
        result = subprocess.run(command, capture_output=True, text=True, timeout=30)
        assert result.returncode == 0 and 'WASI_FS_PREFLIGHT_OK' in result.stdout, result.stderr
        assert (project / 'generated/asset.txt').read_bytes() == b'WASI asset\n'
        assert not (Path(temp) / 'outside-probe.txt').exists()
        denied = subprocess.run([str(wasmtime()), 'run', str(wasm)], capture_output=True, text=True, timeout=30)
        assert denied.returncode != 0, 'Write succeeded without a preopen'
    data = {'status': 'PASS', 'preopened_write': True, 'outside_and_parent_traversal_denied': True,
            'missing_preopen_denied': True, 'java_filesystem_tested': False, 'deployment': False}
    (evidence / 'result.json').write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(data, indent=2))


if __name__ == '__main__':
    main()
