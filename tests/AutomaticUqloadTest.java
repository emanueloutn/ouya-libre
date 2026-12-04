package org.ouyalibre.tv;
import android.app.*;import android.os.*;import java.util.*;
/** No fixtures are reported as discovered media. Live results are logged separately. */
public final class AutomaticUqloadTest extends Instrumentation {
 private int passed;private String query;
 public void onCreate(Bundle b){super.onCreate(b);query=b==null?"Ernst Wolff":b.getString("query","Ernst Wolff");start();}
 private void say(String text){Bundle b=new Bundle();b.putString("stream",text+"\n");sendStatus(0,b);}
 private void check(boolean value,String label){if(!value)throw new AssertionError(label);passed++;say("PASS "+label);}
 public void onStart(){Bundle result=new Bundle();int code=0;try{Net.init(getTargetContext().getAssets().open("cacert.pem"));
  String html="<title>Demo documental español</title><a href='https://uqload.vc/abcdefghijkl.html'>Uqload</a><iframe src='https://uqload.vc/embed-abcdefghijkl.html'></iframe>";
  List<Item> fixture=PublicPageLinks.parse(html,"https://example.org/demo","demo documental");check(fixture.size()==1,"automatic extraction deduplicates public references");check(fixture.get(0).title.equals("Demo documental español")&&fixture.get(0).origin.equals("https://example.org/demo"),"published title and page origin retained automatically");
  check(PublicPageLinks.parse(html,"https://example.org/demo","unrelated title").isEmpty(),"unrelated publishing page is excluded");check(UqloadDiscovery.relevant(fixture,"demo documental latino").size()==1,"Spanish metadata follows existing query rules");
  boolean rejected=false;try{PublicPageLinks.parse("<input type='password'>"+html,"https://example.org/private","demo documental");}catch(java.io.IOException expected){rejected=true;}check(rejected,"account gate is not bypassed");
  UqloadSource source=new UqloadSource();List<Item> found=source.search(query,1);say("LIVE query="+query+" candidates="+found.size());say("REPORT "+source.report());int playable=0;
  for(Item item:found){if(playable>=1)break;check(UqloadSource.accepts(item.url)&&SearchQuery.acceptable(item,query),"live candidate is relevant Uqload reference");Net.beginProbeBudget();try{if(Playable.item(source,item)){playable++;say("LIVE_PLAYABLE "+item.title+" | "+item.url+" | page="+item.origin);}}catch(Exception e){say("LIVE_PROBE_FAILED "+e.getClass().getSimpleName());}finally{Net.endProbeBudget();}}
  result.putString("stream","TOTAL "+passed+" checks; LIVE_PLAYABLE_COUNT="+playable+"\n");
 }catch(Throwable e){code=1;result.putString("stream","FAIL "+e+"\n");}finally{finish(code,result);}}
}
