# Actualizar Bolsillo sin perder tus gastos

**Si usas Samsung 1.2 o 1.6**, guarda una copia JSON y abre Bolsillo-Samsung-1.7.apk. Pulsa **Actualizar**. No necesitas cuenta ni Supabase.

**Si ya usas Xiaomi 1.5 o 1.6**, guarda una copia JSON y abre el APK 1.7 en cada móvil. Pulsa **Actualizar** sin desinstalar. No necesitas repetir ningún paso de Supabase. En **Ajustes → Apariencia**, pulsa el botón del tema actual y elige **Modo claro**, **Modo oscuro** o **Predeterminado del dispositivo**. Esta última opción sigue a Android y viene seleccionada al instalar o actualizar desde 1.6. La elección se guarda en cada móvil. Para editar o eliminar, toca la fila del movimiento marcada con un lápiz.


**No desinstales la app ni borres sus datos.** Las actualizaciones 1.7 de ambas marcas conservan el mismo identificador y firma que las versiones anteriores, y conservan la base de datos local.

## Pasos recomendados

1. En la app que ya tienes, entra en **Ajustes → Guardar copia de seguridad**.
2. Guarda el archivo `.json` en una carpeta que puedas encontrar. Puedes copiarlo también al ordenador. Este archivo contiene los datos de tus gastos.
3. Descarga el APK actual de tu marca desde el mismo repositorio:
   - [Samsung](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.7.0-samsung): `Bolsillo-Samsung-1.7.apk`.
   - [Xiaomi](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.7.0-xiaomi): `Bolsillo-Xiaomi-1.7.apk`.
4. Abre el APK en el móvil y acepta **Actualizar**. No desinstales antes la versión anterior.
5. Abre Bolsillo y comprueba **Resumen → Siempre** y **Movimientos → Siempre**. Deberías encontrar los registros que ya tenías.

**Normalmente no tendrás que importar nada.** Android conserva los datos de la app cuando se instala una actualización compatible encima. La copia JSON es un respaldo adicional y también sirve si cambias de teléfono.

## ¿JSON o CSV?

| Archivo | Para qué sirve |
| --- | --- |
| **Copia JSON** | Restaurar tus gastos desde **Ajustes → Restaurar copia**. Conserva los identificadores, importes, categorías y fechas. |
| **Exportación CSV** | Consultar los gastos en Excel u otra hoja de cálculo. Bolsillo no ofrece importación CSV. |

Si ya exportaste un CSV, conserva ese archivo, pero crea también la copia JSON desde la app actual antes de actualizar.

## Cuándo restaurar la copia

Si cambias de móvil o necesitas recuperar los datos, usa **Ajustes → Restaurar copia** y elige el JSON. La restauración añade los gastos cuyos identificadores no estén ya guardados. No duplica registros con el mismo identificador ni sustituye las ediciones existentes.

Si la actualización falla, **no desinstales para resolverlo**: conserva la app actual y el JSON, y comprueba el mensaje de Android. Desinstalar o borrar datos sí elimina el historial local.

## Las nuevas vistas

- **Mes:** total mensual y gráfico de los últimos seis meses.
- **Año:** total del año elegido, gráfico por categorías y desglose de enero a diciembre; usa las flechas para cambiar de año.
- **Siempre:** suma de todos tus gastos registrados y desglose por años. Incluye los datos antiguos y los restaurados, aunque su fecha sea anterior a la instalación actual.

Las mismas opciones están en el listado **Movimientos** de ambas ediciones, con búsqueda y filtro por categoría. «Siempre» representa los gastos que has guardado en Bolsillo; no depende de la fecha en que descargaste la app.

## Compartir desde Xiaomi 1.7

Actualizar no sube tus datos por sí solo. La incorporación al historial común se confirma después de iniciar sesión desde Ajustes. Usa la misma cuenta en ambos móviles y sigue la [guía de gastos compartidos](COMPARTIR-GASTOS.md). No importes la copia JSON si tus gastos ya aparecen tras actualizar.

## Ingresos y balance

La actualización 1.4 añade ingresos y balance a Mes, Año y Siempre. Consulta la [guía de ingresos](INGRESOS-Y-BALANCE.md) para actualizar Supabase, instalar en los dos móviles y conservar el historial. En Resumen puedes elegir Balance, Gastos o Ingresos; el listado se llama Movimientos.

## Categorías por persona en 1.5

Si ya utilizabas la versión 1.5, no necesitas ejecutar nada. Para instalar desde una versión anterior con 002 ya aplicado, ejecuta [003_income_people.sql](../supabase/003_income_people.sql) una vez después de 002, sin repetir migraciones anteriores. Los nuevos botones son Nómina Jesús, Nómina Ivana, Extra Jesús y Extra Ivana. Los registros anteriores quedan sin asignar hasta que los edites.
