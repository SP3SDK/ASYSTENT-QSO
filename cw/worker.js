let engine,ptr
onmessage=async e=>{
 if(typeof e.data==='number'){engine=await CWEngine();ptr=engine._begin(e.data);postMessage({ready:true});return}
 let a=e.data,text='',peak=0
 for(let i=0;i<a.length;i+=1536){
 engine.HEAP16.set(a.subarray(i,i+1536),ptr>>1)
 text+=engine.UTF8ToString(engine._processCW())
 }
 for(let n of a)peak=Math.max(peak,Math.abs(n))
 postMessage({text,hz:engine._pitch(),speed:engine._speed(),level:Math.sqrt(peak/32768)})
}
