package org.ouyalibre.tv;

import android.content.Context;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Stable row IDs let API 16 keep selection and scroll when public results arrive. */
public final class ResultAdapter extends BaseAdapter {
 private final Context context;private final List<Item> items;
 private final Map<String,Long> ids=new HashMap<String,Long>();private long nextId=1;
 public ResultAdapter(Context context,List<Item> items){this.context=context;this.items=items;}
 public int getCount(){return items.size();}
 public Item getItem(int position){return items.get(position);}
 public boolean hasStableIds(){return true;}
 public long getItemId(int position){String key=getItem(position).key();Long id=ids.get(key);if(id==null){id=nextId++;ids.put(key,id);}return id;}
 public View getView(int position,View recycled,ViewGroup parent){
  Item item=getItem(position);return row(context,recycled,item.title,Ui.site(item.url)+" · "+(item.origin.length()>0?Texts.get("Página: ")+Ui.site(item.origin):item.source)+" · "+(item.language.length()==0?Texts.get("Idioma sin confirmar"):item.language));
 }
 static View row(Context context,View recycled,String heading,String detail){
  LinearLayout row=(LinearLayout)recycled;
  if(row==null){row=new LinearLayout(context);row.setOrientation(LinearLayout.VERTICAL);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(Ui.dp(context,12),Ui.dp(context,4),Ui.dp(context,12),Ui.dp(context,4));row.setLayoutParams(new AbsListView.LayoutParams(-1,Ui.dp(context,54)));
   TextView title=new TextView(context);title.setTextSize(16);title.setTextColor(Ui.TEXT);title.setSingleLine(true);title.setEllipsize(TextUtils.TruncateAt.END);row.addView(title,new LinearLayout.LayoutParams(-1,-2));
   TextView meta=new TextView(context);meta.setTextSize(12);meta.setTextColor(0xffb8cad5);meta.setSingleLine(true);meta.setEllipsize(TextUtils.TruncateAt.END);row.addView(meta,new LinearLayout.LayoutParams(-1,-2));
  }
  ((TextView)row.getChildAt(0)).setText(heading);((TextView)row.getChildAt(1)).setText(detail);return row;
 }
}
