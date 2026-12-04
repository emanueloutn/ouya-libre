package org.ouyalibre.tv;
import android.app.Instrumentation;import android.os.Bundle;
public final class SeekStateTest extends Instrumentation {
 private int passed;private void check(boolean ok,String name){if(!ok)throw new AssertionError(name);passed++;}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle b=new Bundle();try{SeekState state=new SeekState();state.reset(180000,0);
  for(int i=0;i<10;i++)state.relative(180000,3600000,30000,i*20,true);check(state.target()==480000,"ten presses accumulate despite stale clock");
  for(int i=0;i<4;i++)state.relative(0,3600000,-30000,300+i*20,true);check(state.target()==360000,"reverse uses pending destination, not temporary zero");
  check(state.needsSend(),"latest target awaits one native command");state.sent(1000);check(!state.needsSend(),"same target is not resent");
  check(!state.observe(180000,2000,true)&&state.pending(),"old native position cannot confirm new jump");check(state.display()==360000,"pending display remains requested time");
  check(!state.observe(360000,2500,true),"one optimistic target reading is insufficient");check(!state.observe(360000,3300,true),"buffering without advancement is not confirmation");
  check(state.observe(360600,3500,true)&&!state.pending(),"moving clock confirms latest jump");check(state.confirmed()==360600,"confirmed position saved separately");
  state.observe(0,4000,true);check(state.display()==0,"normal clock readings do not trigger playback intervention");state.observe(180000,4500,true);state.observe(181000,5000,true);check(state.rejectedReadings()==0&&state.confirmed()==181000,"normal playback clock is accepted without a pause guard");
  state.absolute(300000,3600000,6000);state.sent(6300);check(!state.observe(360000,6500,false),"earlier forward command cannot confirm reverse");state.observe(300000,7000,false);check(state.observe(300000,7800,false),"paused seek confirms without resuming playback");
  check(SeekState.clamp(-30000,10000)==0,"rewind clamps to start");check(SeekState.clamp(999999,10000)==8000,"forward stays short of EOF");check(SeekState.clamp(Long.MAX_VALUE,0)==Integer.MAX_VALUE,"large deltas cannot overflow negative");
  state.absolute(0,3600000,9000);check(state.target()==0,"explicit start remains a pending zero seek");state.sent(9300);state.observe(0,10000,false);check(state.observe(0,10800,false)&&state.confirmed()==0,"explicit start can replace old resume");
  state.absolute(60000,3600000,11000);check(!state.unavailable(15000)&&state.unavailable(16000),"unseekable source wait is bounded");state.sent(17000);check(!state.expired(41000)&&state.expired(42000),"seek confirmation wait is bounded");int confirmed=state.confirmed();state.cancel();check(!state.pending()&&state.confirmed()==confirmed,"cancellation preserves last confirmed time");
  b.putString("stream","PASS SeekState "+passed+"\n");
 }catch(Throwable e){b.putString("stream","FAIL "+e+"\n");}finish(0,b);}
}
