package studio.mikan.pocketcat;
/** Track screen coordinates. Local coordinates change as the overlay moves. */
final class Flick {
 float[] x=new float[32],y=new float[32];
 long[] times=new long[32];
 int head,n;
 float vx,vy;
 void reset(){head=n=0;vx=vy=0;}
 void add(long t,float a,float b){
  if(n>0&&t<=times[(head+31)%32])return;
  times[head]=t;x[head]=a;y[head]=b;
  int start=head;
  for(int i=1;i<=n&&i<32;i++){
   int old=(head+32-i)%32;
   if(t-times[old]>96)break;
   start=old;
  }
  float scale=t-times[start]<12?0:1000f/(t-times[start]);
  vx=(a-x[start])*scale;vy=(b-y[start])*scale;
  head=(head+1)%32;n=Math.min(32,n+1);
 }
}
