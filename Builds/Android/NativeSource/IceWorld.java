package com.sijot.icemelt;
// Shared fixed-step simulation and drawing commands. Coordinates use a 1280 x 720 stage.
public abstract class IceWorld {
    public abstract void box(float x,float y,float w,float h,int color);
    public abstract void oval(float x,float y,float w,float h,int color);
    public abstract void text(String s,float x,float y,int size,int color);
    public abstract void sound(int index);
    // State 0 title, 1 running, 2 melted, 3 paused. Panels sit above non-running states.
    public int burn,tick,best,gems,lastHit=-1,flash,cooldown,state,panel,clock;
    public int combo,meter,frost,bonus,shake,rated=-1,passed,bridge=-1,crack;
    public int blizzard,magnet,dash,mega,rain,powerIndex,low,toast,selected;
    public float distance,ice=100,points,safeFrom,glide;
    public boolean stopped,armor,dirty,shade,wind,heat;
    public String message="";
    // wallet, owned mask, equipped, local date, five challenge values, high score
    public int[] save=new int[10];
    String[] skins={"Classic","Watermelon","Berry jelly","Ice cream","Penguin","Golden","Rainbow","Ghost"};
    int[] prices={0,10,18,25,35,45,60,80};
    int[] colors={0x41defa,0xff6275,0xec5692,0xffdaa7,0x243959,0xffc044,0xbf82ff,0xdddfff};
    String[] regions={"Desert","Volcano","Factory","Hot City","Inferno","Frozen Peak"};
    String[] powers={"BLIZZARD","ICE ARMOR","MAGNET","MEGA ICE","FROST DASH","RAIN CLOUD"};
    String[] goals={"Reach 500 m in one run","Make 10 perfect stops","Collect 30 crystals","Go 100 m without damage","Stay below 10% ice for 5 s"};
    int[] targets={500,10,30,100,5};
    public void calendar(int date){
        save[1]|=1;
        if(save[3]!=date){
            save[3]=date;for(int j=4;j<=8;j++)save[j]=0;
            low=0;safeFrom=distance;dirty=true;
        }
    }
    void say(String s){message=s;toast=74;}
    void goal(int id,int value){
        int j=id+4;
        if(save[j]>=targets[id]||value<=save[j])return;
        save[j]=value;
        if(value>=targets[id]){
            save[j]=targets[id];save[0]+=10;dirty=true;say("DAILY COMPLETE   +10");sound(4);
        }
    }
    public int score(){return (int)(distance/20);}
    int region(float d){
        float m=d/20%1000;
        return m<100?0:m<250?1:m<400?2:m<600?3:m<800?4:5;
    }
    public void touch(float x,float y){
        if(state==1||cooldown>0)return;
        if(panel!=0){
            if(y<135 && x>1000){panel=0;toast=0;return;}
            if(panel==1){
                for(int a=0;a<8;a++){
                    float dx=x-(207+288*(a%4)),dy=y-(236+204*(a/4));
                    if(dx>=-129&&dx<=129&&dy>=-93&&dy<=93){selected=a;toast=0;return;}
                }
                if(y>=570 && y<661 && x>=436 && x<=844){
                    if(selected==save[2]){panel=0;return;}
                    int bit=1<<selected;
                    if((save[1]&bit)==0){
                        if(save[0]<prices[selected]){say("Need "+(prices[selected]-save[0])+" more");return;}
                        save[0]-=prices[selected];save[1]|=bit;sound(4);
                    }
                    save[2]=selected;dirty=true;sound(1);toast=0;
                }
            }
            return;
        }
        if(y>=588&&y<=704&&(x<366||x>914)){
            panel=x<366?1:2;selected=save[2];toast=0;return;
        }
        press();
    }
    public void press(){
        if(state==2&&cooldown>0)return;
        if(state==2){
            distance=points=safeFrom=glide=0;ice=100;
            tick=clock=gems=flash=burn=combo=meter=frost=bonus=shake=passed=crack=0;
            blizzard=magnet=dash=mega=rain=powerIndex=low=toast=0;
            lastHit=rated=bridge=-1;armor=shade=wind=heat=false;
        }
        state=1;stopped=true;sound(0);
    }
    public void pause(){if(state==1)state=3;dirty=true;}
    int period(int i){return 210-((i%5)*8);}
    int phase(int i){return (clock+90+67*i)%period(i);}
    float vent(int i){return 660+i*780+(i%3)*35;}
    float crystal(int i){return vent(i)-310;}
    // Vent, geyser, moving fire, rockfall, bridge, steam.
    int kind(int i){
        int b=region(vent(i));
        if(b==0)return 0;
        if(b==1)return i%2==0?1:3;
        if(b==2)return i%2==0?4:5;
        if(b==3)return i%3==0?3:2;
        return i%5;
    }
    float hazard(int i){return vent(i)+(kind(i)==2?wave(clock+i*13,100)-50:0);}
    boolean danger(int i){return kind(i)!=4&&phase(i)<(kind(i)==3?53:92);}
    boolean warning(int i){return kind(i)!=4&&period(i)-phase(i)<43;}
    float limit(){return mega>0?200:100;}
    void heal(float amount){ice=min(limit(),ice+amount);}
    void charge(int amount){
        if(frost>0)return;
        meter+=amount;
        if(meter>=100||combo>=5){
            frost=300;meter=combo=0;shake=10;sound(5);say("FROST MODE   3x");
        }
    }
    void rate(int i,float dx){
        if(rated==i||lastHit==i||i<passed||dx<60||dx>147||kind(i)==4||frost+dash+blizzard>0)return;
        if(!danger(i)&&!warning(i))return;
        rated=i;
        if(dx<=100){
            combo++;heal(10);bonus=180;shake=9;sound(4);
            say("PERFECT!   +10   2x");goal(1,save[5]+1);charge(10);
        }else{combo=0;heal(5);say("GREAT   +5");sound(1);}
    }
    void damage(int i){
        if(lastHit==i||frost+dash+blizzard>0)return;
        lastHit=i;
        if(armor){armor=false;say("ARMOR SAVED YOU");sound(0);return;}
        ice-=35;safeFrom=distance;combo=bonus=0;burn=35;shake=8;flash=0;sound(2);
    }
    float powerX(int index){return vent(1+3*index)+198;}
    void grant(int p){
        if(p==0)blizzard=300;
        if(p==1)armor=true;
        if(p==2)magnet=480;
        if(p==3){mega=480;heal(100);}
        if(p==4)dash=135;
        if(p==5)rain=360;
        say(powers[p]);sound(4);
    }
    // Shade, heat and wind occupy different parts of the route between crossings.
    int zone(int i){return (i+1)%3;}
    public void step(boolean held){
        if(state!=1){if(cooldown>0)cooldown--;return;}
        tick++;
        if(frost>0)frost--;if(blizzard>0)blizzard--;
        if(blizzard+frost==0)clock++;
        if(dash>0)dash--;if(rain>0)rain--;if(magnet>0)magnet--;
        if(mega>0&&--mega==0)ice=min(100,ice);
        if(toast>0)toast--;if(shake>0)shake--;if(bonus>0)bonus--;
        if(flash>0)flash--;if(burn>0)burn--;
        boolean brake=held&&!stopped&&dash==0;
        if(brake)sound(0);
        stopped=held&&dash==0;
        int first=(int)(distance/780);
        int area=region(distance);
        shade=wind=heat=false;
        for(int i=first>0?first-1:0;i<=first+1;i++){
            float d=distance-crystal(i);
            if(d>=-144&&d<104){
                shade=zone(i)==0;heat=zone(i)==1;wind=zone(i)==2;
            }
        }
        if(frost+blizzard>0)heat=wind=false;
        float speed=4.25f+min(2.3f,distance/9000)+(wind?2:0);
        if(dash>0)speed*=2.5f;else if(frost>0)speed*=1.65f;
        if(!stopped)glide=speed;
        else if(area==5)glide=glide>.56f?glide-.56f:0;
        else glide=0;
        distance+=glide;points+=glide*(frost>0?3:bonus>0?2:1)/20;
        if(frost+dash==0)ice-=((stopped?.022f:.087f)+min(.043f,distance/480000))*(heat?1.7f:1)*(area==4?1.35f:1);
        if(shade&&stopped)heal(.32f);
        if(rain>0)heal(.28f);
        if(distance>=crystal(gems)-(magnet>0?275:23)){
            gems++;save[0]++;dirty=true;heal(18);flash=36;sound(1);goal(2,save[6]+1);charge(7);
        }
        if(distance>=powerX(powerIndex)-22){grant(powerIndex%6);powerIndex++;}
        for(int i=first>0?first-1:0;i<=first+1;i++){
            float dx=hazard(i)-distance;
            if(brake)rate(i,dx);
            if(kind(i)==4){
                if(dx<125&&dx>-125&&frost+blizzard+dash==0){
                    if(bridge!=i){bridge=i;crack=0;}
                    if(++crack>=82)damage(i);
                }
            }else if(dx>-60&&dx<60&&danger(i))damage(i);
        }
        if(distance>vent(passed)+115){
            if(rated!=passed&&kind(passed)!=4&&frost+dash+blizzard==0)combo=0;
            passed++;
        }
        if(ice<=0){
            state=2;ice=0;stopped=false;cooldown=32;dirty=true;
            if(score()>best)best=score();
            if((int)points>save[9])save[9]=(int)points;
            sound(3);return;
        }
        low=ice<10?low+1:0;
        goal(0,score());goal(3,(int)((distance-safeFrom)/20));goal(4,low/60);
    }


    float min(float a,float b){return a<b?a:b;}
    float wave(int n,int span){
        int k=n%(span*2);
        return k<span?k:span*2-k;
    }
    int dark=0x321c42, milk=0xfff8db, blue=0x45efff, deep=0x083957;
    void pill(float x,float y,float w,float h,int col){
        oval(x+h/2,y+h/2,h,h,col);oval(x+w-h/2,y+h/2,h,h,col);
        box(x+h/2,y,w-h,h,col);
    }
    void square(float x,float y,float w,float h,float r,int c){
        box(x+r,y,w-2*r,h,c);box(x,y+r,w,h-2*r,c);
        oval(x+r,y+r,2*r,2*r,c);oval(x+w-r,y+r,2*r,2*r,c);
        oval(x+r,y+h-r,2*r,2*r,c);oval(x+w-r,y+h-r,2*r,2*r,c);
    }
    void star(float x,float y,float s,int c){
        oval(x,y,s*.26f,s,c);oval(x,y,s*.76f,s*.24f,c);
    }
    int[] skies={0xff9163,0xeb6354,0x8ed3d1,0x9f83cb,0xc33449,0x87d5ff};
    int[] hills={0xad4651,0x70233b,0x31616b,0x433567,0x431932,0x3c85bd};
    int[] far={0xe46850,0xad3440,0x539498,0x66549e,0x8c223a,0xc5f6ff};
    void sky(){
        int b=frost>0?5:region(distance);
        box(0,0,1280,570,skies[b]);
        oval(985,244,360,360,b==5?0xc2f5ff:0xffb66f);
        oval(985,244,278,278,b==5?milk:0xffec9e);
        for(int i=0;i<7;i++){
            float x=(1400+i*237-distance*.05f%1480)%1480-110;
            pill(x,125+(i*43)%115,80+i*7,8,b==5?milk:0xffcb8c);
        }
        for(int i=0;i<9;i++){
            float x=(i*215+1935-distance*.16f%1935)%1935-195;
            int top=288+(i*71)%119;
            if(b==1||b==4||b==5){
                for(int j=0;j<12;j++){
                    int w=24+11*j;
                    box(x+96-w,top+j*19,2*w,21,j<3?(b==5?0xffffff:0xff9239):far[b]);
                }
                if(b!=5)for(int j=0;j<4;j++)oval(x+79+j*10,top-(tick+38*j)%99,8,11,0xffca61);
            }else{
                box(x,top,146,540-top,far[b]);box(x+18,top-24,94,32,far[b]);
                box(x+112,top,34,540-top,hills[b]);
                if(b==2){
                    box(x+14,top-92,28,96,hills[b]);box(x+14,top-80,28,12,milk);
                    oval(x+29,top-99-wave(tick+i*11,28),37,28,0xc5edda);
                    box(x+42,top+28,174,13,hills[b]);
                }
                if(b==3)for(int k=0;k<4;k++)for(int j=0;j<5;j++)
                    box(x+10+24*k,top+13+22*j,12,10,(j+k+i)%3==0?milk:0xa586cf);
            }
        }
        for(int i=0;i<7;i++){
            float x=(i*288+2016-distance*.38f%2016)%2016-256;
            oval(x,544,550,168+(i*63)%115,hills[b]);
            if(b==0){
                int h=80+(i*41)%65;
                square(x,509-h,22,h,10,0x71304a);
                square(x-27,535-h,15,56,7,0x71304a);
                box(x-20,575-h,31,16,0x71304a);
                square(x+38,517-h,15,52,7,0x71304a);
                box(x+19,554-h,28,15,0x71304a);
            }
        }
        if(b==5||blizzard>0)for(int j=0;j<44;j++)star((j*197+tick*2)%1280,(j*83+tick*3)%510,10,milk);
        box(0,515,1280,205,dark);box(0,515,1280,18,b==5?blue:0xffce71);
        box(0,533,1280,28,hills[b]);box(0,561,1280,9,far[b]);
        for(int i=0;i<13;i++){
            float x=i*120-distance%120;
            box(x,533,5,25,dark);box(x+11,540,49,6,far[b]);
        }
    }
    void strip(int i){
        float x=235+crystal(i)-distance;
        if(x<-150||x>1450)return;
        int z=zone(i);
        if(z==0){
            box(x-135,316,13,199,deep);pill(x-149,303,258,25,deep);
            box(x-144,515,248,17,deep);
            text("SHADE  +",x-20,315,18,blue);
        }else if(frost+blizzard==0){
            int c=z==1?0xff582a:0xffcf84;
            box(x-144,515,248,17,c);
            for(int k=0;k<6;k++){
                if(z==1)oval(x-127+k*41,502-(tick+13*k)%107,7,16,0xffdf72);
                else pill(x-138+(tick*4+k*33)%190,365+k*21,53,5,milk);
            }
            pill(x-102,534,162,29,dark);text(z==1?"HEAT WAVE":"HOT WIND",x-21,548,17,milk);
        }
    }
    void fire(int i){
        float x=235+hazard(i)-distance;
        if(x< -135||x>1415)return;
        int t=phase(i), left=period(i)-t, k=kind(i);
        if(frost+blizzard>0){
            square(x-68,497,136,40,10,blue);
            for(int j=-2;j<=2;j++)star(x+j*25,482,23,milk);
            return;
        }
        if(k==4){
            box(x-125,514,250,49,0xff542e);
            int wear=bridge==i?crack:0;
            for(int j=0;j<10;j++){
                float y=510+min(43,wear>62+j*2?(wear-62-j*2)*3:0);
                box(x-125+25*j,y,23,24,wear>45?0xd94f33:0xffb467);
            }
            pill(x-92,428,184,41,dark);text("KEEP SLIDING",x,448,19,milk);
            return;
        }
        boolean hot=danger(i);
        int light=hot?0xff5727:left<43?0xffc229:0x79f6c7;
        square(x-56,504,112,42,9,dark);
        for(int a=-2;a<=2;a++)box(x+19*a-5,514,10,20,light);
        if(k==3&&(hot||warning(i))){
            float y=hot?464:206+(43-left)*5;
            oval(x,y,86,82,dark);oval(x-5,y-6,71,65,0x796377);oval(x-15,y-18,31,16,0xb59494);
        }else if(hot){
            for(int j=0;j<3;j++){
                float h=(j==1?139:88)+wave(t*3+j*14,27)+(k==1?78:0);
                float u=x+(j-1)*27;
                oval(u,508-h/2,47,h,k==5?0xa7dbea:0xfd3c26);
                oval(u,507-h*.36f,34,h*.72f,k==5?0xffffff:0xff941d);
                oval(u,505-h*.21f,22,h*.42f,k==5?0xd8fbff:0xfff388);
                oval(u+wave(t+j*7,17)-9,492-h-wave(t+j*5,21),9,15,milk);
            }
            if(k==2)text("<   >",x,465,28,dark);
        }
        if(warning(i)){
            pill(x-31,389,62,54,dark);text("!",x,416,36,0xffdf72);
            box(x-44,484,88f*(43-left)/43,7,0xffe364);
        }
        if(state==1&&x>295&&x<620&&(hot||warning(i))){
            box(x-100,515,40,17,blue);
            box(x-147,515,46,17,0x72dd9b);
        }
    }

    void gem(int i){
        float x=235+crystal(i)-distance,y=448-wave(tick,22);
        if(magnet>0&&x<735){
            float pull=(735-x)/225;
            x-=(x-235)*min(1,pull);
            y-=120*pull*(1-pull);
            for(int k=1;k<5;k++)star(x+k*17,y+k*2,15-2*k,blue);
        }
        for(int j=0;j<12;j++){
            float w=4+4*(j<6?j:11-j);
            box(x-w,y-36+j*6,2*w,7,0xe1ffff);
            if(j>0&&j<11){box(x-w+4,y-36+j*6,w-4,6,0x45f6ff);box(x,y-36+j*6,w-4,6,0x0086d5);}
        }
        star(x+29,y-29,22,0xffffff);star(x-31,y+16,14,blue);
    }
    void character(int id,float x,float y,float w,boolean live){
        int c=colors[id];boolean frozen=live&&stopped;
        if(frozen)c=0xb3fcff;
        if(id==6)c=colors[1+(tick/14)%5];
        square(x-w/2-3,y-3,w+6,w+6,14,deep);
        square(x-w/2,y,w,w,12,id==1?0x50d379:milk);
        square(x-w*.45f,y+w*.09f,w*.9f,w*.82f,9,c);
        if(id==1)for(int j=0;j<4;j++)oval(x+(j-1.5f)*w*.18f,y+w*.25f,4,7,deep);
        if(id==2){oval(x,y,14,13,0x4ebb73);oval(x+8,y-4,20,9,0xa0f381);}
        if(id==3)for(int j=-1;j<=1;j++)oval(x+j*w*.27f,y+w*.12f,w*.36f,w*.33f,0xff99ac);
        if(id==4){oval(x,y+w*.56f,w*.75f,w*.65f,milk);c=milk;}
        if(id==5)for(int j=-1;j<=1;j++)star(x+j*w*.25f,y+w*.14f,18,0xfffcba);
        if(id==6)for(int j=0;j<5;j++)box(x-w*.42f,y+w*(.11f+.044f*j),w*.84f,w*.048f,colors[j+1]);
        if(id==7)for(int j=-2;j<=2;j++)oval(x+j*w*.18f,y+w*.96f,w*.18f,w*.25f,c);
        if(id==0||id==7)pill(x-w*.36f,y+w*.12f,w*.42f,w*.075f,0xffffff);
        float e=y+w*.49f;
        for(int k=-1;k<=1;k+=2){
            oval(x+k*w*.21f,e,w*.1f,w*(frozen?.05f:.18f),deep);
            oval(x+k*w*.29f,e+w*.14f,w*.13f,w*.065f,0xff91a2);
            if(live&&!frozen&&ice<=25)oval(x+k*w*.21f,e+9+wave(tick,17),6,13,blue);
        }
        if(id==4)oval(x,e+w*.13f,w*.18f,w*.12f,0xff922e);
        else{
            oval(x,e+w*.13f,w*.16f,w*.11f,deep);
            if(!live||ice>75||frozen)oval(x,e+w*.08f,w*.19f,w*.09f,c);
            else if(ice>25)oval(x,e+w*.18f,w*.19f,w*.09f,c);
        }
        if(live&&ice<=50&&!frozen)oval(x+w*.37f,y+10+wave(tick,18),8,14,0xffffff);
    }
    void hero(){
        float w=39+min(100,ice)*.64f+(ice>100?(ice-100)*.31f:0);
        float x=235+(ice<=25&&!stopped?wave(tick*2,6)-3:0),y=515-w;
        oval(x,516,135,16,deep);
        if(state==2){
            oval(x,511,113,19,blue);
            for(int j=-1;j<=1;j+=2){oval(x+15*j,499,16,21,milk);oval(x+15*j,501,8,12,deep);}
            return;
        }
        if(stopped){
            oval(x,516,181,14,0xaffbff);
            for(int j=0;j<6;j++)star(x-73+29*j,y-10+wave(j*23+tick,34),17,0xffffff);
        }else{
            for(int j=0;j<5;j++)oval(x-50-(tick*3+27*j)%126,504-wave(tick+j*10,18),12-j,8-j,blue);
        }
        if(dash+frost>0)for(int j=0;j<5;j++)pill(x-208,y+j*17,178-wave(tick+j*7,58),6,blue);
        if(bonus>147){
            int age=180-bonus;
            for(int j=0;j<8;j++){
                float side=j<4?-1:1;
                star(x+side*(53+age*(1+j%4)),y+27-age*(4-j%4)+age*age*.062f,21-age*.5f,milk);
            }
        }
        if(armor)square(x-w/2-10,y-10,w+20,w+20,19,0xffd451);
        character(save[2],x,y,w,true);
        if(rain>0){
            for(int j=0;j<5;j++)oval(x-40+j*20,y-68+(tick+j*13)%57,5,14,blue);
            pill(x-61,y-92,122,34,milk);oval(x,y-91,63,46,milk);
        }
        if(burn>0)text("-35",x,y-68+burn,26,milk);else if(flash>0)text("+18",x,y-68+flash,26,deep);
    }
    void pages(){
        box(0,0,1280,720,dark);
        text(panel==1?"Character shop":"Daily challenges",300,77,39,milk);
        text(save[0]+" crystals",846,78,27,blue);
        pill(1040,44,155,64,blue);text("BACK",1117,76,23,deep);
        if(panel==1){
            for(int i=0;i<8;i++){
                int x=207+288*(i%4),y=236+204*(i/4);
                square(x-129,y-93,258,186,22,selected==i?blue:0x533563);
                square(x-125,y-89,250,178,18,0x40254f);
                character(i,x,y-76,80,false);
                text(skins[i],x,y+31,23,milk);
                text(save[2]==i?"EQUIPPED":(save[1]&(1<<i))!=0?"OWNED":prices[i]+" crystals",x,y+62,18,blue);
            }
            pill(436,570,408,83,blue);
            text(save[2]==selected?"DONE":(save[1]&(1<<selected))!=0?"EQUIP":"BUY FOR "+prices[selected],640,611,27,deep);
            text(toast>0?message:"Select a character, then tap the button to equip.",640,684,20,milk);
        }else{
            for(int i=0;i<5;i++){
                int y=185+91*i,val=save[i+4],target=targets[i];
                square(90,y-37,1100,75,18,0x4e305f);
                text(goals[i],367,y,24,milk);box(668,y-5,250,10,dark);
                box(668,y-5,250f*val/target,10,blue);
                text(val>=target?"DONE  +10":val+" / "+target,1050,y,23,blue);
            }
            text("Earn 10 crystals per challenge. Resets at local midnight.",640,650,23,milk);
        }
    }
    void bar(int y,String title,float v,int c){
        pill(40,y,306,45,dark);text(title,101,y+22,18,milk);
        pill(159,y+14,165,17,0x745070);if(v>0)pill(159,y+14,17+148*v,17,c);
    }
    void badge(int x,String name,int left){
        pill(x,610,248,58,0x50325c);text(name+(left>0?"  "+((left+59)/60)+"s":""),x+124,639,22,blue);
    }
    public void draw(){
        if(panel>0){pages();return;}
        sky();
        int start=(int)(distance/780);
        for(int i=start>0?start-1:0;i<=start+2;i++)strip(i);
        for(int i=start>0?start-1:0;i<=start+1;i++)fire(i);
        for(int i=gems;crystal(i)-distance<1100;i++)gem(i);
        float px=235+powerX(powerIndex)-distance;
        if(px<1370){
            float y=422-wave(tick,14);
            oval(px,y,69,69,dark);star(px,y,55,0xffe16d);
            pill(px-85,y-81,170,36,dark);text(powers[powerIndex%6],px,y-63,18,milk);
        }
        hero();
        bar(23,mega>0?"MEGA":"ICE",ice/limit(),ice<30?0xff6252:blue);
        bar(75,"FROST",frost>0?frost/300f:meter/100f,0xc7a0ff);
        pill(504,28,272,78,dark);text(score()+" m",640,53,29,milk);
        text(regions[region(distance)],640,86,19,blue);
        pill(931,30,305,70,dark);
        text(state==1?(int)points+" pts   "+(frost>0?"3x":bonus>0?"2x":""):"BEST   "+best+" m",1084,52,24,milk);
        text(state==1?"Perfect streak   "+combo:save[0]+" crystals",1084,81,19,blue);
        if(state!=1){
            String title=state==2?"MELTED":state==3?"PAUSED":"ICE MELT";
            text(title,640,203,96,dark);text(title,640,196,96,milk);
            pill(426,278,428,68,dark);
            text(state==2?"HOLD TO RETRY":state==3?"HOLD TO RESUME":"HOLD TO FREEZE",640,312,29,blue);
            pill(68,610,246,69,blue);text("SHOP",191,644,25,deep);
            pill(966,610,246,69,blue);text("DAILY",1089,644,25,deep);
            text(state==2?(int)points+" pts    /    Best "+save[9]+" pts":"Release to slide. Stop on cyan for Perfect.",640,644,24,milk);
        }else{
            boolean wait=false;
            for(int i=start>0?start-1:0;i<=start+1;i++){
                float dx=hazard(i)-distance;
                if(dx>0&&dx<285&&(danger(i)||warning(i)))wait=true;
            }
            if(toast>0||stopped||ice<30){
                pill(421,158,438,53,dark);
                text(toast>0?message:stopped?(shade?"RESTORING ICE":wait&&frost+blizzard==0?"WAIT FOR GREEN":"RELEASE TO SLIDE"):"LOW ICE",640,184,23,milk);
            }
            int x=26;
            if(frost>0){badge(x,"FROST 3x",frost);x+=260;}
            if(armor){badge(x,"ARMOR",0);x+=260;}
            if(blizzard>0){badge(x,"BLIZZARD",blizzard);x+=260;}
            if(magnet>0){badge(x,"MAGNET",magnet);x+=260;}
            if(mega>0){badge(x,"MEGA ICE",mega);x+=260;}
            if(dash>0){badge(x,"DASH",dash);x+=260;}
            if(rain>0){badge(x,"RAIN",rain);x+=260;}
            if(x==26)text(region(distance)==5?"Slippery ice! Brake early.":shade?"Hold in shade to restore ice.":wind?"Hot wind! Hold to brake.":heat?"Heat wave! Keep moving.":"Stop on cyan for Perfect. Cross on green.",640,640,25,milk);
            else text(gems+" crystals",1102,639,23,milk);
        }
    }
}

