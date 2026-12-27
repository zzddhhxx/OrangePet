package studio.mikan.pocketcat;
import android.graphics.*;
import android.content.Context;
import java.io.*;

// Built lazily on Store.io. The mask, preview and overlay use the same frames.
final class Plush {
 static Bitmap[] sheets=new Bitmap[2];
 static int[] poses={0,0,0,14,28,28,8,7,4,31,6,6,20,16,17,18,3,19,25,3,1,5,4,6,8,26,2,8,1,3,1,23,30,28,2,3,27,0,4,30,31,0,2,3,26,21,22,3,7,7,16,1,7,11,1,24,5,27,8,0,7,16,6,8,2,16,30,24,7,30,3};
 static String[] charm={"","","☁","✧","🦋","","💫","🍣","❄","🚀","🏴‍☠️","🍳","🍃","♫","💨","🐝","🎉"};
 static final int[] flip={0,7,7,8,9,10,11,11,12,13,8,8,7,5,4,0,0,0,0,0};
 static final int[] height={195,161,134,181,163,138,159,169,150,157,173,182,136,149,167,197,191,193,195,195};
 static final int[] foot={231,231,230,205,176,151,163,174,171,184,202,221,232,231,231,231,231,231,231,231};
 static Bitmap make(Context ctx,int a,int rail)throws IOException{
  Bitmap out=Bitmap.createBitmap(1200,960,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(out);Paint p=new Paint(3);p.setTextAlign(Paint.Align.CENTER);
  for(int j=0;j<20;j++){
   c.save();c.translate(j%5*240,j/5*240);c.clipRect(0,0,240,240);
   double t=j*Math.PI/10;float s=(float)Math.sin(t),pulse=(float)Math.sin(t*2);
   float h=196+3*s,y=232,x=120,angle=0,wide=1;
   int id=poses[a];boolean blink=j==14;
   if(rail==1){
    id=blink?1:0;h=228+s*4;y=236;angle=-9+s*3;
    if(a==41)x+=10*s;
    if(a==25)id=26;
   }else if(rail==2||a==8){
    id=blink?5:4;h=173+4*s;angle=0;y=230;wide=173/h;
   }else switch(a){
    case 0:case 1:case 2:case 41: id=(blink||a==1&&j<4)?1:0;angle=a==2?12*s:a==41?8*s:s;break;
    case 3:case 4:case 5:case 33:
     id=(a==3?14:28)+(j%10>=5?1:0);h=161+4*pulse;y-=Math.abs(s)*(a==3?5:17);angle=3*pulse;break;
    case 6:id=j<3?7:j<14?8:j<18?13:7;h=172+12*s;angle=-12*s;y-=30*(1-(float)Math.cos(t));break;
    case 7:case 11:case 18:case 23:id=j<4?6:j<13?(a==7?7:25):j<16?5:0;h=id==6?149:184-8*s;break;
    case 9:case 40:id=31;h=161;angle=j*18;y=200;break;
    case 10:case 45:h=156+4*s;break;
    case 12:case 13:case 14:case 15:case 17:case 46:case 50:angle=4*s;h=194+5*pulse;break;
    case 16:case 19:case 28:case 35:case 70:id=j%10<5?2:3;angle=10*s;y-=22*Math.abs(s);break;
    case 20:case 21:case 30:case 54:id=j<4||j>17?0:1;angle=6*s;h-=11*Math.abs(s);break;
    case 25:case 44:angle=6*pulse;y-=12*Math.abs(pulse);break;
    case 27:case 32:case 39:angle=9*pulse;y-=15+12*s;break;
    case 34:case 42:id=j<3||j>17?0:2;angle=7*pulse;break;
    case 37:id=flip[j];h=height[j];y=foot[j];angle=id==11?180:0;wide=j==2||j==12?1.15f:1;break;
    case 38:id=j%10<5?4:7;h=170+6*pulse;angle=5*s;break;
    case 52:id=j<5?7:j<10?5:0;h=j<5?147+6*j:191-13*pulse;break;
    case 60:id=j<6?28:j<13?31:7;angle=j<6?0:j<13?360*(j-6)/7:0;h=153;y=201;break;
    default:angle=6*s;h+=4*pulse;
   }
   int n=id/16;
   if(sheets[n]==null)try(InputStream in=ctx.getAssets().open("plush/"+(n==0?"moves":"play")+".webp")){
    sheets[n]=BitmapFactory.decodeStream(in);
   }
   int col=id%4,row=id%16/4;
   int[] top=n==0?new int[]{1,326,613,940,1246}:new int[]{1,319,630,943,1234};
   int[] bottom=n==0?new int[]{312,596,920,1244}:new int[]{311,623,935,1230};
   Rect src=new Rect(col*313+2,top[row],col*313+312,bottom[row]);
   float w=Math.min(231,h*src.width()/src.height()*wide);
   c.save();c.rotate(angle,x,y-h*.5f);
   c.drawBitmap(sheets[n],src,new RectF(x-w/2,y-h,x+w/2,y),p);c.restore();
   if(a>=56){p.setColor(0xffffba31);p.setTextSize(40);c.drawText(charm[a-54],38+14*s,62+15*pulse,p);}
   c.restore();
  }
  return out;
 }
}
