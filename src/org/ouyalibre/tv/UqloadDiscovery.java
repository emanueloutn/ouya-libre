package org.ouyalibre.tv;
import java.util.*;import java.io.*;

/** Bounded anonymous discovery from public search results and their publishing pages. */
public final class UqloadDiscovery {
 private String report="";
 public String report(){return report;}
 static List<Item> relevant(List<Item> links,String query){List<Item> found=new ArrayList<Item>();for(Item item:links)if(SearchQuery.acceptable(item,query))found.add(item);return found;}
 public List<Item> search(String query,int page)throws Exception{
  if(page<1||page>10)return Collections.emptyList();List<Item> found=new ArrayList<Item>();Set<String> videos=new HashSet<String>(),pages=new HashSet<String>();List<String> diagnostics=new ArrayList<String>();int checked=0,successful=0;Net.beginProbeBudget(45);
  try{
   try{OkSource ok=new OkSource();List<Item> results=ok.search(query,page);successful++;diagnostics.add("OK.ru: "+results.size()+" resultados públicos");int expanded=0;for(Item result:results){Net.checkBudget();if(UqloadSource.accepts(result.url)){if(videos.add(result.url))found.add(result);continue;}if(!found.isEmpty()||expanded>=6||!OkSource.accepts(result.url)||!SearchQuery.acceptable(result,query))continue;expanded++;checked++;try{for(Item link:ok.externalReferences(result,query))if(videos.add(link.url))found.add(link);}catch(Exception e){Net.checkBudget();diagnostics.add("Resultado OK.ru: "+e.getMessage());}}}catch(Exception e){Net.checkBudget();diagnostics.add("OK.ru: "+e.getMessage());}
   for(String engine:new String[]{"Brave","Google","Bing","DuckDuckGo"}){if(!found.isEmpty())break;
   Net.checkBudget();List<Item> references;try{references=new WebSource(engine).references(query,page);successful++;diagnostics.add(engine+": "+references.size()+" páginas candidatas");}catch(Exception e){Net.checkBudget();diagnostics.add(engine+": "+e.getMessage());continue;}
   int inspected=0;for(Item reference:references){Net.checkBudget();if(found.size()>=24)break;
    if(UqloadSource.accepts(reference.url)){reference.url=UqloadSource.canonical(reference.url);reference.id=reference.url;reference.source="Enlace público";if(videos.add(reference.url))found.add(reference);continue;}
    if(inspected>=2||!pages.add(reference.url))continue;inspected++;checked++;
    try{for(Item link:PublicPageLinks.fetch(reference.url,query)){if(found.size()>=24)break;if(videos.add(link.url))found.add(link);}}catch(Exception e){Net.checkBudget();diagnostics.add(Ui.site(reference.url)+": "+e.getMessage());}
   }
   if(found.size()>=24)break;
  }}catch(InterruptedIOException e){if(Thread.currentThread().isInterrupted())throw e;diagnostics.add("Tiempo de descubrimiento agotado");}finally{Net.endProbeBudget();report=checked+" páginas de detalle revisadas · "+found.size()+" enlaces Uqload extraídos; reproducción comprobada por separado. "+join(diagnostics);}
  if(successful==0&&found.isEmpty())throw new IOException("No se pudo consultar un buscador público. "+report);return found;
 }
 private static String join(List<String> values){StringBuilder text=new StringBuilder();for(String value:values){if(text.length()>0)text.append(" · ");text.append(value);}return text.toString();}
}
