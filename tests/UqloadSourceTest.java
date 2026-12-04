package org.ouyalibre.tv;
import java.util.*;
public final class UqloadSourceTest {
 static int passed;
 static void check(boolean value,String label){if(!value)throw new AssertionError(label);passed++;System.out.println("PASS "+label);}
 static void rejected(String html,String label)throws Exception{boolean failed=false;try{UqloadSource.parse(html,"https://uqload.vc/abcdefghijkl.html");}catch(java.io.IOException expected){failed=true;}check(failed,label);}
 public static void main(String[] args)throws Exception{
  check(UqloadSource.accepts("https://uqload.vc/abcdefghijkl.html"),"public individual link");
  check(UqloadSource.accepts("https://www.uqload.vc/embed-abcdefghijkl.html"),"embed link");
  check(UqloadSource.canonical("https://uqload.vc/embed-abcdefghijkl.html").equals("https://uqload.vc/abcdefghijkl.html"),"embed and share identity");
  for(String url:new String[]{"http://uqload.vc/abcdefghijkl.html","https://uqload.vc.evil.org/abcdefghijkl.html","https://evil.org/abcdefghijkl.html","https://uqload.vc@evil.org/abcdefghijkl.html","https://x@uqload.vc/abcdefghijkl.html","https://uqload.vc:8443/abcdefghijkl.html","https://uqload.vc/login","https://uqload.vc/abcdefghijkl.html?token=x","https://uqload.vc/abcdefghijkl.html#x","https://uqload.vc/%61bcdefghijkl.html"})check(!UqloadSource.accepts(url),"reject "+url);
  String media="<video controls src='https://cdn.example.org/demo.mp4?a=1&amp;b=2'></video>";
  List<Stream> streams=UqloadSource.parse(media,"https://uqload.vc/abcdefghijkl.html");
  check(streams.size()==1&&streams.get(0).url.endsWith("?a=1&b=2"),"public HTML video with query");
  streams=UqloadSource.parse("<video><source src='//cdn.example.org/demo.m3u8'><source src='//cdn.example.org/demo.m3u8'></video>","https://uqload.vc/abcdefghijkl.html");
  check(streams.size()==1,"HLS source and deduplication");
  rejected("<script>sources: ['https://cdn.example.org/demo.mp4']</script>","no JavaScript extraction");
  rejected("<script>var x=\""+media+"\";</script>","ignore HTML literals in scripts");
  rejected("<!--"+media+"-->","ignore commented media");
  rejected("<form action='/login'></form>"+media,"reject forms even with media");
  rejected("<input type='password'>"+media,"reject password prompt");
  rejected("<div class='g-recaptcha'></div>"+media,"reject access challenge");
  rejected("Premium required"+media,"reject premium gate");
  rejected("<video src='http://cdn.example.org/demo.mp4'></video>","reject insecure media");
  rejected("<video data-src='https://cdn.example.org/demo.mp4'></video>","do not interpret custom attributes");
  rejected("<video src='javascript:play()'></video>","reject executable URL");
  check(new UqloadSource().search("demo",0).isEmpty(),"bounded pagination");
  check(UqloadSource.parse("<script>jwplayer('v').setup({sources:[{file:'https://cdn.example.org/public.m3u8'}]});</script>","https://uqload.vc/abcdefghijkl.html").size()==1,"literal anonymous JWPlayer configuration");
  rejected("<script>var WALL=1;</script>"+media,"respect enabled playback wall");
  if(args.length>0){String fixture=new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(args[0])),"UTF-8");List<Stream> real=UqloadSource.parse(fixture,"https://uqload.vc/jvlfy5m8fwrn.html");check(real.size()==1&&new java.net.URL(real.get(0).url).getHost().equals("strm10.uqload.vc"),"supplied public page dictionary configuration");}
  System.out.println(passed+" checks passed");
 }
}
