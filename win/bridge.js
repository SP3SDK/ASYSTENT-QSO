;(()=>{
const bridge=window.desktop121
let stream,ctx,source,proc,seq=0
function stop(){
 seq++;if(proc){proc.onaudioprocess=null;proc.disconnect();proc=null}
 if(source){source.disconnect();source=null}
 stream?.getTracks().forEach(x=>x.stop());stream=null
 ctx?.close();ctx=null;bridge.radio('stop')
}
async function choices(){
 try{
 let inputs=(await navigator.mediaDevices.enumerateDevices()).filter(x=>x.kind==='audioinput')
 for(let id of ['audioCW','audioTV']){
 let o=document.getElementById(id);if(!o)continue
 let selected=o.value;o.length=1
 inputs.forEach((v,i)=>{if(v.deviceId)o.add(new Option(v.label||'Wejście '+(i+1),v.deviceId))})
 if(inputs.some(v=>v.deviceId===selected))o.value=selected
 }
 }catch{}
}
document.addEventListener('DOMContentLoaded',()=>{choices();navigator.mediaDevices?.addEventListener('devicechange',choices)})
async function listen(cw){
 stop();const token=seq
 try{
 let pick=document.getElementById(cw?'audioCW':'audioTV').value
 let st=await navigator.mediaDevices.getUserMedia({audio:{...(pick?{deviceId:{exact:pick}}:{}),autoGainControl:false,noiseSuppression:false,echoCancellation:false},video:false})
 if(token!==seq){st.getTracks().forEach(x=>x.stop());return}
 stream=st;choices()
 ctx=new AudioContext({sampleRate:48000});await ctx.resume()
 if(token!==seq)return
 source=ctx.createMediaStreamSource(stream);proc=ctx.createScriptProcessor(4096,1,1)
 if(!cw){bridge.radio('start');window.rxStarted()}
 let a=new Int16Array(4608),i=0
 proc.onaudioprocess=e=>{
 if(token!==seq)return
 for(let v of e.inputBuffer.getChannelData(0)){
 a[i++]=Math.max(-32768,Math.min(32767,Math.round(v*32767)))
 if(i===a.length){if(cw)window.cwFrame(a);else bridge.radio(new Uint8Array(a.buffer));i=0;a=new Int16Array(4608)}
 }}
 source.connect(proc);proc.connect(ctx.destination)
 stream.getAudioTracks()[0].onended=()=>{if(token===seq)window.rxError('Odłączono wejście audio.')}
 }catch{if(token===seq){stop();window.rxError('Sprawdź wejście audio i uprawnienia Windows.')}}
}
bridge.receive(([k,...a])=>{if(k==='P')window.rxProgress(...a);else if(k==='D')window.rxComplete(...a);else window.rxError('Błąd dekodera SSTV.')})
async function save(k,v){
 const ok=await bridge.exportFile(k,v)
 if(ok===null)return
 if(ok&&k==='adi')window.saved11()
 else question('Asystent QSO','',ok?'Zapisano plik.':'Błąd zapisu pliku.')
}
window.NativeQSO={
 read:()=>bridge.call('read'),write:v=>bridge.call('write',v),csv:t=>save('csv',t),adi:t=>save('adi',t),
 stations:()=>bridge.call('stations'),updateStations:async()=>window.updated11(await bridge.update()),
 storePhoto:v=>bridge.call('photo',v),loadPhoto:n=>bridge.call('image',n),getImage:n=>bridge.call('image',n),removePhoto:()=>{},clearCamera:()=>{},
 picture:n=>save('png',n),modern:()=>false,compass:on=>{if(on)setTimeout(()=>window.heading11(null),40)},
 locate:()=>window.positionResult(),cw:()=>listen(true),listen:()=>listen(false),stop
}
document.addEventListener('visibilitychange',()=>{if(document.hidden)window.pauseRX?.()})
})()
