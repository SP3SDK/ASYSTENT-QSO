const {contextBridge,ipcRenderer:ipc}=require('electron')
contextBridge.exposeInMainWorld('desktop121',{
 call:(k,v)=>ipc.sendSync('data',k,v),
 exportFile:(k,v)=>ipc.invoke('export',k,v),
 update:()=>ipc.invoke('update'),
 radio:v=>ipc.send('radio',v),
 receive:f=>ipc.on('frame',(_,v)=>f(v))
})
