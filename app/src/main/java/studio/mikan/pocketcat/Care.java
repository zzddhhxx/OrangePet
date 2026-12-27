package studio.mikan.pocketcat;
import android.content.*;
import java.util.*;
class Care extends Life {
 SharedPreferences p;
 String prior="";
 Care(Context c){
  p=c.getSharedPreferences("cat",0);
  for(int i=0;i<5;i++)v[i]=p.getInt("value"+i,v[i]);
  mood=p.getInt("mood",1);seconds=p.getInt("together",0);
  xp=p.getInt("xp",0);date=p.getString("date","");count=p.getInt("count",0);refresh();
 }
 String today(){return new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
 void refresh(){free=p.getBoolean("free",false);day(today());}
 void feel(int m){if(m!=mood){mood=m;p.edit().putInt("mood",m).apply();}}
 void record(int a,boolean manual){
  refresh();apply(a,manual);if(free)return;
  SharedPreferences.Editor e=p.edit().putInt("xp",xp).putString("date",date).putInt("count",count);
  for(int i=0;i<5;i++)e.putInt("value"+i,v[i]);
  if(manual)e.putBoolean("seen"+a,true);
  e.apply();
 }
 boolean unlocked(int a){return free||(a!=36||level()>=2)&&(a!=47||close())&&(a!=54||best());}
 String quote(int a){
  String custom=p.getString("words","");
  String[] q=lines[a].split("[|]");
  int nature=p.getInt("nature",0);
  String suffix=new String[]{"！","喵","…哼",""}[nature];
  String s=q[r.nextInt(q.length)]+suffix;
  if(!custom.isEmpty()&&r.nextInt(5)==0)s=custom;
  else if(!free&&close()&&r.nextInt(3)==0)s=address()+"，"+s;
  if(s.equals(prior))s=(q[0]+suffix).equals(prior)?q[1]+suffix:q[0]+suffix;
  prior=s;return s;
 }
}
