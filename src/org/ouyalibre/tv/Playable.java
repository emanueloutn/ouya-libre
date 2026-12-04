package org.ouyalibre.tv;
import java.util.*;
import java.net.*;
import java.io.*;

/** Bounded media probe; never loads an entire movie into RAM. */
public final class Playable {
 private static final ThreadLocal<String> container=new ThreadLocal<String>();
 public static boolean item(Source source,Item item)throws Exception{
  Result result=inspect(source,item);return result.original||!result.links.isEmpty();
 }
 public static final class Result {public boolean original;public final List<Item> links=new ArrayList<Item>();}
 public static Result inspect(Source source,Item item)throws Exception{
  container.remove();Result result=new Result();Exception failure=null;Set<String> seen=new HashSet<String>();
  try{options(source.resolve(item),item,0,result,seen);}catch(Exception e){if(Thread.currentThread().isInterrupted())throw e;failure=e;}
  List<Item> references=Collections.emptyList();try{references=PublicPageLinks.metadata(item);}catch(Exception e){if(Thread.currentThread().isInterrupted())throw e;if(failure==null)failure=e;}
  int count=0;for(Item link:references){if(count++>=2)break;if(seen.contains(link.url))continue;try{options(new UqloadSource().resolve(link),item,0,result,seen);}catch(Exception e){if(Thread.currentThread().isInterrupted())throw e;if(result.original||!result.links.isEmpty())break;}}
  if(!result.original&&result.links.isEmpty()&&failure!=null)throw failure;return result;
 }
 private static void options(List<Stream> streams,Item parent,int depth,Result result,Set<String> seen)throws Exception{
  int nativeCount=0,targetCount=0;
  for(Stream stream:streams){if(Thread.currentThread().isInterrupted())throw new InterruptedException();
   try{if(stream.target!=null){if(depth<2&&targetCount++<4)options(UqloadSource.accepts(stream.target.url)?new LinkSource().resolve(stream.target):new RtvcSource().resolve(stream.target),parent,depth+1,result,seen);}
    else if(stream.publication!=null&&!stream.publication.url.equals(parent.url)){Item link=stream.publication;if(seen.contains(link.url))continue;if(stream.probed||probe(stream.url,0)){seen.add(link.url);link.format=container.get()==null?"":container.get();result.links.add(link);}}
    else if(!result.original&&nativeCount++<4&&(stream.probed||probe(stream.url,0))){parent.format=container.get()==null?"":container.get();result.original=true;}
   }catch(InterruptedException e){throw e;}catch(Exception ignored){}
  }
 }
 static boolean probe(String raw,int depth)throws Exception{
  HttpURLConnection c=Net.open(raw,"bytes=0-8191");
  try{c.setReadTimeout(Net.boundedTimeout(10000));InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[2048];int n;
   while(out.size()<8192&&(n=in.read(b,0,Math.min(b.length,8192-out.size())))>0){Net.checkBudget();out.write(b,0,n);}
   byte[] data=out.toByteArray();if(data.length<8)return false;
   String text=new String(data,"UTF-8").trim();
   if(text.startsWith("#EXTM3U")){
    if(depth>2||text.contains("SAMPLE-AES")||text.contains("KEYFORMAT="))return false;
    List<String> links=new ArrayList<String>();boolean allowed=true;for(String line:text.split("\\r?\\n")){line=line.trim();if(line.startsWith("#EXT-X-STREAM-INF:")){java.util.regex.Matcher size=java.util.regex.Pattern.compile("RESOLUTION=[0-9]+x([0-9]+)").matcher(line);allowed=!size.find()||Integer.parseInt(size.group(1))<=1080;}else if(line.length()>0&&!line.startsWith("#")){if(allowed)links.add(line);allowed=true;}}
    boolean live=text.contains("#EXTINF:")&&!text.contains("#EXT-X-ENDLIST");for(int i=0;i<Math.min(2,links.size());i++){String link=links.get(live?links.size()-1-i:i);try{if(probe(new URL(c.getURL(),link).toString(),depth+1)){container.set("HLS / "+container.get());return true;}}catch(InterruptedIOException e){throw e;}catch(Exception ignored){}}return false;
   }
   if(text.startsWith("<")||text.startsWith("{")||text.startsWith("["))return false;
   // ISO BMFF/MP4 and MPEG TS. A media probe cannot certify every codec/profile.
   if(data[4]=='f'&&data[5]=='t'&&data[6]=='y'&&data[7]=='p'){container.set("ISO-BMFF / MP4");return true;}if(data[0]==0x47&&data.length>=189&&data[188]==0x47){container.set("MPEG-TS");return true;}return false;
  }finally{c.disconnect();}
 }
}
