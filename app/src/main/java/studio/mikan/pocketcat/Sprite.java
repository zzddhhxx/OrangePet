package studio.mikan.pocketcat;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.os.*;

class Sprite extends View {
 SharedPreferences p;
 float gait,impact,flight=-1;
 final Edge edge=new Edge();
 boolean saving;

 Region lastMask;
 boolean trackMask;

 boolean side;
 long updated;
 Matrix transform=new Matrix();
 int poseRail(int n){
  if(n==8||n==37)return 0;
  if(edge.profile(n))return 1;
  return edge.side==Edge.BOTTOM&&(n<=5||n==41||n==52)?2:0;
 }
 void orient(int border,float squish,boolean wall){
  if(edge.side!=border||impact!=squish)invalidate();
  int prior=style==0?poseRail(want):edge.profile(want)?1:0;
  edge.side=border;impact=squish;side=wall;
  if(style!=2&&want>=0&&prior!=(style==0?poseRail(want):edge.profile(want)?1:0))play(want);
 }
 boolean flipped(){
  return edge.lateral()?edge.side==Edge.LEFT:facing>0;
 }
 int request,style,want=-1,a,frame,facing=-1;
 Bitmap sheet,prev,paw;
 final RectF[] grips={new RectF(),new RectF()};
 boolean gripping(){
  return paw!=null&&style!=0&&style!=2&&edge.profile(a);
 }
 final Rect pawFrame=new Rect();
 final Paint rim=new Paint(3);
 final LinearGradient lip=new LinearGradient(217,0,240,0,
   new int[]{0x00562e30,0x76552433,0xff302832,0xff9c8980,0xff403944,0xff292434},
   new float[]{0,.2f,.23f,.36f,.49f,1},Shader.TileMode.CLAMP);
 long lastStride=-1000;
 final int[] curl=new int[2];
 void paws(Canvas c){
  c.save();
  if(edge.side==Edge.LEFT)c.scale(-1,1,120,120);
  boolean moving=a==3||a==4||a==5||a==33;
  // The short bevel passes in front of the shoulder and behind both paws.
  rim.setColor(0xffffffff);rim.setShader(lip);
  if(moving)lastStride=now();
  float settle=Math.min(1,(now()-lastStride)/165f);
  float upper=edge.pawY(0)*(1-settle)+136*settle,lower=edge.pawY(1)*(1-settle)+201*settle;
  c.drawRoundRect(217,upper-13,248,lower+13,9,9,rim);
  if(style==1)brush.setColorFilter(blue);
  for(int i=1;i>=0;i--){
   float y=i==0?upper:lower;
   float lift=a==52?Math.max(0,1-frame/4f):edge.lift(i)*(1-settle);
   curl[i]=Math.round(12*lift);
   float h=28+lift*1.8f;
   float anchor=183-10*lift;
   grips[i].set(anchor,y-h,anchor+78,y+h);
   rim.setShader(null);
   rim.setColor(((int)(84*(1-lift))<<24)|0x4a2632);
   c.drawOval(anchor+22,y-14,253,y+21,rim);
   pawFrame.set(curl[i]*80,0,curl[i]*80+80,64);
   c.drawBitmap(paw,pawFrame,grips[i],brush);
  }
  brush.setColorFilter(null);c.restore();
 }
 Rect src=new Rect(),old=new Rect(),dest=new Rect(0,0,240,240);
 Paint brush=new Paint(3);
 boolean floating,paused,festival;
 long start,sayUntil;
 String line="";
 int[] pixels=new int[240*240];
 ColorMatrixColorFilter blue=new ColorMatrixColorFilter(new float[]{0,0,1,0,0,0,1,0,0,0,1,0,0,0,0,0,0,0,1,0});
 Sprite(Context c,boolean overlay,int skin){
  super(c);p=c.getSharedPreferences("cat",0);floating=overlay;style=skin;
  if(overlay)loadPaw();
  brush.setTextAlign(Paint.Align.CENTER);brush.setTypeface(Typeface.DEFAULT_BOLD);play(0);
 }
 void loadPaw(){
  try(java.io.InputStream in=getContext().getAssets().open("edges/paw.webp")){
   paw=BitmapFactory.decodeStream(in);
  }catch(java.io.IOException ignored){}
 }
 long now(){return SystemClock.uptimeMillis();}
 void play(int n){want=n;Store.load(this,n);}
 void ready(int n,Bitmap b){
  if(sheet!=null&&n!=a&&!src.isEmpty()){prev=sheet;old.set(src);}else prev=null;
  a=n;sheet=b;start=now();invalidate();
 }
 void say(String s){line=s;sayUntil=now()+2100;invalidate();}
 void rect(Canvas c,float x,float y,float w,float h,int color){
  brush.setColor(color);c.drawRoundRect(x,y,x+w,y+h,h/2,h/2,brush);
 }
 void text(Canvas c,String s,float x,float y,float size,int col){
  brush.setColor(col);brush.setTextSize(size);c.drawText(s,x,y,brush);
 }
 void mask(){
  if(Build.VERSION.SDK_INT<33||!floating||!trackMask&&getRootSurfaceControl()==null)return;
  sheet.getPixels(pixels,0,240,src.left,src.top,240,240);
  Region r=new Region();int w=getWidth(),off=getHeight()-w;
  boolean mirrored=flipped();
  for(int y=0;y<240;y+=3){
   int l=-1;
   for(int x=0;x<=240;x+=3){
    int i=mirrored?239-x:x;
    if(x<240&&(pixels[y*240+i]>>>24)>70){if(l<0)l=x;}
    else if(l>=0){r.op(l*w/240,off+y*w/240,x*w/240,off+(y+3)*w/240,Region.Op.UNION);l=-1;}
   }
  }
  if(!transform.isIdentity()){
   Path path=r.getBoundaryPath();
   Matrix pixels=new Matrix(transform);
   pixels.preScale(240f/w,240f/w);pixels.postScale(w/240f,w/240f);
   path.transform(pixels);r.setPath(path,new Region(0,0,w,w));
  }
  if(style!=0&&edge.side==Edge.BOTTOM&&edge.y>88&&a==41){
   for(int k=-1;k<=1;k+=2)r.op((120+k*68-13)*w/240,216*w/240,(120+k*68+13)*w/240,w,Region.Op.UNION);
  }
  if(gripping()){
   for(int finger=0;finger<2;finger++){
    RectF box=grips[finger];
    int u=Math.round((box.left+24-curl[finger])*w/240f);
    int top=Math.round((box.centerY()-19)*w/240f),bottom=Math.round((box.centerY()+19)*w/240f);
    if(edge.side==Edge.LEFT)r.op(0,top,w-u,bottom,Region.Op.UNION);
    else r.op(u,top,w,bottom,Region.Op.UNION);
   }
  }
  if(trackMask)lastMask=new Region(r);
  try{if(getRootSurfaceControl()!=null)getRootSurfaceControl().setTouchableRegion(r);}catch(UnsupportedOperationException ignored){}
 }
 int intensity(int n){return p.getBoolean("fx",true)?p.getInt("fx"+n,80):0;}
 void fx(Canvas c,int n,float t){
  if(saving)return;
  int strength=intensity(n);if(strength==0)return;
  int alpha=(int)(2.55*strength);
  if(n==4){
   brush.setAlpha(alpha/2);c.save();c.translate(22,0);c.drawBitmap(sheet,src,dest,brush);c.restore();brush.setAlpha(255);return;
  }
  if(n==6){
   brush.setColor(0xffad6aff);brush.setAlpha(alpha);brush.setStyle(Paint.Style.STROKE);brush.setStrokeWidth(5);
   c.drawArc(17,168,224,230,t*360,275,false,brush);
   if(a==36||a==57){
    c.save();c.translate(120,192);c.scale(1,.32f);c.rotate(t*360);c.drawCircle(0,0,87,brush);
    for(int k=0;k<6;k++){c.drawLine(0,-82,71,41,brush);c.rotate(60);}
    c.restore();
   }brush.setStyle(Paint.Style.FILL);return;
  }
  int count=Math.round(p.getInt("particles",85)*.09f);
  for(int i=0;i<count;i++){
   double q=i*2*Math.PI/count+t*3;
   float x=120+106*(float)Math.cos(q),y=120+106*(float)Math.sin(q);
   int col=(alpha<<24)|(Color.HSVToColor(new float[]{i*44,.7f,1})&0xffffff);
   if(n==1){float r=45+65*t;x=120+r*(float)Math.cos(q);y=120+r*(float)Math.sin(q);}
   if(n==0)text(c,"♥",x,y,26,(alpha<<24)|0xff4365);
   if(n==1||n==7)text(c,n==1?"✦":"✧",x,y,26,col);
   if(n==2){brush.setColor((alpha<<24)|0x88eaff);brush.setStyle(Paint.Style.STROKE);brush.setStrokeWidth(3);c.drawCircle(18+i*29,210-(t*150+33*i)%190,10,brush);brush.setStyle(Paint.Style.FILL);}
   if(n==3)rect(c,x,y,10,10,col);
   if(n==5&&t>.64)rect(c,100+(i-4)*55*(t-.56f),218-i%3*7,21,11,((int)(alpha*(1-t))<<24)|0xffda9f);
  }
 }
 protected void onDraw(Canvas c){
  if(paused||sheet==null||getWidth()==0)return;
  long ms=now()-start;int duration=Life.duration(a);
  float t=(ms%duration)/(float)duration;
  boolean stride=a==3||a==4||a==5||a==33;
  if(stride&&floating&&gait>=0)t=gait%1;
  if(stride&&gripping())t=edge.phase;
  if(a==6&&flight>=0)t=flight;
  frame=Math.min(19,(int)(t*20));
  int x=240*(frame%5),y=240*(frame/5);
  src.set(x,y,x+240,y+240);
  c.save();c.translate(0,getHeight()-getWidth());c.scale(getWidth()/240f,getWidth()/240f);
  c.save();
  edge.plush=style==0;edge.step(a,t,now()-updated);updated=now();
  transform.setRotate(edge.tilt,120,120);
  float squash=a==40?impact*.24f:a==52&&!gripping()?.19f*(float)Math.sin(4*Math.PI*t)*(1-t)*(1-t):0;
  float sx=a==40&&side?1-squash:1+squash*.42f;
  float sy=a==40&&side?1+squash*.42f:1-squash;
  if(a==68){sx=sy=.12f+.88f*Math.abs((float)Math.cos(Math.PI*t));}
  transform.postScale(sx*edge.zoom,sy*edge.zoom,120, a==52?215:120);
  transform.postTranslate(edge.x,edge.y);
  c.concat(transform);
  int scene=stride||a==40||edge.side!=0?0:p.getInt("scene",0);
  if(scene==1){rect(c,14,80,212,143,0xffffc692);rect(c,25,85,190,129,0xff955862);}
  if(scene==2)rect(c,10,195,220,34,0xff97d9bf);
  if(scene==3)rect(c,5,195,60,28,0xffff7867);
  if(scene==4)text(c,"⚽",37,220,45,0xffff8a36);
  c.save();if(flipped())c.scale(-1,1,120,120);
  brush.setAlpha(255);if(style==1)brush.setColorFilter(blue);
  if(a==5&&!gripping())fx(c,4,t);
  if(prev!=null&&a!=37&&ms<115&&!edge.lateral()&&flight<0&&a!=52){
   brush.setAlpha((int)(255-255*ms/115));c.drawBitmap(prev,old,dest,brush);brush.setAlpha((int)(255*ms/115));
  }else prev=null;
  c.drawBitmap(sheet,src,dest,brush);brush.setAlpha(255);brush.setColorFilter(null);c.restore();
  if((a==6&&flight<0)||a==37||a==9||a==52&&!gripping())fx(c,5,a==52?Math.min(.99f,.65f+t*.9f):t);
  if(a==6||a==52&&!gripping())fx(c,6,t);
  if(a==47||a==54)fx(c,0,t);
  if(a==57||a==68){fx(c,7,t);fx(c,6,t);}
  if(a==63||a==70)fx(c,1,t);
  if(a==16||a==34)fx(c,3,t);
  if(a==12||a==14)fx(c,2,t);
  if(a==19||a==21||a==30)fx(c,0,t);
  if(a==26||a==31||a==35)fx(c,1,t);
  if(a==9||a==37)fx(c,6,t);
  if(a==36){fx(c,7,t);fx(c,6,t);}
  if(a==40&&impact>.1f)fx(c,1,t);
  if(a!=9&&a!=37&&a!=40&&a!=46&&a<55){
  if(p.getBoolean("scarf",false)&&a!=45&&a!=10){
   rect(c,77,148,83,18,0xffeb4f62);rect(c,136,154,21,37,0xffdb364e);
   rect(c,140,175,14,4,0xffffc950);
  }
  if(p.getBoolean("bag",false)&&a!=53&&a!=45&&a!=10){
   rect(c,155,144,38,45,0xff70423b);rect(c,158,147,32,39,0xffbc6240);rect(c,160,162,28,17,0xffffc54d);
  }
  if(p.getBoolean("specs",false)&&(a<=2||a==8||a==19||a==21||a==26||a==30||a==42||a==47)){
   brush.setColor(0xff573040);brush.setStyle(Paint.Style.STROKE);brush.setStrokeWidth(4);
   float mid=100+2*(float)Math.sin(6.283*t);c.drawCircle(87,mid,22,brush);c.drawCircle(153,mid,22,brush);c.drawLine(109,mid,131,mid,brush);
   brush.setStyle(Paint.Style.FILL);
  }
  if(p.getBoolean("reward",false)&&p.getInt("wins",0)>0)text(c,"✿",173,70,42,0xffef4371);
  int accessory=p.getInt("hat",0);
  if(festival||accessory>0)text(c,festival?"🎉":accessory==1?"🎀":"👑",122,47,48,0xffffa444);
  if(p.getBoolean("coat",false)&&a!=9&&a!=37&&a!=10){
   rect(c,81,162,72,37,0xff438da5);rect(c,105,166,24,25,0xffffc75d);
  }
  if(p.getBoolean("cape",false)){rect(c,74,181,92,30,0xff955dd8);text(c,"★",120,206,29,0xffffea9b);}
  if(p.getBoolean("toy",false)&&a==31)text(c,"★",60+60*(1-(float)Math.cos(t*Math.PI*2)),155-106*Math.abs((float)Math.sin(t*Math.PI*2)),30,0xffffed55);
  }
  c.restore();
  if(gripping())paws(c);
  if(style!=0&&edge.side==Edge.BOTTOM&&edge.y>88&&a==41){
   for(int k=-1;k<=1;k+=2){
    float x1=120+k*68;float y1=227+Math.max(0,109-edge.y)*.62f;
    rect(c,x1-15,y1-13,30,27,0xff512d35);rect(c,x1-11,y1-9,22,19,0xfffff2d5);
    rect(c,x1-5,y1,10,5,0xffff9386);
   }
  }
  if(now()<sayUntil&&p.getBoolean("talk",true)){
   float top=gripping()?0:edge.side==Edge.TOP||edge.lateral()?185:0;
   rect(c,1,top,238,54,0xfafff9ed);
   brush.setTextSize(29);float size=29*Math.min(1,218/Math.max(1,brush.measureText(line)));
   text(c,line,120,top+36,size,0xff573539);
  }
  c.restore();mask();
  int perf=p.getInt("perf",1);
  if(saving)postInvalidateDelayed(240);
  else if(edge.turning)postInvalidateOnAnimation();
  else postInvalidateDelayed(Math.max(perf==0?100:perf==1?42:30,duration/20));
 }
}
