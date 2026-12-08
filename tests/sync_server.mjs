// Test-only REST facade over the actual PostgreSQL migration. Never uses Supabase credentials.
import { createRequire } from 'node:module';
import { resolve } from 'node:path';
import { readFile } from 'node:fs/promises';
import http from 'node:http';
const require=createRequire(resolve(process.env.PGLITE_ROOT||'build/db-tests','package.json'));
const {PGlite}=require('@electric-sql/pglite');const db=new PGlite();
const owner='11111111-1111-4111-8111-111111111111';
await db.exec(`create role anon nologin;create role authenticated nologin;create schema auth;create table auth.users(id uuid primary key);create function auth.uid() returns uuid language sql stable as $$select nullif(current_setting('request.jwt.claim.sub',true),'')::uuid$$;grant usage on schema auth to authenticated;grant execute on function auth.uid() to authenticated;insert into auth.users values ('${owner}');`);
await db.exec(await readFile('supabase/001_shared_expenses.sql','utf8'));
await db.exec(await readFile('supabase/002_income_balance.sql','utf8'));
await db.exec(await readFile('supabase/003_income_people.sql','utf8'));
let queue=Promise.resolve();let available=true;let refreshes=0;
const server=http.createServer(async(req,res)=>{
 let raw='';for await(const chunk of req)raw+=chunk;
 const send=(status,body)=>{res.writeHead(status,{'Content-Type':'application/json'});res.end(JSON.stringify(body));};
 if(req.url==='/test/offline'){available=false;return send(200,{});}
 if(req.url==='/test/online'){available=true;return send(200,{});}
 if(req.url==='/test/status')return send(200,{refreshes});
 if(req.url==='/test/reset'){queue=queue.then(async()=>{await db.exec('reset role;truncate bolsillo_private.expenses,bolsillo_private.operations');available=true;refreshes=0;send(200,{});});return;}
 if(!available)return send(503,{});
 if(req.url.startsWith('/auth/v1/token')){
  const b=JSON.parse(raw||'{}');const refresh=req.url.includes('refresh_token');
  if((!refresh&&(b.email!=='prueba@example.invalid'||b.password!=='SoloPrueba123!'))||(refresh&&b.refresh_token!=='test-refresh'))return send(400,{});
  if(refresh)refreshes++;
  return send(200,{access_token:'test-access',refresh_token:'test-refresh',expires_in:refresh?3600:1,user:{id:owner,email:'prueba@example.invalid'}});
 }
 if(!['/rest/v1/rpc/bolsillo_sync','/rest/v1/rpc/bolsillo_sync_v2'].includes(req.url))return send(404,{});
 if(req.headers.authorization!=='Bearer test-access')return send(401,{});
 queue=queue.then(async()=>{
  try{
   await db.exec('reset role');await db.query("select set_config('request.jwt.claim.sub',$1,false)",[owner]);await db.exec('set role authenticated');
   const fn=req.url.endsWith('_v2')?'bolsillo_sync_v2':'bolsillo_sync';
   const r=await db.query('select public.'+fn+'($1::jsonb) as data',[JSON.stringify(JSON.parse(raw).p_operations)]);send(200,r.rows[0].data);
  }catch(e){send(400,{error:'Rejected test operation'});}
 });
});
server.listen(18765,'127.0.0.1',()=>console.log('Test database listening on 127.0.0.1:18765'));
