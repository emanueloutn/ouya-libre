package org.ouyalibre.tv;

/** Requested position is independent of delayed/temporary native clock readings. */
public final class SeekState {
 private int target=-1,sent=-1,confirmed,firstNear=-1,rejected;
 private long requestedAt,sentAt=-1,nearAt=-1,observedAt,settledAt=-1;
 public void reset(int position,long now){target=sent=-1;confirmed=Math.max(0,position);firstNear=-1;requestedAt=now;sentAt=nearAt=settledAt=-1;observedAt=now;rejected=0;}
 public static int clamp(long position,int duration){long limit=duration>0?Math.max(0,duration-2000):Integer.MAX_VALUE;return (int)Math.max(0,Math.min(limit,position));}
 public int relative(int actual,int duration,int delta,long now,boolean playing){if(!pending())observe(actual,now,playing);return absolute((long)(pending()?target:confirmed)+delta,duration,now);}
 public int absolute(long position,int duration,long now){int next=clamp(position,duration);if(target!=next){target=next;sent=-1;sentAt=nearAt=-1;firstNear=-1;requestedAt=now;rejected=0;}return target;}
 public boolean pending(){return target>=0;}
 public int target(){return target;}
 public int confirmed(){return confirmed;}
 public int display(){return pending()?target:confirmed;}
 public boolean needsSend(){return pending()&&sent!=target;}
 public void sent(long now){sent=target;sentAt=now;nearAt=-1;firstNear=-1;}
 public boolean unavailable(long now){return needsSend()&&now-requestedAt>=5000;}
 public boolean expired(long now){return pending()&&sentAt>=0&&now-sentAt>=25000;}
 public int rejectedReadings(){return rejected;}
 public boolean justSettled(long now){return settledAt>=0&&now-settledAt<3000;}
 public boolean observe(int actual,long now,boolean playing){
  if(actual<0)return false;
  if(!pending()){
   confirmed=actual;observedAt=now;rejected=0;return false;
  }
  if(sent!=target||Math.abs((long)actual-target)>3000){nearAt=-1;firstNear=-1;return false;}
  if(nearAt<0){nearAt=now;firstNear=actual;}
  if(now-sentAt>=600&&now-nearAt>=600&&(!playing||actual-firstNear>=350)){
   confirmed=actual;observedAt=now;settledAt=now;target=sent=-1;sentAt=nearAt=-1;firstNear=-1;rejected=0;return true;
  }
  return false;
 }
 public void cancel(){target=sent=-1;sentAt=nearAt=-1;firstNear=-1;rejected=0;}
}
