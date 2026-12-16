import subprocess,time,xml.etree.ElementTree as ET,re
from pathlib import Path
ADB=r'C:\Users\danie\AppData\Local\Android\Sdk\platform-tools\adb.exe'
def adb(*args):
 return subprocess.check_output([ADB,'-s','emulator-5554',*args],text=True,encoding='utf-8',errors='replace')
def tree():
 for _ in range(4):
  result=adb('shell','uiautomator','dump','/sdcard/flow.xml')
  if 'dumped to' in result:
   return ET.fromstring(adb('shell','cat','/sdcard/flow.xml'))
  time.sleep(1)
 raise AssertionError('No fresh UI snapshot; refusing to reuse stale coordinates')
def click(label):
 match=None
 for _ in range(4):
  nodes=list(tree().iter('node'))
  match=next((n for n in (reversed(nodes) if label in ('Resumen','Movimientos','Ajustes','Añadir') else nodes) if n.get('text','').casefold()==label.casefold() or n.get('content-desc')==label),None)
  if match is not None:break
  if label.startswith('Revisar '):adb('shell','input','swipe','500','1800','500','800','350')
  time.sleep(1)
 if match is None: raise AssertionError('Missing: '+label+' / '+str([n.get('text') for n in nodes]))
 x1,y1,x2,y2=map(int,re.findall(r'\d+',match.get('bounds')))
 adb('shell','input','tap',str((x1+x2)//2),str((y1+y2)//2));time.sleep(.8)
def type_in(label,value):
 click(label);adb('shell','input','text',value);adb('shell','input','keyevent','4');time.sleep(.3)
def assert_text(value):
 nodes=list(tree().iter('node'))
 assert any(value in n.get('text','') for n in nodes),value
def screenshot(name):
 adb('shell','screencap','-p','/sdcard/test.png');adb('pull','/sdcard/test.png',str(Path('analysis')/name))
def main():
 adb('shell','am','force-stop','es.bolsillo.app');adb('shell','am','start','-n','es.bolsillo.app/.MainActivity')
 type_in('0,00','12.50');type_in('¿En qué has gastado?','Cafe')
 click('Revisar gasto  →');assert_text('¿Guardamos este gasto?');assert_text('12,50');click('Guardar');click('Gastos')
 assert_text('12,50');assert_text('1 gasto registrado');screenshot('summary-test.png')
 adb('shell','am','force-stop','es.bolsillo.app');adb('shell','am','start','-n','es.bolsillo.app/.MainActivity');time.sleep(.5)
 assert_text('¿En qué has gastado?');click('Resumen');click('Gastos');assert_text('12,50');assert_text('1 gasto registrado')
 click('Movimientos');assert_text('Cafe');click('Cafe');click('Editar');assert_text('Editar gasto')
 click('12,50');adb('shell','input','keyevent','123');adb('shell','input','keyevent','67');adb('shell','input','keyevent','67');adb('shell','input','keyevent','67');adb('shell','input','keyevent','67');adb('shell','input','keyevent','67');adb('shell','input','text','15.75');adb('shell','input','keyevent','4')
 click('Revisar gasto  →');assert_text('15,75');click('Guardar');click('Gastos');assert_text('15,75');assert_text('1 gasto registrado')
 click('Movimientos');click('Cafe');click('Eliminar');click('Cancelar');assert_text('Cafe');click('Cafe');click('Eliminar');click('Eliminar');assert_text('0 movimientos')
 print('PASS: create, confirm, chart, persistence after restart, quick launch, edit without duplicate, cancel deletion, delete')

if __name__ == "__main__":
 main()
