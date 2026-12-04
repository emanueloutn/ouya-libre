package org.ouyalibre.tv;
import android.content.Context;import android.database.Cursor;import android.database.sqlite.*;import android.content.ContentValues;import org.json.*;import java.util.*;
/** Bounded metadata cache. Media URLs and access proofs are never cached here. */
public final class SearchCache extends SQLiteOpenHelper {
 public SearchCache(Context context){super(context,"search-metadata.db",null,1);}
 public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE metadata (cache_key TEXT PRIMARY KEY, created INTEGER, payload TEXT)");}
 public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion){}
 public synchronized List<Item> get(String key){Cursor c=null;try{c=getReadableDatabase().query("metadata",new String[]{"created","payload"},"cache_key=?",new String[]{key},null,null,null);if(!c.moveToFirst()||System.currentTimeMillis()-c.getLong(0)>600000)return null;JSONArray a=new JSONArray(c.getString(1));List<Item> out=new ArrayList<Item>();for(int i=0;i<a.length();i++)out.add(Item.from(a.getJSONObject(i)));return out;}catch(Exception e){return null;}finally{if(c!=null)c.close();}}
 public synchronized void put(String key,List<Item> items){try{JSONArray a=new JSONArray();for(int i=0;i<Math.min(items.size(),80);i++)a.put(items.get(i).json());String payload=a.toString();if(payload.length()>200000)return;SQLiteDatabase db=getWritableDatabase();ContentValues v=new ContentValues();v.put("cache_key",key);v.put("created",System.currentTimeMillis());v.put("payload",payload);db.insertWithOnConflict("metadata",null,v,SQLiteDatabase.CONFLICT_REPLACE);db.execSQL("DELETE FROM metadata WHERE cache_key NOT IN (SELECT cache_key FROM metadata ORDER BY created DESC LIMIT 48)");}catch(Exception e){android.util.Log.w("SearchCache","Metadata cache unavailable",e);}}
}
