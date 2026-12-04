package org.ouyalibre.tv;

import java.util.*;
import java.util.regex.*;

/** Literal title evidence only: no inferred dubbing or fabricated translations. */
public final class SearchRanker {
 private static final Pattern MARKS=Pattern.compile("\\p{M}+"),SEPARATORS=Pattern.compile("[^\\p{L}\\p{N}]+"),YEARS=Pattern.compile("(?:^| )((?:19|20)[0-9]{2})(?: |$)");
 private static final Pattern RELATED=Pattern.compile("analisis|review|resena|trailer|explained|explicad|critica");
 private static final Map<String,QueryData> QUERIES=new LinkedHashMap<String,QueryData>();
 private static final class QueryData {final String title,normalized;final List<String> terms;final boolean spanish,related;QueryData(String query){title=normalize(SearchQuery.title(query));normalized=normalize(query);terms=SearchQuery.terms(query);spanish=SearchQuery.wantsSpanish(query);related=requestedRelated(query);}}
 private static synchronized QueryData data(String query){QueryData value=QUERIES.get(query);if(value==null){value=new QueryData(query);QUERIES.put(query,value);if(QUERIES.size()>24)QUERIES.remove(QUERIES.keySet().iterator().next());}return value;}
 private SearchRanker(){}
 public static String normalize(String s){return SEPARATORS.matcher(MARKS.matcher(java.text.Normalizer.normalize(s.toLowerCase(Locale.US),java.text.Normalizer.Form.NFD)).replaceAll("")).replaceAll(" ").trim();}
 public static boolean requestedRelated(String query){return new Item("","",query,"","","").related();}
 public static boolean languageAllowed(Item item,String query,boolean strict){
  if(!SearchQuery.wantsSpanish(query)||item.spanish())return true;
  if(strict)return false;
  String language=item.language.trim().toLowerCase(Locale.US);
  return language.length()==0||language.equals("und")||language.equals("zxx");
 }
 public static int score(Item item,String query){
  if(query.equals(item.rankQuery)&&item.title.equals(item.rankTitle)&&item.language.equals(item.rankLanguage))return item.rankScore;
  QueryData context=data(query);String t=normalize(item.title),q=context.title;boolean matches=true;if(context.terms.isEmpty())matches=SearchQuery.matches(item.title,query);else{String text=" "+t+" ";for(String term:context.terms)if(!text.contains(" "+term+" ")){matches=false;break;}}int score=matches?100:0;
  if(t.equals(q))score+=40;else if(t.startsWith(q+" "))score+=15;
  if(item.spanish())score+=context.spanish?30:5;
  if((t.contains("latino")||normalize(item.language).contains("latino")))score+=10;
  Matcher years=YEARS.matcher(context.normalized);
  while(years.find())if((" "+t+" ").contains(" "+years.group(1)+" "))score+=15;
  if(RELATED.matcher(t).find()!=context.related)score-=35;
  item.rankScore=score;item.rankTitle=item.title;item.rankLanguage=item.language;item.rankQuery=query;return score;
 }
 public static void sort(List<Item> items,final String query){final Map<Item,Integer> scores=new IdentityHashMap<Item,Integer>();for(Item item:items)scores.put(item,score(item,query));Collections.sort(items,new Comparator<Item>(){public int compare(Item a,Item b){int d=scores.get(b)-scores.get(a);return d!=0?d:a.title.compareToIgnoreCase(b.title);}});}
}
