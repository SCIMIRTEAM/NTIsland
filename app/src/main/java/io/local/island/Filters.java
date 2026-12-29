package io.local.island;
import android.content.*;
import android.content.pm.*;
import android.widget.*;
import android.view.*;
import android.graphics.drawable.*;
import android.text.*;
import java.util.*;
class Filters {
 static void page(Dashboard d){
 Home h=d.h;
 boolean hide=d.page==12;
 Set<String> hidden=new HashSet<>(d.pref.getStringSet("hidden",Collections.emptySet()));
 if(hide)d.note("选中应用后，只通过胶囊点按服务识别当前应用包名，不读取页面内容。关闭该服务后此规则暂停。");
 PackageManager pm=h.getPackageManager();
 Map<String,String> names=new HashMap<>(Sessions.seen);
 Set<String> block=new HashSet<>(Sessions.blocked(h)),auto=new HashSet<>(d.pref.getStringSet("autoApps",Collections.emptySet()));
 auto.removeAll(block);
 for(String pkg:block)names.putIfAbsent(pkg,pkg);
 for(String pkg:auto)names.putIfAbsent(pkg,pkg);
 for(ResolveInfo app:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0))names.put(app.activityInfo.packageName,app.loadLabel(pm).toString());
 names.remove(h.getPackageName());
 ArrayList<String> all=new ArrayList<>(names.keySet()),visible=new ArrayList<>();
 all.sort((x,y)->java.text.Collator.getInstance(Locale.CHINA).compare(names.get(x),names.get(y)));
 EditText query=new EditText(h);query.setSingleLine();query.setHint("搜索应用名称或包名");query.setTextSize(15);query.setTextColor(-1);query.setHintTextColor(d.muted);query.setBackground(d.shape(d.surface,24));query.setPadding(d.d(19),0,d.d(15),0);d.add(query,50,18);
 TextView count=d.text("",13,d.muted);d.add(count,40,4);
 String[] options=hide?new String[]{"显示","隐藏"}:new String[]{"提示","展开","屏蔽"};
 Map<String,Drawable> icons=new HashMap<>();
 ListView list=new ListView(h);list.setDivider(new ColorDrawable(0));list.setDividerHeight(d.d(7));list.setVerticalScrollBarEnabled(false);
 BaseAdapter adapter=new BaseAdapter(){
 public int getCount(){return visible.size();}
 public Object getItem(int i){return visible.get(i);}
 public long getItemId(int i){return i;}
 public View getView(int i,View recycled,ViewGroup parent){
 String id=visible.get(i);FrameLayout f=new FrameLayout(h);f.setBackground(d.shape(d.surface,20));f.setMinimumHeight(d.d(73));
 if(!icons.containsKey(id))try{icons.put(id,pm.getApplicationIcon(id));}catch(Exception e){icons.put(id,pm.getDefaultActivityIcon());}
 ImageView icon=new ImageView(h);icon.setImageDrawable(icons.get(id));d.at(f,icon,33,33,19,13,0,0);
 TextView label=d.text(names.get(id),14,-1);label.setSingleLine();label.setEllipsize(TextUtils.TruncateAt.END);d.at(f,label,-1,27,51,55,11,161);
 int mode=hide?(hidden.contains(id)?1:0):block.contains(id)?2:auto.contains(id)?1:0;
 TextView desc=d.text(hide?(mode==1?"进入后隐藏":"正常显示"):new String[]{"轻触查看","显示正文","不在岛上显示"}[mode],11,d.muted);d.at(f,desc,-2,20,51,55,38,0);
 LinearLayout switcher=new LinearLayout(h);switcher.setGravity(17);switcher.setBackground(d.shape(0xff141415,21));d.at(f,switcher,148,42,21,0,0,9);
 for(int j=0;j<options.length;j++){
 int k=j;TextView t=d.text(options[j],12,mode==j?0xff101011:0xffb4b4ba);t.setGravity(17);t.setContentDescription(names.get(id)+" "+options[j]);t.setSelected(mode==j);
 if(j==mode)t.setBackground(d.shape(j==2?0xffff746e:j==1?0xffa6efce:0xffecece9,20));
 switcher.addView(t,new LinearLayout.LayoutParams(d.d(hide?71:47),d.d(36)));
 t.setOnClickListener(v->{
 if(hide){
 if(k==1)hidden.add(id);else hidden.remove(id);
 d.pref.edit().putStringSet("hidden",new HashSet<>(hidden)).apply();Touch.configure();h.target().behavior.refresh();notifyDataSetChanged();return;
 }
 block.remove(id);auto.remove(id);if(k==1)auto.add(id);if(k==2)block.add(id);
 d.pref.edit().putStringSet("autoApps",new HashSet<>(auto)).putStringSet("blocked",new HashSet<>(block)).apply();
 h.target().notice.dismiss();notifyDataSetChanged();
 });
 }
 return f;
 }
 };
 list.setAdapter(adapter);d.root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
 Runnable filter=()->{
 String q=query.getText().toString().trim().toLowerCase(Locale.ROOT);
 visible.clear();for(String key:all)if((key+" "+names.get(key)).toLowerCase(Locale.ROOT).contains(q))visible.add(key);
 count.setText(visible.isEmpty()?"没有匹配的应用":visible.size()+" 个应用   ·   更改后自动保存");
 adapter.notifyDataSetChanged();list.setSelection(0);
 };
 query.addTextChangedListener(new TextWatcher(){
 public void beforeTextChanged(CharSequence s,int a,int b,int c){}
 public void onTextChanged(CharSequence s,int a,int b,int c){filter.run();}
 public void afterTextChanged(Editable e){}
 });
 filter.run();
 }
}
