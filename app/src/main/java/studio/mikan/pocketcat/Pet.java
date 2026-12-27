package studio.mikan.pocketcat;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.graphics.*;
import android.provider.Settings;
import android.media.*;

import java.util.*;
public class Pet extends Service implements Runnable{
 static Pet running;
 WindowManager wm;
 Context overlay;
 SharedPreferences p;
 Handler h=new Handler(Looper.getMainLooper());
 Care life;
 Buddy main,friend;
 boolean off,registered,saving,charging;
 long together,lastEvent=-9999999,lastSecret=-9999999;
 int previousSecret=-1,battery;
 boolean chance(String key,int fallback){return life.r.nextInt(100)<p.getInt(key,fallback);}
 boolean awake(){return !saving&&mode==0&&p.getBoolean("active",true);}
 boolean initiative(){return awake()&&p.getBoolean("initiative",true);}
 boolean allowEvents(){return !saving&&mode==0&&p.getBoolean("events",true);}
 int surprise(int trigger,boolean festival){
  if(!p.getBoolean("secrets",true)||mode!=0||saving||now()-lastSecret<p.getInt("cool",30)*1000L)return -1;
  int odds=p.getInt("luck",3)*(trigger>0||festival?3:1);
  if(life.r.nextInt(100)>=Math.min(45,odds))return -1;
  lastSecret=now();previousSecret=life.surprise(trigger,festival,previousSecret);
  p.edit().putBoolean("found"+previousSecret,true).apply();
  return previousSecret;
 }
 long check,temp,nextPair,finish;
 AudioManager audio;
 int mode;
 ToneGenerator tone;
 public IBinder onBind(Intent i){return null;}
 long now(){return SystemClock.elapsedRealtime();}
 int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
 BroadcastReceiver screen=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){check=0;kick();}
 };
 void kick(){check=0;h.removeCallbacks(this);h.post(this);}
 public void onCreate(){
  super.onCreate();
  getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("pet","桌宠",2));
  startForeground(1,new Notification.Builder(this,"pet").setSmallIcon(getApplicationInfo().icon)
    .setContentTitle("橘子桌宠 · 陪伴中").setContentText("点击设置、召唤或收起")
    .setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Home.class),PendingIntent.FLAG_IMMUTABLE)).build());
  if(!Settings.canDrawOverlays(this)){stopSelf();return;}
  overlay=this;
  if(Build.VERSION.SDK_INT>=30){
   Display screenDisplay=getSystemService(android.hardware.display.DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
   if(screenDisplay!=null)overlay=createDisplayContext(screenDisplay).createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,null);
  }
  wm=overlay.getSystemService(WindowManager.class);life=new Care(this);p=life.p;
  running=this;audio=getSystemService(AudioManager.class);
  IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);f.addAction(Intent.ACTION_SCREEN_ON);f.addAction(Intent.ACTION_USER_PRESENT);
  registerReceiver(screen,f);registered=true;
  try{main=new Buddy(false);kick();}catch(RuntimeException e){stopSelf();}
 }
 public int onStartCommand(Intent i,int flags,int id){
  if(main!=null){temp=0;main.next=0;kick();}
  return START_NOT_STICKY;
 }
 void interact(int a){if(main!=null)main.act(a,true);}
 void reset(){life=new Care(this);finish=temp=0;main.next=0;kick();}
 void sound(){
  int volume=p.getInt("volume",0);
  if(volume==0||audio.getRingerMode()!=AudioManager.RINGER_MODE_NORMAL)return;
  try{if(tone!=null)tone.release();tone=new ToneGenerator(AudioManager.STREAM_MUSIC,volume);tone.startTone(ToneGenerator.TONE_PROP_BEEP,75);}catch(RuntimeException ignored){}
 }
 void runChecks(){
  if(!Settings.canDrawOverlays(this)){off=true;stopSelf();return;}
  int m=p.getInt("mode",0);
  if(mode!=m){main.stopStory();if(friend!=null)friend.stopStory();mode=m;main.next=0;if(friend!=null)friend.next=0;if(mode!=1)finish=0;}
  boolean dual=p.getBoolean("pair",false);
  if(dual&&friend==null)friend=new Buddy(true);
  else if(!dual&&friend!=null){friend.remove();friend=null;}
  WindowInsets in=main.cat.getRootWindowInsets();
  boolean full=in!=null&&(Build.VERSION.SDK_INT>=30?!in.isVisible(WindowInsets.Type.statusBars()):in.getSystemWindowInsetTop()==0);
  PowerManager power=getSystemService(PowerManager.class);
  BatteryManager energy=getSystemService(BatteryManager.class);
  battery=energy.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
  boolean connected=energy.isCharging();
  boolean eco=power.isPowerSaveMode()||p.getInt("perf",1)==0||(battery>=0&&battery<16&&!connected);
  if(eco&&!saving){main.stopStory();main.next=0;if(friend!=null){friend.stopStory();friend.next=0;}}
  saving=eco;charging=connected;
  off=Arcade.opened||!power.isInteractive()||getSystemService(KeyguardManager.class).isKeyguardLocked()
       ||temp>now()||mode==3||full&&p.getBoolean("full",true);
  main.sync();if(friend!=null)friend.sync();
  if(off)together=0;
  else if(together==0)together=now();
  else if(now()-together>=15000){
   if(!p.getBoolean("free",false)){
    life.seconds+=(int)Math.min(16,(now()-together)/1000);
    p.edit().putInt("together",life.seconds).apply();
   }
   together=now();
  }
  if(!off&&finish>0&&finish<=now()){
   finish=0;main.stopStory();main.act(16,false);main.cat.say("专注完成，休息一下");main.next=now()+2500;
  }
  int hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
  if(!off&&friend!=null&&initiative()&&main.queue.isEmpty()&&friend.queue.isEmpty()&&(!p.getBoolean("night",true)||hour>=7&&hour<22)&&now()>nextPair&&!main.held&&!friend.held&&!main.motion.ball&&!friend.motion.ball&&now()>main.protect&&now()>friend.protect){
   nextPair=now()+39000;if(!chance("invite",20))return;
   int a=new int[]{34,33,10,19}[life.r.nextInt(4)];
   if(!p.getBoolean("walk",true)&&a==33)a=34;
   main.dir=main.pos.x<friend.pos.x?1:-1;friend.dir=-main.dir;
   main.act(a,false);friend.act(a,false);
   if(a==34){main.cat.say("击掌！");friend.cat.say("好呀！");}
   if(a==33)friend.dir=main.dir;
   if(a==34&&!main.motion.rail&&!friend.motion.rail&&p.getBoolean("walk",true)){
    friend.px=main.px+main.dir*main.pos.width*.69f;friend.pos.y=main.pos.y;friend.place();
   }
  }
 }
 public void run(){
  if(running!=this||main==null)return;
  try{
   if(now()>=check||off){runChecks();check=now()+(saving?1050:420);}
   boolean move=false;
   if(!off){move=main.tick();if(friend!=null)move|=friend.tick();}
   h.postDelayed(this,off?1200:move?(saving?60:main.motion.ball||main.leap!=null||friend!=null&&(friend.motion.ball||friend.leap!=null)?16:29):saving?430:110);
  }catch(RuntimeException e){android.util.Log.e("Orange","overlay",e);stopSelf();}
 }
 class Buddy implements View.OnTouchListener{
  Sprite cat;
  final Motion motion=new Motion();
  final Flick flick=new Flick();
  boolean caught,seek,vanished;
  int taps,lastMorning=-1;
  long lastLine=-10000;
  boolean wasCharging;
  ArrayDeque<Integer> queue=new ArrayDeque<>();
  void stopStory(){queue.clear();seek=false;vanished=false;}
  void chain(int... steps){stopStory();for(int n:steps)queue.add(n);advanceStory();}
  void advanceStory(){
   int n=queue.remove();
   if(n==59&&!motion.rail&&p.getBoolean("walk",true)){queue.addFirst(59);goToEdge();return;}
   if(n==68)vanished=false;
   if(n==4&&queue.peek()!=null&&queue.peek()==49){
    if(!motion.rail)dir=px>motion.w*.5?-1:1;
    if(!p.getBoolean("walk",true)||motion.rail&&!p.getBoolean("roam",true)){advanceStory();return;}
   }
   if(!second)life.record(n,false);
   act(n,false);
   if(n==49)next=now()+Life.duration(n)/2;
   if(n==48&&queue.peek()!=null&&queue.peek()==4)cat.facing=px>motion.w*.5?-1:1;
   if(n==48)next=now()+1000;
   if(n==5)next=now()+550;
  }
  void goToEdge(){
   seek=true;act(4,false);
   next=now()+4500;
  }
  boolean approach(float dt){
   float l=motion.x,r=motion.w-l,u=motion.y,b=motion.h-u;
   float distance=Math.min(Math.min(l,r),Math.min(u,b));
   float step=dp(180)*dt;
   if(distance<=step+1||now()>=next){
    motion.snap(l,u,true);seek=false;display();act(41,false);return false;
   }
   if(l==distance){motion.x-=step;dir=-1;}
   else if(r==distance){motion.x+=step;dir=1;}
   else motion.y+=u==distance?-step:step;
   cat.facing=dir;cat.gait=(cat.gait+dt*1.9f)%1;display();return true;
  }
  void clearTaps(){h.removeCallbacks(tap);taps=0;}
  void resolveTaps(){
   int count=taps;clearTaps();
   if(count>0&&!held)gesture(Math.min(2,count-1));
  }
  void save(){
   p.edit().putInt(key("x"),pos.x).putInt(key("y"),pos.y)
    .putBoolean(key("rail"),motion.rail).putFloat(key("railFraction"),motion.s/(2*(motion.w+motion.h))).apply();
  }
  void display(){
   int y0=pos.y;
   px=motion.x;pos.x=Math.round(px);pos.y=Math.round(motion.y);
   if(cat.edge.lateral()&&motion.edge()==cat.edge.side&&pos.width>0)
    cat.edge.climb(pos.y-y0,pos.width);
   cat.orient(motion.edge(),motion.impact,motion.side);
   wm.updateViewLayout(cat,pos);
  }
  WindowManager.LayoutParams pos;
  boolean second,held,drag,removed,menuOpened,follow;
  int dir=1,dx,dy,action,sw,sh;
  long next,protect,last,down;
  float x,y,speed,px;
  Runnable menu=()->openMenu();
  Runnable tap=()->resolveTaps();
  Buddy(boolean other){
   second=other;cat=new Sprite(overlay,true,skin());cat.setOnTouchListener(this);
   pos=new WindowManager.LayoutParams(1,1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
   pos.gravity=Gravity.TOP|Gravity.LEFT;
   pos.x=p.getInt(key("x"),other?dp(200):0);pos.y=p.getInt(key("y"),dp(other?220:320));px=pos.x;
   if(Build.VERSION.SDK_INT>=30)cat.setOnApplyWindowInsetsListener((view,in)->{
    int ime=in.getInsets(WindowInsets.Type.ime()).bottom;
    if(reportedIme!=ime){reportedIme=ime;cat.post(()->{if(!removed)sync();});}
    return in;
   });
   wm.addView(cat,pos);sync();
  }
  String key(String s){return second?s+"B":s;}
  int skin(){return second?1:p.getInt("skin",0);}
  void cancel(){held=drag=follow=false;h.removeCallbacks(menu);clearTaps();}
  void remove(){cancel();removed=true;cat.paused=true;if(cat.getParent()!=null)wm.removeViewImmediate(cat);}
  int reportedIme;
  int available(int total,int top,int bottom,int ime){
   int limit=p.getBoolean("reserve",true)?total*(100-p.getInt("keyboard",39))/100:total;
   return Math.max(1,Math.min(limit,total-Math.max(bottom,ime))-top);
  }
  void sync(){
   android.util.DisplayMetrics m=getResources().getDisplayMetrics();
   int w=Math.round(94*m.density*p.getInt("size",90)/100f);
   boolean pass=p.getBoolean("pass",false);
   float alpha=off?0:Math.min(pass?.78f:1f,p.getInt("opacity",100)/100f);
   int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|((off||pass)?WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:0);
   cat.saving=saving;
   if(cat.style!=skin()){cat.style=skin();cat.play(action);}
   int width=m.widthPixels,height=m.heightPixels;
   if(Build.VERSION.SDK_INT>=30){
    WindowMetrics metrics=wm.getCurrentWindowMetrics();
    Insets safe=metrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
    width=metrics.getBounds().width()-safe.left-safe.right;
    int keyboard=Math.max(reportedIme,metrics.getWindowInsets().getInsets(WindowInsets.Type.ime()).bottom);
    height=available(metrics.getBounds().height(),safe.top,safe.bottom,keyboard);
   }else height=available(height,0,0,0);
   w=Math.max(1,Math.min(w,Math.min(width,height)-1));
   if(sw!=width||sh!=height||pos.width!=w||pos.flags!=flags||pos.alpha!=alpha){
    boolean first=sw==0;
    sw=width;sh=height;
    pos.width=pos.height=w;
    pos.alpha=alpha;pos.flags=flags;cat.paused=off;
    if(off||pass)cancel();
    motion.bounds(sw-w,sh-w,m.density);
    if(first){
     motion.move(px,pos.y);
     if(p.getBoolean(key("rail"),false)){
      motion.rail=true;motion.s=0;motion.travel(p.getFloat(key("railFraction"),0)*2*(motion.w+motion.h));
     }
    }
    display();cat.invalidate();
   }
  }
  void place(){
   if(removed)return;
   if(px>=motion.w)dir=-1;if(px<=0)dir=1;
   motion.move(px,pos.y);display();
  }
  void gesture(int g){if(!removed&&!off)act(p.getInt("gesture"+g,new int[]{30,37,32}[g]),true);}
  void act(int a,boolean manual){
   if(motion.ball||leap!=null)return;
   if(manual&&a==6){randomJump();return;}
   if(manual)stopStory();
   if(a==40&&manual&&p.getBoolean("fling",true)){
    motion.launch((px<motion.w/2?1:-1)*dp(900),-dp(1180),dp(100));
    throwBall();return;
   }
   life.refresh();
   if(a!=33)follow=false;
   if(!life.unlocked(a)){cat.say(a==36?"等级 2 解锁魔法":"再陪我一会儿");return;}
   if(manual){
    if(a==33){follow=true;cat.say("拖着我追手指");}
    life.record(a,true);a=life.response(a,p.getInt("nature",0));sound();protect=now()+2500;
    if(a==41&&!motion.rail&&p.getBoolean("walk",true)){goToEdge();return;}
   }
   life.feel(life.moodAfter(a));life.remember(a);
   action=a;cat.play(a);cat.facing=dir;cat.gait=follow?-1:0;
   if(a==37||a==8)cat.sayUntil=0;
   if(a!=37&&a!=8&&a!=33&&a!=52&&a!=44&&p.getBoolean("talk",true)&&(manual||awake()&&now()-lastLine>=10000&&a!=45&&chance("speech",15))){
    cat.say(life.quote(a));lastLine=now();
   }
   next=now()+(manual&&a==33?9000:Life.duration(a));last=now();speed=0;
  }
  void think(){
   int hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
   life.refresh();
   String md=life.date.substring(5);
   boolean holiday=md.equals(p.getString("birthday",""))||md.equals("01-01")||md.equals("12-25")||md.equals("10-01");
   cat.festival=p.getBoolean("secrets",true)&&holiday;
   boolean quiet=p.getBoolean("night",true)&&(hour<7||hour>=22);
   boolean walk=p.getBoolean("walk",true);
   boolean startCharge=charging&&!wasCharging;wasCharging=charging;
   if(mode==0&&!quiet&&!saving&&startCharge){chain(35,19);return;}
   if(mode==0&&!saving&&!quiet&&hour<10&&hour>=5&&lastMorning!=life.date.hashCode()){
    lastMorning=life.date.hashCode();chain(18,7);return;
   }
   if(mode==0&&!saving&&!quiet){
    if(walk&&initiative()&&now()>coolJump&&p.getBoolean("bigLeap",true)&&(!motion.rail||p.getBoolean("roam",true))&&chance("jumpChance",12)){randomJump();return;}
    int rare=surprise(0,holiday);
    if(rare>=0){
     if(rare==55)chain(55,16);
     else if(rare==56)chain(56,46);
     else if(rare==60)chain(60,52,20);
     else if(rare==59&&!motion.rail&&walk){queue.add(59);goToEdge();}
     else chain(rare);
     return;
    }
    if(allowEvents()&&now()-lastEvent>=p.getInt("cool",30)*1000L&&chance("eventOdds",18)){
     lastEvent=now();
     if(!life.free)p.edit().putBoolean("star",true).apply();
     switch(life.r.nextInt(5)){
      case 0:chain(48,4,49,50,51);break;
      case 1:if(walk)chain(2,4,39,24);else chain(2,39);break;
      case 2:chain(18,7,45);break;
      case 3:chain(53,2,46);break;
      default:chain(41,42,43);break;
     }return;
    }
    if(initiative()&&chance("invite",20)){
     int n=life.pick(42,43,41,21,life.close()?47:20);
     if(n==41&&!motion.rail&&walk){goToEdge();return;}
     if(p.getBoolean("games",true)&&chance("gameOdds",12))cat.say("去小窝玩一局？");
     act(n,false);next+=1600;return;
    }
   }
   int n=life.choose(hour,mode,p.getBoolean("active",true)?p.getInt("activity",65):0,p.getInt("nature",0),walk,quiet,battery,charging);
   if(mode==0&&!quiet&&saving)n=life.pick(45,0,1);
   if(mode==0&&!quiet&&!saving&&walk&&n==41&&!motion.rail&&initiative()){goToEdge();return;}
   if((action==10||action==45)&&n!=10&&n!=45&&mode==0&&!saving&&!quiet)n=11;
   if(now()<protect&&n>=3&&n<=5)n=0;
   if(motion.rail&&!p.getBoolean("roam",true)&&n>=3&&n<=5)n=41;
   if(action==n&&(n==45||n==15)){next=now()+5000;return;}
   if(!second)life.record(n,false);
   if(n==3&&!motion.rail&&life.r.nextBoolean())dir=-dir;
   act(n,false);
   next+=300+(100-p.getInt("freq",58))*48;
   if(n==3||n==4||n==5)next=Math.min(next,now()+3100);
  }
  Leap leap;
  long launched,coolJump;
  boolean jump(float u,float v){
   if(held||motion.ball||off||leap!=null||removed)return false;
   stopStory();follow=false;clearTaps();
   leap=new Leap(motion,u,v);
   dir=leap.u>=leap.x?1:-1;
   launched=now();coolJump=launched+32000;
   protect=launched+4200;next=protect;
   action=6;cat.facing=dir;cat.flight=0;cat.sayUntil=0;
   cat.play(6);kick();return true;
  }
  void randomJump(){
   float u=.13f+.74f*life.r.nextFloat(),v=.13f+.74f*life.r.nextFloat();
   if(!motion.rail||life.r.nextBoolean()){
    switch(motion.rail?motion.edge():1+life.r.nextInt(4)){
     case 1:u=1;break;case 2:v=1;break;case 3:u=0;break;default:v=0;
    }
   }
   jump(u,v);
  }
  boolean fly(long t){
   if(cat.a!=6&&t-launched<350)return true;
   float f=Math.min(1,(t-launched)/(float)leap.duration);
   cat.flight=f;
   leap.sample(motion,f);display();cat.invalidate();
   if(f<1)return true;
   leap=null;cat.flight=-1;save();chain(52,motion.rail?41:0);return false;
  }
  boolean tick(){
   long t=now();
   if(held||taps>0)return false;
   if(leap!=null)return fly(t);
   if(motion.ball){
    motion.integrate(Math.min(80,t-last)/1000f,.54f+.0036f*p.getInt("bounce",66));
    last=t;display();
    if(!motion.ball){
     dir=motion.vx>0?1:-1;save();
     chain(52,life.r.nextBoolean()?38:26);
     cat.say("弹了 "+motion.hits+" 下！");
    }
    return motion.ball;
   }
   if(seek){
    float dt=Math.min(100,t-last)/1000f;last=t;
    return approach(dt);
   }
   if(t>=next){follow=false;if(queue.isEmpty())think();else advanceStory();if(leap!=null)return true;}
   if(action==68&&!vanished&&t-last>820&&p.getBoolean("walk",true)&&(!motion.rail||p.getBoolean("roam",true))){
    vanished=true;
    if(motion.rail)motion.travel(motion.w+motion.h);else motion.move(motion.w-motion.x,motion.h-motion.y);
    display();
   }
   boolean move=action>=3&&action<=5||action==33;
   if(move&&!follow&&!p.getBoolean("walk",true))return false;
   if(move&&motion.rail&&!p.getBoolean("roam",true)&&!follow)return false;
   if(move&&!follow){
    float dt=Math.min(100,t-last)/1000f;last=t;
    float target=dp(action==3?42:action==5?190:105)*p.getInt("speed",100)/100f;
    if(cat.edge.lateral()&&cat.style!=2){
     // Vertical travel needs at least several screen updates per grip.
     target=Math.min(target,pos.width*(action==3?.34f:action==5?.82f:.58f)*p.getInt("speed",100)/100f);
     target=Math.min(target,pos.width*.91f);
     target*=1-.23f*(float)Math.cos(4*Math.PI*cat.edge.phase);
    }
    speed+=(Math.min(1,(next-t)/250f)*target-speed)*Math.min(1,dt*9);
    if(motion.rail){motion.travel(-dir*speed*dt);display();}
    else {px+=dir*speed*dt;place();}
    cat.facing=dir;
    cat.gait=cat.gait%1+dt*speed/(pos.width*(action==3?.44f:.63f));
    cat.invalidate();
   }
   return move&&!follow;
  }
  void throwBall(){
   stopStory();display();life.record(40,true);sound();cat.sayUntil=0;follow=false;
   action=40;cat.facing=motion.vx<0?1:-1;cat.play(40);last=now();kick();
  }
  void openMenu(){
   if(!held||drag)return;
   clearTaps();menuOpened=true;held=false;
   Intent i=new Intent(Pet.this,Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("menu",true);
   try{startActivity(i);}catch(Exception e){cat.say("请打开小窝");}
  }
  public boolean onTouch(View v,MotionEvent e){
   float ax=e.getRawX()-x,ay=e.getRawY()-y;
   if(e.getActionMasked()==MotionEvent.ACTION_DOWN)flick.reset();
   flick.add(e.getEventTime(),e.getRawX(),e.getRawY());
   switch(e.getActionMasked()){
    case MotionEvent.ACTION_DOWN:
     h.removeCallbacks(tap);stopStory();caught=motion.ball||leap!=null;leap=null;cat.flight=-1;
     if(caught){motion.ball=false;motion.impact=0;cat.orient(0,0,false);cat.play(27);next=now()+1500;}
     held=true;menuOpened=drag=false;down=e.getEventTime();x=e.getRawX();y=e.getRawY();dx=pos.x;dy=pos.y;
     h.postDelayed(menu,580);break;
    case MotionEvent.ACTION_MOVE:
     if(!held)break;
     if(!drag&&Math.hypot(ax,ay)>dp(7)){drag=true;motion.rail=false;clearTaps();h.removeCallbacks(menu);cat.play(follow?33:27);}
     if(drag){
      if(follow){dir=dx+ax>=px?1:-1;cat.facing=dir;px+=(dx+ax-px)*.24f;pos.y+=(int)((dy+ay-pos.y)*.24f);}
      else{px=dx+ax;pos.y=dy+(int)ay;}place();
     }break;
    case MotionEvent.ACTION_CANCEL:cancel();next=0;break;
    case MotionEvent.ACTION_UP:
     h.removeCallbacks(menu);held=false;
     if(menuOpened)break;
     float span=(float)Math.hypot(ax,ay);
     if(drag||span>dp(7)){
      clearTaps();
      if(follow){follow=false;act(19,true);}
      else{
       motion.rail=false;motion.move(dx+ax,dy+ay);
       if(p.getBoolean("fling",true)&&motion.launch(flick.vx,flick.vy,span)){
        throwBall();
       }else{
        if(Math.min(Math.min(motion.x,motion.w-motion.x),Math.min(motion.y,motion.h-motion.y))<=dp(5))motion.snap(motion.x,motion.y,true);display();save();
         life.record(52,true);protect=now()+2700;
         chain(52,motion.rail?41:21);
         if(motion.rail&&!cat.edge.lateral())cat.say("抓稳啦！");kick();
       }
      }
     }else if(caught){
      motion.snap(px,pos.y,false);display();save();act(24,true);cat.say("被你抓住啦");
     }else{
      if(++taps==3)resolveTaps();
      else h.postDelayed(tap,320);
     }
   }
   return true;
  }
 }
 public void onDestroy(){
  if(registered)unregisterReceiver(screen);h.removeCallbacksAndMessages(null);
  if(main!=null)main.remove();if(friend!=null)friend.remove();
  if(tone!=null)tone.release();running=null;super.onDestroy();
 }
}
