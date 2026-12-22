"""Independent DTO service and output comparison for actual JWebMP rendering."""
import base64
from collections import Counter
from html.parser import HTMLParser
import json
import re
from run_http_probe import Fixture
from typed_http_fixture import ITEM

ALPHA = [{**ITEM, 'display_name': 'WASI café ☕ <script>alert("x")</script> & "quoted"'},
         {**ITEM, 'display_name': None, 'quantity': 7, 'tags': ['second', 'java']}]
BETA = [{**ITEM, 'display_name': 'Updated & ready', 'quantity': 19, 'tags': ['fresh', 'edge']}]
MARKER = 'JWEBMP_RENDER_OK injected-client dto html css repeat empty recovery cleanup'

class RenderFixture(Fixture):
    def response(self, path, body):
        if path == '/render/malformed': return 200, b'{'
        variants = {'/render/alpha': ALPHA, '/render/beta': BETA, '/render/empty': []}
        if path not in variants: return 404, b'unknown render fixture path'
        return 200, json.dumps(variants[path], ensure_ascii=False).encode('utf-8')

    def verify(self):
        counts = Counter(row['path'] for row in self.requests)
        if dict(counts) != {'/render/alpha': 2, '/render/beta': 1, '/render/empty': 1, '/render/malformed': 1}:
            raise AssertionError(f'Render HTTP traffic differs: {counts}')
        for row in self.requests:
            headers = {k.lower(): v for k,v in row['headers'].items()}
            assert row['method']=='GET' and not base64.b64decode(row['body_base64'])
            assert headers.get('x-probe-token')==self.token and headers.get('accept')=='application/json'
        return dict(counts)

def outputs(log):
    result = {}
    for kind, label, encoded in re.findall(r'^JWEBMP_(HTML|CSS) (\w+) ([A-Za-z0-9+/=]+)$',log,re.M):
        key=(label,kind)
        if key in result: raise AssertionError(f'Duplicate output {key}')
        result[key]=base64.b64decode(encoded,validate=True).decode('utf-8')
    assert MARKER in log.splitlines(), 'Missing render success marker'
    assert set(result)=={(label,kind) for label in ['alpha','beta','empty','recovery'] for kind in ['HTML','CSS']}
    return result

class Content(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True); self.tags=[]; self.ids=[]; self.text=[]
    def handle_starttag(self,tag,attrs):
        self.tags.append(tag)
        self.ids += [v for k,v in attrs if k=='id']
    def handle_data(self,data): self.text.append(data)

def verify_content(rendered):
    for label,expected in [('alpha',ALPHA),('beta',BETA),('empty',[]),('recovery',ALPHA)]:
        html,css=rendered[label,'HTML'],rendered[label,'CSS']
        content=Content(); content.feed(html)
        assert set(content.tags)<= {'div','h2','p'} and 'script' not in content.tags
        assert len(content.ids)==len(set(content.ids)) and 'inventory' in content.ids
        assert 'Inventory' in content.text and 'inventory-card' in html
        for item in expected:
            assert (item['display_name'] or 'Unnamed item') in content.text
            assert f"Quantity: {item['quantity']}" in content.text
            assert f"Price: {item['price']}" in content.text
            assert ', '.join(item['tags']) in content.text
        if not expected: assert 'No items available' in content.text
        assert '#inventory' in css and 'background-color' in css and 'padding-left' in css and '12px' in css
        assert 'font-size' in css and '16px' in css
        if expected: assert '18px' in css and '#item-0-name' in css
    assert rendered['alpha','HTML']==rendered['recovery','HTML']
    assert rendered['alpha','CSS']==rendered['recovery','CSS']
    assert rendered['alpha','HTML']!=rendered['beta','HTML']
    return True
