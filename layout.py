from playwright.sync_api import sync_playwright
from pathlib import Path
with sync_playwright() as p:
 b=p.chromium.launch(executable_path='/usr/bin/chromium',args=['--no-sandbox','--no-proxy-server'])
 t=b.new_page(viewport=dict(width=390,height=844));t.set_default_timeout(2500);errors=[]
 t.on('pageerror',lambda e:errors.append(str(e)) or print(str(e)[:160]))
 t.on('dialog',lambda d:print(d.message[:75]) or d.accept())
 t.route('**/*',lambda r:r.fulfill(body=Path('assets/index.html').read_bytes(),content_type='text/html'))
 t.add_init_script("""window.NativeQSO={read:()=>localStorage.j||'[]',write:s=>{localStorage.j=s;return true},stations:()=>'',compass:on=>{if(on)heading11(55,3,1)},adi:s=>{window.data=s;saved11()},modern:()=>true};localStorage.identity1=JSON.stringify({own:'SP3SDK',home:'JO92DI'})""")
 t.goto('https://appassets.androidplatform.net/',timeout=15000)
 t.wait_for_timeout(500);print(t.inner_text('body')[:110]);c=lambda x:t.click('#'+x)
 c('openBook')
 for w,h in [(320,640),(360,740),(412,920),(820,1180),(844,390)]:
  t.set_viewport_size(dict(width=w,height=h))
  for zoom in [1,1.3]:
   d=t.evaluate("""z=>{document.querySelector('#book').style.fontSize=16*z+'px';return Math.min(...['adiIn','adiOut'].map(k=>document.getElementById(k).getBoundingClientRect().top))-document.getElementById('closeBook').getBoundingClientRect().bottom}""",zoom)
   print(w,zoom,d);assert d>=11
