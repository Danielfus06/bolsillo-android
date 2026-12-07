package es.bolsillo.tests;
import android.app.Instrumentation;
import android.os.Bundle;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import es.bolsillo.app.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.UUID;

/** Real Android SQLite and HTTP, two independent installations' storage. Synthetic data only. */
public class SyncInstrumentation extends Instrumentation {
 int checks=0;
 final String owner="11111111-1111-4111-8111-111111111111";
 void check(boolean yes,String message){if(!yes)throw new AssertionError(message);checks++;}
 ExpenseDb.Entry e(String id,String name,long cents){return new ExpenseDb.Entry(id,name,cents,0,"2026-12-07");}
 JSONObject rpc(JSONArray ops)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL("http://127.0.0.1:18765/rest/v1/rpc/bolsillo_sync").openConnection();
  c.setConnectTimeout(10000);c.setReadTimeout(15000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Authorization","Bearer test-access");c.setRequestProperty("Content-Type","application/json");
  try{try(OutputStream out=c.getOutputStream()){out.write(new JSONObject().put("p_operations",ops).toString().getBytes("UTF-8"));}
   if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());ByteArrayOutputStream data=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)data.write(b,0,n);}return new JSONObject(data.toString("UTF-8"));
  }finally{c.disconnect();}
 }
 void push(ExpenseDb d)throws Exception{d.apply(rpc(d.batch()));}
 void pull(ExpenseDb d)throws Exception{d.apply(rpc(new JSONArray()));}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();ExpenseDb a=null,b=null;Context c=getTargetContext();
  try{
   if(!CloudConfig.TEST)throw new IllegalStateException("Test build required");
   // Only disposable test files. Never delete or clear bolsillo.db.
   c.deleteDatabase("sync-test-a.db");c.deleteDatabase("sync-test-b.db");
   SQLiteDatabase old=c.openOrCreateDatabase("sync-test-a.db",0,null);
   old.execSQL("CREATE TABLE expenses(id TEXT PRIMARY KEY,concept TEXT NOT NULL,cents INTEGER NOT NULL CHECK(cents>0),category INTEGER NOT NULL,date TEXT NOT NULL)");
   String id=UUID.randomUUID().toString();old.execSQL("INSERT INTO expenses VALUES (?,?,1250,0,'2026-12-07')",new Object[]{id,"Compra previa"});old.setVersion(1);old.close();
   a=new ExpenseDb(c,"sync-test-a.db");check(a.all().size()==1,"upgrade keeps existing expense");check(a.owner().isEmpty(),"upgrade does not upload automatically");
   a.bind(owner,"prueba@example.invalid");check(a.pending()==1,"existing data queued after consent");push(a);check(a.pending()==0,"initial upload acknowledged");
   b=new ExpenseDb(c,"sync-test-b.db");b.bind(owner,"prueba@example.invalid");pull(b);check(b.all().size()==1&&b.all().get(0).cents==1250,"second phone sees first expense");
   String second=UUID.randomUUID().toString();b.save(e(second,"Desde B",2500));push(b);pull(a);check(a.all().size()==2,"first phone sees second phone's expense");
   String offline=UUID.randomUUID().toString();a.save(e(offline,"Sin conexión",700));a.close();a=new ExpenseDb(c,"sync-test-a.db");check(a.pending()==1,"pending survives restart");check(b.all().size()==2,"offline write stays local");
   JSONArray batch=a.batch();JSONObject lost=rpc(batch);a.close();a=new ExpenseDb(c,"sync-test-a.db");check(a.batch().toString().equals(batch.toString()),"retry payload persists unchanged");a.apply(rpc(a.batch()));pull(b);check(b.all().size()==3,"retry does not duplicate");check(a.remote(offline).getLong("version")==1,"retry does not increment version");
   a.save(e(id,"Edición A",2000));batch=a.batch();JSONObject reply=rpc(batch);a.save(e(id,"Otra edición mientras se envía",2100));a.apply(reply);check(a.pending()==1,"new edit survives old acknowledgement");push(a);pull(b);check(b.remote(id).getLong("cents")==2100,"new edit sent using acknowledged version");
   a.save(e(id,"Edición simultánea A",3000));b.save(e(id,"Edición simultánea B",4000));push(a);push(b);check(b.conflicts()==1,"simultaneous edits conflict");check(b.pending()==1,"conflicting local edit retained");b.resolve(id,true);push(b);pull(a);check(a.remote(id).getLong("cents")==4000,"explicit local resolution propagates");
   // A pull must not rebase a pending edit onto someone else's newer version.
   b.save(e(id,"Pendiente antigua",4500));a.save(e(id,"Nueva remota",5000));push(a);pull(b);push(b);check(b.conflicts()==1,"pull cannot silently rebase old local edit");b.resolve(id,false);check(b.pending()==0,"use shared discards only explicitly chosen change");
   b.save(e(id,"Edición sin conexión",6000));a.delete(id);push(a);push(b);check(b.conflicts()==1,"remote delete conflicts with stale edit");b.resolve(id,false);check(b.all().size()==2,"remote deletion applied after resolution");
   String temporary=UUID.randomUUID().toString();a.save(e(temporary,"Temporal",10));a.delete(temporary);push(a);check(a.pending()==0,"unsent creation then deletion cancels locally");
   // Copy restored on another phone uses original UUIDs and must not duplicate.
   String duplicate=UUID.randomUUID().toString();a.save(e(duplicate,"Copia común",900));push(a);b.save(e(duplicate,"Copia común",900));push(b);check(b.conflicts()==0&&b.pending()==0,"identical restored IDs merge without conflict");
   // Lost acknowledgement, remote edit and a new local edit must still conflict.
   a.save(e(duplicate,"Enviado sin respuesta",1000));batch=a.batch();rpc(batch);
   a.save(e(duplicate,"Nuevo local tras perder respuesta",1100));pull(b);b.save(e(duplicate,"Cambio posterior de B",1200));push(b);
   a.apply(rpc(a.batch()));push(a);check(a.conflicts()==1,"lost ack cannot rebase onto someone else's later edit");a.resolve(duplicate,false);
   // A draft's original revision is retained even if a background pull advances it.
   long viewed=a.version(duplicate);b.save(e(duplicate,"Cambio mientras A tiene formulario",1300));push(b);pull(a);
   a.save(e(duplicate,"Formulario antiguo",1400),viewed);push(a);check(a.conflicts()==1,"stale open draft conflicts instead of silently overwriting");a.resolve(duplicate,false);
   boolean denied=false;try{b.bind(UUID.randomUUID().toString(),"otra@example.invalid");}catch(IllegalStateException expected){denied=true;}check(denied,"cannot mix accounts");
   denied=false;try{b.apply(new JSONObject().put("protocol",1).put("owner_id",UUID.randomUUID().toString()).put("expenses",new JSONArray()).put("receipts",new JSONArray()));}catch(IllegalStateException expected){denied=true;}check(denied,"reject another owner's response");
   result.putString("stream","PASS: "+checks+" Android checks (migration, two stores, HTTP, retries, offline, conflicts, deletion, account isolation)\n");finish(-1,result);
  }catch(Throwable e){result.putString("stream","FAIL: "+e.toString()+"\n"+android.util.Log.getStackTraceString(e));finish(0,result);}
  finally{if(a!=null)a.close();if(b!=null)b.close();c.deleteDatabase("sync-test-a.db");c.deleteDatabase("sync-test-b.db");}
 }
}
