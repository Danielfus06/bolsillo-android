package es.bolsillo.app;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import java.util.*;
import org.json.*;
import java.time.LocalDate;
public final class ExpenseDb extends SQLiteOpenHelper {
 public static class Entry {
  public String id,concept,date,kind; public long cents; public int category;
  public Entry(String i,String n,long a,int c,String d){this(i,n,a,c,d,"expense");}
  public Entry(String i,String n,long a,int c,String d,String k){id=i;concept=n;cents=a;category=c;date=d;kind=k;}
 }
 public ExpenseDb(Context c){this(c,"bolsillo.db");}
 public ExpenseDb(Context c,String databaseName){super(c,databaseName,null,3);}
 public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE expenses(id TEXT PRIMARY KEY,concept TEXT NOT NULL,cents INTEGER NOT NULL CHECK(cents>0),category INTEGER NOT NULL,date TEXT NOT NULL,kind TEXT NOT NULL DEFAULT 'expense' CHECK(kind IN ('expense','income')))");createSync(db);}
 public void onUpgrade(SQLiteDatabase db,int a,int b){if(b!=3||a<1||a>2)throw new IllegalStateException("Versión no compatible");if(a==1)createSync(db);db.execSQL("ALTER TABLE expenses ADD COLUMN kind TEXT NOT NULL DEFAULT 'expense' CHECK(kind IN ('expense','income'))");}
 public void save(Entry e){save(e,-1);}
 public void save(Entry e,long expected){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{put(d,e);if(!owner(d).isEmpty())dirty(d,expected(json(e,false),expected));d.setTransactionSuccessful();}finally{d.endTransaction();}}
 private void put(SQLiteDatabase db,Entry e){ContentValues v=new ContentValues();v.put("id",e.id);v.put("concept",e.concept);v.put("cents",e.cents);v.put("category",e.category);v.put("date",e.date);v.put("kind",e.kind);if(db.insertWithOnConflict("expenses",null,v,SQLiteDatabase.CONFLICT_REPLACE)==-1)throw new IllegalStateException("No se pudo guardar");}
 public void delete(String id){delete(id,-1);}
 public void delete(String id,long expected){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{Entry e=find(d,id);if(e!=null&&!owner(d).isEmpty())dirty(d,expected(json(e,true),expected));d.delete("expenses","id=?",new String[]{id});d.setTransactionSuccessful();}finally{d.endTransaction();}}
 public ArrayList<Entry> all(){ArrayList<Entry> list=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,concept,cents,category,date,kind FROM expenses ORDER BY date DESC,rowid DESC",null)){while(c.moveToNext())list.add(new Entry(c.getString(0),c.getString(1),c.getLong(2),c.getInt(3),c.getString(4),c.getString(5)));}return list;}
 public int merge(ArrayList<Entry> list){SQLiteDatabase db=getWritableDatabase();int added=0;db.beginTransaction();try{for(Entry e:list){try(Cursor c=db.rawQuery("SELECT id FROM expenses WHERE id=?",new String[]{e.id})){if(c.moveToFirst())continue;}put(db,e);if(!owner(db).isEmpty())dirty(db,json(e,false));added++;}db.setTransactionSuccessful();}finally{db.endTransaction();}return added;}
 private void createSync(SQLiteDatabase d){
  d.execSQL("CREATE TABLE sync_meta(k TEXT PRIMARY KEY,v TEXT NOT NULL)");
  d.execSQL("CREATE TABLE sync_remote(id TEXT PRIMARY KEY,payload TEXT NOT NULL)");
  d.execSQL("CREATE TABLE sync_dirty(id TEXT PRIMARY KEY,payload TEXT NOT NULL,generation TEXT NOT NULL,conflict INTEGER NOT NULL DEFAULT 0)");
  d.execSQL("CREATE TABLE sync_outbox(op_id TEXT PRIMARY KEY,id TEXT NOT NULL UNIQUE,payload TEXT NOT NULL,generation TEXT NOT NULL)");
 }
 private String scalar(SQLiteDatabase d,String sql,String...args){try(Cursor c=d.rawQuery(sql,args)){return c.moveToFirst()?c.getString(0):"";}}
 private String owner(SQLiteDatabase d){return scalar(d,"SELECT v FROM sync_meta WHERE k='owner'");}
 public String owner(){return owner(getReadableDatabase());}
 public int pending(){return Integer.parseInt(scalar(getReadableDatabase(),"SELECT count(*) FROM sync_dirty"));}
 public int conflicts(){return Integer.parseInt(scalar(getReadableDatabase(),"SELECT count(*) FROM sync_dirty WHERE conflict=1"));}
 private void meta(SQLiteDatabase d,String k,String v){ContentValues c=new ContentValues();c.put("k",k);c.put("v",v);d.insertWithOnConflict("sync_meta",null,c,SQLiteDatabase.CONFLICT_REPLACE);}
 public String email(){return scalar(getReadableDatabase(),"SELECT v FROM sync_meta WHERE k='email'");}
 public void bind(String uid,String email){
  UUID.fromString(uid);SQLiteDatabase d=getWritableDatabase();d.beginTransaction();
  try{String existing=owner(d);if(!existing.isEmpty()&&!existing.equals(uid))throw new IllegalStateException("Este historial pertenece a otra cuenta. Inicia sesión con "+email()+".");
   if(existing.isEmpty()){meta(d,"owner",uid);meta(d,"email",email);for(Entry e:all())dirty(d,json(e,false));}
   d.setTransactionSuccessful();
  }finally{d.endTransaction();}
 }
 public static JSONObject json(Entry e,boolean deleted){try{return new JSONObject().put("kind",e.kind).put("id",e.id).put("concept",e.concept).put("cents",e.cents).put("category",e.category).put("date",e.date).put("deleted",deleted);}catch(JSONException x){throw new IllegalArgumentException(x);}}
 public static Entry entry(JSONObject j)throws JSONException{
  String kind=j.optString("kind","expense");if(!kind.equals("expense")&&!kind.equals("income"))throw new IllegalArgumentException("Tipo no válido");
  String id=j.getString("id"),name=j.getString("concept"),date=j.getString("date");UUID.fromString(id);
  LocalDate parsed=LocalDate.parse(date);long cents=j.getLong("cents");int cat=j.getInt("category");
  if(!parsed.toString().equals(date)||parsed.getYear()<1||parsed.getYear()>9999||name.trim().isEmpty()||name.length()>120||cents<1||cents>999999999L||cat<0||cat>(kind.equals("income")?5:8))throw new IllegalArgumentException("Gasto remoto no válido");
  return new Entry(id,name,cents,cat,date,kind);
 }
 private Entry find(SQLiteDatabase d,String id){try(Cursor c=d.rawQuery("SELECT id,concept,cents,category,date,kind FROM expenses WHERE id=?",new String[]{id})){return c.moveToFirst()?new Entry(c.getString(0),c.getString(1),c.getLong(2),c.getInt(3),c.getString(4),c.getString(5)):null;}}
 private JSONObject expected(JSONObject p,long v){try{return p.put("_expected",v);}catch(JSONException e){throw new IllegalArgumentException(e);}}
 public long version(String id){try{JSONObject r=remote(id);return r==null?0:r.getLong("version");}catch(JSONException e){throw new IllegalStateException(e);}}
 private void dirty(SQLiteDatabase d,JSONObject payload){try{
  String id=payload.getString("id");String existing=scalar(d,"SELECT payload FROM sync_dirty WHERE id=?",id);String remote=scalar(d,"SELECT payload FROM sync_remote WHERE id=?",id);
  payload.put("_base_version",!existing.isEmpty()?new JSONObject(existing).getLong("_base_version"):payload.optLong("_expected",-1)>=0?payload.getLong("_expected"):remote.isEmpty()?0:new JSONObject(remote).getLong("version"));payload.remove("_expected");ContentValues c=new ContentValues();c.put("payload",payload.toString());c.put("generation",UUID.randomUUID().toString());
  if(d.update("sync_dirty",c,"id=?",new String[]{id})==0){c.put("id",id);d.insertOrThrow("sync_dirty",null,c);}
 }catch(JSONException x){throw new IllegalArgumentException(x);}}
 public JSONArray batch()throws JSONException{
  SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{
   int existing=Integer.parseInt(scalar(d,"SELECT count(*) FROM sync_outbox"));
   if(existing==0)try(Cursor c=d.rawQuery("SELECT id,payload,generation FROM sync_dirty WHERE conflict=0 ORDER BY rowid LIMIT 100",null)){
    while(c.moveToNext()){
     String remote=scalar(d,"SELECT payload FROM sync_remote WHERE id=?",c.getString(0));JSONObject op=new JSONObject(c.getString(1));
     if(op.getBoolean("deleted")&&remote.isEmpty()){d.delete("sync_dirty","id=?",new String[]{c.getString(0)});continue;}
     op.put("base_version",op.getLong("_base_version"));op.remove("_base_version");String opId=UUID.randomUUID().toString();op.put("op_id",opId);
     ContentValues v=new ContentValues();v.put("op_id",opId);v.put("id",c.getString(0));v.put("payload",op.toString());v.put("generation",c.getString(2));d.insertOrThrow("sync_outbox",null,v);
    }
   }
   JSONArray result=new JSONArray();try(Cursor c=d.rawQuery("SELECT payload FROM sync_outbox ORDER BY rowid",null)){while(c.moveToNext())result.put(new JSONObject(c.getString(0)));}
   d.setTransactionSuccessful();return result;
  }finally{d.endTransaction();}
 }
 private static boolean same(JSONObject a,JSONObject b)throws JSONException{
  if(!a.optString("kind","expense").equals(b.optString("kind","expense")))return false;
  if(a.getBoolean("deleted")&&b.getBoolean("deleted"))return true;
  return a.getBoolean("deleted")==b.getBoolean("deleted")&&a.getString("concept").equals(b.getString("concept"))&&a.getLong("cents")==b.getLong("cents")&&a.getInt("category")==b.getInt("category")&&a.getString("date").equals(b.getString("date"));
 }
 public boolean apply(JSONObject response)throws JSONException{
  if(response.getInt("protocol")!=2||!response.getString("owner_id").equals(owner()))throw new IllegalStateException("La respuesta pertenece a otra cuenta");
  JSONArray rows=response.getJSONArray("expenses"),acks=response.getJSONArray("receipts");if(rows.length()>50000)throw new IllegalArgumentException("Historial demasiado grande");
  HashMap<String,JSONObject> remote=new HashMap<>();
  for(int i=0;i<rows.length();i++){JSONObject j=rows.getJSONObject(i);Entry e=entry(j);j.getBoolean("deleted");if(j.getLong("version")<1||remote.put(e.id,j)!=null)throw new IllegalArgumentException("Respuesta no válida");}
  SQLiteDatabase d=getWritableDatabase();boolean changed=false;d.beginTransaction();try{
   // Keep the entire received snapshot, including tombstones, as the next base.
   for(Map.Entry<String,JSONObject> r:remote.entrySet()){
    String old=scalar(d,"SELECT payload FROM sync_remote WHERE id=?",r.getKey());if(old.isEmpty()||!same(new JSONObject(old),r.getValue()))changed=true;
    ContentValues v=new ContentValues();v.put("id",r.getKey());v.put("payload",r.getValue().toString());d.insertWithOnConflict("sync_remote",null,v,SQLiteDatabase.CONFLICT_REPLACE);
   }
   for(int i=0;i<acks.length();i++){
    JSONObject ack=acks.getJSONObject(i);String opId=ack.getString("op_id"),status=ack.getString("status");
    if(!status.equals("applied")&&!status.equals("conflict"))throw new IllegalArgumentException("Confirmación no válida");
    try(Cursor c=d.rawQuery("SELECT id,generation,payload FROM sync_outbox WHERE op_id=?",new String[]{opId})){
     if(!c.moveToFirst())throw new IllegalArgumentException("Operación desconocida");String id=c.getString(0),gen=c.getString(1);
     if(status.equals("applied")){
      int removed=d.delete("sync_dirty","id=? AND generation=?",new String[]{id,gen});
      // On a retry, the snapshot may include someone else's later edit. Rebase
      // only onto this operation's own revision, never onto that newer snapshot.
      if(removed==0){String newer=scalar(d,"SELECT payload FROM sync_dirty WHERE id=?",id);if(!newer.isEmpty()){JSONObject p=new JSONObject(newer);p.put("_base_version",new JSONObject(c.getString(2)).getLong("base_version")+1);ContentValues v=new ContentValues();v.put("payload",p.toString());d.update("sync_dirty",v,"id=?",new String[]{id});}}
     }
     else{String local=scalar(d,"SELECT payload FROM sync_dirty WHERE id=?",id);JSONObject server=remote.get(id);
      if(!local.isEmpty()&&server!=null&&same(new JSONObject(local),server))d.delete("sync_dirty","id=?",new String[]{id});
      else{ContentValues v=new ContentValues();v.put("conflict",1);d.update("sync_dirty",v,"id=?",new String[]{id});changed=true;}
     }
    }
    d.delete("sync_outbox","op_id=?",new String[]{opId});
   }
   for(Map.Entry<String,JSONObject> r:remote.entrySet())if(scalar(d,"SELECT id FROM sync_dirty WHERE id=?",r.getKey()).isEmpty())applyRow(d,r.getValue());
   d.setTransactionSuccessful();return changed;
  }finally{d.endTransaction();}
 }
 private void applyRow(SQLiteDatabase d,JSONObject j)throws JSONException{if(j.getBoolean("deleted"))d.delete("expenses","id=?",new String[]{j.getString("id")});else put(d,entry(j));}
 public ArrayList<JSONObject> conflictRows()throws JSONException{
  ArrayList<JSONObject> result=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT payload FROM sync_dirty WHERE conflict=1",null)){while(c.moveToNext())result.add(new JSONObject(c.getString(0)));}return result;
 }
 public JSONObject remote(String id)throws JSONException{String s=scalar(getReadableDatabase(),"SELECT payload FROM sync_remote WHERE id=?",id);return s.isEmpty()?null:new JSONObject(s);}
 public void resolve(String id,boolean keepLocal)throws JSONException{
  SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{
   if(keepLocal){String local=scalar(d,"SELECT payload FROM sync_dirty WHERE id=?",id);if(local.isEmpty())throw new IllegalStateException("Conflicto ya resuelto");JSONObject p=new JSONObject(local),r=remote(id);p.put("_base_version",r==null?0:r.getLong("version"));ContentValues v=new ContentValues();v.put("payload",p.toString());v.put("conflict",0);v.put("generation",UUID.randomUUID().toString());d.update("sync_dirty",v,"id=?",new String[]{id});}
   else{JSONObject r=remote(id);if(r!=null)applyRow(d,r);else d.delete("expenses","id=?",new String[]{id});d.delete("sync_dirty","id=?",new String[]{id});}
   d.setTransactionSuccessful();
  }finally{d.endTransaction();}
 }
}
