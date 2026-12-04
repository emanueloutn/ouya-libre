package org.ouyalibre.tv;
import android.content.Context;import java.util.*;
/** Local discovery; playback still resolves the original public page at playback time. */
public final class LibrarySource implements Source {
 private final LinkLibrary library;
 public LibrarySource(Context context){library=new LinkLibrary(context);}
 public String name(){return "Biblioteca local";}
 public List<Item> search(String query){return library.search(query);}
 public List<Stream> resolve(Item item)throws Exception{return new LinkSource().resolve(item);}
}
