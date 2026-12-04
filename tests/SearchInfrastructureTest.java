package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.Bundle;import java.util.*;import org.json.*;
public final class SearchInfrastructureTest extends Instrumentation {
 private int passed;private void check(boolean value,String name){if(!value)throw new AssertionError(name);passed++;}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle b=new Bundle();SearchCache cache=null;try{
  SearchPolicy.enter(new SearchPolicy(2));check(SearchQuery.webVariants("Sintel latino").size()>2&&SearchQuery.webVariants("Sintel latino").size()<=6,"deep expansion bounded");SearchPolicy.leave();check(SearchQuery.webVariants("Sintel latino").size()==2,"policy scoped to worker");
  String html="<meta property='og:video' content='https://example.org/embed/one'><script type='application/ld+json'>{\"@type\":\"VideoObject\",\"contentUrl\":\"https://example.org/film.mp4\"}</script><source src='/film.mp4'>";List<String> links=EmbedDiscovery.links(html,"https://example.org/watch");check(links.size()==2,"OG JSONLD source deduplication");check(links.contains("https://example.org/film.mp4"),"relative media metadata");check(EmbedDiscovery.links("<script>danger('https://example.org/private')</script>","https://example.org/watch").isEmpty(),"arbitrary scripts ignored");
  JSONObject good=new JSONObject("{\"results\":[{\"id\":\"0123456789abcdef0123456789abcdef\",\"title\":\"Demo\"},{\"id\":\"0123456789abcdef0123456789abcdee\",\"is_locked\":true}]}");check(RutubeSource.parse(good).size()==1,"restricted catalog items excluded");boolean denied=false;try{RutubeSource.streams(new JSONObject("{\"error\":403}"));}catch(Exception e){denied=true;}check(denied,"restricted options rejected");
  cache=new SearchCache(getTargetContext());String key="__fixture_metadata_010";Item item=new Item("test","one","Fixture only","","","https://example.org/fixture");item.verified=true;cache.put(key,Arrays.asList(item));List<Item> found=cache.get(key);check(found!=null&&found.size()==1&&!found.get(0).verified,"cached metadata never carries access proof");cache.getWritableDatabase().delete("metadata","cache_key=?",new String[]{key});
  b.putString("stream","PASS infrastructure "+passed+"\n");
 }catch(Throwable e){b.putString("stream","FAIL "+e+"\n");}finally{SearchPolicy.leave();if(cache!=null)cache.close();}finish(0,b);}
}
