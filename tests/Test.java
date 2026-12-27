package studio.mikan.pocketcat;
public class Test {
 public static void main(String[] args){
  Life a=new Life();
  assert Life.ids.length==71&&Life.names.length==71&&Life.lines.length==71;
  a.r.setSeed(1);a.day("1");
  for(int i=0;i<5;i++)a.apply(30,true);
  assert a.xp==8&&a.count==5&&a.v[3]==5;
  int[] saved=a.v.clone();a.day("2027-12-31");
  assert a.count==0&&java.util.Arrays.equals(saved,a.v);
  a.free=true;
  for(int i=0;i<71;i++)a.apply(i,true);
  assert a.xp==8&&a.count==0&&java.util.Arrays.equals(saved,a.v);
  a.free=false;
  assert !a.close()&&!a.best();
  a.seconds=900;assert a.close()&&!a.best();
  a.seconds=3600;assert a.best();
  boolean[] came=new boolean[16];int last=-1;
  for(int i=0;i<10000;i++){
   a.mood=i%6;
   int n=a.choose(i%24,0,80,i%4,false,true,50,false);
   assert n>=0&&n<55&&(n<3||n>5);
   int q=a.choose(12,0,70,1,true,true,8,false);
   assert q==23||q==10||q==45;
   assert a.choose(12,1,70,0,true,true,90,false)==15;
   assert a.choose(12,2,70,0,true,true,90,false)==45;
   q=a.choose(23,0,70,1,true,true,50,false);assert q==45;
   a.apply(a.response(i%55,i%4),i%2==1);
   int k=a.surprise(i%3,i%10==0,last);assert k!=last;
   came[k-55]=true;last=k;a.remember(n);
   for(int value:a.v)assert value>=0&&value<=100;
  }
  for(boolean b:came)assert b;
  for(int j=0;j<71;j++)assert Life.lines[j].contains("|");
  System.out.println("PASS 10000 life steps + all secret events");
  for(int i=0;i<7;i++)for(int seed=0;seed<30;seed++){
   Play g=new Play(i,seed);
   g.advance(60);assert g.over&&!g.won:i+" "+g.score;
   g=new Play(i,seed);
   for(int step=0;step<1200&&!g.over;step++){
    if(g.delay==0)switch(i){
     case 0:g.press(g.x,290);break;
     case 1:g.press(g.x,g.y);break;
     case 2:g.press(g.x,g.y);break;
     case 3:
      int value=new java.util.Random(seed).nextInt(3);
      // Fix the next opponent gesture to exercise each legal outcome in isolation.
      g.r.setSeed(seed);g.press(((value+2)%3)*107+50,255);break;
     case 4:g.press(160,260);g.move(g.x,g.y);break;
     case 5:if(!g.flying){
      float flight=1.12f;
      float target=160+76*(float)Math.sin((g.total+flight)*1.38);
      g.press(160,295);g.release(160+(target-160)/(flight*2.2f),108);
     }break;
     case 6:if(g.age>1.5f)g.press(g.slot*107+51,202);break;
    }
    g.advance(.025f);
   }
   assert g.won&&g.over:"game="+i+" seed="+seed+" score="+g.score;
   int result=g.score;g.advance(1);g.press(100,80);assert result==g.score;
  }
  System.out.println("PASS 7 games x 30 successes + 30 losses");
 }
}
