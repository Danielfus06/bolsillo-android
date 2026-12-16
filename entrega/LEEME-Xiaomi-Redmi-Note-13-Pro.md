# Versión 2 · Xiaomi Redmi Note 13 Pro 5G · HyperOS 3

**Si ya usas Xiaomi 1.5 o 1.6**, guarda una copia JSON y abre el APK 1.7 en cada móvil. Pulsa **Actualizar** sin desinstalar. No necesitas repetir ningún paso de Supabase. En **Ajustes → Apariencia**, pulsa el botón del tema actual y elige **Modo claro**, **Modo oscuro** o **Predeterminado del dispositivo**. Esta última opción sigue a Android y viene seleccionada al instalar o actualizar desde 1.6. La elección se guarda en cada móvil. Para editar o eliminar, toca la fila del movimiento marcada con un lápiz.


Entrega Xiaomi actualizada. Versión interna de Android: **1.7**. Instalador: **Bolsillo-Xiaomi-1.7.apk**.

[Descargar versión 2 · Xiaomi](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.7.0-xiaomi) · [Volver a las dos versiones](../README.md)

Esta versión conserva el registro, las categorías, los gráficos, las copias y los accesos rápidos de Bolsillo, y añade el historial compartido mediante Supabase. La entrega Samsung 1.7 se mantiene separada en la portada del proyecto.

<img src="Registro-1.6.png" alt="Nuevo formulario de Bolsillo para Android" width="320">

*Captura de un emulador Android. No es una captura de HyperOS ni una prueba en el Redmi físico.*

## Actualizar sin perder tus gastos

Guarda una copia **JSON** desde Ajustes y luego instala este APK **encima**, sin desinstalar ni borrar datos. No necesitas importar el CSV. Consulta la [guía de actualización](ACTUALIZAR-SIN-PERDER-GASTOS.md).

En **Resumen** y **Movimientos**, elige **Mes**, **Año** o **Siempre**. «Año» agrupa doce meses y «Siempre» suma todos los registros, incluidos los restaurados.

## Instalar

1. Descarga `Bolsillo-Xiaomi-1.7.apk` desde [la actualización 1.7](https://github.com/Danielfus06/bolsillo-android/releases/tag/v1.7.0-xiaomi). También puedes pasar el APK del ordenador al teléfono por USB o Quick Share.
2. En el Redmi, abre el APK desde el gestor de archivos y sigue las indicaciones de Android.
3. Abre Bolsillo. No necesita cuenta ni conexión para registrar gastos.

Si ya tienes Bolsillo en ese teléfono, instala la actualización encima, sin desinstalar. Mantiene el mismo identificador, firma y base de datos. Es recomendable exportar una copia antes de actualizar.

## Compartir todos los gastos entre dos móviles

En cada teléfono, abre **Ajustes → Conectar cuenta común**, entra con el mismo correo y contraseña de Bolsillo y confirma **Compartir historial**. Espera al estado **Sincronizado**. Se conservan y se incorporan los gastos existentes. La cuenta es distinta del acceso de administración de Supabase.

Con Internet y la app abierta, el historial se comprueba cada ocho segundos. Los cambios sin conexión se envían al recuperar Internet con la app abierta o al reabrirla. Consulta la [guía de gastos compartidos](COMPARTIR-GASTOS.md) para conflictos, copias y cierre de sesión.

## Acceso desde la pantalla de inicio

En **Bolsillo → Ajustes → Crear acceso en inicio**, confirma la solicitud del sistema si aparece. El acceso **Añadir gasto** abre el formulario directamente.

Si el lanzador no admite esa solicitud, mantén pulsado el icono de Bolsillo y arrastra **Añadir gasto** al inicio, si aparece. También puedes colocar el icono normal de Bolsillo en la pantalla principal: abre el mismo formulario.

## Acceso desde el Centro de control

En **Bolsillo → Ajustes → Añadir al panel rápido**, acepta la solicitud de Android. Después, despliega el panel y pulsa **Añadir gasto**.

Si MIUI o HyperOS no muestra esa solicitud, edita los botones del Centro de control y busca **Añadir gasto** entre los disponibles. La presentación y la posibilidad de añadir botones de terceros dependen de la versión del sistema. Si no aparece, usa el acceso en inicio.

El botón abre el formulario incluso si habías dejado la app en el resumen. No guarda ningún gasto por sí solo. Si el dispositivo está bloqueado, puede pedirte desbloquearlo.

## Doble toque trasero

No se ha confirmado el doble toque trasero para la variante y versión de sistema de tu Redmi Note 13 Pro. **RegiStar y Good Lock son la opción de Samsung, no la configuración de Xiaomi.**

Busca **Toque trasero** o **Back tap** en los ajustes del teléfono. Si existe y permite abrir una aplicación, selecciona Bolsillo. Si no aparece, o solo ofrece acciones del sistema, no podemos asignar Bolsillo de esa forma con esos ajustes.

Los accesos al inicio y al panel rápido son alternativas incluidas en la app. Bolsillo no instala un detector de golpes ni necesita un servicio de accesibilidad para esos accesos.

El teléfono indicado es el **Redmi Note 13 Pro 5G con HyperOS 3**. Aun con esa información, la disponibilidad del gesto y sus acciones debe comprobarse en los ajustes de ese dispositivo.

### Alternativa opcional para el doble toque

[Tap, Tap](https://github.com/KieronQuinn/TapTap) es un proyecto independiente que detecta toques traseros y puede abrir aplicaciones. Si el sistema no permite asignar Bolsillo, puedes probarlo descargándolo desde las versiones del propio proyecto, siguiendo su asistente y asignando **Double Tap Actions → Launch app → Bolsillo** (los nombres pueden variar).

Necesita sensores compatibles y funcionamiento en segundo plano. Revisa los permisos que solicite y prueba su detección antes de depender del gesto: no se ha verificado su compatibilidad con este Redmi y HyperOS 3. No se incluye ni se instala con Bolsillo.

## Pasar tus gastos del Samsung al Xiaomi

1. En el Samsung, abre **Bolsillo → Ajustes → Guardar copia de seguridad**.
2. Pasa el archivo JSON al Redmi.
3. En el Redmi, abre **Bolsillo → Ajustes → Restaurar copia** y selecciona el archivo.

La restauración añade los gastos que no existan y no sustituye los que ya tengan el mismo identificador. Si conectas la cuenta común, los nuevos gastos restaurados también se incorporan al historial compartido al sincronizar.

## Qué se ha probado

Compilación y firma Android. La versión 1.0 fue probada en un emulador y el propietario ha confirmado que funciona en su Samsung. La actualización 1.7 se verifica en un emulador Android; todavía queda probar la instalación y los accesos en el Redmi físico. No se ha simulado un Xiaomi ni se garantiza un gesto que el fabricante no ofrezca.

Referencia de Xiaomi sobre ajustes y accesibilidad, cuyas funciones varían según el dispositivo: [soporte oficial](https://www.mi.com/es/support/faq/details/KA-1131518/).

## Ingresos y balance

La actualización 1.4 añade ingresos y balance a Mes, Año y Siempre. Consulta la [guía de ingresos](INGRESOS-Y-BALANCE.md) para actualizar Supabase, instalar en los dos móviles y conservar el historial. En Resumen puedes elegir Balance, Gastos o Ingresos; el listado se llama Movimientos.

## Categorías por persona en 1.5

Si ya utilizabas la versión 1.5, no necesitas ejecutar nada. Para instalar desde una versión anterior con 002 ya aplicado, ejecuta [003_income_people.sql](../supabase/003_income_people.sql) una vez después de 002, sin repetir migraciones anteriores. Los nuevos botones son Nómina Jesús, Nómina Ivana, Extra Jesús y Extra Ivana. Los registros anteriores quedan sin asignar hasta que los edites.
