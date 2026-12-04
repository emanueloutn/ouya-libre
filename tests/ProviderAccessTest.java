package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.Bundle;import org.json.*;import java.io.*;
/** Live, bounded anonymous access checks. A response alone is not playback proof. */
public final class ProviderAccessTest extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();StringBuilder log=new StringBuilder();try{Net.init(getTargetContext().getAssets().open("cacert.pem"));
 String[][] tests={{"Rutube","https://rutube.ru/api/search/video/?query=Big%20Buck%20Bunny&page=1&limit=10"},{"Dailymotion","https://api.dailymotion.com/videos?search=Big%20Buck%20Bunny&fields=id,title,url,duration,language&limit=10"},{"Bing Videos","https://www.bing.com/videos/asyncv2?q=Big%20Buck%20Bunny&async=content&first=1&count=10"},{"Google Videos","https://www.google.com/search?tbm=vid&q=Big%20Buck%20Bunny"},{"Brave Videos","https://search.brave.com/videos?q=Big%20Buck%20Bunny"},{"Yandex Video","https://yandex.com/video/search?text=Big%20Buck%20Bunny"}};
 for(String[] test:tests){Net.beginProbeBudget(25);long start=System.currentTimeMillis();try{String body=Net.text(test[1]);FileOutputStream out=getTargetContext().openFileOutput("probe-"+test[0].replace(" ","-")+".txt",0);try{out.write(body.getBytes("UTF-8"));}finally{out.close();}log.append(test[0]+" received="+body.length()+" ms="+(System.currentTimeMillis()-start)+"\n");}catch(Exception e){log.append(test[0]+" ERROR "+e+"\n");}finally{Net.endProbeBudget();}}
 }catch(Throwable e){log.append("FAILED "+e);}result.putString("stream",log.toString());finish(0,result);}
}
