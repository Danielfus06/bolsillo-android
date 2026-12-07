# Preparación del historial compartido

**Estado: servidor preparado; integración Android pendiente.** Los APK publicados 1.2 siguen siendo locales y no se conectan a Supabase. Ejecutar este SQL no sincroniza por sí solo las apps existentes ni sube sus gastos.

El diseño inicial utiliza una cuenta de acceso de Bolsillo común para los dos teléfonos. Esta cuenta es distinta de la cuenta de administración de Supabase. Ambos teléfonos verán todo su historial, incluidos los cambios y eliminaciones. No hay un apartado de gastos personales.

## Paso actual: crear la base de datos

1. Abre tu proyecto en el panel de Supabase.
2. En la barra lateral, entra en **SQL Editor** y crea una consulta con **New query**.
3. Abre [001_shared_expenses.sql](001_shared_expenses.sql), copia el archivo completo, pégalo en la consulta y pulsa **Run**.
4. Comprueba que termina sin errores, normalmente con el mensaje **Success. No rows returned**.

El archivo crea un esquema privado y un punto de conexión `bolsillo_sync`. No borra tablas existentes ni modifica los datos de los móviles. Puede ejecutarse de nuevo. Mantén `bolsillo_private` fuera de la lista de esquemas expuestos por la API; solo se expone el punto de entrada en `public`.

Después de este paso falta configurar la cuenta de acceso de Bolsillo e integrar y comprobar la sincronización en dos emuladores. No se debe entregar un APK como sincronizado hasta completar esas comprobaciones. No hace falta enviar contraseñas de Supabase ni claves `service_role` para este paso.

## Contrato de sincronización para Android

- Dirección: `POST /rest/v1/rpc/bolsillo_sync`, con clave pública en `apikey` y sesión de usuario en `Authorization: Bearer …`.
- Cuerpo: `{"p_operations":[]}` para consultar; hasta 100 operaciones por solicitud para escribir.
- Cada operación contiene `op_id` UUID estable durante todos los reintentos, `id` UUID del gasto, `base_version` y `deleted` booleano. Crear o editar también requiere `concept`, `cents` entero, `category` entero de 0 a 8 y `date` ISO `YYYY-MM-DD`.
- Los gastos nuevos usan `base_version: 0`. Las ediciones y eliminaciones usan la versión recibida del servidor. El servidor aumenta la versión cuando acepta un cambio.
- La respuesta contiene `protocol: 1`, `owner_id`, `receipts` por operación (`applied` o `conflict`) y una instantánea completa de `expenses`, incluidos los registros eliminados con `deleted: true`.
- El cliente debe conservar operaciones pendientes localmente y sus identificadores hasta recibir confirmación. Un reintento idéntico no duplica el gasto ni vuelve a aplicar una edición. Reutilizar un `op_id` con datos distintos se rechaza.
- Si ambos móviles modifican el mismo gasto desde la misma versión, el segundo cambio devuelve `conflict`: no sobrescribe silenciosamente el primero. Android deberá conservar el cambio local pendiente y ofrecer una resolución explícita antes de descartarlo.
- Una eliminación permanece como marca en el servidor para que un móvil desconectado no pueda resucitar el gasto con una versión antigua.
- Todas las operaciones y la instantánea de una solicitud se procesan en una única transacción, serializada por cuenta. Un error de validación revierte el lote entero.
- La cuenta puede tener hasta 50000 registros, incluidas las marcas de eliminación. Los recibos de operaciones se conservan para reconocer los reintentos antiguos; no purgarlos sin diseñar antes una política segura de retención.

La aplicación futura deberá vincular su copia local a `owner_id` y evitar mezclar historiales de cuentas distintas. La incorporación de los gastos locales existentes debe hacerse mediante una confirmación en la app, conservando sus UUID y una copia de seguridad JSON.

## Seguridad y comprobaciones

Las tablas no conceden lectura ni escritura directa a los roles de la API. Tienen RLS activado. La función privada valida `auth.uid()` y nunca acepta un propietario elegido por el cliente. La entrada pública utiliza los permisos del usuario; únicamente las sesiones autenticadas pueden ejecutarla. No hay credenciales en este directorio.

`tests/supabase_sync.mjs` ejecuta 41 comprobaciones en PostgreSQL aislado mediante PGlite, con identidades ficticias: acceso anónimo denegado, separación de cuentas, visibilidad compartida, duplicados por reintento, conflictos, eliminación, importes y fechas inválidos, y rollback de lotes. Se ejecuta también en GitHub. Este entorno simula el contrato de autenticación; no sustituye las pruebas posteriores de JWT y Android contra el proyecto Supabase real.

```powershell
npm install --prefix build/db-tests --no-audit --no-fund @electric-sql/pglite@0.6.2
node tests/supabase_sync.mjs
```
