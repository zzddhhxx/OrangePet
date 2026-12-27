package studio.mikan.pocketcat;
import java.util.Random;
public class PhysicsTest {
 static void check(Motion m){
  assert m.x>=0&&m.y>=0&&m.x<=m.w&&m.y<=m.h;
  assert !m.rail||m.x==0||m.y==0||m.x==m.w||m.y==m.h;
 }
 public static void main(String[] args){
  Edge e=new Edge();int planted=0;
  for(int width:new int[]{132,240,361,425})for(int direction:new int[]{1,-1}){
   e.phase=0;
   for(int i=0;i<1600;i++){
    float a=e.pawY(0),b=e.pawY(1),p=e.phase;
    e.climb(direction,width);
    assert e.lift(0)<.001f||e.lift(1)<.001f;
    assert e.pawY(1)-e.pawY(0)>38;
    assert e.pawY(0)>123&&e.pawY(1)<220;
    if((int)(p*2)==(int)(e.phase*2)){
     float diff=p<.5f?e.pawY(0)-a:e.pawY(1)-b;
     assert Math.abs(direction+diff*width/240f)<.001;
     planted++;
    }
   }
  }
  System.out.println("PASS "+planted+" planted paw checks, 4 sizes, both directions");
  Motion m=new Motion();m.bounds(300,600,1);
  m.snap(84,10,false);assert m.rail&&m.y==0&&m.edge()==Edge.TOP;
  m.travel(225);assert m.x==300&&m.y==9&&m.edge()==Edge.RIGHT;
  m.travel(600);assert m.x==291&&m.y==600&&m.edge()==Edge.BOTTOM;
  m.travel(300);assert m.x==0&&m.y==591&&m.edge()==Edge.LEFT;
  m.travel(675);assert m.x==84&&m.y==0;
  m.travel(-1800);assert m.x==84&&m.y==0;
  m.bounds(600,300,2);assert m.y==0&&m.x==168;
  m.snap(300,160,false);assert !m.rail;
  m.snap(300,160,true);assert m.rail&&m.y==300;
  assert !m.launch(2200,0,30);
  assert !m.launch(300,-60,400);
  Flick flick=new Flick();
  for(int i=0;i<50;i++)flick.add(i*5,3*i,4*i);
  assert Math.abs(flick.vx-600)<.01&&Math.abs(flick.vy-800)<.01;
  flick.add(450,147,196);assert flick.vx==0&&flick.vy==0;
  Random r=new Random(31);
  for(int n=0;n<4000;n++){
   m.bounds(100+r.nextInt(1400),100+r.nextInt(2400),1+3*r.nextFloat());
   m.rail=false;m.move(r.nextFloat()*m.w,r.nextFloat()*m.h);
   if(n%2==0)m.snap(m.x,m.y,true);
   float u=n%5==0?0:n%5==1?1:r.nextFloat(),v=n%5==2?0:n%5==3?1:r.nextFloat();
   Leap jump=new Leap(m,u,v);
   for(int i=0;i<=60;i++){jump.sample(m,i/60f);check(m);}
   assert Math.abs(m.x-u*m.w)<.01&&Math.abs(m.y-v*m.h)<.01;
   assert m.rail==(u==0||u==1||v==0||v==1);
  }
  System.out.println("PASS 4000 leaps x 61 samples");
  int sum=0;
  for(int i=0;i<5000;i++){
   float d=1+r.nextFloat()*3;
   m.bounds((200+r.nextInt(720))*d,(200+r.nextInt(720))*d,d);
   m.snap(m.w*r.nextFloat(),m.h*r.nextFloat(),true);
   for(int k=0;k<50;k++){m.travel((r.nextFloat()-.5f)*500);check(m);}
   double angle=r.nextDouble()*Math.PI*2;
   float speed=(700+r.nextInt(4000))*d;
   assert m.launch(speed*(float)Math.cos(angle),speed*(float)Math.sin(angle),300*d);
   int k=0;
   float bounce=.54f+r.nextFloat()*.36f;
   while(m.ball){
    m.integrate((10+r.nextInt(35))/1000f,bounce);check(m);assert ++k<680;
   }
   assert m.rail&&m.y==m.h:m.x+" "+m.y+" "+m.w+" "+m.h+" "+m.s;
   sum+=m.hits;
  }
  System.out.println("PASS 250000 edge steps, 5000 throws, "+sum+" impacts");
 }
}
