package es.bolsillo.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import org.json.*;

/** One serial worker per process owns network requests and token refresh. */
public final class SyncManager {
 public interface Listener {void changed(boolean dataChanged);}
 public interface LoginResult {void ready(JSONObject session);void failed(String message);}
 private static SyncManager instance;
 public static synchronized SyncManager get(Context c){if(instance==null)instance=new SyncManager(c.getApplicationContext());return instance;}
 private final ExpenseDb db;
 private final SessionStore store;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private final Handler main=new Handler(Looper.getMainLooper());
 private volatile Listener listener;
 private boolean queued;
 private volatile boolean authenticated;
 public volatile String status="Sincronización sin configurar";
 private SyncManager(Context c){db=new ExpenseDb(c);store=new SessionStore(c);try{authenticated=store.read()!=null;}catch(Exception ignored){authenticated=false;}
  if(!db.owner().isEmpty())status=authenticated?"Pendiente de sincronizar":"Inicia sesión para sincronizar";
 }
 public boolean signedIn(){return authenticated;}
 public void listen(Listener l){listener=l;}
 public void unlisten(Listener l){if(listener==l)listener=null;}
 private void notifyUI(boolean changed){main.post(()->{Listener l=listener;if(l!=null)l.changed(changed);});}
 private static class HttpError extends IOException{final int code;HttpError(int c){super("HTTP "+c);code=c;}}
 private static class AuthRequired extends IOException{}
 private JSONObject request(String path,JSONObject body,String token)throws Exception{
  if(CloudConfig.URL.isEmpty()||CloudConfig.KEY.isEmpty())throw new IOException("Sin configuración");
  URL url=new URL(CloudConfig.URL+path);
  if(!url.getProtocol().equals("https")&&!CloudConfig.TEST)throw new IOException("HTTPS obligatorio");
  HttpURLConnection c=(HttpURLConnection)url.openConnection();
  try{
   c.setConnectTimeout(15000);c.setReadTimeout(25000);c.setInstanceFollowRedirects(false);c.setRequestMethod("POST");c.setDoOutput(true);
   c.setRequestProperty("apikey",CloudConfig.KEY);c.setRequestProperty("Content-Type","application/json");
   if(token!=null)c.setRequestProperty("Authorization","Bearer "+token);
   try(OutputStream out=c.getOutputStream()){out.write(body.toString().getBytes("UTF-8"));}
   int code=c.getResponseCode();if(code<200||code>=300)throw new HttpError(code);
   ByteArrayOutputStream data=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){data.write(b,0,n);if(data.size()>40*1024*1024)throw new IOException("Respuesta demasiado grande");}}
   return new JSONObject(data.toString("UTF-8"));
  }finally{c.disconnect();}
 }
 private JSONObject session(JSONObject reply)throws JSONException{
  JSONObject user=reply.getJSONObject("user");return new JSONObject().put("owner",user.getString("id")).put("email",user.getString("email")).put("access",reply.getString("access_token")).put("refresh",reply.getString("refresh_token")).put("expires",System.currentTimeMillis()+reply.getLong("expires_in")*1000L);
 }
 public void login(String email,String password,LoginResult callback){worker.execute(()->{
  try{
   JSONObject s=session(request("/auth/v1/token?grant_type=password",new JSONObject().put("email",email.trim()).put("password",password),null));
   if(!db.owner().isEmpty()&&!db.owner().equals(s.getString("owner")))throw new IllegalStateException("Este móvil está vinculado a "+db.email()+". Usa esa misma cuenta para conservar su historial separado.");
   main.post(()->callback.ready(s));
  }catch(Exception e){String msg=e instanceof IllegalStateException?e.getMessage():e instanceof HttpError&&((HttpError)e).code==400?"Correo o contraseña incorrectos, o cuenta sin confirmar.":"No se pudo iniciar sesión. Comprueba Internet y vuelve a intentarlo.";main.post(()->callback.failed(msg));}
 });}
 public void connect(JSONObject s){worker.execute(()->{
  try{db.bind(s.getString("owner"),s.getString("email"));store.save(s);authenticated=true;status="Conectado. Preparando el historial…";notifyUI(true);sync();}
  catch(Exception e){status="No se pudo guardar la sesión. Tus gastos siguen en el móvil.";notifyUI(false);}
 });}
 public void signOut(){worker.execute(()->{store.clear();authenticated=false;status="Sesión cerrada. Los cambios se guardan en este móvil hasta volver a entrar.";notifyUI(false);});}
 private JSONObject refresh(JSONObject s)throws Exception{
  JSONObject fresh;
  try{fresh=session(request("/auth/v1/token?grant_type=refresh_token",new JSONObject().put("refresh_token",s.getString("refresh")),null));}
  catch(HttpError e){if(e.code==400||e.code==401){authenticated=false;store.clear();throw new AuthRequired();}throw e;}
  if(!fresh.getString("owner").equals(db.owner()))throw new IllegalStateException("Cuenta distinta");store.save(fresh);return fresh;
 }
 public synchronized void sync(){if(CloudConfig.URL.isEmpty())return;if(queued||!authenticated)return;queued=true;worker.execute(()->{
  boolean changed=false;
  try{
   status="Sincronizando…";notifyUI(false);JSONObject s=store.read();if(s==null)throw new IllegalStateException("Sin sesión");
   if(!s.getString("owner").equals(db.owner()))throw new IllegalStateException("Cuenta distinta");
   if(s.getLong("expires")<System.currentTimeMillis()+60000)s=refresh(s);
   // Bound one pass to 10 batches; further pending data is sent on the next tick.
   for(int pass=0;pass<10;pass++){
    JSONArray batch=db.batch();JSONObject body=new JSONObject().put("p_operations",batch),reply;
    try{reply=request("/rest/v1/rpc/bolsillo_sync_v2",body,s.getString("access"));}
    catch(HttpError ex){if(ex.code!=401)throw ex;s=refresh(s);reply=request("/rest/v1/rpc/bolsillo_sync_v2",body,s.getString("access"));}
    changed|=db.apply(reply);if(batch.length()<100)break;
   }
   int conflicts=db.conflicts(),pending=db.pending();
   status=conflicts>0?conflicts+" cambios necesitan revisión":pending>0?pending+" cambios pendientes de enviar":"Sincronizado · "+java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
  }catch(AuthRequired e){status="La sesión ha caducado. Vuelve a entrar con la misma cuenta; tus cambios siguen guardados.";
  }catch(HttpError e){
   if(e.code==400||e.code==401){status="Revisa tu sesión o los cambios pendientes. Tus gastos siguen guardados.";}
   else if(e.code==404||e.code==403)status="El servicio compartido necesita actualizarse o revisar sus permisos. Consulta la guía de actualización.";
   else status="Servidor no disponible. Tus cambios siguen pendientes.";
  }catch(Exception e){status="No se pudo sincronizar. Tus cambios siguen guardados; reintentaremos al abrir la app.";}
  finally{synchronized(this){queued=false;}notifyUI(changed);}
 });}
}
