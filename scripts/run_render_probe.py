"""Real JWebMP rendering with injected DTO client: full-module JVM vs WASI HTTP."""
import datetime
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import time
from build_jackson_profile import VERSION
from http_tools import prepare_tools, RELEASES, ADAPTER_SHA, WIT_SHA
from prepare_c import prepare
from prepare_render_inputs import prepare as prepare_inputs
from render_fixture import RenderFixture, outputs, verify_content
from wasi_sdk_tool import install as install_sdk
from wasmtime_tool import ROOT, install

def digest(path):
    return hashlib.sha256(Path(path).read_bytes()).hexdigest()

def run(bootstrap=False, angular=False):
    if bootstrap and angular: raise ValueError('Choose one component profile')
    lock = ROOT / 'target/jwebmp-render.running'
    lock.parent.mkdir(parents=True, exist_ok=True)
    try:
        handle = lock.open('x', encoding='utf-8')
    except FileExistsError:
        raise RuntimeError('Render gate already running; preserve its evidence until it finishes: ' + str(lock))
    with handle: handle.write(str(os.getpid()))
    try:
        return _run(bootstrap, angular)
    finally:
        lock.unlink()

def _run(bootstrap=False, angular=False):
    probe = 'c-angular-render' if angular else 'c-bootstrap-render' if bootstrap else 'c-jwebmp-render'
    module = 'angular-render' if angular else 'bootstrap-render' if bootstrap else 'render'
    main = 'com.guicedee.wasi.angular/com.guicedee.wasi.render.angular.JvmAngularProbe' if angular else 'com.guicedee.wasi.bootstrap/com.guicedee.wasi.render.bootstrap.JvmBootstrapProbe' if bootstrap else 'com.guicedee.wasi.render/com.guicedee.wasi.render.JvmRenderingProbe'
    java_options = ['--add-exports', 'com.jwebmp.core.angular/com.jwebmp.core.base.angular.services.compiler.generators=com.guicedee.wasi.angular'] if angular else []
    verify = verify_content
    read_outputs = outputs
    if angular:
        from angular_fixture import verify_content as verify, outputs as read_outputs
    if bootstrap:
        from bootstrap_fixture import verify_content as verify
    directory = ROOT / 'target/c' / probe
    evidence = ROOT / 'target/evidence' / probe
    directory.mkdir(parents=True, exist_ok=True)
    evidence.mkdir(parents=True, exist_ok=True)
    for old in evidence.iterdir():
        if old.is_file(): old.unlink()
    if bootstrap and (evidence / 'browser').exists():
        # This gate owns these flat generated outputs. Do not retain an older
        # browser PASS when a later render run fails before the browser check.
        for old in (evidence / 'browser').iterdir():
            if old.is_file(): old.unlink()
    result = {'probe': probe, 'timestamp_utc': datetime.datetime.now(datetime.timezone.utc).isoformat(),
              'status': 'FAIL', 'steps': [], 'deployment': False, 'http_component_tested': False}

    def step(name, command, timeout=900, env=None):
        print(f'{probe}: {name}', flush=True)
        start = time.monotonic()
        with (evidence / (name + '.log')).open('w', encoding='utf-8') as log:
            try:
                completed = subprocess.run([str(x) for x in command], cwd=ROOT, stdout=log,
                                      stderr=subprocess.PIPE if angular and name == 'execute-wasi' else subprocess.STDOUT,
                                      timeout=timeout, env=env)
                code = completed.returncode
                if completed.stderr:
                    (evidence / (name + '-stderr.log')).write_bytes(completed.stderr)
                    log.write('\n' + completed.stderr.decode('utf-8',errors='replace'))
            except subprocess.TimeoutExpired:
                code = 124
                log.write('\nPROCESS TIMEOUT\n')
        result['steps'].append({'name': name, 'exit_code': code, 'seconds': round(time.monotonic()-start, 3)})
        text = (evidence / (name + '.log')).read_text(encoding='utf-8', errors='replace')
        if code:
            print(text[-6000:])
            raise RuntimeError(f'{name} failed: {code}')
        return text

    try:
        result['local_build_inputs'] = prepare_inputs(lock=ROOT / module / 'local-inputs.lock.json')
        wrapper = ROOT / ('mvnw.cmd' if os.name == 'nt' else 'mvnw')
        maven = [wrapper, '-B', '-ntp', '-s', '.mvn/experiment-settings.xml', '-gs', '.mvn/experiment-settings.xml',
                 '-Dmaven.repo.local=' + str(ROOT / '.cache/m2')]
        step('java-version', ['java', '-version'])
        step('build-root-jvm-tests', [*maven, 'install'])
        # Stock Jackson 3, actual JWebMP jars and the entire generated module path.
        if bootstrap or angular:
            step('build-render-library', [*maven, '-f', 'render/pom.xml', '-DskipTests', 'install'])
        classpath = ROOT / module / 'target/jvm-classpath.txt'
        classpath.unlink(missing_ok=True)
        step('build-jvm', [*maven, '-f', module + '/pom.xml', 'compile', 'dependency:build-classpath',
                          '-Dmdep.outputFile=' + str(classpath)])
        dependencies = classpath.read_text().strip().split(os.pathsep)
        if any('jackson-databind-2.' in Path(p).name or 'jackson-core-2.' in Path(p).name
               or 'guicedee-wasi-' in Path(p).name for p in dependencies):
            raise RuntimeError('JVM baseline must use stock Jackson 3 without WASI extensions')
        result['jvm_module_path'] = [{'file': Path(p).name, 'sha256': digest(p)} for p in dependencies]
        module_path = os.pathsep.join([str(ROOT / module / 'target/classes'), *dependencies])
        if angular:
            catalog = step('angular-catalog', ['java', '--module-path', module_path, '-m',
                'com.guicedee.wasi.angular/com.guicedee.wasi.render.angular.AngularCatalog'])
            if 'ANGULAR_CATALOG_OK' not in catalog: raise RuntimeError('Angular catalog failed')
            result['angular_profile'] = {'component_hook': 'actual ConfigureImportReferences',
                'generator': 'actual TypeScriptCodeGenerator + INgComponent', 'global_scan': 'disabled explicitly on both runtimes',
                'full_compileApp': False, 'host_project_shell': True, 'node_compilation_in_wasi': False}
        if bootstrap:
            catalog = step('bootstrap-catalog', ['java', '--module-path', module_path, '-m',
                'com.guicedee.wasi.bootstrap/com.guicedee.wasi.render.bootstrap.BootstrapCatalog'])
            if 'BOOTSTRAP_CATALOG_OK' not in catalog: raise RuntimeError('Missing Bootstrap provider/asset validation')
            result['bootstrap_profile'] = {'angular_generation_hooks': 'explicitly excluded on both runtimes',
                'npm_bootstrap': '5.3.8', 'browser_assets': 'host supplied; not generated in WASI'}
        with RenderFixture(evidence / 'jvm-requests.json') as fixture:
            log = step('execute-jvm', ['java', '--module-path', module_path, *java_options, '-m',
                main, *fixture.args()], timeout=60)
            result['jvm_request_counts'] = fixture.verify()
            jvm = read_outputs(log)
            verify(jvm)
        for (label, kind), value in jvm.items():
            (evidence / f'jvm-{label}.{kind.lower()}').write_bytes(value.encode('utf-8'))

        step('build-jackson-profile', [sys.executable, 'scripts/build_jackson_profile.py'])
        for name in ('jackson-core', 'jackson-databind'):
            step('install-' + name, [*maven, 'org.apache.maven.plugins:maven-install-plugin:3.1.4:install-file',
                 f'-Dfile=target/jackson-profile/{name}-{VERSION}.jar', f'-DpomFile=target/jackson-profile/{name}.pom'])
        result['jackson_profile'] = json.loads((ROOT / 'target/jackson-profile/profile.json').read_text())
        for compatibility_module in ('classlib', 'compatibility', 'metadata'):
            step('build-' + compatibility_module, [*maven, '-f', compatibility_module + '/pom.xml', '-DskipTests', 'install'])
        revision = '5' if angular else '4'
        compiler_version = '0.16.0-guicedee-wasi-' + revision
        step('build-compiler-fix', [sys.executable, 'scripts/build_teavm_fix.py', '--revision', revision])
        step('install-compiler-fix', [*maven, 'org.apache.maven.plugins:maven-install-plugin:3.1.4:install-file',
             '-Dfile=target/compiler-fix/teavm-core-' + compiler_version + '.jar', '-DpomFile=target/compiler-fix/pom.xml'])
        result['compiler_backport'] = json.loads((ROOT / 'target/compiler-fix/backport.json').read_text())
        step('verify-phi-storage', [sys.executable, 'scripts/verify_phi_storage.py', '--revision', revision])
        step('compile-c', [*maven, '-f', module + '/pom.xml', '-Pwasi,classlib-compat,guice-compat,metadata-compat,compiler-fix',
             '-DskipTests', '-Dcompiler.fix.version=' + compiler_version, '-Dteavm.version=0.16.0', '-Dprobe=' + probe, '-Dprobe.targetType=C',
             '-Dprobe.outputDirectory=' + str(directory), '-Dguicedee.wasi.typed=true', '-Dguicedee.wasi.render=true',
             '-Dguicedee.wasi.render.platform=true', '-Dguicedee.wasi.bootstrap.components=' + str(bootstrap).lower(),
             '-Dguicedee.wasi.angular.components=' + str(angular).lower(),
             '-Djackson.version=' + VERSION, 'process-classes'],
             env={**os.environ, 'MAVEN_OPTS': os.environ.get('MAVEN_OPTS', '') + ' -Xmx8g -Xss16m'})
        binaries, wit = prepare_tools(directory)
        runtime, sdk = install(), install_sdk()
        clang = sdk / 'bin' / ('clang.exe' if os.name == 'nt' else 'clang')
        for name, command in [('wasmtime-version', [runtime, '--version']), ('clang-version', [clang, '--version']),
                ('wit-bindgen-version', [binaries['wit-bindgen'], '--version']), ('wasm-tools-version', [binaries['wasm-tools'], '--version'])]:
            step(name, command)
        result['component_inputs'] = {'tools': RELEASES, 'adapter_sha256': ADAPTER_SHA, 'wit_archive_sha256': WIT_SHA}
        bindings = directory / 'bindings'
        step('generate-bindings', [binaries['wit-bindgen'], 'c', wit, '--out-dir', bindings])
        prepare(directory, annotation_factory_headers=angular, reject_project_filesystem=angular, restore_class_roots=angular, retain_monitors=angular, align_heap=angular)
        core, artifact = directory / 'render-core.wasm', directory / 'render.wasm'
        core.unlink(missing_ok=True); artifact.unlink(missing_ok=True)
        step('compile-wasm', [clang, f'--sysroot={sdk / "share/wasi-sysroot"}', '-O0', '-mllvm', '-wasm-enable-sjlj',
             '-mllvm', '-wasm-use-legacy-eh=false', '-mexception-handling', '-Wno-incompatible-pointer-types',
             '-Wno-parentheses-equality', '-Wno-int-conversion', '-I', ROOT / 'runtime', '-I', bindings,
             directory / 'wasi_all.c', ROOT / 'runtime/wasi_http_probe.c', bindings / 'outbound_probe.c',
             bindings / 'outbound_probe_component_type.o', '-lsetjmp', '-lm', '-Wl,-z,stack-size=4194304', '-o', core])
        step('componentize', [binaries['wasm-tools'], 'component', 'new', core, '--adapt',
             'wasi_snapshot_preview1=' + str(binaries['adapter']), '-o', artifact])
        step('validate', [binaries['wasm-tools'], 'validate', artifact, '--features', 'all'])
        world = step('component-wit', [binaries['wasm-tools'], 'component', 'wit', artifact])
        if 'wasi:http/outgoing-handler@0.2.0' not in world or 'export wasi:cli/run' not in world:
            raise RuntimeError('Missing standard HTTP import or command export')
        result['artifact'] = {'bytes': artifact.stat().st_size, 'sha256': digest(artifact)}
        with RenderFixture(evidence / 'wasi-requests.json') as fixture:
            log = step('execute-wasi', [runtime, 'run', '-W', 'exceptions=y', '-W', 'timeout=40s', '-S', 'http=y',
                 '-S', 'max-resources=64', '-S', 'max-component-handles=64', artifact, *fixture.args()], timeout=60)
            result['wasi_request_counts'] = fixture.verify()
            wasi = read_outputs(log)
            verify(wasi)
        result['comparisons'] = {}
        for key, value in wasi.items():
            label, kind = key
            (evidence / f'wasi-{label}.{kind.lower()}').write_bytes(value.encode('utf-8'))
            same = value.encode('utf-8') == jvm[key].encode('utf-8')
            result['comparisons'][f'{label}.{kind.lower()}'] = {'exact_utf8_equal': same,
                'jvm_sha256': hashlib.sha256(jvm[key].encode('utf-8')).hexdigest(),
                'wasi_sha256': hashlib.sha256(value.encode('utf-8')).hexdigest()}
        if not all(row['exact_utf8_equal'] for row in result['comparisons'].values()):
            raise RuntimeError('JVM and WASI rendering differ; see raw output artifacts')
        result.update(status='PASS', http_component_tested=True, fixture_cleanup='threads joined and sockets closed')
    except Exception as error:
        result['error'] = str(error)
    finally:
        inputs = [p for folder in ('src/main', 'render/src', 'bootstrap-render/src', 'angular-render/src', 'compatibility/src', 'metadata/src', 'classlib/src', 'runtime', 'scripts', 'compiler-tests')
                  for p in (ROOT / folder).rglob('*') if p.is_file() and p.suffix in ('.java', '.py', '.c', '.h')]
        inputs += [ROOT / p for p in ('pom.xml', 'render/pom.xml', 'render/local-inputs.lock.json')]
        if bootstrap: inputs += [ROOT / 'bootstrap-render' / p for p in
            ('pom.xml', 'local-inputs.lock.json', 'browser-assets.lock.json', 'source-provenance.json')]
        if angular: inputs += [ROOT / 'angular-render' / p for p in ('pom.xml', 'local-inputs.lock.json')]
        result['source_sha256'] = {p.relative_to(ROOT).as_posix(): digest(p) for p in sorted(inputs)}
        (evidence / 'result.json').write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')
        print(f'{probe}: {result["status"]} {result.get("error", "JVM/WASI exact HTML and CSS comparison passed")}', flush=True)
    return 0 if result['status'] == 'PASS' else 1

if __name__ == '__main__':
    import argparse
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--bootstrap', action='store_true')
    parser.add_argument('--angular', action='store_true')
    args = parser.parse_args()
    sys.exit(run(args.bootstrap, args.angular))
