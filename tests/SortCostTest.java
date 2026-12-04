package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.*;import java.util.*;
/** CPU fixture only; never publishes these items to the application's catalog. */
public final class SortCostTest extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle b=new Bundle();try{final long[] elapsed={0};runOnMainSync(new Runnable(){public void run(){List<Item> items=new ArrayList<Item>();for(int i=0;i<40;i++)items.add(new Item("fixture",""+i,i%3==0?"Big Buck Bunny latino "+i:"Big Buck Bunny "+i,"",i%3==0?"es":"","https://example.org/"+i));Collections.shuffle(items,new Random(10));long start=SystemClock.elapsedRealtime();SearchRanker.sort(items,"Big Buck Bunny");elapsed[0]=SystemClock.elapsedRealtime()-start;}});b.putString("stream","SORT_40_MAIN_THREAD_MS="+elapsed[0]+"\n");}catch(Throwable e){b.putString("stream","FAIL "+e+"\n");}finish(0,b);}
}
