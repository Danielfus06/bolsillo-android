# Instrucciones del proyecto Bolsillo

## Publicación de cambios

El propietario ha pedido expresamente el 18 de noviembre de 2026 que este proyecto se suba a su GitHub y que, a partir de ahora, todos los cambios realizados en él se suban también.

- Al terminar una tarea con cambios, revisar el diff, ejecutar las comprobaciones pertinentes, crear un commit descriptivo y hacer push al remoto `origin` configurado para este proyecto.
- Esta instrucción autoriza los commits y pushes habituales de este proyecto; no volver a pedir permiso para ellos. Si el usuario indica que no se suba algo, prevalece esa instrucción.
- No usar force push, no sobrescribir cambios ajenos y no cambiar la visibilidad del repositorio sin petición del usuario.
- Si no se puede subir por falta de conexión, autenticación o conflictos, conservar el trabajo local y explicar qué está pendiente. No afirmar que se ha subido sin verificarlo.
- Las actualizaciones de la app deben conservar la clave de firma local y aumentar `versionCode` y `versionName` cuando se entregue una nueva versión. Publicar el APK actualizado en Releases cuando corresponda a una entrega instalable; no versionar binarios de compilación en el código fuente.

## Privacidad y archivos locales

- Nunca subir `.private/`, claves de firma, contraseñas, tokens, bases de datos, copias de gastos personales ni archivos `.env`.
- No subir `.tools/`, `analysis/`, `build/`, el vídeo de referencia ni datos de pruebas generados.
- Mantener las capturas de documentación limitadas a datos ficticios.
- Respetar la visibilidad y la cuenta del remoto existente.

## Validación y documentación

- Mantener el README y la guía de instalación en español y acordes con la funcionalidad real.
- Para cambios de lógica monetaria, ejecutar `tests/MoneyTest.java`.
- Para cambios funcionales Android, compilar y comprobar lo pertinente en un emulador de pruebas. No ejecutar pruebas destructivas sobre un móvil del usuario ni datos reales.
- No afirmar que se ha verificado el doble toque físico en un Samsung real si solo se ha probado el emulador.

## Dos entregas en el mismo repositorio

El propietario pidió el 23 de noviembre de 2026 presentar dos versiones separadas: **versión 1 · Samsung** y **versión 2 · Xiaomi**.

- Conservar la entrega Samsung original en `v1.0.0`, con `Bolsillo-1.0.apk`, y la entrega Xiaomi en `v1.1.0`, con `Bolsillo-1.1.apk`.
- «1» y «2» son las denominaciones de las entregas; los números internos de las entregas históricas son 1.0 y 1.1. No afirmar que el APK Xiaomi tiene versión interna 2.0.
- Mantener una tabla comparativa y descargas explícitas por marca al principio del README. No sustituirlas por un único enlace a la última versión.
- No reemplazar APK históricos ni mover etiquetas publicadas. Para cambios funcionales, crear una nueva entrega versionada y actualizar los enlaces de la marca correspondiente.

## Actualización 1.2 para ambas marcas

- Las entregas vigentes son `v1.2.0-samsung` y `v1.2.0-xiaomi`, ambas con versionName 1.2 y versionCode 3. Comparten código, firma y APK; los archivos de descarga llevan el nombre de la marca.
- Mantener la base de datos y el identificador `es.bolsillo.app` para permitir actualizar encima sin perder gastos. No cambiar las claves de firma.
- Las copias restaurables son JSON. No indicar que el CSV se puede importar mientras la app no ofrezca esa función.
- El histórico «Siempre» incluye todos los registros guardados/restaurados y se basa en sus fechas, no en la fecha de instalación.
