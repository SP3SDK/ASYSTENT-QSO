from pathlib import Path as P
s=P('assets/index.html').read_text()
s=s.replace('<script>', '<script>'+P('win/bridge.js').read_text()+'</script><script>',1)
for id,key in [('cwStation','audioCW'),('setup10','audioTV')]:
 pos=s.index('>',s.index('id="'+id+'"'))+1 if id=='setup10' else s.index('<p id="cwStation"')
 s=s[:pos]+'<label>Źródło dźwięku<select style="width:100%" id="'+key+'"><option value="">Domyślne wejście Windows</option></select></label>'+s[pos:]
s=s.replace('id="gps12"','hidden id="gps12"').replace('id="camera12"','hidden id="camera12"').replace('Przyłóż telefon do głośnika radia','Wybierz wejście odbiornika lub mikrofon').replace('Brak odczytu kompasu. Sprawdź dostępność magnetometru.','Na komputerze dostępny jest azymut z QTH.').replace('Zapisz PNG w galerii','Zapisz PNG na komputerze').replace('Android System WebView','program').replace('Nasłuch CW · mikrofon','Nasłuch CW · wejście audio')
s=s.replace('</html>', '''<style>@media(min-width:850px){#book{width:min(90vw,820px)}#book .day9>details{padding:10px}#bookbar{max-width:1070px}}#camera12,#gps12{display:none!important}</style></html>''')
P('win/index.html').write_text(s)
