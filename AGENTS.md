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

- Las entregas 1.2 son `v1.2.0-samsung` y `v1.2.0-xiaomi`, ambas con versionName 1.2 y versionCode 3. Comparten código, firma y APK; los archivos de descarga llevan el nombre de la marca.
- Mantener la base de datos y el identificador `es.bolsillo.app` para permitir actualizar encima sin perder gastos. No cambiar las claves de firma.
- Las copias restaurables son JSON. No indicar que el CSV se puede importar mientras la app no ofrezca esa función.
- El histórico «Siempre» incluye todos los registros guardados/restaurados y se basa en sus fechas, no en la fecha de instalación.

## Xiaomi 1.3: historial compartido

- La entrega Xiaomi 1.3 es `v1.3.0-xiaomi`, versionName 1.3 y versionCode 4. Samsung mantiene `v1.2.0-samsung`; no reemplazar sus APK ni etiquetas.
- SQLite pasa de esquema 1 a 2 mediante una migración aditiva. Conservar gastos, `sync_dirty`, `sync_outbox`, versiones remotas y vínculo de cuenta. No descartar cambios pendientes sin elección del usuario.
- La configuración de Supabase se lee de `.private/supabase-public.json` al compilar. Solo URL HTTPS y clave publishable; nunca incorporar claves de administración ni contraseñas.
- Las pruebas usan configuración y servidor locales, datos ficticios y APK de prueba fuera de `entrega/`. No publicar builds con `CloudConfig.TEST=true`, permiso HTTP ni `debuggable=true`.
- Validar sincronización con `tests/supabase_sync.mjs`, `tests/SyncInstrumentation.java` y `tests/android_shared.py`. Distinguir emuladores con servidor local de pruebas de validación contra Supabase con una cuenta real.
- Al comprobar GitHub durante esta tarea, el repositorio figuraba público. Se conservó su visibilidad actual; no cambiarla sin petición.

## Xiaomi 1.4: ingresos y balance

- Entrega vigente `v1.4.0-xiaomi`, versionName 1.4, versionCode 5. Conservar Samsung 1.2 y todas las etiquetas históricas.
- SQLite esquema 3 añade `kind` (`expense`/`income`) con valor predeterminado `expense`, conservando cuentas, gastos y colas de sincronización. No reescribir operaciones en vuelo de versiones anteriores.
- Supabase requiere `002_income_balance.sql` después de 001. No volver a ejecutar 001 tras 002. `bolsillo_sync_v2` devuelve ambos tipos; la conexión 1.3 devuelve solo gastos.
- Balance = ingresos menos gastos del periodo. No arrastrar saldos anteriores en la vista mensual; Siempre incluye todo el historial. Mantener cálculos en céntimos enteros y admitir balances negativos.
- Las copias JSON v2 incluyen el tipo; importar también v1 como gastos. Nunca interpretar un ingreso como gasto al restaurar o sincronizar.
- Ejecutar MoneyTest, PeriodTotalsTest, supabase_sync.mjs, SyncInstrumentation y android_income.py para cambios en esta funcionalidad.

## Xiaomi 1.5: ingresos por persona

- Entrega `v1.5.0-xiaomi`, versionName 1.5, versionCode 6. Mantener Samsung 1.2 y etiquetas históricas.
- IDs de ingresos inmutables: 0=Nómina sin asignar, 1=Extra sin asignar, 2..5 sin cambios, 6=Nómina Jesús, 7=Nómina Ivana, 8=Extra Jesús, 9=Extra Ivana. Nunca atribuir automáticamente registros anteriores a una persona.
- Supabase requiere 003 después de 002. No repetir 001 ni 002. Ambos móviles deben usar 1.5 para admitir nuevas categorías. SQLite permanece en esquema 3; JSON en v2.

## Xiaomi 1.6 · Diseño y temas

- Entrega Xiaomi 1.6 con código 7 y etiqueta v1.6.0-xiaomi. Samsung conserva 1.2. Se mantienen los protocolos, el esquema y los IDs de 1.5.
- El tema sigue el modo de Android. Verificar el formulario, el balance, los movimientos y los ajustes en ambos temas. Las capturas del README solo muestran datos ficticios.

## Samsung 1.6 · Historial local

- Entrega Samsung `v1.6.0-samsung`, código 7. Compilar con `./build.ps1 -Samsung`, sin permiso de Internet ni configuración de Supabase. La entrega Xiaomi `v1.6.0-xiaomi` se conserva.
- Mantener la firma, el identificador, la guía RegiStar y la actualización desde Samsung 1.2. Las categorías locales de ingreso 0 y 1 son Nómina y Extra. Conservar los identificadores al restaurar copias.
