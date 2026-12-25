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
 t.fill('#call','SP1ABC')
 for button in ['qcancel','back','qyes']:
  t.evaluate("dirty7=true");c('fresh');assert t.text_content('#qtitle')=='Niezapisane zmiany'
  if button=='back':t.evaluate('backQSO()')
  else:c(button)
  t.wait_for_timeout(80);assert t.input_value('#call')==('' if button=='qyes' else 'SP1ABC')
 assert not errors
