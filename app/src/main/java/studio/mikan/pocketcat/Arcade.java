package studio.mikan.pocketcat;
import android.app.*;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;

final class Arcade extends View {
 static boolean opened;
 final Home home;
 final Sprite cat;
 final TextView line;
 Play game;
 long last;
 int flash=-1;
 boolean rewarded;
 Paint ink=new Paint(3);
 static void open(Home h,int n){
  if(!h.p.getBoolean("games",true))return;
  Dialog window=new Dialog(h);
  window.requestWindowFeature(Window.FEATURE_NO_TITLE);
  LinearLayout l=h.layout(false);
  l.setPadding(h.dp(12),h.dp(8),h.dp(12),h.dp(12));
  l.setBackground(h.bg(0xfffff8ed,24));
  TextView title=new TextView(h);
  title.setText(Play.names[n]+"   ·   目标 "+Play.goals[n]+" 次");
  title.setTextSize(18);title.setTextColor(h.ink);
  title.setTypeface(Typeface.DEFAULT_BOLD);title.setGravity(17);l.addView(title,-1,h.dp(36));
  TextView note=new TextView(h);note.setTextColor(h.ink);note.setGravity(17);
  Sprite cat=new Sprite(h,false,h.p.getInt("skin",0));cat.play(2);
  Arcade board=new Arcade(h,cat,n,note);
  FrameLayout stage=new FrameLayout(h);
  int sw=h.getResources().getDisplayMetrics().widthPixels,sh=h.getResources().getDisplayMetrics().heightPixels;
  int width=Math.min(h.dp(364),Math.min(sw-h.dp(60),Math.max(h.dp(100),(sh-h.dp(232))*320/350)));
  stage.addView(board,-1,-1);
  int size=width*84/320;
  stage.addView(cat,size,size);
  l.addView(stage,width,width*350/320);
  l.addView(note,-1,h.dp(52));
  LinearLayout actions=h.layout(true);l.addView(actions,-1,-2);
  h.btn(actions,"再玩一次",h.melon,()->board.restart(n));
  h.btn(actions,"回小窝",h.mint,window::dismiss);
  window.setContentView(l);
  window.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
  window.getWindow().setLayout(width+h.dp(24),-2);
  window.setOnDismissListener(d->{opened=false;if(Pet.running!=null)Pet.running.kick();});
  opened=true;if(Pet.running!=null)Pet.running.kick();
  window.show();
 }
 Arcade(Home h,Sprite c,int n,TextView v){
  super(h);home=h;cat=c;line=v;ink.setTextAlign(Paint.Align.CENTER);
  setBackground(h.bg(0xffe4f5ef,18));restart(n);
 }
 void restart(int n){
  game=new Play(n,System.nanoTime());rewarded=false;flash=-1;last=SystemClock.uptimeMillis();
  line.setText(Play.rules[n]);invalidate();
 }
 void dot(Canvas c,float x,float y,float r,int color){ink.setColor(color);c.drawCircle(x,y,r,ink);}
 void box(Canvas c,float x,float y,float w,float h,int color){ink.setColor(color);c.drawRoundRect(x,y,x+w,y+h,10,10,ink);}
 void txt(Canvas c,String s,float x,float y,int size){ink.setTextSize(size);ink.setColor(home.ink);c.drawText(s,x,y,ink);}
 void bucket(Canvas c,float x,float y){
  box(c,x-42,y,84,26,0xffd78344);box(c,x-48,y-7,96,13,0xffffb869);
  for(int i=-1;i<=1;i++)dot(c,x+i*19,y+14,3,0xffffefbb);
 }
 void win(){
  if(rewarded)return;
  rewarded=true;
  Care life=home.current();
  if(!life.free)life.record(game.won?17:22,true);
  life.feel(game.won?5:4);
  int wins=home.p.getInt("wins",0);
  if(game.won)home.p.edit().putInt("wins",wins+1).putBoolean("reward",true).putBoolean("won"+game.game,true).apply();
  String prize=game.won?(wins==0?"  ·  获得花朵发夹":"  ·  已赢 "+(wins+1)+" 局"):"";
  line.setText(game.msg+prize);
  cat.play(game.pet);home.preview.play(game.pet);home.status.setText(game.msg);
  if(Pet.running!=null&&Pet.running.main!=null)Pet.running.main.act(game.pet,false);
 }
 protected void onDraw(Canvas c){
  if(getWidth()==0)return;
  long t=SystemClock.uptimeMillis();
  Play g=game;
  if(hasWindowFocus())g.advance(Math.min(.05f,(t-last)/1000f));
  last=t;
  float ratio=getWidth()/320f;
  c.save();c.scale(ratio,ratio);
  float x=g.x,y=g.y,tx=160,ty=242;
  int red=0xffff6c66;
  // Small drifting clouds and a dotted field leave the play area unobstructed.
  for(int i=0;i<3;i++){
   float cx=45+119*i+12*(float)Math.sin(.6*g.total+i),cy=83+32*(i%2);
   dot(c,cx,cy,19,0xafffffff);box(c,cx-32,cy-3,64,16,0xccffffff);
  }
  for(int j=0;j<5;j++)for(int i=0;i<7;i++)dot(c,16+i*48,140+j*41,1.4f,0x22006453);
  box(c,6,4,72,26,0xeaffffff);box(c,244,4,70,26,0xeaffffff);
  if(g.flash!=flash){
   flash=g.flash;cat.play(g.pet);line.setText(g.delay>0?g.msg:Play.rules[g.game]);
  }
  if(g.over){
   win();ty=150;
   txt(c,g.score+" / "+Play.goals[g.game],160,224,22);
   txt(c,g.won?"好搭档！":"再来一局？",160,258,17);
  }else{
   switch(g.game){
    case 0:tx=g.px;ty=300;bucket(c,tx,254);
     dot(c,x,y,16,red);dot(c,x-6,y-6,4,-1);dot(c,x+7,y-16,5,0xff2cb88d);break;
    case 1:ty=307;tx=x<160?268:52;
     box(c,x-1,y+23,2,45,0xff8aa99e);
     dot(c,x,y,31,g.round%2==0?0xffbb85ed:red);dot(c,x-10,y-10,7,-1);break;
    case 2:ty=285;tx=x;
     for(int j=-1;j<=1;j++){
      dot(c,x+j*14,y-8,13,0xffb26fe8);dot(c,x+j*9,y+10,10,0xfffa849e);
      dot(c,x+j*16,y-10,5,-1);
     }
     box(c,x-3,y-14,6,30,home.ink);
     box(c,64,330,192,8,-1);box(c,64,330,192*g.progress,8,red);
     if(g.down)dot(c,g.px,g.py,24,0x55ff7266);
     break;
    case 3:ty=143;
     for(int i=0;i<3;i++){
      box(c,5+107*i,225,96,96,0xffffca87);
      txt(c,Play.hand[i],53+107*i,279,20);
     }
     txt(c,g.gesture<0?"准备好了吗？":"上次我出"+Play.hand[g.gesture],160,74,17);break;
    case 4:tx=x;ty=y;
     dot(c,x,y,48,0x55ffc15a);
     if(g.down){ink.setColor(home.ink);ink.setStrokeWidth(3);c.drawLine(160,330,g.px,g.py,ink);dot(c,g.px,g.py,12,0xffff7294);dot(c,g.px+5,g.py-8,9,0xffffa5bf);}
     txt(c,"按住拖向橘子",160,318,17);break;
    case 5:tx=g.basket();ty=70;bucket(c,tx,127);
     dot(c,x,y,20,red);dot(c,x-6,y-6,5,-1);
     if(g.aiming){ink.setColor(home.ink);ink.setStrokeWidth(2);c.drawLine(x,y,g.px,g.py,ink);}
     break;
    case 6:tx=53+107*g.slot;ty=95;
     for(int i=0;i<3;i++){
      box(c,7+i*107,139,92,118,0xffedab68);box(c,40+i*107,139,25,41,0xffffe8a1);
      txt(c,""+(i+1),53+107*i,222,22);
     }
     txt(c,g.age<=1.3f?"先记住我在哪儿":"快找我呀",160,308,17);break;
   }
   txt(c,g.score+" / "+Play.goals[g.game],42,23,15);
   txt(c,((int)Math.ceil(g.remaining))+" s",273,23,15);
   if(g.delay>0)txt(c,g.msg,160,46,15);
  }
  cat.setTranslationX((Math.max(42,Math.min(278,tx))-42)*ratio);cat.setTranslationY((ty-42)*ratio);
  cat.setVisibility(g.game==6&&!g.over&&g.age>1.3f&&g.delay<=0?INVISIBLE:VISIBLE);
  c.restore();
  if(!g.over&&hasWindowFocus())postInvalidateDelayed(25);
 }
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);last=SystemClock.uptimeMillis();invalidate();}
 public boolean onTouchEvent(MotionEvent e){
  if(getWidth()==0)return false;
  float x=e.getX()*320/getWidth(),y=e.getY()*320/getWidth();
  switch(e.getActionMasked()){
   case 0:game.press(x,y);break;
   case 2:game.move(x,y);break;
   case 1:game.release(x,y);break;
   case 3:game.down=game.aiming=false;
  }
  invalidate();return true;
 }
}
