package studio.mikan.pocketcat;

import java.util.Random;

/** Game coordinates: 320 x 350, fixed dt physics. No dependency on Android timing or Views. */
final class Play {
 static final String[] names={"接水果","拍气球","追蝴蝶","猜拳","逗猫棒","抛球接球","躲猫猫"};
 static final String[] rules={"左右拖动篮子接苹果","趁气球飘走前拍破它","按住蝴蝶跟着飞，攒满爱心","点选你的手势，先赢两局","拖动羽毛到猫爪前，再甩到对侧","从球上向上滑，投进移动的篮子","留心谁在探头，躲好后点那个纸箱"};
 static final String[] hand={"石头","剪刀","布"};
 static final int[] goals={4,5,3,2,4,2,3};
 final int game;
 final Random r;
 float x,y,vx,vy,px=160,py=260,age,total,progress,delay,aimX,aimY,remaining;
 int score,misses,round,slot,gesture=-1,flash,pet=2;
 boolean down,flying,won,over,aiming;
 String msg="";
 Play(int game,long seed){
  this.game=game;r=new Random(seed);
  remaining=game==3?45:game==5?32:24;
  spawn();
 }
 void spawn(){
  age=progress=0;down=aiming=flying=false;
  x=40+r.nextInt(241);if(game==0&&Math.abs(x-px)<60)x=px>160?48+r.nextInt(50):222+r.nextInt(50);y=game==1?291:57;slot=r.nextInt(3);
  if(game==4){x=round%2==0?76:244;y=160;}
  if(game==5){x=160;y=295;}
 }
 void point(boolean ok,String words){
  if(ok)score++;else misses++;
  round++;msg=words;delay=.55f;flash++;pet=ok?19:22;
  if(score>=goals[game]||misses>=(game==3?2:4))finish();
 }
 void finish(){
  over=true;won=score>=goals[game];pet=won?16:r.nextBoolean()?22:44;
  msg=won?"赢啦！一起庆祝吧":pet==44?"不算不算，再来一次":"差一点就好啦";
 }
 boolean hit(float a,float b,float radius){return Math.hypot(x-a,y-b)<=radius;}
 float basket(){return 160+76*(float)Math.sin(total*1.38);}
 void press(float a,float b){
  if(over||delay>0)return;
  if(game==4){aimX=a;aimY=b;}
  down=true;move(a,b);
  if(game==1&&hit(a,b,37))point(true,"啪！爆开啦");
  if(game==3&&b>=225&&b<=321){
   int me=Math.max(0,Math.min(2,(int)(a/107)));
   gesture=r.nextInt(3);
   String phrase="你出"+hand[me]+"，我出"+hand[gesture];
   if(gesture==me){delay=.8f;msg=phrase+"，平手";pet=24;flash++;}
   else point((me+1)%3==gesture,phrase);
  }
  if(game==5&&!flying&&hit(a,b,38)){aiming=true;aimX=a;aimY=b;}
  if(game==6&&age>1.3f&&b>135&&b<275){
   boolean right=(int)(a/107)==slot;point(right,right?"被你发现啦":"嘿嘿，猜错了");
  }
 }
 void move(float a,float b){
  if(over||!down||delay>0)return;
  px=Math.max(0,Math.min(320,a));py=Math.max(0,Math.min(350,b));
  if(game==4&&hit(px,py,42)&&Math.hypot(px-aimX,py-aimY)>42)point(true,"抓到羽毛了！");
 }
 void release(float a,float b){
  if(game==5&&aiming&&!over&&delay==0){
   if(aimY-b>=28){
    flying=true;vx=(a-aimX)*2.2f;vy=-Math.min(700,410+(aimY-b)*.92f);pet=24;flash++;
   }
   aiming=false;
  }
  down=false;
 }
 void advance(float dt){
  while(dt>0&&!over){
   float t=Math.min(dt,1f/120);dt-=t;
   if(delay>0){delay=Math.max(0,delay-t);if(delay==0){spawn();pet=2;flash++;}continue;}
   age+=t;total+=t;remaining=Math.max(0,remaining-t);
   if(remaining<=0){finish();break;}
   switch(game){
    case 0:
     y+=t*(133+score*15);
     if(y>=268){
      boolean ok=Math.abs(x-px)<51;point(ok,ok?"接住苹果啦":"掉了一颗");
     }break;
    case 1:
     y-=t*(108+score*14);x+=t*40*(float)Math.cos(age*4);
     if(y<40)point(false,"飘走啦");break;
    case 2:
     x=160+100*(float)Math.sin(2*age+round);y=135+79*(float)Math.cos(2.7*age);
     if(down&&hit(px,py,56))progress+=t;
     if(progress>=1)point(true,"交到蝴蝶朋友啦");
     else if(age>6)point(false,"它换地方了");break;
    case 5:
     if(flying){
      vy+=t*760;x+=vx*t;y+=vy*t;
      if(vy>0&&y>=125&&y<147&&Math.abs(x-basket())<49)point(true,"空心入篮！");
      else if(y>326||x<0||x>320)point(false,"调整一下方向");
     }break;
    case 6:if(age>4.4f)point(false,"溜走啦");break;
   }
  }
 }
}
