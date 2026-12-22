"""One-time native retry: preserve the failed attempt and validate unchanged Java inputs."""
import datetime, hashlib, inspect, json, os, shutil, subprocess, sys, textwrap, time
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'scripts'))
import run_render_probe as runner
from angular_fixture import outputs, verify_content
ROOT=runner.ROOT; evidence=ROOT/'target/evidence/c-angular-render'; directory=ROOT/'target/c/c-angular-render'
result=json.loads((evidence/'result.json').read_text())
assert result['status']=='FAIL' and result['steps'][-1]['name'] in ('compile-wasm','execute-wasi')
changes={name for name,sha in result['source_sha256'].items() if runner.digest(ROOT/name)!=sha}
assert changes=={'scripts/prepare_c.py','scripts/run_render_probe.py','scripts/run_probe.py'},changes
assert any(s['name']=='compile-c' and s['exit_code']==0 for s in result['steps'])
jvm=outputs((evidence/'execute-jvm.log').read_text(encoding='utf-8'));verify_content(jvm)
for (label,kind),value in jvm.items():
    assert (evidence/f'jvm-{label}.{kind.lower()}').read_bytes()==value.encode('utf-8')
def translation_digest():
    h=hashlib.sha256()
    names=['all.c','classes/com/jwebmp/core/base/angular/client/annotations/typescript/TsDependencies@d@d_impl.c',
        'classes/com/jwebmp/core/base/angular/client/annotations/typescript/TsDevDependencies@d@d_impl.c']
    for name in names:
        h.update(name.encode());h.update(bytes.fromhex(runner.digest(directory/name)))
    return h.hexdigest()
original_translation=translation_digest()
lock=ROOT/'target/jwebmp-render.running'
with lock.open('x') as f:f.write(str(os.getpid()))
attempt=result.get('native_retry',{}).get('attempt',1)+1
previous=f'previous-native-attempt-{attempt}.json'
shutil.copyfile(evidence/'result.json',evidence/previous)
shutil.copyfile(evidence/'compile-wasm.log',evidence/f'previous-native-compile-{attempt}.log')
if (evidence/'execute-wasi.log').exists():shutil.copyfile(evidence/'execute-wasi.log',evidence/f'previous-runtime-{attempt}.log')
result['steps']=result['steps'][:next(i for i,s in enumerate(result['steps']) if s['name']=='compile-wasm')]
result.pop('error',None)
result['native_retry']={'attempt':attempt,'timestamp_utc':datetime.datetime.now(datetime.timezone.utc).isoformat(),
    'previous_result':previous,'amalgamation_and_factory_callers_sha256':original_translation,
    'only_changed_sources':sorted(changes),'script_sha256':runner.digest(__file__)}
def step(name,command,timeout=900,env=None):
    print('c-angular-render retry: '+name,flush=True);start=time.monotonic()
    with (evidence/(name+'.log')).open('w',encoding='utf-8') as log:
        p=subprocess.run(list(map(str,command)),cwd=ROOT,stdout=log,stderr=subprocess.PIPE if name=='execute-wasi' else subprocess.STDOUT,timeout=timeout,env=env)
        if p.stderr:
            (evidence/(name+'-stderr.log')).write_bytes(p.stderr)
            log.write('\n'+p.stderr.decode('utf-8',errors='replace'))
    result['steps'].append({'name':name,'exit_code':p.returncode,'seconds':round(time.monotonic()-start,3)})
    log=(evidence/(name+'.log')).read_text(encoding='utf-8',errors='replace')
    if p.returncode:raise RuntimeError(name+' failed: '+str(p.returncode)+'\n'+log[-5000:])
    return log
try:
    runner.prepare_inputs(lock=ROOT/'angular-render/local-inputs.lock.json')
    runner.prepare(directory,annotation_factory_headers=True,reject_project_filesystem=True,restore_class_roots=True,retain_monitors=True,align_heap=True)
    binaries,wit=runner.prepare_tools(directory); runtime=runner.install();sdk=runner.install_sdk()
    namespace={**vars(runner),'result':result,'step':step,'directory':directory,'evidence':evidence,
        'clang':sdk/'bin/clang.exe','sdk':sdk,'bindings':directory/'bindings','binaries':binaries,
        'runtime':runtime,'jvm':jvm,'read_outputs':outputs,'verify':verify_content}
    # Execute the same native/component/runtime/comparison stages as a fresh run.
    source=inspect.getsource(runner._run)
    tail=source[source.index('        core, artifact ='):source.index('    except Exception as error:')]
    exec(textwrap.dedent(tail),namespace)
    assert translation_digest()==original_translation,'Generated Java-to-C inputs changed during retry'
except Exception as error:
    result.update(status='FAIL',error=str(error));print(str(error),flush=True)
finally:
    result['source_sha256']={name:runner.digest(ROOT/name) for name in result['source_sha256']}
    result['source_sha256']['runtime/wasi_angular_files.c']=runner.digest(ROOT/'runtime/wasi_angular_files.c')
    (evidence/'result.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    lock.unlink()
print('c-angular-render retry: '+result['status'],flush=True)
raise SystemExit(0 if result['status']=='PASS' else 1)
