package studio.mikan.pocketcat;
final class Leap {
 float x,y,u,v,arc,bend;
 long duration;
 Leap(Motion m,float tx,float ty){
  x=m.x/m.w;y=m.y/m.h;u=Motion.clamp(tx,1);v=Motion.clamp(ty,1);
  float len=(float)Math.hypot((x-u)*m.w,(y-v)*m.h)/m.d;
  duration=(long)Math.min(1100,490+.64f*len);
  // Quadratic Bezier with a bounded control point, including tall displays.
  arc=Math.min((y+v)/2,Math.min(.55f,(115+len*.48f)*m.d/m.h));
  if(y+v<.18f)arc=-.31f;
  bend=Math.abs(x-u)<.22f?((x+u)<1?.32f:-.32f):0;
 }
 void sample(Motion m,float t){
  float q=2*t*(1-t);
  m.rail=false;
  m.move(m.w*(x+(u-x)*t+bend*q),m.h*(y+(v-y)*t-arc*q));
  if(t>=1){
   m.move(u*m.w,v*m.h);
   if(u==0||u==1||v==0||v==1)m.snap(m.x,m.y,true);
  }
 }
}
