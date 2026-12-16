# Un historial común en los dos móviles

**Si ya usas Xiaomi 1.5 o 1.6**, guarda una copia JSON y abre el APK 1.7 en cada móvil. Pulsa **Actualizar** sin desinstalar. No necesitas repetir ningún paso de Supabase. En **Ajustes → Apariencia**, pulsa el botón del tema actual y elige **Modo claro**, **Modo oscuro** o **Predeterminado del dispositivo**. Esta última opción sigue a Android y viene seleccionada al instalar o actualizar desde 1.6. La elección se guarda en cada móvil. Para editar o eliminar, toca la fila del movimiento marcada con un lápiz.


La entrega **Xiaomi 1.7** permite usar una cuenta común de Bolsillo en dos móviles. Ambos pueden añadir, editar y eliminar gastos. Los totales de Mes, Año y Siempre incluyen el mismo historial una vez sincronizado.

## Activarlo sin perder lo que ya tienes

1. En cada móvil que ya tenga gastos, guarda una copia desde **Ajustes → Guardar copia de seguridad**. Es un archivo JSON, no CSV.
2. Instala `Bolsillo-Xiaomi-1.7.apk` **encima de la app actual**, sin desinstalar ni borrar datos. En el segundo móvil puedes instalarla por primera vez.
3. En el primer móvil, abre **Ajustes → Historial compartido → Conectar cuenta común**.
4. Introduce el correo y la contraseña de la cuenta creada en **Supabase → Authentication → Users**. No uses la contraseña de administración de Supabase.
5. Revisa la explicación y pulsa **Compartir historial**. Los gastos locales se incorporan a la cuenta común y se descargan los que ya existan. Espera al mensaje **Sincronizado**.
6. Repite en el segundo móvil con **exactamente el mismo correo y contraseña**.
7. Añade un gasto desde un móvil y abre **Movimientos → Siempre** en el otro. Con Internet y ambas apps abiertas, debería aparecer tras unos segundos.

No hace falta importar la copia JSON para actualizar. Guárdala como respaldo. Si ambos teléfonos ya contienen una copia del mismo gasto con el mismo identificador, no se duplica. Dos gastos introducidos manualmente por separado tienen identificadores distintos y se consideran movimientos distintos, aunque su concepto e importe coincidan.

## Cuándo se actualiza

- Se intenta enviar un cambio al guardarlo y se comprueba el historial cada **8 segundos mientras la app está abierta**.
- También se sincroniza al volver a abrirla. **Sincronizar ahora** permite solicitarlo desde Ajustes.
- Con la app cerrada no hay un servicio permanente ni notificaciones de nuevos gastos. El otro móvil obtiene las novedades al abrir Bolsillo.
- Sin Internet puedes añadir, editar o eliminar gastos. Los cambios quedan guardados en el móvil, incluso si cierras y vuelves a abrir la app. Se envían cuando recuperas la conexión y la app está abierta.
- El estado indica los cambios pendientes. Antes de desinstalar, borrar datos o cambiar de móvil, comprueba que no quedan pendientes y guarda una copia JSON.

## Si ambos modificáis el mismo gasto

La app conserva el cambio pendiente y muestra **Revisar cambios**. Verás la propuesta de este móvil y la versión del historial común:

- **Usar compartido:** adopta el estado común y descarta ese cambio pendiente local.
- **Usar mi cambio:** vuelve a enviar el cambio de este móvil sobre la última versión conocida.
- **Más tarde:** conserva el conflicto para revisarlo después.

Esto también se aplica si un móvil elimina un gasto que el otro estaba editando. Mientras haya conflictos, los dos móviles pueden mostrar diferencias; resuélvelos para volver a tener el mismo historial. No se sobrescriben silenciosamente cambios simultáneos.

## Cuenta y privacidad

La cuenta de Bolsillo da acceso a todos los gastos comunes. Compártela solamente con la otra persona que deba verlos y gestionarlos. El APK contiene la dirección y la clave pública de conexión del proyecto configurado, pero ninguna contraseña ni clave de administración.

Los gastos vinculados se almacenan en Supabase y en una copia local en cada móvil. Las conexiones de la entrega se realizan por HTTPS. Las sesiones se guardan cifradas con una clave del sistema Android; la app no guarda la contraseña escrita en el formulario. La protección de la base de datos comprueba la identidad de la cuenta para cada solicitud.

**Cerrar sesión** detiene la sincronización en ese móvil y elimina la sesión guardada, pero conserva su historial y sus cambios pendientes. No oculta los gastos locales a quien pueda abrir la app en ese teléfono. Para reanudar, vuelve a entrar con la misma cuenta. No se permite vincular ese historial local a otra cuenta distinta.

Si olvidas la contraseña o la sesión deja de ser válida, vuelve a iniciar sesión con la cuenta común; no desinstales como solución. La administración de la cuenta y su recuperación se realizan en tu proyecto Supabase. Esta entrega no incluye recuperación de contraseña dentro de la app.

## Comprobaciones y límites

Se comprueban la lógica de importes, los permisos del servidor, la migración de SQLite y el intercambio entre dos emuladores con datos ficticios. El servidor de pruebas ejecuta la misma migración PostgreSQL detrás de una API local que simula la autenticación. La función del proyecto real también se comprobó sin sesión y deniega el acceso.

La comprobación final con vuestra cuenta real se hace al iniciar sesión en los móviles: no se ha usado vuestra contraseña ni se han subido vuestros gastos durante las pruebas. No se ha probado el doble toque físico del Redmi.

El registro admite hasta 50000 entradas, incluidas las marcas de gastos eliminados. La sincronización no es una copia de seguridad histórica: las eliminaciones se comparten. Conserva copias JSON periódicas.

## Ingresos y balance

La actualización 1.4 añade ingresos y balance a Mes, Año y Siempre. Consulta la [guía de ingresos](INGRESOS-Y-BALANCE.md) para actualizar Supabase, instalar en los dos móviles y conservar el historial. En Resumen puedes elegir Balance, Gastos o Ingresos; el listado se llama Movimientos.

## Categorías por persona en 1.5

Si ya utilizabas la versión 1.5, no necesitas ejecutar nada. Para instalar desde una versión anterior con 002 ya aplicado, ejecuta [003_income_people.sql](../supabase/003_income_people.sql) una vez después de 002, sin repetir migraciones anteriores. Los nuevos botones son Nómina Jesús, Nómina Ivana, Extra Jesús y Extra Ivana. Los registros anteriores quedan sin asignar hasta que los edites.
