"""Two disposable emulators, the test APK and tests/sync_server.mjs only.
Never run against a physical phone or production Supabase. All credentials below are fake.
"""
import subprocess,time,re,xml.etree.ElementTree as ET,urllib.request,json
from pathlib import Path
ADB=r'C:\Users\danie\AppData\Local\Android\Sdk\platform-tools\adb.exe'
class Phone:
 def __init__(self,serial):
  assert serial in ('emulator-5554','emulator-5556');self.serial=serial
 def adb(self,*args):return subprocess.check_output([ADB,'-s',self.serial,*args],text=True,encoding='utf-8',errors='replace')
 def tree(self):
  for _ in range(4):
   out=self.adb('shell','uiautomator','dump','/sdcard/shared-test.xml')
   if 'dumped to' in out:
    root=ET.fromstring(self.adb('shell','cat','/sdcard/shared-test.xml'))
    if any(n.get('text')=="System UI isn't responding" for n in root.iter('node')):
     n=next(n for n in root.iter('node') if n.get('text')=='Wait');x,y,r,b=map(int,re.findall(r'\d+',n.get('bounds')));self.adb('shell','input','tap',str((x+r)//2),str((y+b)//2));time.sleep(2);continue
    return root
   time.sleep(1)
  raise AssertionError('No fresh snapshot: '+self.serial)
 def texts(self):return [n.get('text','') for n in self.tree().iter('node')]
 def click(self,label):
  for attempt in range(4):
   nodes=list(self.tree().iter('node'));n=next((n for n in (reversed(nodes) if label in ('Resumen','Movimientos','Ajustes','Añadir') else nodes) if n.get('text','').casefold()==label.casefold() or n.get('content-desc','')==label),None)
   if n is not None:break
   bounds=next(n.get('bounds') for n in nodes if n.get('bounds')!='[0,0][0,0]');x,y,w,h=map(int,re.findall(r'\d+',bounds));self.adb('shell','input','swipe',str(w//2),str(int(h*.8)),str(w//2),str(int(h*.3)),'350');time.sleep(.4)
  assert n is not None, (self.serial,label,[n.get('text') for n in nodes])
  x,y,r,b=map(int,re.findall(r'\d+',n.get('bounds')));self.adb('shell','input','tap',str((x+r)//2),str((y+b)//2));time.sleep(.6)
 def type(self,label,value):self.click(label);self.adb('shell','input','text',value);self.adb('shell','input','keyevent','4')
 def wait(self,text):
  for _ in range(12):
   if any(text in t for t in self.texts()):return
   time.sleep(1)
  raise AssertionError((self.serial,'Missing '+text,self.texts()))
 def connect(self):
  self.click('Ajustes')
  if 'Sincronizar ahora' in self.texts():self.click('Sincronizar ahora');self.wait('Sincronizado');return
  self.click('Conectar cuenta común');self.type('Correo de Bolsillo','prueba@example.invalid');self.type('Contraseña de Bolsillo','SoloPrueba123!');self.click('Entrar');self.wait('Compartir todo el historial');self.click('Compartir historial');self.wait('Sincronizado')
 def add(self,name,amount):
  self.click('Añadir');self.type('0,00',amount);self.type('¿En qué has gastado?',name.replace(' ','%s'));self.click('Revisar gasto  →');self.click('Guardar')
 def history(self):self.click('Movimientos');self.click('Siempre')
 def snapshot(self,name):
  data=subprocess.check_output([ADB,'-s',self.serial,'exec-out','screencap','-p']);Path('analysis',name).write_bytes(data)

def control(action):
 with urllib.request.urlopen('http://127.0.0.1:18765/test/'+action) as r:return json.load(r)

def main():
 a,b=Phone('emulator-5554'),Phone('emulator-5556')
 for p in (a,b):
  p.adb('reverse','tcp:18765','tcp:18765');p.adb('shell','input','keyevent','224');p.adb('shell','wm','dismiss-keyguard');p.adb('shell','svc','power','stayon','true');p.adb('emu','power','ac','on')
  p.adb('shell','am','force-stop','es.bolsillo.app');p.adb('shell','am','start','-n','es.bolsillo.app/.MainActivity')
 a.connect();b.connect();print('PASS: shared login and initial merge',flush=True)
 a.add('Compra movil uno','12.34');b.history();b.wait('Compra movil uno')
 b.add('Compra movil dos','56.78');a.history();a.wait('Compra movil dos');print('PASS: new expenses visible in both directions',flush=True)
 control('offline');a.add('Compra sin red','9.87');a.adb('shell','am','force-stop','es.bolsillo.app');a.adb('shell','am','start','-n','es.bolsillo.app/.MainActivity');a.history();a.wait('Compra sin red')
 b.history();assert 'Compra sin red' not in b.texts();control('online');a.click('Ajustes');a.click('Sincronizar ahora');a.wait('Sincronizado');b.history();b.wait('Compra sin red');print('PASS: offline creation survives restart and later synchronizes',flush=True)
 b.click('Compra movil uno');b.click('Eliminar');b.click('Eliminar');a.history()
 for _ in range(12):
  if 'Compra movil uno' not in a.texts():break
  time.sleep(1)
 assert 'Compra movil uno' not in a.texts();print('PASS: deletion propagates',flush=True)
 for p,name in ((a,'shared-phone-a.png'),(b,'shared-phone-b.png')):
  p.click('Resumen');p.click('Siempre');p.snapshot(name)
  stored=p.adb('shell','run-as','es.bolsillo.app','cat','shared_prefs/session.xml')
  assert 'test-access' not in stored and 'test-refresh' not in stored and 'prueba@example.invalid' not in stored
 assert control('status')['refreshes']>=2
 print('PASS: encrypted sessions and token refresh; all shared UI checks passed',flush=True)

if __name__=='__main__':main()
