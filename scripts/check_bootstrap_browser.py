"""Local Chromium checks of unmodified JVM/WASI Bootstrap markup and pinned assets.

Exit 1 means a real browser compatibility failure, even when WASI parity passes.
"""
import argparse
import base64
import hashlib
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
import io
import importlib.metadata
import json
from pathlib import Path
import shutil
import tarfile
import threading
import urllib.request
from playwright.sync_api import sync_playwright
from wasmtime_tool import ROOT

def assets():
    cache=ROOT/'.cache/bootstrap-browser'; cache.mkdir(parents=True,exist_ok=True)
    entries=json.loads((ROOT/'bootstrap-render/browser-assets.lock.json').read_text())
    for e in entries:
        target=cache/e['file']
        if not target.exists():
            with urllib.request.urlopen(e['tarball'],timeout=30) as response: data=response.read()
            assert e['integrity']=='sha512-'+base64.b64encode(hashlib.sha512(data).digest()).decode(), 'npm integrity mismatch'
            with tarfile.open(fileobj=io.BytesIO(data),mode='r:gz') as tar:
                target.write_bytes(tar.extractfile(e['member']).read())
        assert hashlib.sha256(target.read_bytes()).hexdigest()==e['sha256'], f'Asset changed: {target}'
    return entries,cache

def page_html(html,css):
    return ('<!doctype html><html lang="en"><head><meta charset="utf-8">'
        '<meta name="viewport" content="width=device-width, initial-scale=1">'
        '<title>JWebMP Bootstrap component probe</title>'
        '<link rel="stylesheet" href="bootstrap-5.3.8-bootstrap.min.css">'
        '<style>'+css+'</style></head><body>'+html+
        '<script src="@popperjs-core-2.11.8-popper.min.js"></script>'
        '<script src="bootstrap-5.3.8-bootstrap.min.js"></script></body></html>')

def run(runtimes):
    evidence=ROOT/'target/evidence/c-bootstrap-render'; out=evidence/'browser'; out.mkdir(parents=True,exist_ok=True)
    (out/'result.json').unlink(missing_ok=True)
    entries,cache=assets()
    for e in entries: shutil.copyfile(cache/e['file'],out/e['file'])
    result={'status':'FAIL','deployment':False,'assets':entries,'runtimes':{},'controls':{},
        'playwright_version':importlib.metadata.version('playwright')}
    if runtimes==['jvm','wasi']:
        render=json.loads((evidence/'result.json').read_text())
        assert render['status']=='PASS', 'Render parity gate must pass before combined browser qualification'
        result['render_result_sha256']=hashlib.sha256((evidence/'result.json').read_bytes()).hexdigest()
        for runtime in runtimes:
            for kind in ('html','css'):
                assert hashlib.sha256((evidence/f'{runtime}-alpha.{kind}').read_bytes()).hexdigest()==render['comparisons'][f'alpha.{kind}'][runtime+'_sha256'], 'Stale or changed browser input'
    for runtime in runtimes:
        html=(evidence/f'{runtime}-alpha.html').read_text(encoding='utf-8')
        css=(evidence/f'{runtime}-alpha.css').read_text(encoding='utf-8')
        (out/f'{runtime}.html').write_text(page_html(html,css),encoding='utf-8')
    # Independent standard Bootstrap markup proves that the same assets/browser
    # can style a badge and toggle collapse; it never replaces plugin output.
    control='<span id="badge" class="badge rounded-pill text-bg-primary">Available</span><button id="toggle" data-bs-toggle="collapse" data-bs-target="#details" aria-expanded="false">Details</button><div id="details" class="collapse">Control details</div>'
    (out/'control.html').write_text(page_html(control,''),encoding='utf-8')
    class Handler(SimpleHTTPRequestHandler):
        def __init__(self,*a,**kw): super().__init__(*a,directory=str(out),**kw)
        def log_message(self,*args): pass
    server=ThreadingHTTPServer(('127.0.0.1',0),Handler)
    thread=threading.Thread(target=server.serve_forever); thread.start()
    origin=f'http://127.0.0.1:{server.server_port}'
    try:
        with sync_playwright() as p:
            browser=p.chromium.launch(headless=True)
            try:
                result['browser']=browser.version
                context=browser.new_context(viewport={'width':1200,'height':800},device_scale_factor=1)
                context.route('**/*',lambda route: route.continue_() if route.request.url.startswith(origin+'/') else route.abort())
                page=context.new_page()
                errors=[]; page.on('pageerror',lambda e:errors.append(str(e)))
                page.goto(origin+'/control.html',wait_until='networkidle')
                result['controls']['bootstrap_version']=page.evaluate('bootstrap.Collapse.VERSION')=='5.3.8'
                result['controls']['badge']=page.locator('#badge').evaluate('(e)=>getComputedStyle(e).backgroundColor==="rgb(13, 110, 253)" && parseFloat(getComputedStyle(e).borderRadius)>100')
                page.locator('#toggle').click()
                page.wait_for_function('document.querySelector("#details").classList.contains("show")')
                result['controls']['collapse']=page.locator('#details').is_visible()
                for runtime in runtimes:
                    checks={}; observations={}; errors.clear()
                    page.set_viewport_size({'width':1200,'height':800})
                    page.goto(origin+f'/{runtime}.html',wait_until='networkidle')
                    def style(selector,prop): return page.locator(selector).evaluate('(e,p)=>getComputedStyle(e)[p]',prop)
                    a=page.locator('#item-0-column').bounding_box(); b=page.locator('#item-1-column').bounding_box(); row=page.locator('#inventory-row').bounding_box()
                    checks['desktop_two_columns']=abs(a['y']-b['y'])<1 and abs(a['width']/row['width']-0.5)<0.01 and b['x']>a['x']
                    checks['card_style']=style('#item-0','borderTopWidth')=='1px' and style('#item-0','backgroundColor')=='rgb(255, 255, 255)'
                    checks['button_style']=style('#item-0-toggle','backgroundColor')=='rgb(13, 110, 253)'
                    checks['disabled_button']=page.locator('#item-0-disabled').is_disabled() and float(style('#item-0-disabled','opacity'))<1
                    checks['typed_css']=style('#inventory','paddingLeft')=='12px' and style('#inventory','backgroundColor')=='rgb(240, 248, 255)' and style('#item-0-name','fontSize')=='18px'
                    observations['badge_background']=style('#item-0-badge','backgroundColor'); observations['badge_radius']=style('#item-0-badge','borderRadius')
                    observations['badge_classes']=page.locator('#item-0-badge').get_attribute('class')
                    observations['collapse_attributes']=page.locator('#item-0-toggle').evaluate('(e)=>Object.fromEntries(Array.from(e.attributes,a=>[a.name,a.value]))')
                    checks['badge_color']=observations['badge_background']=='rgb(13, 110, 253)'
                    checks['badge_pill']=float(observations['badge_radius'].removesuffix('px'))>100
                    checks['collapse_initially_hidden']=not page.locator('#item-0-details').is_visible()
                    page.locator('#item-0-toggle').click(); page.wait_for_timeout(500)
                    checks['collapse_opens']=page.locator('#item-0-details').is_visible() and page.locator('#item-0-toggle').get_attribute('aria-expanded')=='true'
                    page.locator('#item-0-toggle').click(); page.wait_for_timeout(500)
                    checks['collapse_closes']=checks['collapse_opens'] and not page.locator('#item-0-details').is_visible() and page.locator('#item-0-toggle').get_attribute('aria-expanded')=='false'
                    page.screenshot(path=str(out/f'{runtime}-desktop.png'),full_page=True)
                    page.set_viewport_size({'width':390,'height':844})
                    a=page.locator('#item-0-column').bounding_box(); b=page.locator('#item-1-column').bounding_box(); row=page.locator('#inventory-row').bounding_box()
                    checks['mobile_stacked']=b['y']>a['y'] and abs(a['x']-b['x'])<1 and abs(a['width']/row['width']-1)<0.01
                    checks['no_horizontal_overflow']=page.evaluate('document.documentElement.scrollWidth<=innerWidth')
                    checks['no_script_injection']=page.locator('script:not([src])').count()==0 and '<script>alert("x")</script>' in page.locator('#item-0-name').text_content()
                    checks['no_browser_errors']=not errors
                    page.screenshot(path=str(out/f'{runtime}-mobile.png'),full_page=True)
                    result['runtimes'][runtime]={'checks':checks,'observations':observations,'errors':list(errors),
                        'html_sha256':hashlib.sha256((evidence/f'{runtime}-alpha.html').read_bytes()).hexdigest(),
                        'css_sha256':hashlib.sha256((evidence/f'{runtime}-alpha.css').read_bytes()).hexdigest()}
                context.close()
            finally: browser.close()
        if all(result['controls'].values()) and all(all(v['checks'].values()) for v in result['runtimes'].values()):result['status']='PASS'
    except Exception as error: result['error']=str(error)
    finally:
        server.shutdown(); server.server_close(); thread.join(timeout=5)
        result['cleanup']={'server_closed':True,'thread_joined':not thread.is_alive()}
        result['script_sha256']=hashlib.sha256(Path(__file__).read_bytes()).hexdigest()
        (out/'result.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(result,indent=2))
    return 0 if result['status']=='PASS' else 1

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__); parser.add_argument('--runtime',choices=['jvm','wasi','both'],default='both')
    args=parser.parse_args(); raise SystemExit(run(['jvm','wasi'] if args.runtime=='both' else [args.runtime]))
