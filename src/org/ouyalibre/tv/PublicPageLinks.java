package org.ouyalibre.tv;

import android.text.Html;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.regex.*;

/** Public page references; no script execution or form submission. */
public final class PublicPageLinks {
 private static final int MAX_BYTES=1024*1024;
 static String clean(String value){return Html.fromHtml(value).toString().replaceAll("\\s+"," ").trim();}
 static List<Item> metadata(Item item)throws Exception{return OkExternalLinks.extract(new org.json.JSONObject().put("description",item.description),item.title,item.origin.length()>0?item.origin:item.url,item.title);}
 static void accessible(String html)throws IOException{
  if(Pattern.compile("(?is)<input\\b[^>]*type\\s*=\\s*['\"]?password\\b|(?:id|class)\\s*=\\s*['\"][^'\"]*(?:g-recaptcha|h-captcha|cf-chl-|challenge-form)|/cdn-cgi/challenge-platform/").matcher(html).find())throw new IOException(Texts.get("La página requiere contraseña o una comprobación de acceso. No se importará."));
 }
 static String target(String raw,String page)throws Exception{
  URL url=Net.safe(new URL(new URL(page),clean(raw)).toString());
  if(UqloadSource.accepts(url.toString()))return UqloadSource.canonical(url.toString());
  // The public /e/<id>?<poster> embed uses its query solely for the poster image.
  if(!url.getProtocol().equals("https")||!UqloadSource.host(url.getHost())||(url.getPort()!=-1&&url.getPort()!=443))return null;
  Matcher embed=Pattern.compile("^/e/([a-z0-9]{12})/?$").matcher(url.getPath());String query=url.getQuery();
  if(embed.matches()&&url.getRef()==null&&(query==null||query.matches("strm[0-9]+\\.uqload\\.vc/i/[A-Za-z0-9_./-]+")))return "https://"+(url.getHost().toLowerCase(Locale.US).endsWith("uqload.com")?"uqload.com":"uqload.vc")+"/"+embed.group(1)+".html";
  return null;
 }
 static List<Item> parse(String html,String page)throws Exception{return parse(html,page,"");}
 static List<Item> parse(String html,String page,String query)throws Exception{
  if(html.length()>MAX_BYTES)throw new IOException(Texts.get("La página supera el tamaño admitido."));
  Net.safe(page);html=html.replaceAll("(?s)<!--.*?-->","");accessible(html);
  String markup=html.replaceAll("(?is)<script\\b[^>]*>.*?</script\\s*>","").replaceAll("(?is)<textarea\\b[^>]*>.*?</textarea\\s*>","");
  Matcher title=Pattern.compile("(?is)<title\\b[^>]*>(.*?)</title\\s*>").matcher(markup);String pageTitle=title.find()?clean(title.group(1)):Ui.site(page);if(pageTitle.length()>300)pageTitle=pageTitle.substring(0,300);
  if(query.length()>0&&!SearchQuery.matches(pageTitle,query))return Collections.emptyList();
  Map<String,Item> links=new LinkedHashMap<String,Item>();
  if(UqloadSource.accepts(page))add(links,UqloadSource.canonical(page),pageTitle,page);
  String lowerMarkup=markup.toLowerCase(Locale.US);
  Matcher tags=Pattern.compile("(?is)<(a|iframe)\\b([^>]{0,8192})>").matcher(markup);
  while(tags.find()&&links.size()<40){String attr=tags.group(1).equalsIgnoreCase("a")?"href":"src";Matcher url=Pattern.compile("(?is)(?:^|\\s)"+attr+"\\s*=\\s*(['\"])([^'\"]{1,4096})\\1").matcher(tags.group(2));if(!url.find())continue;
   String target;try{target=target(url.group(2),page);}catch(Exception ignored){continue;}if(target==null)continue;
   String label=pageTitle;
   if(attr.equals("href")){int closing=lowerMarkup.indexOf("</a",tags.end());if(closing>=tags.end()&&closing-tags.end()<2000){String text=clean(markup.substring(tags.end(),closing));if(text.length()>0&&!text.startsWith("http")&&!text.matches("(?i)(ver|play|watch|uqload|enlace|video|vídeo|servidor|server|reproducir|opción)( [0-9]+)?"))label=text;}}
   add(links,target,label,page);
  }
  List<Item> found=new ArrayList<Item>(links.values());if(query.length()>0){for(Item item:found)if(!SearchQuery.matches(item.title,query)){item.title=pageTitle;item.language=OkSource.language(pageTitle);}return UqloadDiscovery.relevant(found,query);}return found;
 }
 private static void add(Map<String,Item> links,String url,String title,String page){if(links.containsKey(url))return;Item item=new Item("Enlace público",url,title,Texts.get("Enlace encontrado en una página pública."),OkSource.language(title),url);item.origin=page;links.put(url,item);}
 public static List<Item> fetch(String page)throws Exception{return fetch(page,"");}
 public static List<Item> fetch(String page,String query)throws Exception{
  Net.safe(page);HttpURLConnection connection=Net.open(page,null);
  try{String type=connection.getContentType();if(type==null||!type.toLowerCase(Locale.US).startsWith("text/html"))throw new IOException(Texts.get("Se requiere una página HTML pública."));InputStream in=connection.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[4096];int n;while((n=in.read(buffer))!=-1){Net.checkBudget();if(out.size()+n>MAX_BYTES)throw new IOException(Texts.get("La página supera el tamaño admitido."));out.write(buffer,0,n);}return parse(new String(out.toByteArray(),"UTF-8"),connection.getURL().toString(),query);}finally{connection.disconnect();}
 }
}
