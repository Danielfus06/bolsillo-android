"""Disposable emulator-5554 only, dated December 2026.

Load the six-record JSON fixture through the old app before updating:
2024-02-29: 1.50; 2025-12-31: 100; 2026-01-01: 20;
2026-12-02: 30.50 and 0.25; 2027-01-01: 40.
Concepts are 'Prueba periodo 0' through 'Prueba periodo 5'.
No expense is deleted or changed by this test.
"""
import time
from android_flow import adb, tree, click, type_in, assert_text, screenshot

def main():
    assert adb('shell','date','+%Y-%m').strip()=='2026-12', 'Fixture expects December 2026'
    adb('shell','am','force-stop','es.bolsillo.app')
    adb('shell','am','start','-n','es.bolsillo.app/.MainActivity')
    click('◴ Resumen');click('Gastos')
    click('Mes');assert_text('30,75');assert_text('2 gastos registrados')
    click('Año');assert_text('Año 2026');assert_text('50,75');assert_text('3 gastos registrados')
    screenshot('annual-fixture.png')
    click('Año anterior');assert_text('Año 2025');assert_text('100,00');assert_text('1 gastos registrados')
    click('Año anterior');assert_text('Año 2024');assert_text('1,50')
    click('Siempre');assert_text('192,25');assert_text('6 gastos registrados')
    screenshot('all-time-fixture.png')
    click('≡ Movimientos');assert_text('6 movimientos');assert_text('192,25')
    type_in('Buscar concepto…','Prueba%speriodo%s3');assert_text('1 movimientos');assert_text('30,50')
    click('◴ Resumen');click('Gastos');assert_text('192,25')
    click('Año');assert_text('Año 2024')
    click('Año anterior');assert_text('Año 2023');assert_text('0,00');assert_text('0 gastos registrados')
    click('Siempre');assert_text('192,25')
    # Recreating the activity must preserve period and the selected year.
    adb('shell','settings','put','system','accelerometer_rotation','0')
    try:
        adb('shell','settings','put','system','user_rotation','1');time.sleep(2)
        assert_text('Tus gastos.')
    finally:
        adb('shell','settings','put','system','user_rotation','0')
    time.sleep(2)
    assert_text('192,25')
    print('PASS: monthly/annual/all totals, year navigation, leap year, empty year, filtered all-time history, activity recreation')

if __name__=='__main__':
    main()
