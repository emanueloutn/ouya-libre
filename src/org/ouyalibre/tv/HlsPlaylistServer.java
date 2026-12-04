package org.ouyalibre.tv;
import java.io.*;import java.net.*;import java.util.UUID;
/** Serves only one in-memory playlist to this device; media stays on its original host. */
final class HlsPlaylistServer implements Closeable {
 private final ServerSocket server;private final byte[] data;private final String path="/"+UUID.randomUUID()+"/seek.m3u8";private volatile boolean running=true;
 HlsPlaylistServer(String playlist)throws IOException{data=playlist.getBytes("UTF-8");server=new ServerSocket(0,4,InetAddress.getByName("127.0.0.1"));Thread thread=new Thread(new Runnable(){public void run(){while(running)try{Socket peer=server.accept();try{peer.setSoTimeout(5000);BufferedReader in=new BufferedReader(new InputStreamReader(peer.getInputStream(),"US-ASCII"));String request=in.readLine(),line;int count=0;while((line=in.readLine())!=null&&line.length()>0)if(++count>50)throw new IOException("Headers");boolean head=request!=null&&request.startsWith("HEAD ");if(request==null||!(request.startsWith("GET "+path+" ")||request.startsWith("HEAD "+path+" ")))throw new IOException("Unknown resource");OutputStream out=peer.getOutputStream();out.write(("HTTP/1.1 200 OK\r\nContent-Type: application/vnd.apple.mpegurl\r\nContent-Length: "+data.length+"\r\nConnection: close\r\n\r\n").getBytes("US-ASCII"));if(!head)out.write(data);out.flush();}finally{peer.close();}}catch(IOException ignored){}}},"hls-seek-playlist");thread.setDaemon(true);thread.start();}
 String url(){return "http://127.0.0.1:"+server.getLocalPort()+path;}
 public void close(){running=false;try{server.close();}catch(IOException ignored){}}
}
