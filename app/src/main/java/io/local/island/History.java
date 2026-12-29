package io.local.island;
import android.app.*;
import android.content.*;
import java.util.*;
import java.text.*;
class History {
 static String reason(int n){
 switch(n){
 case 1:return "进程自行退出";
 case 2:return "系统信号终止";
 case 3:return "内存不足";
 case 4:return "应用崩溃";
 case 5:return "原生代码崩溃";
 case 6:return "应用无响应";
 case 7:return "初始化失败";
 case 8:return "权限变更";
 case 9:return "资源使用超限";
 case 10:return "用户请求停止";
 case 11:return "用户会话停止";
 case 12:return "依赖进程退出";
 case 13:return "其他系统原因";
 case 14:return "系统冻结进程";
 case 15:return "软件包状态变化";
 case 16:return "应用更新";
 default:return "原因未确定";
 }
 }
 static String read(Context c){
 SharedPreferences store=c.getSharedPreferences("history",0);
 TreeMap<Long,String> data=new TreeMap<>(Collections.reverseOrder());
 for(Map.Entry<String,?> item:store.getAll().entrySet())data.put(Long.parseLong(item.getKey()),item.getValue().toString());
 for(ApplicationExitInfo e:c.getSystemService(ActivityManager.class).getHistoricalProcessExitReasons(c.getPackageName(),0,20)){
 int r=e.getReason();
 data.put(e.getTimestamp(),reason(r)+(r==2?" · 信号 "+e.getStatus():"")+" · PID "+e.getPid());
 }
 SharedPreferences.Editor edit=store.edit().clear();
 SimpleDateFormat fmt=new SimpleDateFormat("MM-dd HH:mm:ss",Locale.CHINA);
 StringBuilder result=new StringBuilder();
 int i=0;
 for(Map.Entry<Long,String> item:data.entrySet()){
 if(i++>=20)break;
 edit.putString(item.getKey().toString(),item.getValue());
 result.append(fmt.format(new Date(item.getKey()))).append("  ").append(item.getValue()).append((char)10);
 }
 edit.apply();
 return i==0?"暂无系统退出记录":result.toString().trim();
 }
 static final java.util.concurrent.ExecutorService io=java.util.concurrent.Executors.newSingleThreadExecutor();
}
