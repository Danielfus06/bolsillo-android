<div align="center">

# ◒ Bolsillo

### Tu dinero, a la vista.

Tu registro para Android: anota ingresos y gastos, consulta el balance y comparte el historial entre dos móviles con la entrega Xiaomi.

![Android 8 o posterior](https://img.shields.io/badge/Android-8%2B-244ED6?style=flat-square)
![Java](https://img.shields.io/badge/Java-Nativo-244ED6?style=flat-square)
![Sin conexión](https://img.shields.io/badge/Funciona-sin_conexión-244ED6?style=flat-square)
![Idioma](https://img.shields.io/badge/Idioma-Español-244ED6?style=flat-square)

[**Versión 1 · Samsung**](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.7.0-samsung) · [**Versión 2 · Xiaomi**](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.7.0-xiaomi)

</div>

## Elige la versión para tu móvil

**Samsung y Xiaomi 1.7 comparten diseño, gráficos, ingresos y tres opciones de apariencia.** Samsung guarda el historial en el teléfono. Xiaomi permite compartirlo entre dos móviles. Instala la actualización encima de tu app para conservar los gastos.

| | Versión 1 · Samsung | Versión 2 · Xiaomi |
| --- | --- | --- |
| **Móvil de referencia** | Samsung Galaxy S24 | Redmi Note 13 Pro 5G · HyperOS 3 |
| **Versión interna actual** | **1.7**, actualiza desde 1.0, 1.2 o 1.6 | **1.7**, actualiza desde 1.1 hasta 1.6 |
| **Funciones** | Ingresos, gastos y balance por Mes, Año y Siempre. Datos locales | Ingresos, gastos y balance por Mes, Año y Siempre; cuenta común |
| **Acceso rápido** | Good Lock / RegiStar; también inicio y panel rápido | Inicio y Centro de control, según soporte del sistema |
| **Instalador** | `Bolsillo-Samsung-1.7.apk` | `Bolsillo-Xiaomi-1.7.apk` |
| **Descarga** | [**Descargar para Samsung**](https://github.com/Danielfus06/bolsillo-android/releases/download/v1.7.0-samsung/Bolsillo-Samsung-1.7.apk) | [**Descargar para Xiaomi**](https://github.com/Danielfus06/bolsillo-android/releases/download/v1.7.0-xiaomi/Bolsillo-Xiaomi-1.7.apk) |
| **Instrucciones** | [Guía Samsung S24](entrega/LEEME-Samsung-S24.md) | [Guía Xiaomi / HyperOS 3](entrega/LEEME-Xiaomi-Redmi-Note-13-Pro.md) |
| **Código de la entrega** | [v1.7.0-samsung](https://github.com/Danielfus06/bolsillo-android/tree/v1.7.0-samsung) | [v1.7.0-xiaomi](https://github.com/Danielfus06/bolsillo-android/tree/v1.7.0-xiaomi) |

**Antes de actualizar: [cómo conservar tus gastos](entrega/ACTUALIZAR-SIN-PERDER-GASTOS.md).** No desinstales. Como copia de seguridad usa JSON; el CSV no se importa en Bolsillo.

«Versión 1» y «versión 2» identifican las entregas por marca. La descarga Samsung mantiene la app **1.7** local. La descarga Xiaomi incorpora **1.7**, con el mismo identificador y firma para actualizar sin perder gastos. El código actual de `main` corresponde a 1.7; las etiquetas conservan cada entrega.

Las entregas históricas se conservan: [Samsung original 1.0](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.0.0) y [Xiaomi original 1.1](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.1.0). No se han reemplazado esos APK ni sus etiquetas.

La visibilidad del repositorio no determina el acceso a los gastos: el historial compartido requiere iniciar sesión en la cuenta común de Bolsillo. Sin conectar una cuenta, la app sigue funcionando en modo local.

## Nuevo icono y temas en Bolsillo 1.7

El nuevo icono combina una tarjeta verde menta con un bolsillo blanco sobre azul. Se adapta a la forma de los iconos de tu móvil y admite los iconos temáticos en lanzadores compatibles.

En **Ajustes → Apariencia**, pulsa el botón del tema actual y elige **Modo claro**, **Modo oscuro** o **Predeterminado del dispositivo**. Esta última opción sigue a Android y viene seleccionada al instalar o actualizar desde 1.6. La elección se guarda en cada móvil. En Xiaomi puedes compartir tus movimientos y mantener una apariencia distinta en cada teléfono.

<p align="center">
<img src="entrega/Samsung-Claro-1.7.png" alt="Ajustes de Samsung en modo claro" width="30%">
<img src="entrega/Apariencia-1.7.png" alt="Selector de tema" width="30%">
<img src="entrega/Xiaomi-Oscuro-1.7.png" alt="Ajustes de Xiaomi en modo oscuro" width="30%">
</p>

## Registro y resumen

El importe aparece en primer plano al añadir un movimiento. El resumen muestra el balance del periodo junto a los ingresos y los gastos. Toca una fila con el lápiz en **Movimientos** para editarla o eliminarla.

<p align="center">
<img src="entrega/Registro-1.6.png" alt="Registro rápido de un gasto" width="30%">
<img src="entrega/Balance-1.6.png" alt="Balance con ingresos y gastos por mes" width="30%">
<img src="entrega/Historial-1.6.png" alt="Historial en modo oscuro" width="30%">
</p>

*Capturas de Xiaomi en emuladores con datos ficticios. Desde 1.5 basta con actualizar la aplicación en ambos teléfonos. No hay cambios en Supabase.*

## Samsung Galaxy S24 · Historial personal

En **Añadir → Ingreso**, elige Nómina, Extra, Ventas, Regalos, Reembolsos u Otros ingresos. La app funciona sin conexión ni cuenta. En **Ajustes** encontrarás la guía para abrir Bolsillo con dos toques desde RegiStar. [Descargar la edición local de Samsung](https://github.com/Danielfus06/bolsillo-android/releases/download/v1.7.0-samsung/Bolsillo-Samsung-1.7.apk).

<p align="center">
<img src="entrega/Samsung-Ingreso-1.6.png" alt="Categorías de ingreso personales en Samsung" width="32%">
<img src="entrega/Samsung-Ajustes-1.6.png" alt="Accesos rápidos y guía de RegiStar" width="32%">
</p>

Si vienes de [Samsung 1.2](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.2.0-samsung), instala el APK Samsung sobre tu aplicación actual. Las dos ediciones usan el mismo identificador. Para seguir compartiendo una cuenta de Xiaomi, conserva la edición Xiaomi.

## Xiaomi · Nóminas y extras de Jesús e Ivana

En **Añadir → Ingreso**, las nóminas y extras tienen cuatro botones: **Nómina Jesús**, **Nómina Ivana**, **Extra Jesús** y **Extra Ivana**. Se distinguen también en gráficos, filtros y exportaciones, y siguen sumando al balance común.

<img src="entrega/Ingresos-personas-1.6.png" alt="Cuatro botones: Nómina Jesús, Nómina Ivana, Extra Jesús y Extra Ivana" width="280">

Los ingresos antiguos conservan su importe y fecha. Las categorías anteriores se muestran como **Nómina (sin asignar)** y **Extra (sin asignar)**; puedes asignarlas desde **Movimientos → Ingresos → toca el registro → Editar**.

Si vienes de 1.4 y todavía no tienes las categorías por persona, ejecuta una vez [003_income_people.sql](supabase/003_income_people.sql), después de 002, y actualiza **los dos móviles a 1.7** antes de usarlas. No repitas 001 ni 002. Las versiones anteriores a 1.5 no admiten las nuevas categorías.

## Ingresos y balance

En **Añadir**, elige **Gasto** o **Ingreso**. En Xiaomi, las categorías de ingresos incluyen Nómina Jesús, Nómina Ivana, Extra Jesús, Extra Ivana, Ventas, Regalos, Reembolsos y Otros ingresos.

En **Resumen**, cambia entre **Balance**, **Gastos** e **Ingresos**, manteniendo el selector **Mes / Año / Siempre**. El balance es ingresos menos gastos: **1.000 € − 100 € = 900 €**. Puede ser negativo y se calcula solo con los movimientos del periodo elegido; el balance mensual no arrastra meses anteriores.

[Guía de ingresos y actualización 1.7](entrega/INGRESOS-Y-BALANCE.md). Solo para la sincronización de Xiaomi, actualiza ambos móviles y aplica las migraciones 002 y 003 de Supabase en orden, solo las que te falten para compartir también los ingresos. Se conservan gastos, cuentas y envíos pendientes.

## Mes, Año y Siempre

| Periodo | Total y gráfico por categorías | Evolución y lista |
| --- | --- | --- |
| **Mes** | Ingresos, gastos o balance del mes seleccionado | Se conservan los últimos seis meses del gráfico y el historial mensual. |
| **Año** | Ingresos, gastos o balance del año seleccionado | Doce meses, incluidos los que no tienen gastos. Las flechas cambian de año. El listado se agrupa por meses. |
| **Siempre** | Total histórico de ingresos, gastos o balance | Gráfico y desglose por años; listado agrupado por año. |

En las dos ediciones, el selector aparece en **Resumen** y **Movimientos**. El total histórico incluye los registros antiguos o restaurados: usa la fecha de cada gasto, no la fecha de instalación. Editar o eliminar un gasto actualiza los totales.



## Qué es Bolsillo

**Xiaomi 1.7: todos los ingresos y gastos en los dos móviles.** Conecta la misma cuenta desde Ajustes y confirma la incorporación del historial local. Añadir, editar o eliminar se refleja en ambos tras sincronizar. [Cómo activar los gastos compartidos](entrega/COMPARTIR-GASTOS.md) · [Configuración de Supabase](supabase/README.md).

Con la app abierta y conexión, se comprueban novedades cada ocho segundos; al reabrirla se envían los cambios pendientes. No hay un servicio permanente con la app cerrada. Los conflictos entre ediciones simultáneas se resuelven desde **Revisar cambios**.



Bolsillo nace de una idea sencilla: registrar un gasto debería llevar unos segundos. Abre la app, introduce el importe y el concepto, elige una categoría y confirma. El resumen mensual se actualiza al guardar.

Las dos entregas comparten el registro de gastos, las categorías, los gráficos y las copias de seguridad. Ambas incorporan las vistas anual e histórica y mantienen las guías de acceso rápido para cada marca.

## Qué puedes hacer

| Función | Para qué sirve |
| --- | --- |
| **Accesos Android** | Solicitar un acceso en inicio o el botón Añadir gasto en el panel rápido. |
| **Registro rápido** | Añadir importe en euros, concepto, categoría y fecha, con revisión antes de guardar. |
| **Resumen por periodo** | Consultar el total mensual, anual o histórico; cada edición separa ingresos, gastos y balance. |
| **Gráfico por categorías** | Ver el reparto del gasto y el porcentaje de cada categoría. |
| **Evolución** | Comparar seis meses, los doce meses de un año o los años de todo el historial. |
| **Historial** | Buscar por concepto, filtrar por categoría y editar o eliminar movimientos. |
| **Historial compartido · Xiaomi 1.7** | Una cuenta común, cambios pendientes sin conexión y revisión de conflictos. |
| **Copias de seguridad** | Exportar y restaurar movimientos mediante archivos JSON. |
| **Exportación CSV** | Llevar tus movimientos a una hoja de cálculo. |

Las nueve categorías de gastos de ambas versiones son: comida y bebida, compras, transporte, hogar, ocio, salud, viajes, suscripciones y otros.

## Del acceso rápido al gasto guardado

```mermaid
flowchart LR
    A[Inicio, panel rápido o gesto compatible] --> B[Bolsillo abre el formulario]
    B --> C[Importe y concepto]
    C --> D[Categoría y fecha]
    D --> E[Revisar y guardar]
    E --> F[Resumen actualizado]
```

**Samsung:** el gesto lo detecta **RegiStar**. En un Samsung compatible, se configura desde **Good Lock → RegiStar → Back-Tap action → Double Tap → Open app → Bolsillo**. Los nombres y la disponibilidad pueden variar según One UI y la región. La prueba inicial debe hacerse con la pantalla encendida y el teléfono desbloqueado.

**Xiaomi / Redmi:** desde **Ajustes** de Bolsillo puedes solicitar el acceso de inicio o el botón del panel rápido. La disponibilidad del doble toque trasero y de la acción de abrir una app depende del modelo, la región y MIUI/HyperOS; no se ha confirmado para el Redmi concreto. Consulta la [guía de Xiaomi](entrega/LEEME-Xiaomi-Redmi-Note-13-Pro.md).

## Instalar en tu móvil

1. En tu app actual, guarda una copia desde **Ajustes → Guardar copia de seguridad** (JSON).
2. Descarga el APK de tu marca (**Samsung 1.7** o **Xiaomi 1.7**) en la tabla de arriba y pásalo al móvil.
3. Abre el APK y elige **Actualizar**, sin desinstalar ni borrar datos.
4. Abre Bolsillo y comprueba tus gastos. En **Resumen → Siempre** puedes ver el total acumulado.

Normalmente no necesitas importar nada: la actualización conserva la base de datos. **Restaurar copia** sirve para recuperar el JSON si cambias de teléfono o necesitas recuperar una copia. El CSV sirve para hojas de cálculo y no se puede restaurar en Bolsillo.

Si Android rechaza la actualización, no desinstales para forzarla: conserva la copia y comprueba el mensaje. Consulta la [guía de actualización](entrega/ACTUALIZAR-SIN-PERDER-GASTOS.md).

## Tus datos se quedan contigo

- Los gastos se guardan en una base de datos SQLite dentro del móvil.
- Sin conectar una cuenta, el historial sigue siendo local. Xiaomi 1.7 solicita Internet para la sincronización opcional.
- No incluye conexión con Notion. Al vincular la cuenta en Xiaomi 1.7, los gastos se guardan también en Supabase y se comparten con los móviles de esa cuenta.
- Las copias se crean manualmente desde **Ajustes → Guardar copia de seguridad**.
- Al restaurar, se añaden los gastos nuevos y se conservan los existentes con el mismo identificador.

Las copias JSON de 1.7 conservan ingresos y gastos. También se pueden restaurar copias antiguas de gastos; las categorías por persona requieren 1.5 o posterior. El CSV distingue los movimientos con una columna Tipo.

**Desinstalar la app o borrar sus datos elimina el historial local.** Guarda una copia antes de hacerlo. El JSON permite restaurar; el CSV sirve para consultar en una hoja de cálculo.

## Estado del proyecto

**Dos entregas actualizadas:** versión 1 · Samsung y versión 2 · Xiaomi, Samsung con app **1.7** local y Xiaomi con app **1.7** y sincronización opcional, interfaz en español, moneda EUR y categorías fijas. Compatible con Android 8 o posterior y compilada contra Android API 35.

Se han comprobado en un emulador Android el registro, la confirmación, los gráficos, la persistencia tras cerrar la app, la edición sin duplicados, la eliminación y la exportación/restauración JSON. También hay pruebas de importes y precisión en céntimos.

El propietario ha confirmado que la app funciona en su Samsung. Las actualizaciones se prueban en un emulador Android: queda verificar la instalación y los accesos en el Redmi Note 13 Pro físico. No se afirma compatibilidad del doble toque trasero con ese modelo ni con todos los teléfonos Android.

## Compilar el proyecto

El proyecto usa Java y las herramientas del Android SDK directamente, sin Gradle ni bibliotecas externas de ejecución.

Necesitas Windows, PowerShell, un JDK compatible, Android SDK Build Tools **35.0.0** y la plataforma **android-35**. El script utiliza el JDK incluido en Android Studio.

La rama `main` contiene el código más reciente y la documentación de ambas entregas. Para reproducir una entrega concreta, usa su etiqueta: `v1.7.0-samsung` para Samsung o `v1.7.0-xiaomi` para Xiaomi; las etiquetas anteriores conservan el código original.

1. Clona el repositorio.
2. Ajusta las variables `$sdk` y `$jdk` al principio de `build.ps1` a las rutas de tu equipo.
3. Para Samsung ejecuta `./build.ps1 -Samsung`. Genera `entrega/Bolsillo-Samsung-1.7.apk` sin leer la configuración de Supabase y sin permiso de Internet.
4. Para Xiaomi prepara la configuración pública descrita en [supabase/README.md](supabase/README.md) y ejecuta `./build.ps1`. Genera `entrega/Bolsillo-Xiaomi-1.7.apk` y `entrega/Bolsillo-1.7.apk`.

En la primera compilación se crea una clave local en `.private/`. Esa carpeta está excluida de Git: consérvala de forma privada para poder firmar futuras actualizaciones con la misma clave. Una compilación con otra clave no puede actualizar directamente la aplicación ya instalada desde las versiones de este repositorio.

## Estructura

```text
app/
  AndroidManifest.xml          Configuración Android y acceso de inicio
  res/                         Icono, tema y acceso directo
  src/es/bolsillo/app/
    MainActivity.java          Formulario, resumen, historial y copias
    AddExpenseTileService.java Botón de acceso desde ajustes rápidos
    ExpenseDb.java             Almacenamiento SQLite
    Money.java                 Validación y formato de importes
    BackupCodec.java           Copias JSON v2 y lectura de copias v1
    SyncManager.java           Conexión y sincronización con Supabase
    SessionStore.java          Sesión cifrada con Android Keystore
    PeriodTotals.java          Totales por mes, año e historial completo
entrega/                       Guía y capturas; APK disponible en Releases
tests/                         Pruebas de importes y flujo Android
build.ps1                      Compilación y firma local
AGENTS.md                      Instrucciones de mantenimiento del proyecto
```

## Pruebas

Las comprobaciones de importes se ejecutan automáticamente en GitHub con cada push y pull request. Para ejecutarlas localmente con un JDK en el PATH:

```shell
javac -encoding UTF-8 -d build/tests app/src/es/bolsillo/app/Money.java app/src/es/bolsillo/app/PeriodTotals.java tests/MoneyTest.java tests/PeriodTotalsTest.java
java -cp build/tests MoneyTest
java -cp build/tests PeriodTotalsTest
```

`tests/android_flow.py` prueba la interacción real en `emulator-5554`. Requiere Python, ADB y la app instalada. Ajusta la ruta de ADB del script y úsalo únicamente con un emulador de pruebas vacío: crea, edita y elimina un gasto ficticio.

`tests/android_access.py` comprueba el acceso del panel y la conservación de un formulario sin guardar en el emulador, con el botón previamente añadido. También se verificó manualmente el acceso fijado en la pantalla de inicio y la conservación del gasto de prueba al actualizar desde 1.0.

Las pruebas de periodos cubren cambios de año, meses vacíos, años bisiestos, céntimos, grandes acumulados y gastos antiguos restaurados.

`tests/android_periods.py` comprueba Mes, Año y Siempre, navegación por años, búsqueda del historial y conservación del periodo al girar la pantalla. Requiere un emulador de pruebas fechado en diciembre de 2026 y los seis registros ficticios descritos al comienzo del archivo. Se comprobó también que actualizar desde las entregas 1.0 y 1.1 conserva los gastos, sin desinstalar. Estas comprobaciones se realizaron en emulador, no en los teléfonos físicos.

Las pruebas de sincronización están documentadas en [supabase/README.md](supabase/README.md). Incluyen PostgreSQL aislado, SQLite Android, dos emuladores, reintentos, conflictos, sesiones cifradas y conservación de cambios sin conexión. No se ha utilizado la cuenta real del propietario para estas pruebas.

## Inspiración

El flujo de registro está inspirado en un vídeo de captura rápida de gastos y en [Expense Tracker de Easlo](https://www.easlo.co/templates/expense-tracker). Bolsillo es una implementación independiente para Android; no es una aplicación oficial de Easlo, Notion o Samsung.
