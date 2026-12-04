package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.Bundle;import java.io.*;
public final class PureRegressionTest extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle b=new Bundle();PrintStream original=System.out;ByteArrayOutputStream bytes=new ByteArrayOutputStream();try{System.setOut(new PrintStream(bytes,true,"UTF-8"));CoreTest.main(new String[0]);IptvTest.main(new String[0]);UqloadSourceTest.main(new String[0]);SearchExpansionTest.main(new String[0]);b.putString("stream",bytes.toString("UTF-8")+"PASS PURE REGRESSIONS\n");}catch(Throwable e){b.putString("stream",bytes.toString()+"FAIL "+e+"\n");}finally{System.setOut(original);}finish(0,b);}
}
