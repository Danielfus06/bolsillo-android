"""Run with Bolsillo 1.1 on the disposable emulator-5554, never a real phone.

The tile must first be added through Settings > Add to quick panel. This test
does not alter expenses. It opens the tile from the summary and checks that a
partly written expense is preserved. UI labels use the app's Spanish locale.
"""
import time
from android_flow import adb, tree, click, type_in, assert_text

TILE = 'es.bolsillo.app/.AddExpenseTileService'

def main():
    assert 'custom(' + TILE + ')' in adb('shell', 'settings', 'get', 'secure', 'sysui_qs_tiles'), 'Add the tile before running'
    adb('shell', 'am', 'force-stop', 'es.bolsillo.app')
    adb('shell', 'am', 'start', '-n', 'es.bolsillo.app/.MainActivity')
    type_in('0,00', '8.00')
    type_in('¿En qué has gastado?', 'Borrador')
    click('◴ Resumen')
    assert_text('Tu mes, de un vistazo.')
    adb('shell', 'cmd', 'statusbar', 'expand-settings')
    time.sleep(2)
    adb('shell', 'cmd', 'statusbar', 'click-tile', TILE)
    for _ in range(6):
        time.sleep(2)
        if any('Un gasto. Y listo.' in n.get('text', '') for n in tree().iter('node')):
            break
    else:
        raise AssertionError('Tile did not open the form')
    assert_text('Borrador')
    assert_text('8.00')
    click('⚙ Ajustes')
    click('Cambiar teléfono')
    click('Xiaomi / Redmi')
    assert_text('Redmi Note 13 Pro 5G')
    assert_text('HyperOS 3')
    adb('shell', 'am', 'force-stop', 'es.bolsillo.app')
    print('PASS: quick tile opens form, keeps draft, Xiaomi guide available; no expenses changed')

if __name__ == '__main__':
    main()
