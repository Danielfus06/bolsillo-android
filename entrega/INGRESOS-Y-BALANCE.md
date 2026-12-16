# Ingresos, gastos y balance · Xiaomi 1.7

**Si ya usas Xiaomi 1.5 o 1.6**, guarda una copia JSON y abre el APK 1.7 en cada móvil. Pulsa **Actualizar** sin desinstalar. No necesitas repetir ningún paso de Supabase. En **Ajustes → Apariencia**, pulsa el botón del tema actual y elige **Modo claro**, **Modo oscuro** o **Predeterminado del dispositivo**. Esta última opción sigue a Android y viene seleccionada al instalar o actualizar desde 1.6. La elección se guarda en cada móvil. Para editar o eliminar, toca la fila del movimiento marcada con un lápiz.


Ahora puedes registrar dinero que entra, además de lo que gastas. Por ejemplo: **1.000 € de ingresos − 100 € de gastos = 900 € de balance**.

## Añadir un ingreso

1. En **Añadir**, elige **Ingreso**.
2. Introduce el importe, el concepto y la fecha.
3. Elige una categoría: **Nómina Jesús, Nómina Ivana, Extra Jesús, Extra Ivana, Ventas, Regalos, Reembolsos u Otros ingresos**.
4. Pulsa **Revisar ingreso → Guardar**.

Para un gasto, elige **Gasto** y usa las categorías habituales. Introduce siempre un importe positivo; el tipo indica si se suma como ingreso o se resta como gasto. El tipo se elige al crear el movimiento. Para corregir un movimiento creado con el tipo equivocado, elimínalo y vuelve a registrarlo con el tipo correcto.

## Ingresos anteriores y edición

Las nóminas y extras anteriores permanecen **sin asignar**; no se atribuyen automáticamente a ninguna persona. En **Movimientos → Ingresos → Siempre**, toca el registro y pulsa **Editar** para elegir la persona, cambiar importe, concepto o fecha. También puedes eliminarlo. Todo se refleja en el balance compartido.

Actualiza ambos móviles a **1.7** antes de guardar categorías por persona: 1.4 no admite estas categorías. Las copias JSON con las nuevas categorías también requieren 1.5 o posterior.

## Tres vistas en Resumen

| Vista | Qué muestra |
| --- | --- |
| **Balance** | Ingresos menos gastos, con los dos importes separados, un gráfico comparativo y el desglose por periodos. |
| **Gastos** | El total gastado, el reparto por las categorías de siempre y su evolución. Los ingresos no se cuentan como gastos. |
| **Ingresos** | El total ingresado, el reparto por categorías de ingresos y su evolución. |

Todas funcionan con **Mes**, **Año** y **Siempre**:

- **Mes:** balance del mes seleccionado y comparación de los últimos seis meses.
- **Año:** balance del año seleccionado y desglose de enero a diciembre, incluidos los meses vacíos.
- **Siempre:** balance de todos los movimientos guardados y restaurados, con desglose por años.

El balance mensual es la diferencia **de ese mes**; no arrastra el saldo de meses anteriores. El anual hace lo mismo para ese año. Para ver lo que queda sumando todo el historial, usa **Siempre**. Si gastas más de lo que ingresas, el balance aparece negativo. No es una consulta a tu banco: solo incluye los movimientos que hayas registrado.

## Movimientos y dos móviles

En **Movimientos**, filtra por **Todos**, **Gastos** o **Ingresos**, además del periodo, categoría y búsqueda por concepto. Los totales de esa pantalla corresponden a los filtros elegidos. Puedes editar o eliminar tanto ingresos como gastos.

Con la cuenta común ya conectada, los ingresos se comparten igual que los gastos. Instala **1.5 en los dos móviles** para que ambos vean ingresos y balance. La app 1.3 sigue compartiendo gastos, pero no muestra ingresos ni los interpreta como gastos.

## Actualizar sin perder datos

1. Guarda una copia **JSON** desde Ajustes en cada móvil y comprueba los cambios pendientes.
2. En Supabase, ejecuta completo [002_income_balance.sql](../supabase/002_income_balance.sql) en **SQL Editor → New query → Run**, si todavía no lo has hecho. Si ya terminó con `Success`, no necesitas repetirlo. No vuelvas a ejecutar 001.
3. Ejecuta [003_income_people.sql](../supabase/003_income_people.sql) una vez después de 002. No repitas 001 ni 002 si ya estaban aplicados.
4. Instala `Bolsillo-Xiaomi-1.7.apk` encima de la app actual, **sin desinstalar ni borrar datos**.
5. Se conservan los gastos existentes, la cuenta vinculada, la sesión y los envíos pendientes. Los movimientos antiguos siguen siendo gastos.
6. Comprueba **Resumen → Siempre → Balance** y el estado de sincronización en ambos móviles.

## Copias y exportación

Las copias JSON nuevas incluyen el tipo de cada movimiento y permiten restaurar ingresos y gastos. La versión 1.5 también lee tus copias JSON antiguas, que contienen solo gastos. Las apps anteriores no pueden restaurar las copias nuevas: utiliza 1.5 o posterior cuando incluyan categorías por persona.

El CSV incluye una columna **Tipo** para distinguir ingresos de gastos. Es una exportación para hojas de cálculo; no se importa en Bolsillo. Actualizar normalmente no requiere restaurar ni importar ningún archivo.

## Comprobaciones

Pruebas de importes y balance por mes, año e historial completo, balances negativos, meses vacíos, categorías y céntimos. La migración del servidor se comprueba con gastos y recibos de operaciones ya existentes. En Android se comprueba la actualización desde los esquemas locales anteriores, los envíos pendientes, los ingresos compartidos y las copias JSON antiguas y nuevas.

Las pruebas usan datos ficticios y un servidor local con la misma migración PostgreSQL. El nuevo punto de conexión del Supabase real se ha comprobado sin sesión y deniega el acceso. La prueba final con vuestra cuenta se realiza al abrir la actualización en los móviles; no se ha utilizado vuestra contraseña ni vuestros movimientos durante el desarrollo.
