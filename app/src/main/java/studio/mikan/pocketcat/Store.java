package studio.mikan.pocketcat;
import android.content.*;
import android.graphics.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.util.concurrent.*;
class Store{
 static ExecutorService io=Executors.newSingleThreadExecutor();
 static android.util.LruCache<String,Bitmap> cache=new android.util.LruCache<>(5);
 static void load(Sprite v,int a){
  Context c=v.getContext().getApplicationContext();
  String id=Life.ids[a]+".webp";
  boolean use=v.style==2,plush=v.style==0;
  int rail=plush?v.poseRail(a):0;
  boolean perched=!use&&v.edge.profile(a);
  String variant=a==8?"idle":a==2?"peek":a==4||a==5||a==33?"walk":Life.ids[a];
  switch(a){
   case 21:case 47:variant="shy";break;
   case 28:variant="happy";break;
   case 52:variant="idle";break;
  }
  String path=perched?"edges/"+variant+".webp":"frames/"+id;
  String k=plush?"plush/"+rail+"/"+a:(use?"custom/":"")+path;
  int request=++v.request;
  Bitmap b=cache.get(k);
  if(b!=null){v.ready(a,b);return;}
  io.execute(()->{
   Bitmap found=cache.get(k);
   if(found==null){
    if(plush){
     try{found=Plush.make(c,a,rail);cache.put(k,found);}catch(IOException ignored){}
    }else{
    File f=new File(c.getFilesDir(),"pack/"+id);
    try(InputStream in=use&&f.isFile()?new FileInputStream(f):c.getAssets().open(path)){
     found=BitmapFactory.decodeStream(in);
     if(found!=null&&found.getWidth()==680&&found.getHeight()==544){Bitmap small=found;found=Bitmap.createScaledBitmap(small,1200,960,true);small.recycle();}
     if(found!=null)cache.put(k,found);
    }catch(IOException ignored){}
   }
   }
   Bitmap result=found;
   v.post(()->{if(result!=null&&request==v.request&&v.want==a&&use==(v.style==2))v.ready(a,result);});
  });
 }
 static void install(Context c,android.net.Uri uri)throws IOException{
  File dir=new File(c.getFilesDir(),"next"),dst=new File(c.getFilesDir(),"pack");
  dir.mkdirs();clear(dir);
  Set<String> allow=new HashSet<>();
  for(String id:Life.ids)allow.add(id+".webp");
  int total=0;
  try(ZipInputStream in=new ZipInputStream(c.getContentResolver().openInputStream(uri))){
   ZipEntry item;
   byte[] data=new byte[16384];
   while((item=in.getNextEntry())!=null){
    String name=item.getName();
    if(!allow.remove(name))throw new IOException("文件名无效");
    File f=new File(dir,name);
    try(OutputStream out=new FileOutputStream(f)){
     int n,len=0;
     while((n=in.read(data))!=-1){
      len+=n;total+=n;
      if(len>4000000||total>64000000)throw new IOException("素材过大");
      out.write(data,0,n);
     }
    }
    BitmapFactory.Options opt=new BitmapFactory.Options();opt.inJustDecodeBounds=true;
    BitmapFactory.decodeFile(f.getPath(),opt);
    if(opt.outWidth!=1200||opt.outHeight!=960||!"image/webp".equals(opt.outMimeType))throw new IOException("需要 1200 × 960 WebP");
    Bitmap b=BitmapFactory.decodeFile(f.getPath());
    if(b==null||!b.hasAlpha())throw new IOException("缺少透明通道");
    b.recycle();
   }
  }
  if(!new File(dir,"idle.webp").exists())throw new IOException("缺少 idle.webp");
  File old=new File(c.getFilesDir(),"old");clear(old);old.delete();
  if(dst.exists()&&!dst.renameTo(old))throw new IOException();
  if(!dir.renameTo(dst)){old.renameTo(dst);throw new IOException();}
  clear(old);cache.evictAll();
 }
 static void clear(File d){File[] files=d.listFiles();if(files!=null)for(File f:files)f.delete();}
}
