package io.local.island;
import android.app.*;
import android.content.*;
import android.os.*;
import android.service.notification.*;
import android.graphics.drawable.*;
import java.util.*;
import java.util.regex.Pattern;
public class Sessions extends NotificationListenerService {
 static final Pattern CHAT=Pattern.compile("(^|[^a-z])(chat[s]?|xchat|dm[s]?|direct[ _-]?messages?|im|sms|mms|msg[s]?|messages?|messaging|e?mail[s]?|inbox|conversations?|private|replies|reply|mentions?)([^a-z]|$)|私信|消息|聊天|会话|邮件|短信|回复|提及",Pattern.CASE_INSENSITIVE);
 static final Pattern SYSTEM=Pattern.compile("service|transport|progress|sys|status|navigation|call|alarm|stopwatch|location_sharing");
 static SharedPreferences config(Context c){return c.getSharedPreferences("setup",0);}
 static boolean enabled(Context c){return config(c).getBoolean("messages",true);}

 static Set<String> blocked(Context c){return config(c).getStringSet("blocked",Collections.emptySet());}
 static final Map<String,String> seen=new HashMap<>();
 static boolean isMessage(Notification n,Ranking r){
 if("msg".equals(n.category)||"email".equals(n.category)||r.isConversation()||n.extras.containsKey(Notification.EXTRA_MESSAGES)||n.extras.containsKey(Notification.EXTRA_CONVERSATION_TITLE))return true;
 if("android.app.Notification$MessagingStyle".equals(n.extras.getString(Notification.EXTRA_TEMPLATE)))return true;
 if(n.actions!=null)for(Notification.Action a:n.actions)if(a!=null&&(a.getSemanticAction()==Notification.Action.SEMANTIC_ACTION_REPLY||a.getRemoteInputs()!=null))return true;
 NotificationChannel channel=r.getChannel();
 return CHAT.matcher(String.valueOf(n.getChannelId())+" "+(channel==null?"":channel.getName())).find();
 }
 static String field(Bundle b,String... keys){
 for(String k:keys){CharSequence value=b.getCharSequence(k);if(value!=null&&value.length()>0)return value.toString();}
 return "";
 }
 public void onNotificationPosted(StatusBarNotification s,RankingMap map){
 try{handle(s,map);}catch(RuntimeException error){android.util.Log.w("DotIsland","Notification format: "+error.getClass().getSimpleName());}
 }
 void handle(StatusBarNotification s,RankingMap map){
 if(!Floating.active||!enabled(this)||s==null||s.isOngoing())return;
 String pkg=s.getPackageName();
 if(pkg.equals(getPackageName())||blocked(this).contains(pkg))return;
 Pill p=Floating.instance.view;
 if(!p.awake||p.notice.locked()||p.cardOpen||p.notice.expanded&&!p.notice.automatic)return;
 Notification n=s.getNotification();
 if(n.visibility==Notification.VISIBILITY_SECRET||(n.flags&(Notification.FLAG_GROUP_SUMMARY|Notification.FLAG_FOREGROUND_SERVICE))!=0)return;
 Ranking r=new Ranking();
 if(map==null||!map.getRanking(s.getKey(),r)||!r.matchesInterruptionFilter()||r.getImportance()<NotificationManager.IMPORTANCE_DEFAULT||r.isSuspended())return;
 if(n.extras.containsKey(Notification.EXTRA_MEDIA_SESSION)||n.extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE)||n.extras.getInt(Notification.EXTRA_PROGRESS_MAX)>0)return;
 boolean chat=isMessage(n,r);
 if(!chat&&SYSTEM.matcher(String.valueOf(n.category)).matches())return;
 String name=pkg,from=field(n.extras,Notification.EXTRA_TITLE,Notification.EXTRA_TITLE_BIG,Notification.EXTRA_CONVERSATION_TITLE);
 Drawable icon=null;
 try{android.content.pm.ApplicationInfo info=getPackageManager().getApplicationInfo(pkg,0);name=info.loadLabel(getPackageManager()).toString();icon=info.loadIcon(getPackageManager());}catch(Exception ignored){}
 if(icon==null&&n.getSmallIcon()!=null)icon=n.getSmallIcon().loadDrawable(this);
 seen.put(pkg,name);
 String text=field(n.extras,Notification.EXTRA_BIG_TEXT,Notification.EXTRA_TEXT);
 if(text.isEmpty()){
 CharSequence[] lines=n.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);
 if(lines!=null&&lines.length>0)text=String.valueOf(lines[lines.length-1]);
 }
 if(text.isEmpty()&&n.extras.containsKey(Notification.EXTRA_MESSAGES)){
 Parcelable[] items=n.extras.getParcelableArray(Notification.EXTRA_MESSAGES);
 if(items!=null&&items.length>0&&items[items.length-1] instanceof Bundle){
 Bundle last=(Bundle)items[items.length-1];text=field(last,"text");if(from.isEmpty())from=field(last,"sender");
 }
 }
 if(text.isEmpty())text=field(n.extras,Notification.EXTRA_SUB_TEXT,Notification.EXTRA_SUMMARY_TEXT);
 if(text.isEmpty()&&from.isEmpty()&&n.contentIntent==null&&!chat)return;
 if(text.isEmpty()&&from.isEmpty())text="请打开原应用查看通知";
 p.notice.show(s.getKey(),name,icon,from.isEmpty()?name:from,text,n.contentIntent,config(this).getStringSet("autoApps",Collections.emptySet()).contains(pkg));
 }
 public void onNotificationRemoved(StatusBarNotification s){
 if(Floating.active&&s!=null&&s.getKey().equals(Floating.instance.view.notice.key))Floating.instance.view.notice.dismiss();
 }
}
