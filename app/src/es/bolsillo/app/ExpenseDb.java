package es.bolsillo.app;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import java.util.*;
public final class ExpenseDb extends SQLiteOpenHelper {
 public static class Entry {
  public String id,concept,date; public long cents; public int category;
  public Entry(String i,String n,long a,int c,String d){id=i;concept=n;cents=a;category=c;date=d;}
 }
 public ExpenseDb(Context c){super(c,"bolsillo.db",null,1);}
 public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE expenses(id TEXT PRIMARY KEY,concept TEXT NOT NULL,cents INTEGER NOT NULL CHECK(cents>0),category INTEGER NOT NULL,date TEXT NOT NULL)");}
 public void onUpgrade(SQLiteDatabase db,int a,int b){throw new IllegalStateException("Versión no compatible");}
 public void save(Entry e){put(getWritableDatabase(),e);}
 private void put(SQLiteDatabase db,Entry e){ContentValues v=new ContentValues();v.put("id",e.id);v.put("concept",e.concept);v.put("cents",e.cents);v.put("category",e.category);v.put("date",e.date);db.insertWithOnConflict("expenses",null,v,SQLiteDatabase.CONFLICT_REPLACE);}
 public void delete(String id){getWritableDatabase().delete("expenses","id=?",new String[]{id});}
 public ArrayList<Entry> all(){ArrayList<Entry> list=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,concept,cents,category,date FROM expenses ORDER BY date DESC,rowid DESC",null)){while(c.moveToNext())list.add(new Entry(c.getString(0),c.getString(1),c.getLong(2),c.getInt(3),c.getString(4)));}return list;}
 public int merge(ArrayList<Entry> list){SQLiteDatabase db=getWritableDatabase();int added=0;db.beginTransaction();try{for(Entry e:list){try(Cursor c=db.rawQuery("SELECT id FROM expenses WHERE id=?",new String[]{e.id})){if(c.moveToFirst())continue;}put(db,e);added++;}db.setTransactionSuccessful();}finally{db.endTransaction();}return added;}
}
