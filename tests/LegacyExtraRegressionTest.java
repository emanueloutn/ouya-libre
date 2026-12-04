package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.Bundle;import java.io.*;
public final class LegacyExtraRegressionTest extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle b=new Bundle();PrintStream previous=System.out;ByteArrayOutputStream out=new ByteArrayOutputStream();try{System.setOut(new PrintStream(out,true,"UTF-8"));DriveDeviceTest.main(new String[0]);WebDeviceTest.main(new String[0]);b.putString("stream",out.toString("UTF-8")+"PASS EXTRA REGRESSIONS\n");}catch(Throwable t){b.putString("stream",out.toString()+"FAIL "+t+"\n");}finally{System.setOut(previous);}finish(0,b);}
}
