-- Bolsillo: ejecutar completo en SQL Editor de un proyecto Supabase.
-- No contiene claves, cuentas ni gastos personales. No modifica tablas de la app local.
begin;

create schema if not exists bolsillo_private;
revoke all on schema bolsillo_private from public, anon, authenticated;

create table if not exists bolsillo_private.expenses (
  owner_id uuid not null references auth.users(id) on delete cascade,
  id uuid not null,
  concept text not null check (length(btrim(concept)) between 1 and 120),
  cents bigint not null check (cents between 1 and 999999999),
  category integer not null check (category between 0 and 8),
  expense_date date not null check (expense_date between date '0001-01-01' and date '9999-12-31'),
  version bigint not null check (version > 0),
  deleted boolean not null default false,
  updated_at timestamptz not null default now(),
  primary key (owner_id, id)
);

create table if not exists bolsillo_private.operations (
  owner_id uuid not null references auth.users(id) on delete cascade,
  op_id uuid not null,
  payload jsonb not null,
  result text not null check (result in ('applied', 'conflict')),
  primary key (owner_id, op_id)
);

alter table bolsillo_private.expenses enable row level security;
alter table bolsillo_private.operations enable row level security;
revoke all on all tables in schema bolsillo_private from public, anon, authenticated;

-- Se usa una función privada con identidad de propietario. Solo accede al
-- usuario autenticado; el cliente nunca puede elegir owner_id.
create or replace function bolsillo_private.sync(p_operations jsonb)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $$
declare
  owner uuid := auth.uid();
  op jsonb;
  expense_id uuid;
  operation_id uuid;
  base_version bigint;
  previous bolsillo_private.expenses%rowtype;
  receipt bolsillo_private.operations%rowtype;
  present boolean;
  outcome text;
  receipts jsonb := '[]'::jsonb;
  snapshot jsonb;
  is_deleted boolean;
begin
  if owner is null then raise exception 'Se requiere iniciar sesión' using errcode = '42501'; end if;
  if p_operations is null or jsonb_typeof(p_operations) <> 'array' then
    raise exception 'Se esperaba una lista de operaciones' using errcode = '22023';
  end if;
  if jsonb_array_length(p_operations) > 100 then
    raise exception 'Máximo 100 operaciones por solicitud' using errcode = '22023';
  end if;
  -- Serializa las solicitudes de los dos móviles y devuelve una foto coherente.
  perform pg_advisory_xact_lock(hashtextextended(owner::text, 0));
  for op in select value from jsonb_array_elements(p_operations) loop
    if jsonb_typeof(op) <> 'object' or
       not (op ?& array['op_id', 'id', 'base_version', 'deleted']) or
       jsonb_typeof(op->'deleted') <> 'boolean' or
       jsonb_typeof(op->'base_version') <> 'number' or
       (op->>'base_version') !~ '^[0-9]+$' then
      raise exception 'Operación no válida' using errcode = '22023';
    end if;
    expense_id := (op->>'id')::uuid;
    operation_id := (op->>'op_id')::uuid;
    base_version := (op->>'base_version')::bigint;
    is_deleted := (op->>'deleted')::boolean;
    if expense_id is null or operation_id is null then
      raise exception 'Identificador no válido' using errcode = '22023';
    end if;

    select * into receipt from bolsillo_private.operations
      where owner_id = owner and op_id = operation_id;
    if found then
      if receipt.payload <> op then
        raise exception 'Identificador de operación reutilizado con otros datos' using errcode = '22023';
      end if;
      outcome := receipt.result;
    else
      select * into previous from bolsillo_private.expenses
        where owner_id = owner and id = expense_id;
      present := found;
      if (present and previous.version <> base_version) or
         (not present and (base_version <> 0 or is_deleted)) then
        outcome := 'conflict';
      else
        if not is_deleted then
          if not (op ?& array['concept', 'cents', 'category', 'date']) or
             jsonb_typeof(op->'concept') <> 'string' or
             jsonb_typeof(op->'date') <> 'string' or
             jsonb_typeof(op->'cents') <> 'number' or
             jsonb_typeof(op->'category') <> 'number' or
             (op->>'cents') !~ '^[0-9]+$' or
             (op->>'category') !~ '^[0-9]+$' or
             (op->>'date') !~ '^[0-9]{4}-[0-9]{2}-[0-9]{2}$' then
            raise exception 'Gasto no válido' using errcode = '22023';
          end if;
          if not present and (select count(*) from bolsillo_private.expenses where owner_id = owner) >= 50000 then
            raise exception 'El historial ha alcanzado 50000 registros' using errcode = '22023';
          end if;
          insert into bolsillo_private.expenses(owner_id, id, concept, cents, category, expense_date, version, deleted)
          values (owner, expense_id, op->>'concept', (op->>'cents')::bigint,
                  (op->>'category')::integer, (op->>'date')::date, base_version + 1, false)
          on conflict (owner_id, id) do update set
            concept = excluded.concept, cents = excluded.cents, category = excluded.category,
            expense_date = excluded.expense_date, version = excluded.version,
            deleted = false, updated_at = clock_timestamp();
        else
          update bolsillo_private.expenses set deleted = true,
            version = base_version + 1, updated_at = clock_timestamp()
            where owner_id = owner and id = expense_id;
        end if;
        outcome := 'applied';
      end if;
      insert into bolsillo_private.operations(owner_id, op_id, payload, result)
        values (owner, operation_id, op, outcome);
    end if;
    receipts := receipts || jsonb_build_array(jsonb_build_object('op_id', operation_id, 'status', outcome));
  end loop;

  select coalesce(jsonb_agg(jsonb_build_object(
    'id', id, 'concept', concept, 'cents', cents, 'category', category,
    'date', to_char(expense_date, 'YYYY-MM-DD'), 'version', version, 'deleted', deleted
  ) order by id), '[]'::jsonb) into snapshot
  from bolsillo_private.expenses where owner_id = owner;
  return jsonb_build_object('protocol', 1, 'owner_id', owner, 'receipts', receipts, 'expenses', snapshot);
end;
$$;

revoke all on function bolsillo_private.sync(jsonb) from public, anon, authenticated;
grant usage on schema bolsillo_private to authenticated;
grant execute on function bolsillo_private.sync(jsonb) to authenticated;

-- Único punto de entrada público; no permite saltarse la autenticación.
create or replace function public.bolsillo_sync(p_operations jsonb default '[]'::jsonb)
returns jsonb
language sql
security invoker
set search_path = ''
as $$ select bolsillo_private.sync(p_operations); $$;
revoke all on function public.bolsillo_sync(jsonb) from public, anon, authenticated;
grant execute on function public.bolsillo_sync(jsonb) to authenticated;

notify pgrst, 'reload schema';
commit;
