from pathlib import Path as P
s=P('base.html').read_text()
s=s.replace('>1.1<','>1.2.1<').replace('QSO 1.1','QSO 1.2.1')
for tag in ["$('gps12')","b","edit","$('fresh')","$('out9')","$('confirm11')"]:
 s=s.replace(tag+'.onclick=()=>{',tag+'.onclick=async()=>{')
for title,action in [('Lokalizacja QSO','Pobierz GPS'),('Zapis obrazu','Zapisz obraz'),('Niezapisane zmiany','Zastąp'),('Niezapisane zmiany','Porzuć zmiany'),('Eksport CSV','Zapisz CSV'),('Import CSV','Dodaj wpisy'),('Import ADIF','Dodaj QSO')]:
 s=s.replace("confirm(",f"await question('{title}','{action}',",1)
s=s.replace("alert(","question('Asystent QSO','',").replace('Porzucić zmiany w formularzu?', 'Czy porzucić zmiany i rozpocząć nowe QSO?')
s=s.replace('<script>',"""<dialog id="question121" style="width:min(92vw,460px);background:#102633;color:#eef8fc;border:1px solid #416377;border-radius:20px"><h2 id="qtitle"></h2><p style="white-space:pre-line" id="qbody"></p><div class="row"><button id="qcancel">Anuluj</button><button class="primary" id="qyes"></button></div></dialog>
<script>
function question(title,action,msg){
 return new Promise(resolve=>{
 const d=$('question121')
 if(d.open)return resolve(false)
 $('qtitle').textContent=title;$('qbody').textContent=msg
 $('qcancel').hidden=!action;$('qyes').textContent=action||'Rozumiem'
 d.returnValue='';d.onclose=()=>resolve(d.returnValue==='yes')
 $('qyes').onclick=()=>d.close('yes');$('qcancel').onclick=()=>d.close()
 d.showModal();$(action?'qcancel':'qyes').focus()
 })
}
""",1).replace("const dialogs=[...","if($('question121').open){$('question121').close();return true} const dialogs=[...")
import json,html
s=s.replace("script-src 'unsafe-inline';","script-src 'unsafe-inline' 'wasm-unsafe-eval'; worker-src blob:;").replace('<div class="group" id="bands">','<button id="enterCW" style="width:100%;margin-bottom:10px;color:#65e8c1" hidden>Nasłuch CW</button><div class="group" id="bands">').replace('function hint(){',"function hint(){$('enterCW').hidden=$('mode').value!=='CW';")
engine=P('cw/engine.js').read_text()+'\n'+P('cw/worker.js').read_text()
s=s.replace('</html>',P('cw/ui.html').read_text().replace('LICENSE121',html.escape(P('assets/GGMorse-LICENSE.txt').read_text())).replace('WORKER121',json.dumps(engine).replace('</','<\\/'))+'</html>')
s=s.replace('<button id="lookup"', '<button hidden id="history121" style="width:100%;margin:8px 0;color:#65e8c1"></button><button id="lookup"',1).replace('<div id="entries">','''<input id="find121" type="search" placeholder="Znak lub fragment znaku" style="width:100%"><div class="row tools9"><select id="band121"><option value="">Pasma</option></select><select id="mode121"><option value="">Emisje</option></select></div><small id="hits121"></small><div id="entries">''')
s=s.replace('function renderBook(focus9){',"""
let limit121=100,exact121=false
function prev121(){
 const c=$('call').value.trim().toUpperCase(),h=$('history121')
 const rows=records.filter(r=>!tvRecord(r)&&r.call===c).sort((a,b)=>b.time.localeCompare(a.time))
 h.hidden=!rows.length
 if(rows.length){
 const r=rows[0];h.textContent='Historia · '+rows.length+' QSO · ostatnie '+r.time.slice(0,10)+' · '+r.band+' '+(r.type||r.mode)+' · '+(r.sent||'—')+' / '+(r.received||'—')+' ›'
 h.onclick=()=>{clear121();exact121=true;$('find121').value=c;$('openBook').click()}
 }
}
function clear121(){for(let k of ['date9','find121','band121','mode121'])$(k).value='';limit121=100;exact121=false}
$('call').addEventListener('input',prev121)
for(let k of ['find121','band121','mode121'])$(k).oninput=()=>{if(k==='find121')exact121=false;limit121=100;renderBook()}
function renderBook(focus9){
 if(focus9)clear121()
 prev121()
 for(let [k,values] of [['band121',bands7],['mode121',[...new Set(records.flatMap(r=>[r.mode,r.type]).filter(Boolean))].sort()]]){
 const el=$(k),old=el.value;el.length=1;for(let v of values)el.add(new Option(v,v));el.value=old||''
 }
 let find=$('find121').value.trim().toUpperCase(),bf=$('band121').value,mf=$('mode121').value,hits=0
""")
s=s.replace("if(!groups.has(day)){","""if(find&&(exact121?r.call!==find:!r.call.includes(find))||bf&&bf!==r.band||mf&&mf!==r.mode&&mf!==r.type)continue
 if(++hits>limit121&&r!==focus9)continue
 if(!groups.has(day)){""",1).replace("if(records.length&&!groups.size)","""$('hits121').textContent='Znaleziono · '+hits+(exact121?' · dokładny znak':'')
 if(hits>limit121)btn('entries','Pokaż kolejne',()=>{limit121+=100;renderBook()})
 if(records.length&&!groups.size)""").replace('Brak wpisów tego dnia.','Brak wpisów dla tych filtrów.').replace("Wszystkie dni","Wyczyść filtry").replace("$('clearDate9').onclick=()=>{$('date9').value='';","$('clearDate9').onclick=()=>{clear121();").replace("function reset(){clearInterval","function reset(){$('history121').hidden=true;clearInterval")
s=s.replace('else conflicts.push(r)','else conflicts.push(r)').replace("if(conflicts.length)msg.textContent+=", """$('diff121')?.remove()
 if(conflicts.length){
 let root=document.createElement('details');root.id='diff121'
 let label=document.createElement('summary');label.textContent='Porównaj różnice · '+conflicts.length;root.append(label);msg.after(root)
 for(let row of conflicts.slice(0,100)){
 let old=index.get(row.id),item=document.createElement('p')
 item.style.whiteSpace='pre-wrap';item.style.overflowWrap='anywhere'
 item.textContent=old.call+' · '+utc7(old.time)+' UTC\\n'+cols9.filter(k=>String(old[k]??'')!==String(row[k]??'')).map(k=>k+' · '+(old[k]||'—')+' → '+(row[k]||'—')).join('\\n')
 root.append(item)
 }
 }
 if(conflicts.length)msg.textContent+=""")
s=s.replace('<a id="coffee11"', '''<p><a href="mailto:sp3sdk@gmail.com">✉ sp3sdk@gmail.com</a></p><p><a href="https://github.com/SP3SDK/ASYSTENT-QSO" rel="noreferrer">GitHub · SP3SDK/ASYSTENT-QSO ↗</a></p><a id="coffee11"''')
s=s.replace("if(!records.length)$('entries')", "if(!records.length)$('entries')")
s=s.replace("function clear7(){restore12();","function clear7(){$('cwText').value='';restore12();")
s=s.replace("if(!conflicts.length)", "if(!conflicts.length)")
s=s.replace("records=next;persistent=true;$('date9').value='';renderBook();msg", "records=next;persistent=true;clear121();renderBook();msg")
s=s.replace("records=next;$('date9').value='';renderBook();say", "records=next;clear121();renderBook();say")
P('assets/index.html').write_text(s)
