package org.ouyalibre.tv;
import java.util.*;
/** Bounded identities already shown in this query; earlier pages remain revisit-able. */
public final class PageHistory {
 private String query="";private final Map<String,Integer> firstPage=new LinkedHashMap<String,Integer>();
 public void start(String value,boolean fresh){if(fresh||!query.equals(value)){firstPage.clear();query=value;}}
 public boolean skip(Item item,int page){Integer previous=firstPage.get(SearchQuery.identity(item));return previous!=null&&previous<page;}
 public void remember(Item item,int page){if(!item.verified)return;String key=SearchQuery.identity(item);Integer previous=firstPage.get(key);if(previous==null||page<previous)firstPage.put(key,page);if(firstPage.size()>3000)firstPage.remove(firstPage.keySet().iterator().next());}
 int size(){return firstPage.size();}
}
