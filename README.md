<div align="center">

# ◒ Bolsillo

### Un gasto. Y listo.

Tu gestor de gastos para Android: anota lo que gastas en segundos y descubre dónde se va tu dinero.

![Android 8 o posterior](https://img.shields.io/badge/Android-8%2B-276653?style=flat-square)
![Java](https://img.shields.io/badge/Java-Nativo-276653?style=flat-square)
![Sin conexión](https://img.shields.io/badge/Funciona-sin_conexión-276653?style=flat-square)
![Idioma](https://img.shields.io/badge/Idioma-Español-276653?style=flat-square)

[**Versión 1 · Samsung**](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.0.0) · [**Versión 2 · Xiaomi**](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.1.0)

</div>

## Elige la versión para tu móvil

**Un mismo proyecto, dos entregas separadas.** Cada una tiene su instalador, sus instrucciones y su código identificado por una etiqueta de GitHub.

| | Versión 1 · Samsung | Versión 2 · Xiaomi |
| --- | --- | --- |
| **Móvil de referencia** | Samsung Galaxy S24 | Xiaomi Redmi Note 13 Pro **5G**, **HyperOS 3** |
| **Qué entrega es** | La app original, cuyo funcionamiento confirmó el propietario en Samsung. | La adaptación con instrucciones para Xiaomi y nuevos accesos rápidos Android. |
| **Abrir rápidamente** | Doble toque trasero configurado con Good Lock / RegiStar; icono de Bolsillo y acceso directo. | Botones para crear un acceso en inicio y añadir **Añadir gasto** al panel rápido / Centro de control, según soporte de HyperOS. |
| **Doble toque trasero** | Se configura desde RegiStar, en Samsung. | Pendiente de comprobar en el Redmi físico. La guía explica cómo revisar la opción del sistema y la alternativa opcional Tap, Tap. |
| **Instalador** | `Bolsillo-1.0.apk` | `Bolsillo-1.1.apk` |
| **Descarga** | [**Descargar versión 1 · Samsung**](https://github.com/Danielfus06/bolsillo-android/releases/download/v1.0.0/Bolsillo-1.0.apk) | [**Descargar versión 2 · Xiaomi**](https://github.com/Danielfus06/bolsillo-android/releases/download/v1.1.0/Bolsillo-1.1.apk) |
| **Instrucciones** | [Guía Samsung S24](entrega/LEEME-Samsung-S24.md) | [Guía Redmi Note 13 Pro 5G / HyperOS 3](entrega/LEEME-Xiaomi-Redmi-Note-13-Pro.md) |
| **Código de esa entrega** | [Etiqueta v1.0.0](https://github.com/Danielfus06/bolsillo-android/tree/v1.0.0) | [Etiqueta v1.1.0](https://github.com/Danielfus06/bolsillo-android/tree/v1.1.0) |

**Cómo leer los números:** «versión 1» y «versión 2» identifican las dos entregas por móvil. Android muestra **1.0** en la entrega Samsung y **1.1** en la entrega Xiaomi. Se conservan los APK originales y sus firmas. La versión 2 sigue siendo compatible con Samsung, pero aquí se presenta como la entrega preparada para Xiaomi.

El repositorio y sus descargas son **privados**: inicia sesión en GitHub con una cuenta autorizada. No necesitas una cuenta para utilizar la app una vez instalada.

<div align="center">
<img src="entrega/Vista-previa.png" alt="Formulario y resumen mensual compartidos por las entregas de Bolsillo" width="564">

*Capturas reales del emulador con un gasto de prueba. Las apps se instalan vacías.*
</div>

## Qué es Bolsillo

Bolsillo nace de una idea sencilla: registrar un gasto debería llevar unos segundos. Abre la app, introduce el importe y el concepto, elige una categoría y confirma. El resumen mensual se actualiza al guardar.

Las dos entregas comparten el registro de gastos, las categorías, los gráficos y las copias de seguridad. La **versión 1 · Samsung** conserva la experiencia original; la **versión 2 · Xiaomi** añade la guía para Redmi y los botones de configuración de accesos rápidos.

## Qué puedes hacer

| Función | Para qué sirve |
| --- | --- |
| **Accesos Android de la versión 2** | Solicitar un acceso en inicio o el botón Añadir gasto en el panel rápido. |
| **Registro rápido** | Añadir importe en euros, concepto, categoría y fecha, con revisión antes de guardar. |
| **Resumen mensual** | Consultar el total gastado y cambiar de mes. |
| **Gráfico por categorías** | Ver el reparto del gasto y el porcentaje de cada categoría. |
| **Evolución** | Comparar los últimos seis meses respecto al mes seleccionado. |
| **Historial** | Buscar por concepto, filtrar por categoría y editar o eliminar movimientos. |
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

1. Elige arriba tu entrega: **versión 1 · Samsung** (`Bolsillo-1.0.apk`) o **versión 2 · Xiaomi** (`Bolsillo-1.1.apk`).
2. Si lo has descargado en el ordenador, pásalo al móvil mediante Quick Share o USB.
3. Abre el archivo desde **Mis archivos** y sigue las indicaciones de Android.
4. Abre **Bolsillo** y registra tu primer gasto.

Es una instalación mediante APK; la app no está publicada en Google Play. Sigue la guía de tu marca para configurar el acceso rápido y las copias de seguridad.

**Actualizaciones:** ambas entregas comparten el identificador de aplicación y la firma. Si pasas de la versión 1 a la versión 2 en el mismo móvil, instala encima, sin desinstalar, para conservar los gastos. Android puede impedir instalar el APK 1.0 sobre el 1.1 por ser anterior. No desinstales para cambiar de entrega sin guardar antes una copia JSON. Para pasar gastos entre teléfonos, exporta la copia en uno y restáurala en el otro; no hay sincronización automática.

## Tus datos se quedan contigo

- Los gastos se guardan en una base de datos SQLite dentro del móvil.
- La app funciona sin cuenta y no solicita permiso de Internet.
- No incluye conexión con Notion ni sincronización entre dispositivos.
- Las copias se crean manualmente desde **Ajustes → Guardar copia de seguridad**.
- Al restaurar, se añaden los gastos nuevos y se conservan los existentes con el mismo identificador.

**Desinstalar la app o borrar sus datos elimina el historial local.** Guarda una copia antes de hacerlo. El JSON permite restaurar; el CSV sirve para consultar en una hoja de cálculo.

## Estado del proyecto

**Dos entregas disponibles:** versión 1 · Samsung (app 1.0) y versión 2 · Xiaomi (app 1.1), ambas con interfaz en español, moneda EUR y categorías fijas. Compatible con Android 8 o posterior y compilada contra Android API 35.

Se han comprobado en un emulador Android el registro, la confirmación, los gráficos, la persistencia tras cerrar la app, la edición sin duplicados, la eliminación y la exportación/restauración JSON. También hay pruebas de importes y precisión en céntimos.

El propietario ha confirmado que la app funciona en su Samsung. La versión 2 · Xiaomi (app 1.1) se ha probado en un emulador Android: queda verificar la instalación y los accesos en el Redmi Note 13 Pro físico. No se afirma compatibilidad del doble toque trasero con ese modelo ni con todos los teléfonos Android.

## Compilar el proyecto

El proyecto usa Java y las herramientas del Android SDK directamente, sin Gradle ni bibliotecas externas de ejecución.

Necesitas Windows, PowerShell, un JDK compatible, Android SDK Build Tools **35.0.0** y la plataforma **android-35**. El script utiliza el JDK incluido en Android Studio.

La rama `main` contiene el código más reciente y la documentación de ambas entregas. Para reproducir una entrega concreta, usa su etiqueta: `v1.0.0` para Samsung o `v1.1.0` para Xiaomi.

1. Clona el repositorio.
2. Ajusta las variables `$sdk` y `$jdk` al principio de `build.ps1` a las rutas de tu equipo.
3. Ejecuta desde la raíz del proyecto:

```powershell
.\build.ps1
```

Desde `main` o la etiqueta `v1.1.0`, el APK se genera en `entrega/Bolsillo-1.1.apk`. La etiqueta `v1.0.0` genera `entrega/Bolsillo-1.0.apk`. En la primera compilación se crea una clave local en `.private/`. Esa carpeta está excluida de Git: consérvala de forma privada para poder firmar futuras actualizaciones con la misma clave. Una compilación con otra clave no puede actualizar directamente la aplicación ya instalada desde las versiones de este repositorio.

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
entrega/                       Guía y capturas; APK disponible en Releases
tests/                         Pruebas de importes y flujo Android
build.ps1                      Compilación y firma local
AGENTS.md                      Instrucciones de mantenimiento del proyecto
```

## Pruebas

Las comprobaciones de importes se ejecutan automáticamente en GitHub con cada push y pull request. Para ejecutarlas localmente con un JDK en el PATH:

```shell
javac -encoding UTF-8 -d build/tests app/src/es/bolsillo/app/Money.java tests/MoneyTest.java
java -cp build/tests MoneyTest
```

`tests/android_flow.py` prueba la interacción real en `emulator-5554`. Requiere Python, ADB y la app instalada. Ajusta la ruta de ADB del script y úsalo únicamente con un emulador de pruebas vacío: crea, edita y elimina un gasto ficticio.

`tests/android_access.py` comprueba el acceso del panel y la conservación de un formulario sin guardar en el emulador, con el botón previamente añadido. También se verificó manualmente el acceso fijado en la pantalla de inicio y la conservación del gasto de prueba al actualizar desde 1.0.

## Inspiración

El flujo de registro está inspirado en un vídeo de captura rápida de gastos y en [Expense Tracker de Easlo](https://www.easlo.co/templates/expense-tracker). Bolsillo es una implementación independiente para Android; no es una aplicación oficial de Easlo, Notion o Samsung.
