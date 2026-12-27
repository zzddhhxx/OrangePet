package studio.mikan.pocketcat;
import android.app.*;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.provider.Settings;
import android.net.Uri;
import java.io.*;
import java.util.Arrays;
public class Home extends Activity {
 SharedPreferences p;
 LinearLayout root,box;
 Sprite preview;
 int page;
 ScrollView scroll;
 Care life;
 TextView status;
 int ink=0xff483244,melon=0xffffac65,paper=0xfffff8ed,mint=0xffb8ebd9;
 int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(radius));g.setColor(color);return g;}
 LinearLayout layout(boolean row){
  LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);l.setGravity(Gravity.CENTER);return l;
 }
 TextView label(String s,int size){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(ink);t.setPadding(dp(6),dp(8),dp(6),dp(8));
  if(size>=18)t.setTypeface(Typeface.DEFAULT_BOLD);box.addView(t,-1,-2);return t;
 }
 void card(String title){
  box=layout(false);box.setPadding(dp(12),dp(10),dp(12),dp(12));box.setBackground(bg(0xffffffff,24));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);root.addView(box,lp);label(title,18);
 }
 LinearLayout row(){LinearLayout l=layout(true);box.addView(l,-1,-2);return l;}
 Button btn(LinearLayout row,String name,int color,Runnable run){
  Button b=new Button(this);b.setText(name);b.setTextSize(14);b.setTextColor(ink);b.setPadding(dp(2),dp(3),dp(2),dp(3));
  b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x22483244),bg(color,16),null));
  b.setOnClickListener(v->run.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),dp(4),dp(3),dp(4));row.addView(b,lp);return b;
 }
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void toggle(String title,String key,boolean init){
  Switch sw=new Switch(this);sw.setText(title);sw.setTextColor(ink);sw.setTextSize(15);sw.setChecked(p.getBoolean(key,init));sw.setPadding(dp(5),0,dp(5),0);
  sw.setOnCheckedChangeListener((v,b)->{p.edit().putBoolean(key,b).apply();if(key.equals("free")||key.equals("games"))show(page);});
  box.addView(sw,-1,dp(48));
 }
 void slider(String title,String key,int min,int max,int def){
  String units=key.equals("cool")?" 秒":"%";int val=p.getInt(key,def);TextView t=label(title+"    "+val+units,15);
  SeekBar s=new SeekBar(this);s.setContentDescription(title);s.setMax(max-min);s.setProgress(val-min);
  s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar b,int n,boolean user){t.setText(title+"    "+(n+min)+units);p.edit().putInt(key,n+min).apply();}
   public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}
  });box.addView(s,-1,dp(34));
 }
 void choose(String title,String key,String[] options,int def){
  Button b=btn(row(),title+"  ·  "+options[p.getInt(key,def)],paper,()->{});
  b.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(title).setItems(options,(d,i)->{
   if(key.equals("skin")&&i==2&&!new File(getFilesDir(),"pack/idle.webp").exists()){toast("请先导入角色包");return;}
   if(key.equals("hat")&&i==2&&life.level()<2&&!life.free){toast("等级 2 解锁皇冠");return;}
   p.edit().putInt(key,i).apply();b.setText(title+"  ·  "+options[i]);
   if(key.equals("skin")){preview.style=i;preview.play(0);}
   if(key.equals("mode")&&Pet.running!=null)Pet.running.kick();
  }).show());
 }
 void edit(String title,String key,String def){
  btn(row(),title+"  ·  "+p.getString(key,def),paper,()->{
   EditText e=new EditText(this);e.setText(p.getString(key,def));e.setSingleLine();e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(18)});
   new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("保存",(d,i)->{
    String value=e.getText().toString().trim();
    if(key.equals("birthday")&&!value.isEmpty()&&!value.matches("(0[1-9]|1[012])-(0[1-9]|[12][0-9]|3[01])")){toast("格式如 08-16");return;}
    p.edit().putString(key,value.isEmpty()?def:value).apply();show(page);
   }).setNegativeButton("取消",null).show();
  });
 }
 void summon(){
  if(!Settings.canDrawOverlays(this)){
   try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}
   catch(ActivityNotFoundException e){startActivity(new Intent(Settings.ACTION_SETTINGS));}return;
  }
  if(p.getInt("mode",0)==3)p.edit().putInt("mode",0).apply();
  p.edit().putBoolean("pass",false).apply();
  startForegroundService(new Intent(this,Pet.class));moveTaskToBack(true);
 }
 void jumpMap(){
  Pet pet=Pet.running;
  if(pet==null||pet.main==null){toast("先召唤桌宠，再回来选落点");return;}
  Pet.Buddy b=pet.main;
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("点选落点 · 靠边可扒住")
   .setNegativeButton("取消",null).create();
  View map=new View(this){
   Paint pen=new Paint(3);
   RectF bounds=new RectF();
   protected void onDraw(Canvas c){
    float k=Math.min((getWidth()-dp(42))/b.motion.w,(getHeight()-dp(42))/b.motion.h);
    float dx=b.motion.w*k/2,dy=b.motion.h*k/2;
    bounds.set(getWidth()/2-dx,getHeight()/2-dy,getWidth()/2+dx,getHeight()/2+dy);
    pen.setColor(mint);c.drawRoundRect(bounds,dp(8),dp(8),pen);
    pen.setColor(paper);c.drawRect(bounds.left+dp(8),bounds.top+dp(8),bounds.right-dp(8),bounds.bottom-dp(8),pen);
    pen.setColor(melon);c.drawCircle(bounds.left+b.motion.x*k,bounds.top+b.motion.y*k,dp(8),pen);
   }
   public boolean onTouchEvent(MotionEvent e){
    if(e.getAction()==MotionEvent.ACTION_UP&&!bounds.isEmpty()){
     float x=e.getX(),y=e.getY(),r=dp(8);
     if(x<bounds.left-r||x>bounds.right+r||y<bounds.top-r||y>bounds.bottom+r)return true;
     float u=x<=bounds.left+r?0:x>=bounds.right-r?1:(x-bounds.left)/bounds.width();
     float v=y<=bounds.top+r?0:y>=bounds.bottom-r?1:(y-bounds.top)/bounds.height();
     if(b.jump(u,v)){dialog.dismiss();moveTaskToBack(true);}else toast("请先恢复桌宠显示或等动作结束");
    }
    return true;
   }
  };
  FrameLayout holder=new FrameLayout(this);
  holder.addView(map,-1,Math.min(dp(360),getResources().getDisplayMetrics().heightPixels/2));
  dialog.setView(holder);dialog.show();
 }
 void play(int a){
  life=current();
  if(!life.unlocked(a)&&page!=2){toast(a==36?"升到 2 级解锁":"再多陪我一会儿吧");return;}
  scroll.smoothScrollTo(0,0);
  int pose=page==2?a:life.response(a,p.getInt("nature",0));
  preview.play(pose);status.setText(Life.names[pose]+(p.getBoolean("talk",true)?"  ·  "+life.quote(pose):""));
  if(page!=2){
   if(Pet.running!=null){Pet.running.interact(a);if(a==33)toast("9 秒内拖动桌宠追手指");}else {life.record(a,true);life.feel(life.moodAfter(pose));}
   if(panel!=null)updatePanel();
  }
 }
 void grid(int... actions){
  LinearLayout l=null;int j=0;
  for(int a:actions){if(j++%3==0)l=row();btn(l,Life.names[a],paper,()->play(a));}
 }
 TextView panel;
 void updatePanel(){
  if(life.free){panel.setText("自由模式开启，成长和任务已暂停");return;}
  StringBuilder s=new StringBuilder("等级 "+life.level()+"    ·    "+life.xp+" XP\n");
  int i=0;for(String key:new String[]{"饱腹","体力","心情","好感","清洁"}){
   int v=life.v[i++];s.append("\n"+key+"   "+"━━━━━━━━━━".substring(0,v/10)+"   "+v);
  }
  s.append("\n\n今日互动  "+Math.min(5,life.count)+" / 5    "+(life.count>=5?"已获得 3 XP":"奖励 3 XP"));
  int seen=0;for(i=0;i<Life.ids.length;i++)if(p.getBoolean("seen"+i,false))seen++;
  s.append("\n收集了 "+seen+" 种互动"+(life.xp>=1?"  ·  初次相遇":"")+(life.v[3]>=30?"  ·  好朋友":"")+(p.getBoolean("star",false)?"  ·  小星星":""));
  int found=0;for(i=Life.PUBLIC;i<Life.ids.length;i++)if(p.getBoolean("found"+i,false))found++;
  s.append("\n心情 · "+Life.moods[life.mood]+"    称呼 · "+life.address()+"\n桌面相伴 "+life.seconds/60+" 分钟    彩蛋 "+found+" / 16");
  panel.setText(s);
 }
 Care current(){Care l=Pet.running==null?new Care(this):Pet.running.life;l.refresh();return l;}
 void arcade(){
  String[] names=Play.names.clone();
  for(int i=0;i<names.length;i++)if(p.getBoolean("won"+i,false))names[i]+="   ✓";
  new AlertDialog.Builder(this).setTitle("橘子游乐场 · "+p.getInt("wins",0)+" 胜")
   .setItems(names,(d,i)->Arcade.open(this,i)).setNegativeButton("回小窝",null).show();
 }
 void show(int n){
  page=n;life=current();panel=null;
  ScrollView sc=new ScrollView(this);scroll=sc;sc.setFillViewport(true);sc.setBackgroundColor(paper);
  root=layout(false);root.setGravity(Gravity.TOP);root.setPadding(dp(16),dp(40),dp(16),dp(55));box=root;
  sc.addView(root);setContentView(sc);
  label(p.getString("name","橘子")+"的小窝",26);
  LinearLayout nav=row();String[] titles={"陪伴","养成","图鉴","设置"};
  for(int i=0;i<4;i++){int j=i;btn(nav,titles[i],n==j?melon:0xffffffff,()->show(j));}
  if(n!=3){
   card(new String[]{"今天一起做什么？","成长手记","动作放映室"}[n]);
   preview=new Sprite(this,false,p.getInt("skin",0));box.addView(preview,dp(154),dp(154));preview.setOnClickListener(v->play(30));
   status=label(n==2?"点选动作循环预览，不消耗体力":"摸摸头，听听它想说什么",14);status.setGravity(17);
  }
  if(n==0){
   LinearLayout l=row();btn(l,Settings.canDrawOverlays(this)?"召唤到桌面":"允许悬浮窗",melon,this::summon);
   btn(l,"收起",mint,()->{stopService(new Intent(this,Pet.class));toast("已收起");});
   if(p.getBoolean("games",true)){
    btn(row(),"玩一局   ·   7 个小游戏",0xffe5dcff,this::arcade);
   }
   LinearLayout jumps=row();
   btn(jumps,"选落点大跳",melon,this::jumpMap);
   btn(jumps,"随机大跳",mint,()->{
    Pet pet=Pet.running;
    if(pet==null||pet.main==null||pet.off){toast("请先召唤桌宠");return;}
    pet.main.randomJump();moveTaskToBack(true);
   });
   grid(8,30,28,29,13,14,12,31,32,33,34,16,37,38,39,40,41,42,46);
   label("单击摸头，双击后空翻，长按回到互动菜单。慢拖到左右两边扒住边框偷看，拖到顶部倒挂。快速甩出变猫球，三连击执行设置中选择的动作。",14);
   card("陪伴模式");
   choose("当前模式","mode",new String[]{"日常","学习","休息","游戏勿扰"},0);
   btn(row(),"专注 25 分钟",mint,()->{
    if(Pet.running==null){toast("请先召唤桌宠");return;}
    p.edit().putInt("mode",1).apply();Pet.running.finish=SystemClock.elapsedRealtime()+1500000;Pet.running.kick();show(0);
   });
   if(Pet.running!=null&&Pet.running.finish>0)label("专注结束时间约 "+android.text.format.DateFormat.format("HH:mm",System.currentTimeMillis()+Pet.running.finish-SystemClock.elapsedRealtime()),14);
   btn(row(),"暂时隐藏 5 分钟",paper,()->{if(Pet.running!=null){Pet.running.temp=SystemClock.elapsedRealtime()+300000;Pet.running.kick();toast("可随时召唤");}});
  }else if(n==1){
   toggle("自由模式","free",false);panel=label("",15);updatePanel();grid(13,14,12,10,17,36);
   label("每次互动 +1 XP，每 10 XP 升一级。离线不扣数值。",14);
   label("相伴 15 分钟或好感 20 解锁拥抱，60 分钟或好感 50 解锁亲亲。",14);
   grid(47,54,45,53,46,50);
   card("装扮与场景");
   toggle("莓果围巾","scarf",false);toggle("圆框眼镜","specs",false);
   toggle("旅行背包","bag",false);
   if(p.getInt("wins",0)>0)toggle("花朵发夹 · 游乐场奖励","reward",true);
   else label("首次赢得小游戏，解锁花朵发夹",14);
   choose("头饰","hat",new String[]{"无","蝴蝶结","皇冠 · 2 级"},0);
   toggle("星星腰带","cape",false);
   if(life.free||life.level()>=2)toggle("星星球 · 接球时显示","toy",false);else label("等级 2 解锁星星球",14);
   if(life.free||life.level()>=3)toggle("海蓝小马甲","coat",false);else label("等级 3 解锁海蓝小马甲",14);
   choose("场景","scene",new String[]{"无","小窝","软垫","食盆","足球"},0);
   toggle("蓝莓来作伴","pair",false);
  }else if(n==2){
   int[] ids=new int[Life.PUBLIC];for(int i=0;i<ids.length;i++)ids[i]=i;grid(ids);
   card("我的角色");
   choose("角色","skin",new String[]{"毛绒橘子","蓝莓","导入角色","经典橘子"},0);
   btn(row(),"导入透明帧包 ZIP",mint,()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE),7));
   label("导入后请选择「导入角色」。只替换动画，缺失动作使用橘子。",14);
  }else{
   card("性格与台词");
   edit("名字","name","橘子");choose("性格","nature",new String[]{"活泼","呆萌","傲娇","安静"},0);
   edit("常用台词","words","");edit("生日 MM-DD","birthday","");
   toggle("离线台词气泡","talk",true);
   slider("主动对白概率","speech",0,80,15);
   card("小惊喜");
   toggle("小游戏入口与邀请","games",true);
   slider("招手时邀请玩游戏的概率","gameOdds",0,100,12);
   toggle("偶尔主动打招呼","initiative",true);slider("主动互动概率","invite",0,80,20);
   toggle("随机小故事","events",true);slider("小故事概率","eventOdds",0,80,18);
   toggle("隐藏彩蛋","secrets",true);slider("日常彩蛋概率","luck",0,15,3);
   slider("小故事和惊喜的冷却时间","cool",5,180,30);
   label("概率按每次自主选择计算。小游戏只会在你点开后启动。省电、学习和休息时暂停主动邀请与惊喜。",14);
   card("桌面与手势");
   toggle("全屏时隐藏","full",true);toggle("夜间安静   22:00 — 07:00","night",true);
   toggle("始终预留键盘高度","reserve",true);slider("底部预留百分比","keyboard",15,70,39);
   label("默认只在屏幕上方 61% 活动。关掉固定预留后，仅在系统报告键盘高度时避让。若键盘更高，请调大预留比例。",14);
   toggle("自动散步","walk",true);toggle("沿四边散步","roam",true);
   toggle("自主大跳","bigLeap",true);slider("自主大跳概率","jumpChance",0,60,12);
   label("慢拖松手可自由放置，离边缘 5 dp 内才吸附。关闭自动散步可原地陪伴。陪伴页可指定大跳落点，手势中的跳跃会随机大跳。",14);
   toggle("快速甩出变猫球","fling",true);
   slider("猫球弹力","bounce",0,100,66);
   label("慢拖到左右两侧歪头探出，经典橘子移动时交替换爪，顶部倒挂，底部趴下。关闭沿边散步可原地停靠。快甩触发猫球，连续点击三次执行下方选择的动作。",14);
   toggle("触摸穿透 · 召唤后恢复触摸","pass",false);
   String[] gestures=Arrays.copyOf(Life.names,Life.PUBLIC);
   choose("单击","gesture0",gestures,30);choose("双击","gesture1",gestures,37);choose("三连击","gesture2",gestures,32);
   slider("桌宠大小","size",60,140,90);slider("不透明度","opacity",20,100,100);
   toggle("活泼模式","active",true);slider("移动速度","speed",20,180,100);slider("活跃度","activity",0,100,65);slider("动作频率","freq",0,100,58);
   choose("性能","perf",new String[]{"省电","均衡","高画质"},1);
   slider("互动提示音","volume",0,100,0);
   card("特效");
   toggle("特效总开关","fx",true);slider("粒子密度","particles",0,100,85);int k=0;
   for(String title:new String[]{"爱心","星光","泡泡","彩虹","残影","落地烟尘","光环","魔法星"})slider(title,"fx"+k++,0,100,80);
   btn(row(),"恢复设置，保留成长记录",mint,()->{
    SharedPreferences.Editor e=p.edit();
    for(String key:p.getAll().keySet())if(!key.matches("value[0-4]|xp|date|count|star|seen[0-9]+|mood|wins|together|found[0-9]+|won[0-9]+"))e.remove(key);
    e.apply();if(Pet.running!=null)Pet.running.reset();show(0);
   });
  }
 }
 protected void onActivityResult(int req,int result,Intent data){
  super.onActivityResult(req,result,data);
  if(req!=7||result!=RESULT_OK||data==null)return;
  toast("正在检查素材…");
  Store.io.execute(()->{
   try{Store.install(this,data.getData());runOnUiThread(()->{toast("素材已导入");show(2);});}
   catch(Exception e){runOnUiThread(()->toast("导入失败 "+e.getMessage()));}
  });
 }
 protected void onCreate(Bundle state){super.onCreate(state);p=getSharedPreferences("cat",0);wasGranted=Settings.canDrawOverlays(this);show(0);}
 protected void onNewIntent(Intent i){super.onNewIntent(i);show(0);}
 protected void onResume(){super.onResume();if(page==0&&Settings.canDrawOverlays(this)&&!wasGranted)show(0);wasGranted=Settings.canDrawOverlays(this);}
 boolean wasGranted;
}
