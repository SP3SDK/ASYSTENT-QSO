from playwright.sync_api import sync_playwright
from pathlib import Path
with sync_playwright() as p:
 b=p.chromium.launch(executable_path='/usr/bin/chromium',args=['--no-sandbox','--no-proxy-server'])
 def page(desktop):
  t=b.new_page(viewport=dict(width=1170 if desktop else 360,height=844));t.set_default_timeout(3400)
  t.on('pageerror',lambda e: print(str(e)[:150]))
  path='win/index.html' if desktop else 'assets/index.html'
  t.route('**/*',lambda r:r.fulfill(body=Path(path).read_bytes(),content_type='text/html'))
  t.add_init_script("""localStorage.identity1=JSON.stringify({own:'SP3SDK',home:'JO92DI'});window.NativeQSO={read:()=>localStorage.j||'[]',write:s=>{localStorage.j=s;return true},stations:()=>'',modern:()=>true,csv:v=>window.output=v};window.desktop121={call:(k,v)=>NativeQSO[k](v),receive:()=>{},exportFile:async(k,v)=>{window.output=v;return true}}""".replace('window.desktop121=', 'window.fake=window.NativeQSO;window.desktop121=').replace('=>NativeQSO[k]', '=>fake[k]'))
  t.goto('https://appassets.androidplatform.net/',timeout=15000);t.wait_for_timeout(300)
  t.click('#openBook');return t
 a=page(False);d=page(True)
 def export(t):
  t.click('#out9');t.click('#qyes');t.wait_for_timeout(100)
  if t.is_visible('#qyes'):t.click('#qyes')
  return t.evaluate('output')
 def load(t,v):
  t.set_input_files('#file9',{'name':'asystent.csv','mimeType':'text/csv','buffer':v.encode()});t.click('#qyes');t.wait_for_timeout(150)
 def seed(t,i):
  t.evaluate("""i=>{records.push({call:'SP'+i+'TEST',own,home,id:'t'+i,time:'2026-03-20T14:00:00.000Z',hz:145500000,band:'2 m',mode:'FM',notes:'Ślesin; łąka',sent:'59',received:'58'});saveJournal(records);renderBook()}""",i)
 seed(a,1);load(d,export(a));seed(d,2);load(a,export(d))
 print(a.inner_text('#msg9'));assert a.evaluate("records.length===2&&records[0].notes==='Ślesin; łąka'")
