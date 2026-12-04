package org.ouyalibre.tv;
/** Immutable per-search limits; never applies to player or IPTV requests. */
public final class SearchPolicy {
 public final int mode,variants,checks,seconds;
 private static final ThreadLocal<SearchPolicy> active=new ThreadLocal<SearchPolicy>();
 public SearchPolicy(int value){mode=Math.max(0,Math.min(2,value));variants=mode==0?2:mode==1?3:6;checks=mode==0?16:mode==1?36:60;seconds=mode==0?12:mode==1?18:25;}
 public static void enter(SearchPolicy value){active.set(value);}
 public static void leave(){active.remove();}
 public static int variantLimit(){SearchPolicy value=active.get();return value==null?2:value.variants;}
}
