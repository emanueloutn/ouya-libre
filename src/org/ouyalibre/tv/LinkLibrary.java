package org.ouyalibre.tv;

import android.content.*;
import org.json.*;
import java.io.IOException;
import java.util.*;

/** User-curated links, separate from favorites, playback history and IPTV. */
public final class LinkLibrary {
 private final SharedPreferences prefs;
 public LinkLibrary(Context context){prefs=context.getSharedPreferences("public-links",0);}
 public List<Item> items(){List<Item> items=new ArrayList<Item>();try{JSONArray array=new JSONArray(prefs.getString("items","[]"));for(int i=0;i<array.length();i++)try{items.add(Item.from(array.getJSONObject(i)));}catch(Exception ignored){}}catch(Exception ignored){}return items;}
 public List<Item> search(String query){List<Item> found=new ArrayList<Item>();String q=OkSource.normalize(query).trim();for(Item item:items()){String text=OkSource.normalize(item.title+" "+Ui.site(item.url)+(item.origin.length()>0?" "+Ui.site(item.origin):""));boolean match=true;for(String word:q.split(" +"))if(word.length()>0&&!text.contains(word)){match=false;break;}if(match)found.add(item);}return found;}
 public void put(Item item)throws Exception{List<Item> items=items();boolean existing=false;for(Item old:items)if(old.url.equals(item.url))existing=true;if(!existing&&items.size()>=300)throw new IOException(Texts.get("La biblioteca admite hasta 300 enlaces. Elimina uno antes de añadir otro."));List<Item> updated=new ArrayList<Item>();if(!existing)updated.add(item);boolean replaced=false;for(Item old:items)if(old.url.equals(item.url)){if(!replaced){updated.add(item);replaced=true;}}else updated.add(old);write(updated);}
 public void remove(String url)throws Exception{List<Item> updated=new ArrayList<Item>();for(Item item:items())if(!item.url.equals(url))updated.add(item);write(updated);}
 private void write(List<Item> items)throws Exception{JSONArray array=new JSONArray();for(Item item:items)array.put(item.json());if(!prefs.edit().putString("items",array.toString()).commit())throw new IOException(Texts.get("No se pudo guardar la biblioteca."));}
}
