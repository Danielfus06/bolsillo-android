-- Bolsillo 1.5: categorías de ingresos de Jesús e Ivana.
-- Ejecutar después de 002. Conserva todos los registros y operaciones pendientes.
-- Actualizar ambos móviles a 1.5 antes de registrar las nuevas categorías.
begin;
alter table bolsillo_private.expenses drop constraint if exists expenses_category_check;
alter table bolsillo_private.expenses add constraint expenses_category_check check (category between 0 and 9);
alter table bolsillo_private.expenses drop constraint if exists bolsillo_movement_kind;
alter table bolsillo_private.expenses add constraint bolsillo_movement_kind check (
 (kind='expense' and category between 0 and 8) or
 (kind='income' and category between 0 and 9)
);
-- Los IDs 0 y 1 conservan su significado genérico; 2..5 tampoco cambian.
-- 6=Nómina Jesús, 7=Nómina Ivana, 8=Extra Jesús, 9=Extra Ivana.
commit;
