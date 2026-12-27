package studio.mikan.pocketcat;

/** All coordinates are the window's top left in the usable display, in px.
 * Rail distance starts at top left and increases clockwise. */
final class Motion {
 float w,h,d,x,y,s,vx,vy,age,impact;
 boolean rail,ball,side;
 int hits;
 static float clamp(float x,float end){return Math.max(0,Math.min(end,x));}
 void bounds(float width,float height,float density){
  if(w>0&&h>0){x*=width/w;y*=height/h;}
  d=density;w=Math.max(1,width);h=Math.max(1,height);
  if(rail)snap(x,y,true);else move(x,y);
 }
 void move(float left,float top){x=clamp(left,w);y=clamp(top,h);}
 void snap(float left,float top,boolean force){
  move(left,top);ball=false;
  float r=Math.min(Math.min(x,w-x),Math.min(y,h-y));
  rail=force||r<=d*22;
  if(!rail)return;
  if(y==r)s=x;
  else if(w-x==r)s=w+y;
  else if(h-y==r)s=2*w+h-x;
  else s=2*(w+h)-y;
  travel(0);
 }
 void travel(float delta){
  float length=2*(w+h);
  s=(s+delta)%length;if(s<0)s+=length;
  if(s<w)move(s,0);
  else if(s<w+h)move(w,s-w);
  else if(s<2*w+h)move(2*w+h-s,h);
  else move(0,length-s);
 }
 int edge(){
  if(!rail)return 0;
  if(s<w)return Edge.TOP;
  if(s<w+h)return Edge.RIGHT;
  if(s<2*w+h)return Edge.BOTTOM;
  return Edge.LEFT;
 }
 boolean launch(float ux,float uy,float distance){
  float speed=(float)Math.hypot(ux,uy);
  if(speed<650*d||distance<24*d)return false;
  float scale=Math.min(1,2400*d/speed);
  vx=ux*scale;vy=uy*scale;hits=0;age=impact=0;
  rail=false;ball=true;return true;
 }
 void hit(boolean wall,float speed){
  if(speed>125*d){impact=1;side=wall;hits++;}
 }
 void integrate(float seconds,float restitution){
  // Small substeps keep the result consistent on displays with different refresh rates.
  while(ball&&seconds>0){
   float dt=Math.min(1/180f,seconds);seconds-=dt;
   age+=dt;if(age>4)restitution=Math.min(.48f,restitution);impact=Math.max(0,impact-dt*6.8f);
   x+=vx*dt;vy+=d*1580*dt;y+=vy*dt;
   vx*=1-.35f*dt;
   if(x<0||x>w){
    x=clamp(x,w);hit(true,Math.abs(vx));vx=-vx*restitution;
   }
   if(y<0||y>h){
    y=clamp(y,h);hit(false,Math.abs(vy));vy=-vy*restitution;vx*=.91f;
    if(y==h&&Math.abs(vy)<115*d){vy=0;vx*=1-9*dt;}
   }
   if(age>6||(y==h&&vy==0&&Math.abs(vx)<45*d)){
    ball=false;impact=0;snap(x,h,true);y=h;
   }
  }
 }
}
