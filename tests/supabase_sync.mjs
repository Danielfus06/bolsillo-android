// Isolated PostgreSQL tests: no network or access to the actual Supabase project.
// npm install --prefix build/db-tests --no-audit --no-fund @electric-sql/pglite@0.6.2
// node tests/supabase_sync.mjs
import { createRequire } from 'node:module';
import { resolve } from 'node:path';
import { readFile } from 'node:fs/promises';
import assert from 'node:assert/strict';
import { randomUUID } from 'node:crypto';

const require = createRequire(resolve(process.env.PGLITE_ROOT || 'build/db-tests', 'package.json'));
const { PGlite } = require('@electric-sql/pglite');
const db = new PGlite();
let checks = 0;
const same = (actual, expected) => { assert.deepEqual(actual, expected); checks++; };
async function denied(fn) { await assert.rejects(fn); checks++; }
try {
  // Minimal Supabase auth contract, with distinct unprivileged database roles.
  await db.exec(`
    create role anon nologin;
    create role authenticated nologin;
    create schema auth;
    create table auth.users(id uuid primary key);
    create function auth.uid() returns uuid language sql stable as
      $$select nullif(current_setting('request.jwt.claim.sub', true), '')::uuid$$;
    grant usage on schema auth to authenticated;
    grant execute on function auth.uid() to authenticated;
  `);
  const migration = await readFile('supabase/001_shared_expenses.sql', 'utf8');
  await db.exec(migration);
  await db.exec(migration); // Safe to run again without losing data or permissions.
  const a = randomUUID(), b = randomUUID();
  await db.query('insert into auth.users values ($1), ($2)', [a, b]);
  async function login(owner, role = 'authenticated') {
    await db.exec('reset role');
    await db.query("select set_config('request.jwt.claim.sub', $1, false)", [owner]);
    await db.exec('set role ' + role);
  }
  async function sync(ops = []) {
    const r = await db.query('select public.bolsillo_sync($1::jsonb) as data', [JSON.stringify(ops)]);
    return r.rows[0].data;
  }
  const expense = (overrides = {}) => ({op_id: randomUUID(), id: randomUUID(), base_version: 0,
    deleted: false, concept: 'Compra ficticia', cents: 1250, category: 0, date: '2026-12-07', ...overrides});
  await login('', 'anon');
  await denied(() => sync());
  await login('');
  await denied(() => sync());
  await login(a);
  same((await sync()).expenses, []);
  const first = expense();
  let r = await sync([first]);
  same(r.owner_id, a);
  same(r.expenses.length, 1);
  same(r.expenses[0].version, 1);
  same(r.receipts[0].status, 'applied');
  r = await sync([first]); // Retry after lost response must not duplicate/increment.
  same(r.expenses.length, 1);
  same(r.expenses[0].version, 1);
  await denied(() => sync([{...first, cents: 1}]));
  // Another login session for the same account receives exactly the shared state.
  await login(a);
  same((await sync()).expenses[0].cents, 1250);
  const edit = expense({id: first.id, base_version: 1, cents: 2000});
  await sync([edit]);
  r = await sync([expense({id: first.id, base_version: 1, cents: 9000})]);
  same(r.receipts[0].status, 'conflict');
  same(r.expenses[0].cents, 2000);
  same(r.expenses[0].version, 2);
  r = await sync([{op_id: randomUUID(), id: first.id, base_version: 2, deleted: true}]);
  same(r.expenses[0].deleted, true);
  r = await sync([expense({id: first.id, base_version: 2})]);
  same(r.receipts[0].status, 'conflict');
  same(r.expenses[0].deleted, true);
  r = await sync([first]); // A very old retry must not resurrect a deleted expense.
  same(r.expenses[0].deleted, true);
  await login(b);
  same((await sync()).expenses, []);
  r = await sync([expense({id: first.id, cents: 500})]);
  same(r.expenses[0].cents, 500); // IDs cannot cross account boundaries.
  await denied(() => db.query('select * from bolsillo_private.expenses'));
  await denied(() => db.query('select * from bolsillo_private.operations'));
  await denied(() => db.query('delete from bolsillo_private.expenses'));
  await login(a);
  same((await sync()).expenses[0].deleted, true);
  for (const bad of [expense({cents: 0}), expense({cents: 0.5}), expense({cents: 1000000000}),
      expense({category: 9}), expense({category: -1}), expense({concept: ' '}),
      expense({concept: 'x'.repeat(121)}), expense({date: '2026-02-30'}),
      expense({date: '0000-01-01'}), expense({base_version: null}), expense({deleted: null})]) {
    await denied(() => sync([bad]));
  }
  await denied(() => sync(Array.from({length: 101}, () => expense())));
  await denied(() => sync({}));
  await denied(() => sync(null));
  const valid = expense();
  await denied(() => sync([valid, expense({cents: 0})]));
  same((await sync()).expenses.length, 1); // The complete batch is atomic.
  r = await sync([valid]);
  same(r.expenses.length, 2);
  // Upgrade a populated server without dropping legacy receipts or expenses.
  await db.exec('reset role');
  const incomeMigration=await readFile('supabase/002_income_balance.sql','utf8');
  await db.exec(incomeMigration);await db.exec(incomeMigration);
  async function sync2(ops=[]) {return (await db.query('select public.bolsillo_sync_v2($1::jsonb) as data',[JSON.stringify(ops)])).rows[0].data;}
  await login('', 'anon');await denied(()=>sync2());
  await login(a);
  same((await sync2()).protocol,2);same((await sync2()).expenses.length,2);
  same((await sync()).protocol,1);same((await sync([first])).expenses.length,2);
  same((await sync2([{...valid,kind:'expense'}])).receipts[0].status,'applied');
  const salary=expense({kind:'income',concept:'Nómina',cents:100000});
  r=await sync2([salary]);same(r.expenses.find(e=>e.id===salary.id).kind,'income');
  same((await sync()).expenses.length,2); // 1.3 never mistakes salary for spending.
  same((await sync2([salary])).expenses.length,3);
  await denied(()=>sync2([{...salary,kind:'expense'}]));
  await denied(()=>sync2([expense({kind:'income',category:6})]));
  await denied(()=>sync2([expense({kind:'unknown'})]));
  await denied(()=>sync2([expense({kind:null})]));
  await denied(()=>sync([expense({kind:'income'})]));
  r=await sync([{op_id:randomUUID(),id:salary.id,base_version:1,deleted:true}]);
  same(r.receipts[0].status,'conflict');same((await sync2()).expenses.find(e=>e.id===salary.id).deleted,false);
  r=await sync2([expense({id:salary.id,base_version:1,kind:'expense'})]);same(r.receipts[0].status,'conflict');
  r=await sync2([{op_id:randomUUID(),id:salary.id,base_version:1,deleted:true,kind:'income'}]);
  same(r.expenses.find(e=>e.id===salary.id).deleted,true);
  await login(b);same((await sync2()).expenses.length,1);
  await db.exec('reset role');
  const peopleMigration=await readFile('supabase/003_income_people.sql','utf8');
  await db.exec(peopleMigration);await db.exec(peopleMigration);
  await login(a);
  same((await sync2()).expenses.find(e=>e.id===salary.id).category,0);
  for(const category of [6,7,8,9]) {
    const movement=expense({kind:'income',category});
    const result=await sync2([movement]);
    same(result.expenses.find(e=>e.id===movement.id).category,category);
    same((await sync2([movement])).receipts[0].status,'applied');
  }
  await denied(()=>sync2([expense({kind:'income',category:10})]));
  await denied(()=>sync2([expense({kind:'expense',category:9})]));
  same((await sync()).expenses.every(e=>e.kind==='expense'),true);
  console.log(`PASS: ${checks} checks (authentication, isolation, retries, conflicts, deletion, validation, atomicity, income migration, legacy compatibility)`);
} finally { await db.close(); }
