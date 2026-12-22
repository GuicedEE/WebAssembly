"""Independent checks of files emitted by the actual JWebMP Angular generator."""
import base64
import re
from render_fixture import ALPHA, BETA, Content

MARKER='ANGULAR_GENERATION_OK injected-client dto hook typescript template css cache recovery cleanup'

def outputs(log):
    result={}
    for label,ext,encoded in re.findall(r'^ANGULAR_FILE (\w+) AngularInventory\.(html|scss|ts) ([A-Za-z0-9+/=]+)$',log,re.M):
        key=(label,ext.upper()); assert key not in result
        result[key]=base64.b64decode(encoded,validate=True).decode('utf-8')
    assert MARKER in log.splitlines(), 'Missing Angular generation marker'
    assert set(result)=={(label,ext) for label in ('alpha','beta','empty','recovery') for ext in ('HTML','SCSS','TS')}
    assert not re.search(r'(^SEVERE:|^\[SEVERE\]|^\[ERROR\]|^Exception|^ERROR|^WASI_LOG (ERROR|FATAL|THROWING):)',log,re.M), 'Generator reported a swallowed error'
    return result

def verify_content(rendered):
    for label,expected in [('alpha',ALPHA),('beta',BETA),('empty',[]),('recovery',ALPHA)]:
        html,css,ts=(rendered[label,k] for k in ('HTML','SCSS','TS'))
        c=Content();c.feed(html)
        assert set(c.tags)<= {'div','h2','p','button'} and len(c.ids)==len(set(c.ids))
        assert 'Angular inventory' in c.text and 'Clicks: {{ count }}' in c.text
        assert '(click)="increment()"' in html
        for item in expected:
            assert (item['display_name'] or 'Unnamed item') in c.text
            assert f"Quantity: {item['quantity']}" in c.text and f"Price: {item['price']}" in c.text
            assert ', '.join(item['tags']) in c.text
        if not expected: assert 'No items available' in c.text
        assert '#inventory' in css and 'background-color:aliceblue' in css and 'padding-left:12px' in css
        for text in ["@Component(","selector:'wasi-inventory'","templateUrl:'./AngularInventory.html'",
                     "'./AngularInventory.scss'",'export class AngularInventory','count = 0;',
                     'increment(): void { this.count++; }','ChangeDetectionStrategy.Eager','standalone:true',
                     'ngOnInit()', 'this.count = 1;', 'ngOnDestroy()', 'ANGULAR_PROBE_DESTROYED']:
            assert text in ts,text
    for ext in ('HTML','SCSS','TS'): assert rendered['alpha',ext]==rendered['recovery',ext]
    assert rendered['alpha','HTML']!=rendered['beta','HTML']
