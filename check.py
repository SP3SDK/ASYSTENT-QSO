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
 c('change');t.select_option('#cat8','3');c('all8');t.click('#identity > button.primary')
 assert t.locator('#bands button:visible').count()==12
 t.fill('#call','SP0TEST');t.fill('#otherGrid','KO01NJ');c('dir14');print(t.inner_text('#distance11'));c('return11');c('openBook')
 def load(data):
  c('adiIn');t.set_input_files('#file11',{'name':'test.adi','mimeType':'text/plain','buffer':data.encode()});t.wait_for_timeout(250);print(t.inner_text('#body11')[:125])
 sample='<EOH><CALL:5>DL1AB<QSO_DATE:8>20260324<TIME_ON:4>1015<FREQ:6>14.074<MODE:3>FT8<RST_SENT:3>-09<RST_RCVD:3>+05<EOR><CALL:5>SP2AB<QSO_DATE:8>20260325<TIME_ON:4>1115<BAND:2>2m<MODE:2>FM<EOR>'
 load(sample);c('confirm11');c('qyes');c('exit11');c('adiOut');c('preview11');c('save11');c('exit11');data=t.evaluate('data');print(data[:230]);load(data);assert 'Duplikаты'.replace('аты','aty')+' · 2' in t.inner_text('#body11')
 t.reload();t.wait_for_timeout(300);assert t.evaluate('records.length')==2
 assert not errors,errors
 c('change');c('status15');c('update15');t.evaluate('NativeQSO.updateStations=()=>{NativeQSO.stations=()=>JSON.stringify({date:Date.now(),items:{SP0TEST:"Radom"}});updated11(true)}');c('yes15');assert 'Zaktualizowano' in t.inner_text('#out15')
 t.click('#identity > button.primary');t.fill('#call','SP0TEST');c('lookup');assert 'Radom' in t.inner_text('#town')
 c('openBook');c('adiOut');t.select_option('#scope11',index=3);c('preview11');c('qyes');assert not t.locator('#save11').count();c('exit11')
 load(sample.replace('-09','-10')+'<CALL:2>XX<EOR>');assert 'Różnice · 1' in t.inner_text('#body11')
 assert not errors,errors
 c('exit11');c('closeBook');t.fill('#call','DL1AB');assert t.is_visible('#history121');c('history121');assert t.locator('.day9').count()==1
 c('clearDate9');t.fill('#find121','AB');assert t.locator('.day9').count()==2
 t.select_option('#mode121','FT8');assert t.locator('.day9').count()==1
 c('clearDate9');t.select_option('#band121','2 m');assert t.locator('.day9').count()==1
 c('clearDate9')
 data=t.evaluate(r"""()=> '\ufeff'+[cols9,...records.map(line9)].map(r=>r.map(quote9).join(';')).join('\r\n')""")
 t.set_input_files('#file9',{'name':'test.csv','mimeType':'text/csv','buffer':data.replace('-09','-10').encode()});t.wait_for_timeout(200)
 print(t.inner_text('#msg9'));assert 'Różnice · 1' in t.inner_text('#msg9');assert t.is_visible('#diff121')
 assert not errors,errors
