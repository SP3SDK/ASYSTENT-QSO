const {app,BrowserWindow,session,ipcMain,dialog,shell}=require('electron')
const fs=require('fs'),path=require('path'),crypto=require('crypto')
const {spawn}=require('child_process'),{createInterface}=require('readline')
const root=app.getPath('userData'),location=n=>path.join(root,n)
let win,radio
if(!app.requestSingleInstanceLock()){app.quit()}else{
app.on('second-instance',()=>{if(win){win.restore();win.focus()}})
app.whenReady().then(()=>{
 fs.mkdirSync(root,{recursive:true})
 win=new BrowserWindow({width:1150,height:840,minWidth:380,minHeight:500,autoHideMenuBar:true,icon:path.join(__dirname,'icon.ico'),webPreferences:{preload:path.join(__dirname,'preload.js'),contextIsolation:true,nodeIntegration:false,sandbox:true,devTools:false}})
 win.removeMenu()
 const isLocal=(wc,p,d)=>wc===win.webContents&&p==='media'&&!d.mediaTypes?.includes('video')
 session.defaultSession.setPermissionCheckHandler((wc,p)=>wc===win.webContents&&p==='media')
 session.defaultSession.setPermissionRequestHandler((wc,p,cb,d)=>cb(isLocal(wc,p,d)))
 function external(url){
 try{let u=new URL(url)
 if(url==='mailto:sp3sdk@gmail.com'||u.protocol==='https:'&&['github.com','www.qrz.com','www.hamqth.com','www.openstreetmap.org','eli.gov.pl','www.iaru-r1.org','www.geonames.org','buycoffee.to'].includes(u.hostname)){
 if(dialog.showMessageBoxSync(win,{title:'Asystent QSO',message:'Otworzyć zewnętrzny adres?',detail:url,buttons:['Anuluj','Otwórz']})===1)shell.openExternal(url)
 }}catch{}
 }
 win.webContents.setWindowOpenHandler(({url})=>{external(url);return {action:'deny'}})
 win.webContents.on('will-navigate',(e,url)=>{e.preventDefault();external(url)})
 win.webContents.on('will-attach-webview',e=>e.preventDefault())
 win.on('closed',()=>{radio?.kill();app.quit()})
 win.loadFile(path.join(__dirname,'index.html'))
})
}
function atomic(name,value){
 const f=location(name),tmp=f+'.new'
 fs.writeFileSync(tmp,value,{flush:true})
 if(fs.existsSync(f))fs.copyFileSync(f,f+'.bak')
 fs.renameSync(tmp,f)
}
const image=v=>typeof v==='string'&&/^[a-f0-9-]{36}\.(png|jpg)$/.test(v)
ipcMain.on('data',(e,k,v)=>{
 try{
 if(k==='read'||k==='stations'){
 let f=location(k==='read'?'journal.json':'uke.json')
 e.returnValue=fs.existsSync(f)?fs.readFileSync(f,'utf8'):(k==='read'?'[]':'');return}
 if(k==='write'&&v.length<=24000000&&Array.isArray(JSON.parse(v))){atomic('journal.json',v);e.returnValue=true;return}
 if(k==='photo'&&v.startsWith('data:image/jpeg;base64,')){let n=crypto.randomUUID()+'.jpg';fs.writeFileSync(location(n),Buffer.from(v.split(',')[1],'base64'));e.returnValue=n;return}
 if(k==='image'&&image(v)){e.returnValue='data:image/'+(v.endsWith('.png')?'png':'jpeg')+';base64,'+fs.readFileSync(location(v),'base64');return}
 e.returnValue=false
 }catch{e.returnValue=k==='read'?'ERROR':false}
})
ipcMain.handle('export',async(_,k,v)=>{
 try{
 if(!['csv','adi','png'].includes(k))return false
 let data=k==='png'?(image(v)?fs.readFileSync(location(v)):null):v
 if(!data)return false
 let result=await dialog.showSaveDialog(win,{defaultPath:'Asystent-QSO.'+k,filters:[{name:k.toUpperCase(),extensions:[k]}]})
 if(result.canceled)return null
 if(!result.filePath.toLowerCase().endsWith('.'+k))return false
 fs.writeFileSync(result.filePath,data,{flush:true});return true
 }catch{return false}
})
ipcMain.handle('update',async()=>{
 try{
 let items={}
 for(let path of ['individuals','clubs','individual_devices','club_devices']){
 let r=await fetch('https://amator.uke.gov.pl/pl/'+path+'/export.csv',{redirect:'error',signal:AbortSignal.timeout(25000)})
 if(!r.ok)return false
 let raw=await r.arrayBuffer();if(raw.byteLength>6000000)return false
 let text=new TextDecoder().decode(raw);if(text.includes('�'))text=new TextDecoder('windows-1250').decode(raw)
 let quote=false,row=[],v='',cols=0,key,city,count=0
 for(let i=0;i<=text.length;i++){
 let ch=text[i]||'\n'
 if(ch==='"'){if(quote&&text[i+1]==='"'){v+=ch;i++}else quote=!quote}
 else if(!quote&&(ch===';'||ch==='\n')){
 row.push(v.trim());v='';if(ch===';')continue
 if(!cols){cols=row.length;key=row.indexOf('call_sign');city=Math.max(row.indexOf('station_location'),row.indexOf('station_city'));if(key<0||city<0)return false}
 else if(row.length===cols){let c=row[key].toUpperCase();if(/^[A-Z0-9/]{3,20}$/.test(c)&&row[city].length<160){items[c]=row[city];count++}}
 else if(row.length!==1||row[0])return false
 row=[]
 }else v+=ch
 }
 if(quote||count<(path==='individuals'?10000:50))return false
 }
 atomic('uke.json',JSON.stringify({date:Date.now(),items}));return true
 }catch{return false}
})
ipcMain.on('radio',(_,v)=>{
 if(v==='stop'){radio?.kill();radio=null;return}
 if(v==='start'){
 radio?.kill()
 const proc=radio=spawn(path.join(__dirname,'jre','bin','java.exe'),['-Xmx96m','-Djava.awt.headless=true','-cp',path.join(__dirname,'classes'),'Radio'],{windowsHide:true})
 proc.stdin.on('error',()=>{})
 function fail(){if(radio===proc&&!win.isDestroyed()){radio=null;win.webContents.send('frame',['error'])}}
 proc.on('error',fail);proc.on('exit',fail)
 createInterface({input:proc.stdout}).on('line',line=>{
 if(proc!==radio||win.isDestroyed())return
 let [k,m,l,h,b]=line.split('|')
 if(k==='D'){try{let n=crypto.randomUUID()+'.png';fs.writeFileSync(location(n),Buffer.from(b,'base64'));win.webContents.send('frame',['D',n,m,Date.now()])}catch{fail();proc.kill()}}
 else win.webContents.send('frame',['P',b,m,+l,+h])
 })
 }else if(v instanceof Uint8Array&&v.length<=65536&&radio)radio.stdin.write(v)
})
