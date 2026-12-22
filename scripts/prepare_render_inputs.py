"""Verify exact local JWebMP/GuicedEE build inputs before using the isolated repo."""
import argparse
import hashlib
import json
from pathlib import Path
import shutil
from wasmtime_tool import ROOT

LOCK = ROOT / 'render/local-inputs.lock.json'

def prepare(source_repository=None, lock=LOCK):
    entries = json.loads(lock.read_text(encoding='utf-8'))
    for entry in entries:
        relative = Path(entry['repository_path'])
        if relative.is_absolute() or '..' in relative.parts:
            raise ValueError('Invalid locked repository path')
        target = ROOT / '.cache/m2' / relative
        if not target.is_file():
            if source_repository is None:
                raise RuntimeError(f'Missing local build input {relative}; run prepare_render_inputs.py --source-repository PATH')
            source = Path(source_repository) / relative
            if not source.is_file() or hashlib.sha256(source.read_bytes()).hexdigest() != entry['sha256']:
                raise RuntimeError(f'Local build input does not match lock: {source}')
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(source, target)
        if hashlib.sha256(target.read_bytes()).hexdigest() != entry['sha256']:
            raise RuntimeError(f'Isolated build input changed: {target}')
    return entries

if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source-repository', type=Path)
    parser.add_argument('--lock', type=Path, default=LOCK)
    args = parser.parse_args()
    print(f'Verified {len(prepare(args.source_repository, args.lock))} locked local build files')
