package org.ouyalibre.tv;
import java.io.*;import java.net.*;import java.util.*;import java.util.regex.*;
/** Current-playback-only VOD metadata; no signed URLs are persisted. */
final class HlsSeekSource {
 private String original,base,text;
 synchronized HlsSeekWindow prepare(String source,int width,int height,int target)throws Exception{
  if(!source.equals(original)||text==null){String current=source;for(int depth=0;depth<3;depth++){String manifest=Net.text(current);if(!manifest.contains("#EXT-X-STREAM-INF:")){HlsSeekWindow.parse(manifest,current,target);original=source;base=current;text=manifest;break;}
    List<String> variants=new ArrayList<String>();List<Integer> widths=new ArrayList<Integer>(),heights=new ArrayList<Integer>();String info=null;for(String raw:manifest.split("\r?\n")){String line=raw.trim();if(line.startsWith("#EXT-X-STREAM-INF:")){if(line.contains("AUDIO="))throw new IOException("La variante tiene audio separado");info=line;}else if(info!=null&&line.length()>0&&!line.startsWith("#")){Matcher size=Pattern.compile("RESOLUTION=([0-9]+)x([0-9]+)").matcher(info);int w=0,h=0;if(size.find()){w=Integer.parseInt(size.group(1));h=Integer.parseInt(size.group(2));}variants.add(Net.safe(new URL(new URL(current),line).toString()).toString());widths.add(w);heights.add(h);info=null;}}
    int selected=-1;if(variants.size()==1)selected=0;else for(int i=0;i<variants.size();i++)if(widths.get(i)==width&&heights.get(i)==height){selected=i;break;}if(selected<0)throw new IOException("No se pudo conservar la calidad de esta lista HLS");current=variants.get(selected);
   }}if(text==null||!source.equals(original))throw new IOException("Lista HLS no reconocida");return HlsSeekWindow.parse(text,base,target);
 }
}
