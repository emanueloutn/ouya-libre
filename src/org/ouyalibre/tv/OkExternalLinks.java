package org.ouyalibre.tv;
import org.json.*;import java.util.*;import java.util.regex.*;

/** Literal references published in the matching result's metadata, not recommended videos. */
public final class OkExternalLinks {
 static List<Item> extract(Object data,String title,String origin,String query)throws Exception{
  Map<String,Item> found=new LinkedHashMap<String,Item>();if(!SearchQuery.matches(title,query))return new ArrayList<Item>();scan(data,title,origin,found,0,new int[]{0});return new ArrayList<Item>(found.values());
 }
 private static void scan(Object data,String title,String origin,Map<String,Item> found,int depth,int[] nodes)throws Exception{
  Net.checkBudget();if(depth>8||++nodes[0]>600||found.size()>=12)return;
  if(data instanceof JSONObject){JSONObject object=(JSONObject)data;Iterator<String> keys=object.keys();while(keys.hasNext()){String key=keys.next(),lower=key.toLowerCase(Locale.US);if(lower.contains("recommend")||lower.contains("related")||lower.equals("owner")||lower.equals("ads")||lower.contains("advert"))continue;scan(object.opt(key),title,origin,found,depth+1,nodes);}}
  else if(data instanceof JSONArray){JSONArray array=(JSONArray)data;for(int i=0;i<array.length();i++)scan(array.opt(i),title,origin,found,depth+1,nodes);}
  else if(data instanceof String){String text=(String)data;if(text.length()>128*1024)text=text.substring(0,128*1024);text=text.replace("\\/","/").replace("&quot;","\"").replace("&#39;","'").replace("&lt;","<").replace("&gt;",">").replace("&amp;","&");if(text.contains("%")&&text.toLowerCase(Locale.US).contains("uqload"))try{text=java.net.URLDecoder.decode(text,"UTF-8");}catch(Exception ignored){}
   Matcher urls=Pattern.compile("(?i)(?:https?:)?//(?:www\\.)?uqload\\.(?:vc|com)/[^\\s\"'<>\\\\]+").matcher(text);
   while(urls.find()&&found.size()<12){String raw=urls.group().replaceAll("[),.;}\\]]+$","");String url;try{url=PublicPageLinks.target(raw,origin);}catch(Exception ignored){continue;}if(url==null||found.containsKey(url))continue;Item item=new Item("Enlace público",url,title,"Enlace publicado en el resultado de OK.ru; reproducción comprobada por separado.",OkSource.language(title),url);item.origin=origin;found.put(url,item);}
  }
 }
}
