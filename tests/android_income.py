"""UI test on two disposable emulators with test APK and local test server only."""
import time,json
from android_shared import Phone,control

def add_income(p,name,amount):
 p.click('＋ Añadir');p.click('Ingreso');p.type('0,00',amount);p.type('¿De dónde viene el ingreso?',name.replace(' ','%s'));p.click('Revisar ingreso  →');p.click('Guardar')

def summary(p,period='Mes',mode='Balance'):
 p.click('◴ Resumen');p.click(period);p.click(mode)

def main():
 control('reset');a,b=Phone('emulator-5554'),Phone('emulator-5556')
 for p in (a,b):
  # Refuse to clear a production build; only the disposable local test app.
  config=p.adb('shell','dumpsys','package','es.bolsillo.app')
  assert 'DEBUGGABLE' in config
  p.adb('shell','pm','clear','es.bolsillo.app');p.adb('reverse','tcp:18765','tcp:18765');p.adb('shell','input','keyevent','224');p.adb('shell','wm','dismiss-keyguard');p.adb('shell','svc','power','stayon','true');p.adb('emu','power','ac','on');p.adb('shell','am','start','-n','es.bolsillo.app/.MainActivity')
 a.connect();b.connect();print('PASS: both phones connected with empty history',flush=True)
 add_income(a,'Nomina de prueba','1000');summary(b,mode='Ingresos');b.wait('1.000,00');b.wait('1 ingresos registrados')
 b.add('Compra de prueba','100');summary(a);a.wait('900,00');summary(b);b.wait('900,00')
 a.snapshot('income-balance-month.png');b.snapshot('income-balance-second-phone.png');print('PASS: 1000 income - 100 expense = 900 on both phones',flush=True)
 summary(a,'Año');a.wait('900,00');a.snapshot('income-balance-year.png');summary(a,'Siempre');a.wait('900,00')
 summary(a,mode='Gastos');a.wait('100,00');a.wait('1 gastos registrados');a.snapshot('income-expenses.png')
 summary(a,mode='Ingresos');a.wait('1.000,00');a.wait('Nómina Jesús');a.snapshot('income-only.png')
 summary(a,'Año');a.click('Año anterior');a.wait('0,00');a.click('Año siguiente');print('PASS: month/year/all and separate categories',flush=True)
 b.history();b.click('Ingresos');b.wait('Nomina de prueba');assert 'Compra de prueba' not in b.texts()
 b.click('Nomina de prueba');b.click('Editar');b.wait('Editar ingreso');b.click('1000,00');b.adb('shell','input','keyevent','123')
 for _ in range(8):b.adb('shell','input','keyevent','67')
 b.adb('shell','input','text','1200');b.adb('shell','input','keyevent','4');b.click('Revisar ingreso  →');b.click('Guardar');summary(a);a.wait('1.100,00')
 b.history();b.click('Ingresos');b.click('Nomina de prueba');b.click('Eliminar');b.click('Eliminar');summary(a);a.wait('-100,00');a.snapshot('income-negative-balance.png');print('PASS: income edit/delete propagates and negative balance displayed',flush=True)
 control('offline');add_income(a,'Ingreso pendiente','150');a.adb('shell','am','force-stop','es.bolsillo.app');a.adb('shell','am','start','-n','es.bolsillo.app/.MainActivity');summary(a);a.wait('50,00');control('online');summary(b);b.wait('50,00')
 print('PASS: offline income survives restart and synchronizes',flush=True)
 for i,label in enumerate(('Nómina Jesús','Nómina Ivana','Extra Jesús','Extra Ivana')):
  a.click('＋ Añadir');a.click('Ingreso');a.type('0,00','10');a.type('¿De dónde viene el ingreso?','Persona%s'+str(i))
  if i>0:a.click(label)
  if i==0:a.snapshot('income-people-form.png')
  a.click('Revisar ingreso  →');a.wait(label);a.click('Guardar');b.history();b.wait('Persona '+str(i));b.wait(label)
 summary(a,mode='Ingresos');a.wait('190,00');summary(b);b.wait('90,00')
 print('PASS: four person categories saved, synchronized and included in balance; all income UI checks passed',flush=True)

if __name__=='__main__':main()
