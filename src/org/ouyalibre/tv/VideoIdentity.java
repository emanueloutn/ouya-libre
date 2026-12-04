package org.ouyalibre.tv;
import java.net.URL;import java.util.Locale;import java.util.regex.*;
/** Canonical known video identifiers; never changes URLs or published access keys. */
public final class VideoIdentity {
 private static final Pattern UUID=Pattern.compile("[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}"),PEER_PATH=Pattern.compile("^/videos/(?:watch|embed)/([0-9a-fA-F-]{36})/?$");
 private VideoIdentity(){}
 public static String of(Item item){if(item.identityValue!=null&&item.source.equals(item.identitySource)&&item.id.equals(item.identityId)&&item.url.equals(item.identityUrl))return item.identityValue;String key=calculate(item);item.identitySource=item.source;item.identityId=item.id;item.identityUrl=item.url;item.identityValue=key;return key;}
 private static String calculate(Item item){try{URL u=new URL(item.url);String host=u.getHost().toLowerCase(Locale.US),authority=host+(u.getPort()!=-1&&u.getPort()!=u.getDefaultPort()?":"+u.getPort():"");
  if(item.source.startsWith("PeerTube · "))return "peertube:"+authority+"#video="+(UUID.matcher(item.id).matches()?item.id.toLowerCase(Locale.US):item.id);
  Matcher peer=PEER_PATH.matcher(u.getPath());if(peer.matches()&&UUID.matcher(peer.group(1)).matches())return "peertube:"+authority+"#video="+peer.group(1).toLowerCase(Locale.US);
  if(UqloadSource.host(host)&&UqloadSource.accepts(item.url))return "uqload:"+new URL(UqloadSource.canonical(item.url)).getPath();
  if((host.equals("ok.ru")||host.endsWith(".ok.ru"))&&OkSource.accepts(item.url))return "ok:"+u.getPath().replaceAll("[^0-9]","");
  if((host.equals("rutube.ru")||host.equals("www.rutube.ru"))&&RutubeSource.accepts(item.url)){String[] parts=u.getPath().split("/");return "rutube:"+parts[parts.length-1].toLowerCase(Locale.US);}
  if(host.equals("drive.google.com")&&DriveSource.accepts(item.url))return "drive:"+DriveSource.id(item.url);
  return u.getProtocol().toLowerCase(Locale.US)+"://"+authority+u.getFile();
 }catch(Exception invalid){return item.url;}}
}
