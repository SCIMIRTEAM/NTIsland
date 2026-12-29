package io.local.island;
import android.accessibilityservice.*;
import android.view.accessibility.AccessibilityEvent;
public class Touch extends AccessibilityService {
 static Touch current;
 static String foreground="";
 static void configure(){
 if(current==null)return;
 AccessibilityServiceInfo config=current.getServiceInfo();
 if(config==null)return;
 boolean used=!Sessions.config(current).getStringSet("hidden",java.util.Collections.emptySet()).isEmpty();
 config.eventTypes=used?AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED:0;
 if(!used)foreground="";
 current.setServiceInfo(config);
 }
 protected void onServiceConnected(){
 AccessibilityServiceInfo config=new AccessibilityServiceInfo();
 config.eventTypes=0;
 config.feedbackType=AccessibilityServiceInfo.FEEDBACK_GENERIC;
 setServiceInfo(config);
 current=this;configure();
 if(!Restore.enabled(this))return;
 if(Floating.instance!=null){Floating.instance.retries=0;Floating.instance.attach();}
 else if(android.provider.Settings.canDrawOverlays(this)){
 try{startForegroundService(new android.content.Intent(this,Floating.class));}
 catch(IllegalStateException|SecurityException e){android.util.Log.w("DotIsland","Unable to restore overlay",e);}
 }
 }
 public void onAccessibilityEvent(AccessibilityEvent event){
 if(event.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||event.getPackageName()==null)return;
 String pkg=event.getPackageName().toString();
 if(pkg.equals("com.android.systemui")||pkg.equals("android"))return;
 foreground=pkg;
 if(Floating.active)Floating.instance.view.behavior.refresh();
 }
 public void onInterrupt(){}
 public void onDestroy(){
 if(current==this){
 current=null;foreground="";
 if(Floating.instance!=null)Floating.instance.attach();
 }
 super.onDestroy();
 }
}
