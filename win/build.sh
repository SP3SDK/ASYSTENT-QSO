set -eu
python win/prepare.py
A=pack/resources/app
mkdir -p "$A/classes"
javac --release 17 -d "$A/classes" src/xdsopl/robot36/*.java win/Radio.java
cp win/{main.js,preload.js,index.html,package.json,icon.ico} assets/*.txt "$A/"
python - <<'PY'
from pathlib import Path
with open('remove.nsh','w') as f:
 for x in sorted(Path('pack').rglob('*'),key=lambda x:-len(x.parts)):
  name=str(x.relative_to('pack')).replace(chr(36),chr(36)*2).replace('/','\\')
  print(('RMDir' if x.is_dir() else 'Delete')+' "$INSTDIR\\'+name+'"',file=f)
PY
makensis -NOCD -V2 win/setup.nsi
