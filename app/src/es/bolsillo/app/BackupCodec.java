package es.bolsillo.app;
import java.util.*;
import org.json.*;

/** v1 contains expenses only; v2 explicitly identifies each movement's kind. */
public final class BackupCodec {
 public static String encode(List<ExpenseDb.Entry> entries)throws JSONException{
  JSONArray rows=new JSONArray();for(ExpenseDb.Entry e:entries){JSONObject j=ExpenseDb.json(e,false);j.remove("deleted");rows.put(j);}
  return new JSONObject().put("app","Bolsillo").put("version",2).put("currency","EUR").put("expenses",rows).toString(2);
 }
 public static ArrayList<ExpenseDb.Entry> decode(String text)throws JSONException{
  JSONObject o=new JSONObject(text);int version=o.getInt("version");
  if(!o.getString("app").equals("Bolsillo")||!o.getString("currency").equals("EUR")||(version!=1&&version!=2))throw new IllegalArgumentException("Copia no compatible");
  JSONArray a=o.getJSONArray("expenses");if(a.length()>50000)throw new IllegalArgumentException("Demasiados movimientos");
  HashSet<String> ids=new HashSet<>();ArrayList<ExpenseDb.Entry> result=new ArrayList<>();
  for(int i=0;i<a.length();i++){
   JSONObject j=a.getJSONObject(i);
   if(version==1){if(j.has("kind")&&!j.getString("kind").equals("expense"))throw new IllegalArgumentException("Tipo incompatible con copia antigua");j.put("kind","expense");}
   else if(!j.has("kind"))throw new IllegalArgumentException("Falta el tipo de movimiento");
   if(!(j.get("cents") instanceof Number)||!(j.get("category") instanceof Number)||!j.get("cents").toString().matches("[0-9]+")||!j.get("category").toString().matches("[0-9]+"))throw new IllegalArgumentException("Importe o categoría no válidos");
   ExpenseDb.Entry e=ExpenseDb.entry(j);if(!ids.add(e.id))throw new IllegalArgumentException("Identificador duplicado");result.add(e);
  }
  return result;
 }
}
