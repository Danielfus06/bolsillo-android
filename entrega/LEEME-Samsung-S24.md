# Versión 1 · Samsung Galaxy S24

Entrega Samsung actualizada. Versión interna de Android: **1.7**. Instalador: **Bolsillo-Samsung-1.7.apk**.

[Descargar versión 1 · Samsung](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.7.0-samsung) · [Volver a las dos versiones](../README.md)

En **Ajustes → Apariencia**, pulsa el botón del tema actual y elige **Modo claro**, **Modo oscuro** o **Predeterminado del dispositivo**. Esta última opción sigue a Android y viene seleccionada al instalar o actualizar desde 1.6. La elección se guarda en cada móvil. Puedes registrar gastos e ingresos y consultar **Balance**, **Gastos** e **Ingresos** por separado. Los datos se guardan en este móvil sin cuenta ni acceso a Internet.

## Actualizar sin perder tus gastos

Guarda una copia **JSON** desde Ajustes y luego instala este APK **encima**, sin desinstalar ni borrar datos. No necesitas importar el CSV. Consulta la [guía de actualización](ACTUALIZAR-SIN-PERDER-GASTOS.md).

En **Resumen** y **Movimientos**, elige **Mes**, **Año** o **Siempre**. «Año» agrupa doce meses y «Siempre» suma todos los registros, incluidos los restaurados.

## Instalar

1. Pasa `Bolsillo-Samsung-1.7.apk` al teléfono con un cable USB o Quick Share.
2. En el móvil, abre **Mis archivos → Descargas** (o la carpeta donde lo hayas guardado) y toca el APK.
3. Sigue las indicaciones de Android para instalar esta app local. No está publicada en Google Play. Si Samsung bloquea la instalación, comprueba el mensaje antes de cambiar ningún ajuste.
4. Abre **Bolsillo**. No necesita cuenta, permisos especiales ni conexión a Internet.

## Activar el doble toque trasero

1. Instala [Good Lock, de Samsung](https://galaxystore.samsung.com/detail/com.samsung.android.goodlock) desde Galaxy Store.
2. Dentro de Good Lock, instala y abre [RegiStar](https://galaxystore.samsung.com/detail/com.samsung.android.app.galaxyregistry).
3. Activa **Back-Tap action** (toque posterior).
4. En **Double Tap**, elige **Open app → Bolsillo**.
5. Con el móvil desbloqueado y la pantalla encendida, da dos toques en la parte trasera. Se abrirá el formulario para añadir un gasto.

Los nombres y la disponibilidad pueden variar según One UI y la región. El gesto lo reconoce RegiStar, no la app de gastos. Si falla con la funda, prueba sin ella y revisa la sensibilidad de RegiStar. El propietario ha confirmado que esta app funciona en su Samsung; las pruebas de desarrollo se hicieron en un emulador Android.

También puedes mantener pulsado el icono de Bolsillo y usar **Añadir gasto**. Si tu lanzador lo permite, arrastra ese acceso a la pantalla de inicio.

## Registrar y consultar

- **Añadir:** importe en euros, concepto, categoría y fecha. Acepta coma o punto decimal. Toca **Revisar gasto** y después **Guardar**.
- **Ingresos:** elige **Añadir → Ingreso** y selecciona Nómina, Extra, Ventas, Regalos, Reembolsos u Otros ingresos.
- **Resumen:** selector Mes / Año / Siempre, total y categorías del periodo, seis meses de evolución, doce meses del año o desglose histórico por años. Las flechas cambian el mes o el año.
- **Movimientos:** historial del mes, año o completo, con búsqueda y filtro por categoría. Toca la fila con el lápiz para editar o eliminar cualquier ingreso o gasto.
- **Ajustes:** instrucciones del gesto, copia de seguridad, restauración y exportación CSV.

La app empieza vacía. Las imágenes de prueba muestran datos ficticios que no vienen en el instalador. Hay nueve categorías de gastos y seis categorías de ingresos.

## Guardar una copia

En **Ajustes → Guardar copia de seguridad**, elige dónde guardar el archivo JSON. Puedes copiarlo a tu ordenador o a tu almacenamiento habitual. Contiene tus gastos e ingresos: consérvalo en un lugar privado.

Para recuperarlo, usa **Restaurar copia**. Se añaden los registros nuevos; los que ya tienen el mismo identificador no se sustituyen. Para trabajar con una hoja de cálculo, elige **Exportar movimientos a CSV**.

Los datos viven solo en este móvil: no se sincronizan con Notion, otros teléfonos ni servidores. Desinstalar la app o borrar sus datos elimina el historial local. Guarda una copia antes de hacerlo.

## Qué se ha replicado

El vídeo muestra un iPhone con una secuencia de registro rápido, categoría, revisión y envío a Notion. Bolsillo reproduce el registro y la revisión en Android, y añade los gráficos dentro de la propia app. No es una copia de la plantilla ni se conecta a tu cuenta de Notion.

Referencia: [Expense Tracker de Easlo](https://www.easlo.co/templates/expense-tracker).
