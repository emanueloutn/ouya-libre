package org.ouyalibre.tv;
import java.io.IOException;import java.net.URL;import java.util.*;
/** Segment-aligned view of an anonymous, unencrypted MPEG-TS VOD playlist. */
public final class HlsSeekWindow {
 public final String playlist;public final int offset,duration,firstSegment;
 private HlsSeekWindow(String text,int start,int total,int first){playlist=text;offset=start;duration=total;firstSegment=first;}
 public static HlsSeekWindow parse(String text,String base,int requested)throws Exception{
  if(text==null||text.length()>1024*1024||!text.trim().startsWith("#EXTM3U")||!text.contains("#EXT-X-ENDLIST"))throw new IOException("Se requiere una lista HLS de vídeo completo");
  List<String> urls=new ArrayList<String>();List<Double> lengths=new ArrayList<Double>();long sequence=0;double pending=-1,total=0;boolean independent=false;
  for(String raw:text.split("\r?\n")){String line=raw.trim();if(line.startsWith("#EXT-X-KEY:")||line.startsWith("#EXT-X-MAP:")||line.startsWith("#EXT-X-BYTERANGE:")||line.startsWith("#EXT-X-DISCONTINUITY")||line.startsWith("#EXT-X-STREAM-INF:"))throw new IOException("Esta variante HLS no admite el salto por segmentos");
   if(line.startsWith("#EXT-X-MEDIA-SEQUENCE:")){sequence=Long.parseLong(line.substring(22));if(sequence<0||sequence>Long.MAX_VALUE-20000)throw new IOException("Secuencia no válida");}
   else if(line.equals("#EXT-X-INDEPENDENT-SEGMENTS"))independent=true;
   else if(line.startsWith("#EXTINF:")){pending=Double.parseDouble(line.substring(8).split(",")[0]);if(Double.isNaN(pending)||Double.isInfinite(pending)||pending<=0||pending>120)throw new IOException("Duración de segmento no válida");}
   else if(line.length()>0&&!line.startsWith("#")){if(pending<0||urls.size()>=20000)throw new IOException("Lista de segmentos no válida");URL url=Net.safe(new URL(new URL(base),line).toString());urls.add(url.toString());lengths.add(pending);total+=pending;pending=-1;}
  }
  if(urls.isEmpty()||pending>=0||total*1000>Integer.MAX_VALUE)throw new IOException("Duración HLS no válida");
  double target=Math.max(0,Math.min(requested,Math.max(0,total*1000-2000)))/1000.0,start=0;int first=0;while(first<urls.size()-1&&start+lengths.get(first)<=target){start+=lengths.get(first);first++;}
  int max=1;for(double value:lengths)max=Math.max(max,(int)Math.ceil(value));StringBuilder out=new StringBuilder("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:"+max+"\n#EXT-X-PLAYLIST-TYPE:VOD\n#EXT-X-MEDIA-SEQUENCE:"+(sequence+first)+"\n");if(independent)out.append("#EXT-X-INDEPENDENT-SEGMENTS\n");
  for(int i=first;i<urls.size();i++)out.append("#EXTINF:"+String.format(Locale.US,"%.6f",lengths.get(i))+",\n"+urls.get(i)+"\n");out.append("#EXT-X-ENDLIST\n");return new HlsSeekWindow(out.toString(),(int)Math.round(start*1000),(int)Math.round(total*1000),first);
 }
}
