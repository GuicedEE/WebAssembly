"""Independent content checks for the real Bootstrap component rendering gate."""
from render_fixture import ALPHA, BETA, Content

class BootstrapContent(Content):
    def __init__(self):
        super().__init__(); self.elements={}
    def handle_starttag(self,tag,attrs):
        super().handle_starttag(tag,attrs)
        a=dict(attrs)
        if 'id' in a: self.elements[a['id']] = (tag,a)

def verify_content(rendered):
    for label,expected in [('alpha',ALPHA),('beta',BETA),('empty',[]),('recovery',ALPHA)]:
        html,css=rendered[label,'HTML'],rendered[label,'CSS']
        c=BootstrapContent(); c.feed(html)
        assert set(c.tags)<= {'div','h2','h5','p','span','button'}, c.tags
        assert len(c.ids)==len(set(c.ids)) and 'inventory' in c.ids
        def classes(id): return set(c.elements[id][1].get('class','').split())
        assert 'container-fluid' in classes('inventory-container') and 'row' in classes('inventory-row')
        assert 'Inventory' in c.text
        for i,item in enumerate(expected):
            id=f'item-{i}'
            assert {'col-12','col-md-6'}<=classes(id+'-column')
            assert 'card' in classes(id) and 'card-body' in classes(id+'-body')
            assert 'card-title' in classes(id+'-name')
            assert {'btn','btn-primary'}<=classes(id+'-toggle')
            assert 'badge' in classes(id+'-badge') and 'collapse' in classes(id+'-details')
            assert 'disabled' in c.elements[id+'-disabled'][1]
            assert (item['display_name'] or 'Unnamed item') in c.text
            assert f"Quantity: {item['quantity']}" in c.text and f"Price: {item['price']}" in c.text
            assert ', '.join(item['tags']) in c.text
        if not expected: assert 'No items available' in c.text
        assert '#inventory' in css and 'background-color' in css and 'padding-left' in css and '12px' in css
        assert 'font-size' in css and '16px' in css
        if expected: assert '18px' in css and '#item-0-name' in css
    assert rendered['alpha','HTML']==rendered['recovery','HTML']
    assert rendered['alpha','CSS']==rendered['recovery','CSS']
    assert rendered['alpha','HTML']!=rendered['beta','HTML']
