# Preparación del historial compartido

## Ingresos y balance · app 1.4

Si ya configuraste la sincronización 1.3, ejecuta ahora **solo** [002_income_balance.sql](002_income_balance.sql) completo en **SQL Editor → New query → Run**. Debe terminar con `Success. No rows returned`. Conserva todos los gastos, cuentas y operaciones pendientes; no es necesario volver a ejecutar 001.

Esta migración añade el tipo de movimiento y la conexión `bolsillo_sync_v2`. La app 1.3 sigue mostrando y compartiendo únicamente gastos; los ingresos se verán al instalar la app 1.4 en ambos móviles. Los recibos de operaciones anteriores se conservan para no duplicar envíos pendientes durante la actualización.

Para un proyecto nuevo, ejecuta 001, 002 y 003 en ese orden. No vuelvas a ejecutar 001 después de 002: volvería a instalar la función de sincronización antigua.

**Estado: integrado en Xiaomi 1.5, con ingresos y gastos.** Los APK históricos 1.2 siguen siendo locales. Ejecutar este SQL no sube gastos por sí solo: cada móvil debe conectar y confirmar la cuenta desde Ajustes en la nueva app. Consulta la [guía de uso compartido](../entrega/COMPARTIR-GASTOS.md).

El diseño inicial utiliza una cuenta de acceso de Bolsillo común para los dos teléfonos. Esta cuenta es distinta de la cuenta de administración de Supabase. Ambos teléfonos verán todo su historial, incluidos los cambios y eliminaciones. No hay un apartado de gastos personales.

## Paso actual: crear la base de datos

1. Abre tu proyecto en el panel de Supabase.
2. En la barra lateral, entra en **SQL Editor** y crea una consulta con **New query**.
3. Abre [001_shared_expenses.sql](001_shared_expenses.sql), copia el archivo completo, pégalo en la consulta y pulsa **Run**.
4. Comprueba que termina sin errores, normalmente con el mensaje **Success. No rows returned**.

El archivo crea un esquema privado y un punto de conexión `bolsillo_sync`. No borra tablas existentes ni modifica los datos de los móviles. Puede ejecutarse de nuevo. Mantén `bolsillo_private` fuera de la lista de esquemas expuestos por la API; solo se expone el punto de entrada en `public`.

Después, crea la cuenta común desde **Authentication → Users → Add user → Create new user**, con correo y contraseña propios de Bolsillo y confirmación de usuario. Ambos móviles entran con esa cuenta. No hace falta enviar contraseñas de Supabase ni claves `service_role`. Mantén habilitado el acceso por correo y contraseña. La app no ofrece registro abierto ni recuperación de contraseña en su interfaz.

## Contrato de sincronización para Android

- Dirección: `POST /rest/v1/rpc/bolsillo_sync_v2` (1.4); `bolsillo_sync` se conserva para 1.3, con clave pública en `apikey` y sesión de usuario en `Authorization: Bearer …`.
- Cuerpo: `{"p_operations":[]}` para consultar; hasta 100 operaciones por solicitud para escribir.
- Cada operación nueva contiene `kind` (`expense` o `income`) y `op_id` UUID estable durante todos los reintentos, `id` UUID del gasto, `base_version` y `deleted` booleano. Crear o editar también requiere `concept`, `cents` entero, `category` entero de 0 a 8 para gastos o de 0 a 9 para ingresos desde 003 y `date` ISO `YYYY-MM-DD`.
- Los gastos nuevos usan `base_version: 0`. Las ediciones y eliminaciones usan la versión recibida del servidor. El servidor aumenta la versión cuando acepta un cambio.
- La respuesta contiene `protocol: 2`, `owner_id`, `receipts` por operación (`applied` o `conflict`) y una instantánea completa de `expenses`, incluidos los registros eliminados con `deleted: true`.
- El cliente debe conservar operaciones pendientes localmente y sus identificadores hasta recibir confirmación. Un reintento idéntico no duplica el gasto ni vuelve a aplicar una edición. Reutilizar un `op_id` con datos distintos se rechaza.
- Si ambos móviles modifican el mismo gasto desde la misma versión, el segundo cambio devuelve `conflict`: no sobrescribe silenciosamente el primero. Android conserva el cambio local pendiente y ofrece una resolución explícita desde Ajustes → Revisar cambios antes de descartarlo.
- Una eliminación permanece como marca en el servidor para que un móvil desconectado no pueda resucitar el gasto con una versión antigua.
- Todas las operaciones y la instantánea de una solicitud se procesan en una única transacción, serializada por cuenta. Un error de validación revierte el lote entero.
- La cuenta puede tener hasta 50000 registros, incluidas las marcas de eliminación. Los recibos de operaciones se conservan para reconocer los reintentos antiguos; no purgarlos sin diseñar antes una política segura de retención.

La aplicación vincula su copia local a `owner_id` y rechaza el acceso con otra cuenta. La incorporación de los gastos locales existentes se confirma en la app, conservando sus UUID. Se recomienda guardar antes una copia JSON. Cerrar sesión elimina los tokens, pero conserva el vínculo, los gastos y los cambios pendientes.

## Seguridad y comprobaciones

Las tablas no conceden lectura ni escritura directa a los roles de la API. Tienen RLS activado. La función privada valida `auth.uid()` y nunca acepta un propietario elegido por el cliente. La entrada pública utiliza los permisos del usuario; únicamente las sesiones autenticadas pueden ejecutarla. No hay credenciales en este directorio.

`tests/supabase_sync.mjs` ejecuta 72 comprobaciones en PostgreSQL aislado mediante PGlite, con identidades ficticias: acceso anónimo denegado, separación de cuentas, visibilidad compartida, duplicados por reintento, conflictos, eliminación, importes y fechas inválidos, y rollback de lotes. Se ejecuta también en GitHub. Este entorno simula el contrato de autenticación; no sustituye las pruebas posteriores de JWT y Android contra el proyecto Supabase real.

```powershell
npm install --prefix build/db-tests --no-audit --no-fund @electric-sql/pglite@0.6.2
node tests/supabase_sync.mjs
```

## Configuración de compilación

Crea `.private/supabase-public.json` en tu copia local, sin incluirlo en Git:

```json
{"url":"https://TU-PROYECTO.supabase.co","publishable_key":"sb_publishable_TU_CLAVE_PUBLICA"}
```

La compilación genera `CloudConfig.java` dentro de `build/`, excluido de Git. La URL y la clave publishable se incluyen en el APK porque son necesarias para conectarse. No son credenciales de administración; los permisos se verifican con la sesión autenticada. Nunca usar claves secretas o `service_role`. Las sesiones se cifran mediante Android Keystore y las conexiones de la entrega requieren HTTPS.

## Pruebas Android reproducibles

Usa exclusivamente emuladores desechables, sin cuentas ni gastos personales. Instala PGlite como se indica arriba y ejecuta `node tests/sync_server.mjs`. Este servidor solo escucha en localhost y ejecuta la misma migración con usuarios ficticios; no contacta con Supabase.

Crea `.private/supabase-test-public.json`:

```json
{"url":"http://127.0.0.1:18765","publishable_key":"sb_publishable_test"}
```

1. Ejecuta `./build.ps1 -TestBuild` y `./tests/build-instrumentation.ps1`.
2. En `emulator-5554`, instala `build/Bolsillo-test.apk` y `build/instrumentation/tests.apk`.
3. Configura `adb -s emulator-5554 reverse tcp:18765 tcp:18765`.
4. Ejecuta `adb -s emulator-5554 shell am instrument -w es.bolsillo.tests/es.bolsillo.tests.SyncInstrumentation`.
5. Para el recorrido de interfaz, reinicia el servidor de pruebas para vaciar únicamente su base de datos ficticia y prepara dos emuladores (`5554` y `5556`) con la app de pruebas sin vincular. Ejecuta `python tests/android_shared.py`.

Las pruebas instrumentadas usan archivos SQLite separados (`sync-test-a.db` y `sync-test-b.db`), comprueban la migración desde esquema 1 y simulan envíos con respuesta perdida, escritura durante un envío, conflicto tras descargar cambios, borrados y restauración repetida. El recorrido en dos emuladores comprueba inicio de sesión, renovación y cifrado de sesiones, altas en ambos sentidos, reconexión y eliminación.

**No publicar `build/Bolsillo-test.apk`.** Es depurable y permite HTTP solo para las pruebas. Compila sin `-TestBuild` para generar la entrega firmada con la configuración HTTPS real. Las pruebas locales no validan por sí solas las credenciales de la cuenta real ni el comportamiento de HyperOS físico.

El tipo de un movimiento es inmutable en el servidor: un UUID de gasto no puede convertirse en ingreso. El formulario fija el tipo al editar. Los recibos heredados sin `kind` se interpretan como gastos para conservar los reintentos de 1.3. `tests/android_income.py` comprueba el ejemplo 1000 − 100 = 900 en dos emuladores, edición y eliminación de ingresos, balance negativo y reconexión.

## Categorías por persona · Xiaomi 1.5

Después de 002, ejecuta `003_income_people.sql`. Amplía únicamente las restricciones de categoría, sin modificar filas, cuentas, recibos ni funciones. No vuelvas a ejecutar 001 o 002. Actualiza ambos móviles a 1.5 antes de usar las categorías nuevas.

Los IDs de ingresos 0 y 1 permanecen sin asignar; 2..5 conservan su significado. Se añaden 6=Nómina Jesús, 7=Nómina Ivana, 8=Extra Jesús y 9=Extra Ivana. Los gastos siguen limitados a 0..8. La sincronización conserva protocolo 2. La app 1.4 no admite las categorías nuevas.
