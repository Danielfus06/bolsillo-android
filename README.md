<div align="center">

# ◒ Bolsillo

### Un gasto. Y listo.

Tu gestor de gastos para Android: anota lo que gastas en segundos y descubre dónde se va tu dinero.

![Android 8 o posterior](https://img.shields.io/badge/Android-8%2B-276653?style=flat-square)
![Java](https://img.shields.io/badge/Java-Nativo-276653?style=flat-square)
![Sin conexión](https://img.shields.io/badge/Funciona-sin_conexión-276653?style=flat-square)
![Idioma](https://img.shields.io/badge/Idioma-Español-276653?style=flat-square)

[**Descargar para Android**](https://github.com/Danielfus06/bolsillo-android/releases/latest) · [**Instalar en Xiaomi**](entrega/LEEME-Xiaomi-Redmi-Note-13-Pro.md) · [**Instalar en Samsung**](entrega/LEEME-Samsung-S24.md) · [**Cómo compilar**](#compilar-el-proyecto)

<img src="entrega/Vista-previa.png" alt="Formulario y resumen mensual de Bolsillo con datos ficticios" width="564">

*Capturas reales del emulador con un gasto de prueba. La app se instala vacía.*

</div>

## Qué es Bolsillo

Bolsillo nace de una idea sencilla: registrar un gasto debería llevar unos segundos. Abre la app, introduce el importe y el concepto, elige una categoría y confirma. El resumen mensual se actualiza al guardar.

La versión 1.1 añade una guía para **Xiaomi Redmi Note 13 Pro 5G con HyperOS 3** y accesos directos desde la pantalla de inicio y el panel de ajustes rápidos. Mantiene la configuración de **Samsung S24** con Good Lock y RegiStar. El mismo APK sirve para ambas marcas.

## Qué puedes hacer

| Función | Para qué sirve |
| --- | --- |
| **Accesos Android** | Solicitar un acceso en inicio o el botón Añadir gasto en el panel rápido. |
| **Registro rápido** | Añadir importe en euros, concepto, categoría y fecha, con revisión antes de guardar. |
| **Resumen mensual** | Consultar el total gastado y cambiar de mes. |
| **Gráfico por categorías** | Ver el reparto del gasto y el porcentaje de cada categoría. |
| **Evolución** | Comparar los últimos seis meses respecto al mes seleccionado. |
| **Historial** | Buscar por concepto, filtrar por categoría y editar o eliminar movimientos. |
| **Copias de seguridad** | Exportar y restaurar gastos mediante archivos JSON. |
| **Exportación CSV** | Llevar tus movimientos a una hoja de cálculo. |

Las nueve categorías de esta versión son: comida y bebida, compras, transporte, hogar, ocio, salud, viajes, suscripciones y otros.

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

1. Descarga **Bolsillo-1.1.apk** desde [la última versión](https://github.com/Danielfus06/bolsillo-android/releases/latest).
2. Si lo has descargado en el ordenador, pásalo al móvil mediante Quick Share o USB.
3. Abre el archivo desde **Mis archivos** y sigue las indicaciones de Android.
4. Abre **Bolsillo** y registra tu primer gasto.

Es una instalación mediante APK; la app no está publicada en Google Play. Consulta la [guía para Samsung S24](entrega/LEEME-Samsung-S24.md) para configurar el doble toque y las copias de seguridad.

## Tus datos se quedan contigo

- Los gastos se guardan en una base de datos SQLite dentro del móvil.
- La app funciona sin cuenta y no solicita permiso de Internet.
- No incluye conexión con Notion ni sincronización entre dispositivos.
- Las copias se crean manualmente desde **Ajustes → Guardar copia de seguridad**.
- Al restaurar, se añaden los gastos nuevos y se conservan los existentes con el mismo identificador.

**Desinstalar la app o borrar sus datos elimina el historial local.** Guarda una copia antes de hacerlo. El JSON permite restaurar; el CSV sirve para consultar en una hoja de cálculo.

## Estado del proyecto

**Versión 1.1**, con interfaz en español, moneda EUR y categorías fijas. Compatible con Android 8 o posterior y compilada contra Android API 35.

Se han comprobado en un emulador Android el registro, la confirmación, los gráficos, la persistencia tras cerrar la app, la edición sin duplicados, la eliminación y la exportación/restauración JSON. También hay pruebas de importes y precisión en céntimos.

El propietario ha confirmado que la app funciona en su Samsung. La versión 1.1 se prueba en un emulador Android: queda verificar la instalación y los accesos en el Redmi Note 13 Pro físico. No se afirma compatibilidad del doble toque trasero con ese modelo ni con todos los teléfonos Android.

## Compilar el proyecto

El proyecto usa Java y las herramientas del Android SDK directamente, sin Gradle ni bibliotecas externas de ejecución.

Necesitas Windows, PowerShell, un JDK compatible, Android SDK Build Tools **35.0.0** y la plataforma **android-35**. El script utiliza el JDK incluido en Android Studio.

1. Clona el repositorio.
2. Ajusta las variables `$sdk` y `$jdk` al principio de `build.ps1` a las rutas de tu equipo.
3. Ejecuta desde la raíz del proyecto:

```powershell
.\build.ps1
```

El APK se genera en `entrega/Bolsillo-1.1.apk`. En la primera compilación se crea una clave local en `.private/`. Esa carpeta está excluida de Git: consérvala de forma privada para poder firmar futuras actualizaciones con la misma clave. Una compilación con otra clave no puede actualizar directamente la aplicación ya instalada desde las versiones de este repositorio.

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
