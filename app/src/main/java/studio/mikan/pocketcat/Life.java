package studio.mikan.pocketcat;
import java.util.*;
public class Life {
 static final String[] ids="idle blink look walk run dash jump stretch sit roll sleep wake bath eat drink read dance game yawn happy shy cuddle sad sleepy shock angry proud lift tickle poke pat ball wand chase five charge magic flip knead butterfly spring peek wave blep stomp dream rain hug notice pickup bite belly land pack kiss cool cloud rune fairy ghost trip sushi snow rocket pirate chef leaf music ninja bee party".split(" ");
 static final String[] names="呼吸 眨眼 张望 散步 奔跑 冲刺 跳跃 伸懒腰 趴卧 打滚 睡眠 醒来 洗澡 吃饭 喝水 看书 跳舞 玩游戏 哈欠 开心 害羞 撒娇 委屈 困倦 惊讶 生气 得意 抱起 挠痒 戳脸 拍拍 接球 逗猫棒 追逐 击掌 充电 魔法 后空翻 踩奶 扑蝴蝶 弹力猫球 探头 招手 鬼脸 跺脚 抱枕 撑伞 拥抱 发现 捡起 啃苹果 拍肚皮 落地 出游 亲亲 惊喜1 惊喜2 惊喜3 惊喜4 惊喜5 惊喜6 惊喜7 惊喜8 惊喜9 惊喜10 惊喜11 惊喜12 惊喜13 惊喜14 惊喜15 惊喜16".split(" ");
 static final String[] lines={"晒一会儿太阳吧|陪你慢慢来|今天也有我","眨一下就好|猜我在想谁","哪里有鱼？|有新发现","去探险啦|散步去咯","追上我呀|出发！","嗖！|风吹耳朵啦","碰到星星了|再高一点","伸个懒腰|一起活动一下","趴好啦|等你呀","咕噜咕噜|转晕啦","呼噜噜|做个甜梦","睡饱啦|早呀","泡泡真多|香喷喷","好香呀|再来一口","咕嘟咕嘟|你也喝水呀","陪你读书|一起加油","踩踩节拍|跳给你看","再玩一局|赢啦","啊呜…|我有点困","好喜欢|嘿嘿","脸好烫|被发现啦","抱抱嘛|再陪我一会","轻一点嘛|求安慰","眼皮好重|休息一下","哇！|吓一跳","哼！|耳朵要炸毛了","我厉害吧|夸夸我","飞起来啦|抱稳我","好痒呀|哈哈哈","软乎乎|轻一点","好舒服|呼噜呼噜","接住啦|再抛一次","羽毛！|别跑","等我一下|抓住你了","击个掌|好搭档","补充能量|充电中","送你好运|星光落下啦","转一圈！|落地成功","揉揉小面团|这里好软","蝴蝶别跑|差一点点","弹弹弹|看我飞起来","被你发现了|就看一眼","这儿！|我在呢","略略略|吐个舌头","哼哼|爪爪抗议","小熊晚安|抱紧一点","来伞下呀|陪你躲雨","贴贴|好暖和","有苹果！|闻到香味了","抓住了|分你一半","咔嚓|脆脆的","吃饱啦|圆滚滚","稳稳落地|没摔着","出发喽|去看看世界","亲亲|送你一个吻","有点酷|专属舞台","下朵云吧|棉花糖","叮！|许个愿吧","变一下|长出翅膀","藏好啦|偷偷看你","哎呀|假装没摔","饭团出没|加个餐","下雪啦|接住雪花","要起飞了|倒计时","出海！|找到宝藏","大厨开工|翻个面","叶子伪装|嘘嘘","唱给你听|踩着拍子","咻！|我在这里","嗡嗡|找蜂蜜","今天真棒|一起庆祝"};
 int[] v={75,85,80,0,90};
 static final int PUBLIC=55;
 static final String[] moods={"开心","好奇","害羞","困倦","傲娇","兴奋"};
 int xp,count,mood=1,seconds;
 int lastChoice=-1,previous=-1,recentReaction=-1;
 boolean close(){return free||seconds>=900||v[3]>=20;}
 boolean best(){return free||seconds>=3600||v[3]>=50;}
 String address(){return best()?"心尖尖":close()?"搭子":"主人";}
 int pick(int... bag){
  int i=r.nextInt(bag.length);
  for(int j=0;j<bag.length;j++){
   int n=bag[(i+j)%bag.length];
   if(n!=lastChoice&&n!=previous)return n;
  }
  return bag[i];
 }
 int remember(int n){previous=lastChoice;lastChoice=n;return n;}
 int surprise(int trigger,boolean festival,int last){
  if(festival&&last!=70&&r.nextBoolean())return 70;
  if(trigger==1&&last!=55&&r.nextBoolean())return 55;
  if(trigger==2&&last!=68&&r.nextBoolean())return 68;
  int n=55+r.nextInt(16);return n==last?55+(n-54)%16:n;
 }
 int response(int a,int nature){
  int[][] reactions={{19,21,30,47},{42,24,21,30},{20,21,47,30},{23,18,21,30},{43,26,21,25},{16,19,47,42}};
  int n=a;
  if(a==30||a==28||a==29){
   if(a==30&&best()&&r.nextInt(4)==0)n=54;
   else if(r.nextInt(4)==0)n=new int[]{19,20,26,21}[nature];
   else if(a==30)n=reactions[mood][r.nextInt(4)];
   else if(a==28)n=r.nextBoolean()?28:mood==4?44:19;
   else n=r.nextBoolean()?29:mood==4?25:24;
   if(n==47&&!close())n=21;
   if(n==recentReaction)n=a==29?43:a==28?28:n==21?20:21;
   recentReaction=n;
  }
  return n;
 }
 int moodAfter(int a){
  switch(a){
   case 10:case 18:case 23:case 45:return 3;
   case 20:case 21:case 47:case 54:return 2;
   case 22:case 25:case 26:case 43:case 44:return 4;
   case 5:case 16:case 17:case 31:case 33:case 39:case 40:return 5;
   case 2:case 24:case 41:case 48:case 53:return 1;
   case 11:case 13:case 19:case 35:case 42:case 51:return 0;
   default:return mood;
  }
 }
 String date="";
 boolean free;
 Random r=new Random();
 int level(){return 1+xp/10;}
 void day(String today){if(!today.equals(date)){date=today;count=0;}}
 void apply(int a,boolean manual){
  if(free)return;
  if(manual){xp++;count++;v[3]++;v[2]+=3;if(count==5)xp+=3;}
  if(a==13||a==50)v[0]+=25;
  if(a==14)v[1]+=8;
  if(a==12)v[4]+=30;
  if(a==10||a==35||a==45)v[1]+=10;
  if(a==3||a==4||a==5||a==33){v[0]--;v[1]-=2;v[4]--;}
  if(a==31||a==32||a==17)v[2]+=8;
  if(!manual&&a==8)v[2]--;
  for(int i=0;i<5;i++)v[i]=Math.min(100,Math.max(0,v[i]));
 }
 int choose(int hour,int mode,int activity,int nature,boolean walk,boolean quiet,int battery,boolean charging){
  if(mode==1)return 15;
  if(mode==2)return 45;
  if(quiet&&(hour>=22||hour<7))return 45;
  if(battery>=0&&battery<16&&!charging)return pick(23,45,10);
  if(charging&&r.nextInt(4)==0)return 35;
  if(!free){
   if(v[1]<25)return 45;
   if(v[0]<28)return 13;
   if(v[4]<20)return 12;
   if(v[2]<35)return 17;
  }
  if(hour<10&&r.nextInt(5)==0)return pick(18,7,2);
  if(r.nextInt(100)>=activity+(nature==0?8:nature==3?-30:0))return pick(0,1,2,7,8,45);
  if(walk&&r.nextInt(10)<(mood==5?6:4))return pick(3,4,5);
  if(r.nextBoolean()){
   switch(mood){
    case 0:return pick(16,38,19,9);
    case 1:return pick(39,2,41,53);
    case 2:return pick(20,21,38);
    case 3:return pick(18,45,7);
    case 4:return pick(43,26,25);
    case 5:return pick(6,9,39,31);
   }
  }
  return pick(6,7,9,16,17,19,20,21,26,31,32,15,38,39,46,nature==1?24:nature==2?25:1);
 }
 static int duration(int a){
  switch(a){case 45:return 3600;case 41:return 2300;case 52:return 660;case 40:return 620;case 5:return 650;case 4:case 33:case 1:return 850;case 3:case 6:return 1200;case 37:return 1500;case 0:case 10:return 3200;default:return 1900;}
 }
}
