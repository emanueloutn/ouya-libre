package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.Bundle;import java.util.*;
public final class SearchRankerTest extends Instrumentation {
 private int count;
 private void check(boolean value,String name){if(!value)throw new AssertionError(name);count++;}
 private Item item(String title,String language){return new Item("test",title,title,"",language,"https://example.org/"+count);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle b=new Bundle();try{
 check(SearchQuery.matches("Пример видео","Пример видео"),"Cyrillic retained");
 check(!SearchQuery.matches("Other video","Пример видео"),"Cyrillic mismatch rejected");
 check(SearchQuery.matches("EL PRISIONERO DE AZKABAN","prisionero de azkaban"),"literal title retained");
 check(SearchQuery.matches("Animación: Sintel","animacion sintel"),"accents and punctuation");
 check(SearchQuery.acceptable(item("Sintel",""),"Sintel español"),"unknown language admitted honestly");
 check(!SearchQuery.acceptable(item("Sintel",""),"Sintel español",true),"strict language rejects unknown");
 check(!SearchQuery.acceptable(item("Sintel","en"),"Sintel español"),"known English excluded");
 check(SearchQuery.acceptable(item("Sintel latino",""),"Sintel español",true),"explicit title Spanish accepted");
 check(!SearchQuery.acceptable(item("Sintel trailer",""),"Sintel"),"unrequested trailer excluded");
 check(SearchQuery.acceptable(item("Sintel trailer",""),"Sintel trailer"),"requested trailer accepted");
 check(!SearchQuery.acceptable(item("Other film",""),"Sintel español"),"unrelated unknown rejected");
 check(SearchRanker.score(item("Sintel latino",""),"Sintel latino")>SearchRanker.score(item("Sintel",""),"Sintel latino"),"Spanish priority");
 check(SearchRanker.score(item("Viaje a la luna 1902",""),"Viaje a la luna 1902")>SearchRanker.score(item("Viaje a la luna 2020",""),"Viaje a la luna 1902"),"year ranking");
 check(SearchQuery.identity(new Item("Uqload","a","Demo","","","https://uqload.com/abcdefghijkl.html")).equals(SearchQuery.identity(new Item("Uqload","b","Demo","","","https://uqload.vc/abcdefghijkl.html"))),"Uqload domain aliases deduplicated");
 check(SearchQuery.terms("2001 A Space Odyssey").contains("2001"),"leading numeric title is retained");
 check(SearchQuery.terms("Blade Runner 2049").contains("2049"),"future numeric sequel title is retained");
 Item mutable=item("Sintel","");int original=SearchRanker.score(mutable,"Sintel");mutable.title="Other film";check(SearchRanker.score(mutable,"Sintel")<original,"rank cache invalidates when title changes");
 b.putString("stream","PASS SearchRanker "+count+"\n");
 }catch(Throwable t){b.putString("stream","FAIL "+t+"\n");}finish(0,b);}
}
