package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.Bundle;import org.json.*;import java.util.*;
public final class NewProviderTest extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();StringBuilder log=new StringBuilder();try{Net.init(getTargetContext().getAssets().open("cacert.pem"));
  for(Source source:new Source[]{new RutubeSource(),new DailymotionSource()}){int checked=0,accessible=0;try{List<Item> items=source.search("Big Buck Bunny");log.append(source.name()+" candidates="+items.size()+"\n");for(Item item:items){if(!SearchQuery.matches(item.title,"Big Buck Bunny"))continue;if(checked++>=3)break;Net.beginProbeBudget(25);try{List<Stream> streams=source.resolve(item);boolean success=false;for(Stream stream:streams){if(Playable.probe(stream.url,0)){success=true;break;}}if(success)accessible++;log.append(source.name()+" "+item.url+" streams="+streams.size()+" access="+success+"\n");}catch(Exception e){log.append(source.name()+" ERROR "+e+"\n");}finally{Net.endProbeBudget();}}}catch(Exception e){log.append(source.name()+" SEARCH_ERROR "+e+"\n");}log.append(source.name()+" ACCESS_CHECKED="+accessible+"\n");}
 }catch(Throwable e){log.append("FAIL "+e);}result.putString("stream",log.toString());finish(0,result);}
}
