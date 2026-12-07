<div align="center">

# ◒ Bolsillo

### Un gasto. Y listo.

Tu gestor de gastos para Android: anota lo que gastas en segundos y descubre dónde se va tu dinero.

![Android 8 o posterior](https://img.shields.io/badge/Android-8%2B-276653?style=flat-square)
![Java](https://img.shields.io/badge/Java-Nativo-276653?style=flat-square)
![Sin conexión](https://img.shields.io/badge/Funciona-sin_conexión-276653?style=flat-square)
![Idioma](https://img.shields.io/badge/Idioma-Español-276653?style=flat-square)

[**Versión 1 · Samsung**](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.2.0-samsung) · [**Versión 2 · Xiaomi**](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.3.0-xiaomi)

</div>

## Elige la versión para tu móvil

**Nuevo en Xiaomi 1.3: historial compartido entre dos móviles con Supabase.** Samsung conserva su entrega 1.2 con Mes, Año y Siempre. Instala la actualización encima de tu app para conservar los gastos.

| | Versión 1 · Samsung | Versión 2 · Xiaomi |
| --- | --- | --- |
| **Móvil de referencia** | Samsung Galaxy S24 | Redmi Note 13 Pro 5G · HyperOS 3 |
| **Versión interna actual** | **1.2**, actualiza desde 1.0 o 1.1 | **1.3**, actualiza desde 1.1 o 1.2 |
| **Funciones** | Mes, Año y Siempre; datos locales | Mes, Año y Siempre; cuenta común y sincronización opcional |
| **Acceso rápido** | Good Lock / RegiStar; también inicio y panel rápido | Inicio y Centro de control, según soporte del sistema |
| **Instalador** | `Bolsillo-Samsung-1.2.apk` | `Bolsillo-Xiaomi-1.3.apk` |
| **Descarga** | [**Descargar para Samsung**](https://github.com/Danielfus06/bolsillo-android/releases/download/v1.2.0-samsung/Bolsillo-Samsung-1.2.apk) | [**Descargar para Xiaomi**](https://github.com/Danielfus06/bolsillo-android/releases/download/v1.3.0-xiaomi/Bolsillo-Xiaomi-1.3.apk) |
| **Instrucciones** | [Guía Samsung S24](entrega/LEEME-Samsung-S24.md) | [Guía Xiaomi / HyperOS 3](entrega/LEEME-Xiaomi-Redmi-Note-13-Pro.md) |
| **Código de la entrega** | [v1.2.0-samsung](https://github.com/Danielfus06/bolsillo-android/tree/v1.2.0-samsung) | [v1.3.0-xiaomi](https://github.com/Danielfus06/bolsillo-android/tree/v1.3.0-xiaomi) |

**Antes de actualizar: [cómo conservar tus gastos](entrega/ACTUALIZAR-SIN-PERDER-GASTOS.md).** No desinstales. Como copia de seguridad usa JSON; el CSV no se importa en Bolsillo.

«Versión 1» y «versión 2» identifican las entregas por marca. La descarga Samsung mantiene la app **1.2** local. La descarga Xiaomi incorpora **1.3**, con el mismo identificador y firma para actualizar sin perder gastos. El código actual de `main` corresponde a 1.3; las etiquetas conservan cada entrega.

Las entregas históricas se conservan: [Samsung original 1.0](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.0.0) y [Xiaomi original 1.1](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.1.0). No se han reemplazado esos APK ni sus etiquetas.

La visibilidad del repositorio no determina el acceso a los gastos: el historial compartido requiere iniciar sesión en la cuenta común de Bolsillo. Sin conectar una cuenta, la app sigue funcionando en modo local.

## Nuevo: Año y Siempre

| Periodo | Total y gráfico por categorías | Evolución y lista |
| --- | --- | --- |
| **Mes** | Gastos del mes seleccionado | Se conservan los últimos seis meses del gráfico y el historial mensual. |
| **Año** | Todos los gastos del año seleccionado | Doce meses, incluidos los que no tienen gastos. Las flechas cambian de año. El listado se agrupa por meses. |
| **Siempre** | Suma de todos los gastos guardados, sin límite de fechas | Gráfico y desglose por años; listado agrupado por año. |

El selector aparece en **Resumen** y **Gastos**. El total histórico incluye los registros antiguos o restaurados: usa la fecha de cada gasto, no la fecha de instalación. Se muestran las fechas del primer y último gasto registrado. Editar o eliminar un gasto actualiza los totales.

<div align="center">
<img src="entrega/Vista-periodos.png" alt="Nuevos resúmenes Año y Siempre de Bolsillo" width="584">

*Capturas reales del emulador con gastos ficticios. Las apps se instalan vacías; al actualizar conservan tus registros.*
</div>

## Qué es Bolsillo

**Xiaomi 1.3: todos los gastos en los dos móviles.** Conecta la misma cuenta desde Ajustes y confirma la incorporación del historial local. Añadir, editar o eliminar se refleja en ambos tras sincronizar. [Cómo activar los gastos compartidos](entrega/COMPARTIR-GASTOS.md) · [Configuración de Supabase](supabase/README.md).

Con la app abierta y conexión, se comprueban novedades cada ocho segundos; al reabrirla se envían los cambios pendientes. No hay un servicio permanente con la app cerrada. Los conflictos entre ediciones simultáneas se resuelven desde **Revisar cambios**.

<div align="center">
<img src="entrega/Compartido-movil-1.png" alt="Primer móvil con el historial compartido sincronizado" width="280">
<img src="entrega/Compartido-movil-2.png" alt="Segundo móvil con el mismo total y gráfico" width="280">

*Dos emuladores independientes con el mismo historial. Datos ficticios y servidor local de pruebas.*
</div>

Bolsillo nace de una idea sencilla: registrar un gasto debería llevar unos segundos. Abre la app, introduce el importe y el concepto, elige una categoría y confirma. El resumen mensual se actualiza al guardar.

Las dos entregas comparten el registro de gastos, las categorías, los gráficos y las copias de seguridad. Ambas incorporan las vistas anual e histórica y mantienen las guías de acceso rápido para cada marca.

## Qué puedes hacer

| Función | Para qué sirve |
| --- | --- |
| **Accesos Android** | Solicitar un acceso en inicio o el botón Añadir gasto en el panel rápido. |
| **Registro rápido** | Añadir importe en euros, concepto, categoría y fecha, con revisión antes de guardar. |
| **Resumen por periodo** | Consultar el total mensual, anual o histórico. |
| **Gráfico por categorías** | Ver el reparto del gasto y el porcentaje de cada categoría. |
| **Evolución** | Comparar seis meses, los doce meses de un año o los años de todo el historial. |
| **Historial** | Buscar por concepto, filtrar por categoría y editar o eliminar movimientos. |
| **Gastos compartidos · Xiaomi 1.3** | Una cuenta común, cambios pendientes sin conexión y revisión de conflictos. |
| **Copias de seguridad** | Exportar y restaurar gastos mediante archivos JSON. |
| **Exportación CSV** | Llevar tus movimientos a una hoja de cálculo. |

Las nueve categorías de ambas versiones son: comida y bebida, compras, transporte, hogar, ocio, salud, viajes, suscripciones y otros.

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
2. Descarga el APK de tu marca (**Samsung 1.2** o **Xiaomi 1.3**) en la tabla de arriba y pásalo al móvil.
3. Abre el APK y elige **Actualizar**, sin desinstalar ni borrar datos.
4. Abre Bolsillo y comprueba tus gastos. En **Resumen → Siempre** puedes ver el total acumulado.

Normalmente no necesitas importar nada: la actualización conserva la base de datos. **Restaurar copia** sirve para recuperar el JSON si cambias de teléfono o necesitas recuperar una copia. El CSV sirve para hojas de cálculo y no se puede restaurar en Bolsillo.

Si Android rechaza la actualización, no desinstales para forzarla: conserva la copia y comprueba el mensaje. Consulta la [guía de actualización](entrega/ACTUALIZAR-SIN-PERDER-GASTOS.md).

## Tus datos se quedan contigo

- Los gastos se guardan en una base de datos SQLite dentro del móvil.
- Sin conectar una cuenta, el historial sigue siendo local. Xiaomi 1.3 solicita Internet para la sincronización opcional.
- No incluye conexión con Notion. Al vincular la cuenta en Xiaomi 1.3, los gastos se guardan también en Supabase y se comparten con los móviles de esa cuenta.
- Las copias se crean manualmente desde **Ajustes → Guardar copia de seguridad**.
- Al restaurar, se añaden los gastos nuevos y se conservan los existentes con el mismo identificador.

**Desinstalar la app o borrar sus datos elimina el historial local.** Guarda una copia antes de hacerlo. El JSON permite restaurar; el CSV sirve para consultar en una hoja de cálculo.

## Estado del proyecto

**Dos entregas actualizadas:** versión 1 · Samsung y versión 2 · Xiaomi, Samsung con app **1.2** local y Xiaomi con app **1.3** y sincronización opcional, interfaz en español, moneda EUR y categorías fijas. Compatible con Android 8 o posterior y compilada contra Android API 35.

Se han comprobado en un emulador Android el registro, la confirmación, los gráficos, la persistencia tras cerrar la app, la edición sin duplicados, la eliminación y la exportación/restauración JSON. También hay pruebas de importes y precisión en céntimos.

El propietario ha confirmado que la app funciona en su Samsung. Las actualizaciones se prueban en un emulador Android: queda verificar la instalación y los accesos en el Redmi Note 13 Pro físico. No se afirma compatibilidad del doble toque trasero con ese modelo ni con todos los teléfonos Android.

## Compilar el proyecto

El proyecto usa Java y las herramientas del Android SDK directamente, sin Gradle ni bibliotecas externas de ejecución.

Necesitas Windows, PowerShell, un JDK compatible, Android SDK Build Tools **35.0.0** y la plataforma **android-35**. El script utiliza el JDK incluido en Android Studio.

La rama `main` contiene el código más reciente y la documentación de ambas entregas. Para reproducir una entrega concreta, usa su etiqueta: `v1.2.0-samsung` para Samsung o `v1.3.0-xiaomi` para Xiaomi; las etiquetas anteriores conservan el código original.

1. Clona el repositorio.
2. Ajusta las variables `$sdk` y `$jdk` al principio de `build.ps1` a las rutas de tu equipo.
3. Prepara la configuración pública local indicada en [supabase/README.md](supabase/README.md).
4. Ejecuta desde la raíz del proyecto:

```powershell
.\build.ps1
```

El script actual genera `entrega/Bolsillo-1.3.apk` y `entrega/Bolsillo-Xiaomi-1.3.apk`. Requiere `.private/supabase-public.json` con `url` HTTPS y `publishable_key`; consulta la guía de Supabase. La entrega Samsung 1.2 se conserva en su etiqueta. En la primera compilación se crea una clave local en `.private/`. Esa carpeta está excluida de Git: consérvala de forma privada para poder firmar futuras actualizaciones con la misma clave. Una compilación con otra clave no puede actualizar directamente la aplicación ya instalada desde las versiones de este repositorio.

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
