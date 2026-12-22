"""Compare SSA with stock TeaVM and exercise a sparse graph under a fixed heap cap."""
import json
import os
import subprocess
from wasmtime_tool import ROOT

def run(revision=4):
    directory = ROOT / 'target/evidence' / ('phi-storage' if revision == 4 else f'phi-storage-{revision}')
    directory.mkdir(parents=True, exist_ok=True)
    result = {'status': 'FAIL', 'max_heap_mib': 128, 'compiler_revision': revision}
    original = ROOT / '.cache/m2/org/teavm/teavm-core/0.16.0/teavm-core-0.16.0.jar'
    patched = ROOT / f'target/compiler-fix/teavm-core-0.16.0-guicedee-wasi-{revision}.jar'
    hppc = ROOT / '.cache/m2/org/teavm/teavm-relocated-libs-hppc/0.16.0/teavm-relocated-libs-hppc-0.16.0.jar'
    def execute(name, command):
        p = subprocess.run(list(map(str, command)), cwd=ROOT, capture_output=True, text=True, timeout=60)
        (directory / (name + '.log')).write_text(p.stdout + p.stderr, encoding='utf-8')
        return p
    try:
        built = execute('compile', ['javac', '-cp', original, '-d', directory, ROOT / 'compiler-tests/PhiStorageProbe.java'])
        if built.returncode: raise RuntimeError(built.stderr)
        rows = {}
        for name, jar in [('stock', original), ('sparse', patched)]:
            command = ['java', '-Xmx128m', '-cp', os.pathsep.join(map(str, [directory, jar, hppc])), 'PhiStorageProbe']
            small = execute(name + '-join-loop', command)
            if small.returncode or 'PHI_JOIN_LOOP_OK' not in small.stdout: raise RuntimeError(name + ' join/loop failed')
            rows[name] = small.stdout
            copies = execute(name + '-register-copies', command + ['register'])
            if copies.returncode or 'REGISTER_COPY_OK' not in copies.stdout:
                raise RuntimeError(name + ' register copies failed: ' + copies.stderr)
            large = execute(name + '-large', command + ['large'])
            if name == 'stock':
                if large.returncode == 0 or 'OutOfMemoryError' not in large.stderr: raise RuntimeError('Dense control did not exhaust heap')
            elif large.returncode or 'PHI_SPARSE_OK' not in large.stdout:
                raise RuntimeError('Sparse graph failed: ' + large.stderr)
        if rows['stock'] != rows['sparse']: raise RuntimeError('SSA join/loop output changed')
        result.update(status='PASS', identical_join_loop_ssa=True, dense_control_out_of_memory=True,
                      sparse_control_passed=True, register_copy_results_equal=True)
    except Exception as error:
        result['error'] = str(error)
    (directory / 'result.json').write_text(json.dumps(result, indent=2) + '\n')
    print(json.dumps(result))
    return 0 if result['status'] == 'PASS' else 1

if __name__ == '__main__':
    import argparse
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--revision', type=int, choices=[4, 5], default=4)
    raise SystemExit(run(parser.parse_args().revision))
