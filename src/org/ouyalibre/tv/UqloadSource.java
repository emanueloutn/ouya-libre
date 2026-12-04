package org.ouyalibre.tv;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.regex.*;

/** Anonymous player configuration only: no script execution, token APIs or form submission. */
public final class UqloadSource implements PagedSource {
 private final UqloadDiscovery discovery=new UqloadDiscovery();
 public String report(){return discovery.report();}
 public String name(){return "Uqload · búsqueda automática";}
 public List<Item> search(String q)throws Exception{return search(q,1);}
 public List<Item> search(String q,int page)throws Exception{return discovery.search(q,page);}
 static boolean host(String h){return h.equalsIgnoreCase("uqload.vc")||h.equalsIgnoreCase("www.uqload.vc")||h.equalsIgnoreCase("uqload.com")||h.equalsIgnoreCase("www.uqload.com");}
 static String canonical(String raw)throws Exception{
  URL u=Net.safe(raw);
  if(!host(u.getHost())||!u.getProtocol().equals("https")||(u.getPort()!=-1&&u.getPort()!=443)||u.getQuery()!=null||u.getRef()!=null)throw new IOException("Enlace de Uqload no reconocido");
  Matcher m=Pattern.compile("^/(?:embed-)?([a-z0-9]{12})(?:\\.html)?/?$").matcher(u.getPath());
  if(!m.matches())throw new IOException("Se requiere un enlace público individual de uqload.vc");
  return "https://"+(u.getHost().toLowerCase(Locale.US).endsWith("uqload.com")?"uqload.com":"uqload.vc")+"/"+m.group(1)+".html";
 }
 public static boolean accepts(String raw){try{canonical(raw);return true;}catch(Exception e){return false;}}
 private static IOException unavailable(){return new IOException(Texts.get("Uqload no ofrece un vídeo público directo compatible: puede requerir cuenta, autorización, JavaScript o una comprobación de acceso."));}
 static List<Stream> parse(String html,String base)throws Exception{
  html=html.replaceAll("(?s)<!--.*?-->","");
  // Fail closed even when a restricted page also includes a sample/trailer URL.
  if(Pattern.compile("(?is)<input\\b[^>]*type\\s*=\\s*['\"]?password\\b|<form\\b[^>]*action\\s*=\\s*['\"][^'\"]*(?:login|signin)|g-recaptcha|h-captcha|cf-chl-|challenge-platform|premium required|login required|sign in to watch|private video|access denied|\\bWALL\\s*=\\s*1\\b").matcher(html).find())throw unavailable();
  // Ignore comments and scripts: literals in JavaScript are not an open HTML media declaration.
  String markup=html.replaceAll("(?s)<!--.*?-->","").replaceAll("(?is)<script\\b[^>]*>.*?</script\\s*>","");
  List<Stream> out=new ArrayList<Stream>();Set<String> seen=new HashSet<String>();
  Matcher videos=Pattern.compile("(?is)<video\\b([^>]*)>(.*?)</video\\s*>").matcher(markup);
  while(videos.find()&&out.size()<8){add(out,seen,videos.group(1),base);Matcher sources=Pattern.compile("(?is)<source\\b([^>]*)>").matcher(videos.group(2));while(sources.find()&&out.size()<8)add(out,seen,sources.group(1),base);}
  // Read literal JWPlayer sources, including the site's standard dictionary encoding.
  // This is string substitution, never eval or execution of provider JavaScript.
  Matcher scripts=Pattern.compile("(?is)<script\\b[^>]*>(.*?)</script\\s*>").matcher(html.replaceAll("(?s)<!--.*?-->",""));
  while(scripts.find()&&out.size()<8){String config=scripts.group(1);if(config.length()>256*1024)continue;
   if(config.contains("eval(function(p,a,c,k,e,d)"))config=unpack(config);
   Matcher sources=Pattern.compile("(?s)\\bsources\\s*:\\s*\\[([^\\]]{1,16384})\\]").matcher(config);
   while(sources.find()&&out.size()<8){Matcher file=Pattern.compile("(?s)\\bfile\\s*:\\s*(['\"])((?:\\\\.|[^'\"\\\\])*)\\1").matcher(sources.group(1));while(file.find()&&out.size()<8)add(out,seen," src=\""+literal(file.group(2))+"\"",base);}
  }
  if(out.isEmpty())throw unavailable();return out;
 }
 static String literal(String s)throws IOException{
  StringBuilder out=new StringBuilder();for(int i=0;i<s.length();i++){char c=s.charAt(i);if(c=='\\'){if(++i==s.length())throw new IOException("Configuración incompleta");c=s.charAt(i);if(c=='n')c='\n';else if(c=='r')c='\r';else if(c=='t')c='\t';else if(c!='\\'&&c!='\''&&c!='\"'&&c!='/')throw new IOException("Escape de configuración no admitido");}out.append(c);}return out.toString();
 }
 static String unpack(String script)throws IOException{
  Matcher packed=Pattern.compile("(?s)\\}\\(\\s*'((?:\\\\.|[^'\\\\])*+)'\\s*,\\s*36\\s*,\\s*([0-9]{1,4})\\s*,\\s*'((?:\\\\.|[^'\\\\])*+)'\\.split\\('\\|'\\)").matcher(script);
  if(!packed.find())throw new IOException("Configuración de Uqload no reconocida");
  String payload=literal(packed.group(1));String[] dict=literal(packed.group(3)).split("\\|",-1);int count=Integer.parseInt(packed.group(2));if(count>2000||dict.length!=count)throw new IOException("Diccionario de Uqload no reconocido");
  Matcher words=Pattern.compile("\\b[0-9a-z]+\\b").matcher(payload);StringBuffer out=new StringBuffer();while(words.find()){String word=words.group();String replacement=word;try{int index=Integer.parseInt(word,36);if(index<count&&dict[index].length()>0)replacement=dict[index];}catch(NumberFormatException ignored){}words.appendReplacement(out,Matcher.quoteReplacement(replacement));if(out.length()>512*1024)throw new IOException("Configuración demasiado grande");}words.appendTail(out);return out.toString();
 }
 private static void add(List<Stream> out,Set<String> seen,String attrs,String base)throws Exception{
  Matcher src=Pattern.compile("(?is)(?:^|\\s)src\\s*=\\s*(['\"])(.*?)\\1").matcher(attrs);if(!src.find())return;
  String raw=src.group(2).replace("&amp;","&").replace("&#38;","&");URL u=Net.safe(new URL(new URL(base),raw).toString());
  if(!u.getProtocol().equals("https")||(u.getPort()!=-1&&u.getPort()!=443))return;
  String path=u.getPath().toLowerCase(Locale.US);if(!path.endsWith(".mp4")&&!path.endsWith(".m4v")&&!path.endsWith(".3gp")&&!path.endsWith(".m3u8"))return;
  if(seen.add(u.toString()))out.add(new Stream("Uqload · "+(path.endsWith(".m3u8")?"HLS":"vídeo público"),u.toString()));
 }
 public List<Stream> resolve(Item item)throws Exception{
  canonical(item.url);HttpURLConnection c=Net.open(item.url,null);String html;String page=c.getURL().toString();
  try{
   if(!host(c.getURL().getHost())||!c.getURL().getProtocol().equals("https"))throw unavailable();
   String type=c.getContentType();if(type==null||!type.toLowerCase(Locale.US).startsWith("text/html"))throw unavailable();
   InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;
   while((n=in.read(b))!=-1){Net.checkBudget();if(out.size()+n>1024*1024)throw new IOException("Página de Uqload demasiado grande");out.write(b,0,n);}html=new String(out.toByteArray(),"UTF-8");
  }finally{c.disconnect();}
  // Resolution reads anonymous declarations only. Search verification still calls
  // Playable.probe; playback must not download the same segments a second time.
  List<Stream> options=parse(html,page);for(Stream stream:options){Net.checkBudget();stream.publication=item;}return options;
 }
}
