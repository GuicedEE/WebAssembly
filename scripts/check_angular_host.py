"""Compile actual generated Angular files with host TypeScript/AOT, then use Chromium."""
import argparse
import hashlib
from http.server import SimpleHTTPRequestHandler,ThreadingHTTPServer
import json
import os
from pathlib import Path
import shutil
import subprocess
import threading
from playwright.sync_api import sync_playwright
from angular_fixture import outputs, verify_content
from render_fixture import ALPHA, BETA
from wasmtime_tool import ROOT

def digest(p): return hashlib.sha256(Path(p).read_bytes()).hexdigest()

def run(jvm_only=False,skip_install=False):
    source=ROOT/'target/evidence/c-angular-render'; work=ROOT/'target/angular-host'
    evidence=ROOT/'target/evidence'/('angular-host-jvm' if jvm_only else 'angular-host')
    evidence.mkdir(parents=True,exist_ok=True); work.mkdir(parents=True,exist_ok=True)
    (evidence/'result.json').unlink(missing_ok=True)
    result={'status':'FAIL','deployment':False,'node_compilation_location':'host','steps':[],'browser':{},'controls':{}}
    def step(name,command,expected=0,timeout=180):
        print('angular-host: '+name,flush=True)
        p=subprocess.run([str(v) for v in command],cwd=work,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,
            text=True,encoding='utf-8',errors='replace',timeout=timeout,env={**os.environ,'NG_CLI_ANALYTICS':'false','CI':'true'})
        (evidence/(name+'.log')).write_text(p.stdout,encoding='utf-8')
        result['steps'].append({'name':name,'exit_code':p.returncode})
        if (p.returncode!=0 if expected==0 else p.returncode==0):
            raise RuntimeError(name+' had unexpected exit status '+str(p.returncode)+'\n'+p.stdout[-4500:])
        return p.stdout
    try:
        if not jvm_only:
            parity=json.loads((source/'result.json').read_text()); assert parity['status']=='PASS'
            result['render_result_sha256']=digest(source/'result.json')
        runtimes=['jvm'] if jvm_only else ['jvm','wasi']
        for runtime in runtimes:
            files=outputs((source/f'execute-{runtime}.log').read_text(encoding='utf-8'));verify_content(files)
            for (label,kind),value in files.items():
                assert (source/f'{runtime}-{label}.{kind.lower()}').read_bytes()==value.encode('utf-8')
                if not jvm_only: assert digest(source/f'{runtime}-{label}.{kind.lower()}')==parity['comparisons'][f'{label}.{kind.lower()}'][runtime+'_sha256']
        host=ROOT/'angular-render/host'
        for name in ['package.json','package-lock.json','angular.json','tsconfig.json']: shutil.copyfile(host/name,work/name)
        generated=work/'src/generated';generated.mkdir(parents=True,exist_ok=True)
        for name in ('main.ts','index.html'):shutil.copyfile(host/name,work/'src'/name)
        result['host_sources_sha256']={name:digest(work/name) for name in
            ('package.json','package-lock.json','angular.json','tsconfig.json','src/main.ts','src/index.html')}
        node=shutil.which('node'); npm=shutil.which('npm.cmd') or shutil.which('npm')
        result['node']=step('node-version',[node,'--version']).strip()
        result['npm']=step('npm-version',[npm,'--version']).strip()
        if not skip_install:step('npm-ci',[npm,'ci','--no-audit','--no-fund','--cache',ROOT/'.cache/npm'],timeout=300)
        step('npm-peer-resolution',[npm,'ls','--depth=0'])
        result['package_lock_sha256']=digest(work/'package-lock.json')
        tsc=[node,work/'node_modules/typescript/bin/tsc','--noEmit','-p','tsconfig.json']
        ng=[node,work/'node_modules/@angular/cli/bin/ng.js','build','--configuration=production']
        cases=[('jvm','alpha'),('jvm','beta'),('jvm','empty')] if jvm_only else [('jvm','alpha'),('wasi','beta'),('wasi','empty'),('wasi','alpha')]
        result['generated_inputs']={}
        result['built_outputs']={}
        for runtime,label in cases:
            case=runtime+'-'+label
            for ext in ('ts','html','scss'):shutil.copyfile(source/f'{runtime}-{label}.{ext}',generated/f'AngularInventory.{ext}')
            result['generated_inputs'][case]={p.name:digest(p) for p in generated.iterdir() if p.is_file()}
            step(case+'-typescript',tsc)
            step(case+'-angular-aot',[*ng,'--output-path','dist/'+case])
            result['built_outputs'][case]={p.relative_to(work/'dist'/case).as_posix():digest(p)
                for p in sorted((work/'dist'/case).rglob('*')) if p.is_file()}
            assert result['generated_inputs'][case]=={p.name:digest(p) for p in generated.iterdir() if p.is_file()}, 'Build changed generator output'
        # Negative controls prove both the TypeScript checker and strict Angular
        # template checker execute. Restore the original generated files exactly.
        template=generated/'AngularInventory.html'; saved=template.read_bytes()
        try:
            assert b'{{ count }}' in saved
            template.write_bytes(saved.replace(b'{{ count }}',b'{{ missingCounter }}'))
            log=step('negative-template',[*ng,'--output-path','dist/negative-template'],expected=1)
            assert 'missingCounter' in log
            result['controls']['invalid_template_rejected']=True
        finally:template.write_bytes(saved)
        ts=generated/'AngularInventory.ts';saved=ts.read_bytes()
        try:
            assert b'count = 0;' in saved
            ts.write_bytes(saved.replace(b'count = 0;',b'count: number = "not a number";'))
            log=step('negative-typescript',tsc,expected=1)
            assert 'TS2322' in log
            result['controls']['invalid_typescript_rejected']=True
        finally:ts.write_bytes(saved)
        assert result['generated_inputs'][cases[-1][0]+'-'+cases[-1][1]]=={p.name:digest(p) for p in generated.iterdir() if p.is_file()}
        class Handler(SimpleHTTPRequestHandler):
            def __init__(self,*a,**kw):super().__init__(*a,directory=str(work/'dist'),**kw)
            def log_message(self,*args):pass
        server=ThreadingHTTPServer(('127.0.0.1',0),Handler);thread=threading.Thread(target=server.serve_forever);thread.start()
        origin=f'http://127.0.0.1:{server.server_port}'
        try:
            with sync_playwright() as p:
                browser=p.chromium.launch(headless=True);result['chromium']=browser.version
                try:
                    context=browser.new_context(viewport={'width':1000,'height':750})
                    context.route('**/*',lambda route:route.continue_() if route.request.url.startswith(origin+'/') else route.abort())
                    for runtime,label in cases:
                        case=runtime+'-'+label;page=context.new_page();errors=[];messages=[]
                        page.on('pageerror',lambda e:errors.append(str(e)))
                        page.on('console',lambda m:errors.append(m.text) if m.type=='error' else messages.append(m.text))
                        page.goto(origin+'/'+case+'/browser/',wait_until='networkidle')
                        page.wait_for_function('window.probeApplication !== undefined')
                        assert page.locator('#increment').text_content()=='Clicks: 1', 'Generated ngOnInit did not execute'
                        page.locator('#increment').click();page.locator('#increment').click()
                        page.wait_for_function('document.querySelector("#increment").textContent === "Clicks: 3"')
                        expected={'alpha':ALPHA,'beta':BETA,'empty':[]}[label]
                        assert page.locator('.inventory-item').count()==len(expected)
                        for i,item in enumerate(expected):
                            assert page.locator(f'#item-{i}-name').text_content()==(item['display_name'] or 'Unnamed item')
                            assert page.locator(f'#item-{i}-quantity').text_content()==f"Quantity: {item['quantity']}"
                        if not expected:assert page.locator('#inventory-empty').text_content()=='No items available'
                        assert page.locator('#inventory').evaluate('(e)=>getComputedStyle(e).backgroundColor')=='rgb(240, 248, 255)'
                        assert page.locator('#inventory').evaluate('(e)=>getComputedStyle(e).paddingLeft')=='12px'
                        assert page.locator('script:not([src])').count()==0
                        page.screenshot(path=str(evidence/(case+'.png')),full_page=True)
                        page.evaluate('window.probeApplication.destroy(); delete window.probeApplication;')
                        assert messages.count('ANGULAR_PROBE_DESTROYED')==1, messages
                        assert page.locator('#increment').count()==0, 'Component DOM not released'
                        assert not errors,errors
                        result['browser'][case]={'status':'PASS','dto_items':len(expected),'ngOnInit':True,'click_updates':2,'typed_css':True,'ngOnDestroy':True,'dom_released':True,'errors':errors}
                        page.close()
                    context.close()
                finally:browser.close()
        finally:
            server.shutdown();server.server_close();thread.join(timeout=5)
            result['cleanup']={'server_closed':True,'thread_joined':not thread.is_alive()}
        result['status']='PASS'
    except Exception as error:result['error']=str(error)
    finally:
        result['script_sha256']=digest(__file__)
        (evidence/'result.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(result,indent=2));return 0 if result['status']=='PASS' else 1

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--jvm-only',action='store_true');parser.add_argument('--skip-install',action='store_true')
    args=parser.parse_args();raise SystemExit(run(args.jvm_only,args.skip_install))
