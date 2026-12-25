import math,array
s=array.array('h',[int(14000*math.sin(2*math.pi*i*700/48000)) for i in range(2880)])
z=array.array('h',[0])*2880
with open('sample.raw','wb') as f:
 for word in '-.-. --.- / -.-. --.- / -.. . / ... .--. ...-- ... -.. -.- / --... ...-- / '.split()*5:
  for c in word:
   if c=='/':z.tofile(f);z.tofile(f)
   else:(s*(3 if c=='-' else 1)+z).tofile(f)
  (z*2).tofile(f)
open('full','wb').write(open('sample.raw','rb').read()+bytes(192000))
