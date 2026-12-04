package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.Bundle;import java.util.*;
/** Real public API pages; metadata distinction is not media playback proof. */
public final class PaginationTest extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle b=new Bundle();StringBuilder log=new StringBuilder();try{Net.init(getTargetContext().getAssets().open("cacert.pem"));for(PagedSource source:new PagedSource[]{new RutubeSource(),new ArchiveSource(),new SepiaSource()}){Net.beginProbeBudget(25);try{List<Item> first=source.search("Big Buck Bunny",1),second=source.search("Big Buck Bunny",2);Set<String> ids=new HashSet<String>();for(Item item:first)ids.add(SearchQuery.identity(item));int distinct=0;for(Item item:second)if(!ids.contains(SearchQuery.identity(item)))distinct++;if(second.isEmpty()||distinct==0)throw new Exception("No independently paginated candidates");log.append("PASS PAGE2 "+source.name()+" first="+first.size()+" second="+second.size()+" new_ids="+distinct+"\n");}catch(Exception e){log.append("FAIL PAGE2 "+source.name()+" "+e+"\n");}finally{Net.endProbeBudget();}}}catch(Throwable e){log.append("FAIL "+e);}b.putString("stream",log.toString());finish(0,b);}
}
