package org.ouyalibre.tv;
import java.util.*;import java.net.URL;import java.util.regex.*;import org.json.*;

/** Reads declared public media metadata, never executes page scripts. */
public final class EmbedDiscovery {
 private EmbedDiscovery(){}
 public static List<String> links(String html,String base)throws Exception{
  LinkedHashSet<String> out=new LinkedHashSet<String>();
  Matcher tags=Pattern.compile("<(?:meta|video|source|link)\\b[^>]{0,8000}>",Pattern.CASE_INSENSITIVE).matcher(html);
  while(tags.find()&&out.size()<6){Map<String,String> attrs=new HashMap<String,String>();Matcher a=Pattern.compile("([\\w:-]+)\\s*=\\s*[\"']([^\"']*)[\"']").matcher(tags.group());while(a.find())attrs.put(a.group(1).toLowerCase(Locale.US),a.group(2));String property=attrs.get("property");if(property==null)property=attrs.get("name");if(property!=null&&(property.equals("og:video")||property.equals("og:video:url")||property.equals("og:video:secure_url")))add(out,attrs.get("content"),base);if(tags.group().matches("(?is)<(?:video|source)\\b.*"))add(out,attrs.get("src"),base);if("canonical".equals(attrs.get("rel")))add(out,attrs.get("href"),base);}
  Matcher json=Pattern.compile("<script\\b[^>]*type\\s*=\\s*[\"']application/ld\\+json[\"'][^>]*>([\\s\\S]*?)</script>",Pattern.CASE_INSENSITIVE).matcher(html);int scripts=0;
  while(json.find()&&scripts++<6&&out.size()<6){String raw=json.group(1).trim();if(raw.length()>100000)continue;try{Object object=raw.startsWith("[")?new JSONArray(raw):new JSONObject(raw);walk(object,base,out,0);}catch(JSONException malformed){}}
  return new ArrayList<String>(out);
 }
 private static void walk(Object object,String base,Set<String> out,int depth)throws Exception{if(depth>5||out.size()>=6)return;if(object instanceof JSONArray){JSONArray a=(JSONArray)object;for(int i=0;i<Math.min(30,a.length())&&out.size()<6;i++)walk(a.get(i),base,out,depth+1);}else if(object instanceof JSONObject){JSONObject j=(JSONObject)object;String type=j.optString("@type");if(type.contains("VideoObject")){add(out,j.optString("contentUrl"),base);add(out,j.optString("embedUrl"),base);}for(String key:new String[]{"@graph","video","mainEntity","itemListElement","item"})if(j.has(key))walk(j.get(key),base,out,depth+1);}}
 private static void add(Set<String> out,String raw,String base)throws Exception{if(raw==null||raw.length()==0||raw.length()>4096||out.size()>=6)return;try{URL u=new URL(new URL(base),raw.replace("&amp;","&"));Net.safe(u.toString());if(!u.toString().equals(base))out.add(u.toString());}catch(Exception invalid){}}
}
