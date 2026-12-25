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
 t.evaluate("choose('40 m');set(7030000)")
 t.screenshot(path='docs/radio.png')
 t.on('console',lambda m:print(m.text[:110]) if m.type=='error' else None)
 t.evaluate('NativeQSO.cw=()=>window.ready121=true;NativeQSO.stop=()=>{}')
 t.select_option('#mode','CW');c('enterCW');c('cwStart');c('qyes');t.wait_for_timeout(650);print(t.inner_text('#cwMsg'));assert t.evaluate('!!window.ready121')
 import base64
 audio=Path('full').read_bytes()
 for i in range(0,len(audio),921600):
  t.evaluate("""b=>{let a=new Int16Array(Uint8Array.from(atob(b),c=>c.charCodeAt(0)).buffer);for(let i=0;i+4608<=a.length;i+=4608)cwFrame(a.slice(i,i+4608))}""",base64.b64encode(audio[i:i+921600]).decode())
 t.wait_for_timeout(1100);print(t.input_value('#cwText')[:120]);print(t.inner_text('#cwStats'));assert 'SP3SDK 73' in t.input_value('#cwText')
 t.screenshot(path='docs/cw.png');c('cwNote');assert 'SP3SDK' in t.input_value('#notes')

 t.evaluate("dirty7=true");c('fresh');t.screenshot(path='docs/komunikat.png');c('qcancel')
 t.evaluate('''()=>{records=Array.from({length:3},(_,i)=>({own,home,id:String(i),call:'SP0TEST',band:'2 m',hz:145500000,mode:'FM',sent:'59',received:'58',time:'2026-03-20T14:0'+i+':00.000Z'}));renderBook()}''')
 c('openBook');t.screenshot(path='docs/dziennik.png')
 c('closeBook');c('author11');assert 'sp3sdk@gmail.com' in t.inner_text('#about11');assert 'SP3SDK/ASYSTENT-QSO' in t.inner_text('#about11')
