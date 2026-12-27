package studio.mikan.pocketcat;
/** All distances are in the 240-unit sprite space. The safe-area window stays put. */
final class Edge {
 static final int NONE=0,LEFT=1,TOP=2,RIGHT=3,BOTTOM=4;
 int side;
 float x,y,tilt,zoom=1;
 boolean turning,plush;
 boolean lateral(){return side==LEFT||side==RIGHT;}
 boolean profile(int a){
  return lateral()&&(a<=5||a==8||a>=18&&a<=21||a>=23&&a<=25||a==28||a==30||
    a==33||a==41||a==43||a==47||a==52||a==54);
 }
 // Distance comes from the integer window position, not the sprite frame clock.
 // In the support half of a stride the paw moves exactly opposite the window.
 static final float STRIDE=46;
 float phase;
 void climb(int pixels,int width){
  phase=(phase+pixels*240f/(width*STRIDE))%1;
  if(phase<0)phase++;
 }
 float cycle(int paw){return (phase+.5f*paw)%1;}
 float lift(int paw){
  float p=cycle(paw);
  return p<=.5f?0:(float)Math.pow(Math.sin(2*Math.PI*p),2);
 }
 float pawY(int paw){
  float p=cycle(paw);
  return (paw==0?138:204)+STRIDE*(.25f-p+(p<=.5f?0:(2*p-1)-(float)(Math.sin(4*Math.PI*p)/(2*Math.PI))));
 }
 void step(int action,float phase,long elapsed){
  float wave=(float)Math.sin(phase*2*Math.PI);
  boolean reveal=action==41;
  float sign=side==RIGHT?1:-1;
  float dx=0,dy=0,angle=0,size=1;
  if(plush&&(action==37||action==8)){}else if(lateral()){
   // Leave room for both eyes even at the most withdrawn part of the peek.
   if(profile(action)){
    dx=sign*(plush?65:56);angle=-sign*30;size=1.065f;dy=15;
    if(action==3||action==4||action==5||action==33){
     float pull=(float)Math.sin(4*Math.PI*phase);
     dx+=sign*3*pull;dy+=3*pull;angle+=sign*wave*4;
    }else if(action==41){angle-=sign*2*wave;dy+=2*wave;}
    if(action==52)dy+=13*(float)Math.sin(phase*2*Math.PI)*(1-phase)*(1-phase);
    else if(action==23)dy+=4;
   }
   else if(action==10||action==45){dy=-12;dx=sign*54;angle=-sign*30;}
   else {dx=sign*(action==59?97:59);dy=0;size=.98f;angle=-sign*30;}
  }else if(side==TOP){
   angle=180;
   dy=reveal?-58-wave*16:-53-4*wave;
  }else if(side==BOTTOM){
   dy=(reveal?82+wave*33:action==59?120:action==10||action==45?91:72+wave*5)+2;
  }
  if(plush&&side==BOTTOM)dy=0;
  float k=(float)(1-Math.exp(-Math.min(elapsed,100)/68.0));
  float turn=(angle-tilt+540)%360-180;
  tilt+=turn*k;
  if(tilt>180)tilt-=360;
  if(tilt< -180)tilt+=360;
  if(Math.abs(turn)<.1f)tilt=angle;
  x+=(dx-x)*k;y+=(dy-y)*k;zoom+=(size-zoom)*k;
  if(Math.abs(x)<.05f)x=0;
  if(Math.abs(y)<.05f)y=0;
  turning=Math.abs(turn)>6||Math.abs(x-dx)>6||Math.abs(y-dy)>6;
 }
}
