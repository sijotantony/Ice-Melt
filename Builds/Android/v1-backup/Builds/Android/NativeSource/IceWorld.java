package com.sijot.icemelt;
// Shared fixed-step simulation and drawing commands. Coordinates use a 1280 x 720 stage.
public abstract class IceWorld {
    public abstract void box(float x,float y,float w,float h,int color);
    public abstract void oval(float x,float y,float w,float h,int color);
    public abstract void text(String s,float x,float y,int size,int color);
    public abstract void sound(int index);
    public int burn, tick, best, gems, lastHit=-1, flash, cooldown, state;
    public float distance, ice=100;
    public boolean stopped;
    public int score(){return (int)(distance/20);}
    public void press(){
        if(state==2 && cooldown>0) return;
        if(state==2){
            distance=0; ice=100; tick=gems=flash=burn=0; lastHit=-1;
        }
        state=1; stopped=true; sound(0);
    }
    public void pause(){if(state==1)state=3;}
    int period(int i){return 210-((i%5)*8);}
    int phase(int i){return (tick+90+67*i)%period(i);}
    float vent(int i){return 660+i*780+(i%3)*35;}
    float crystal(int i){return vent(i)-310;}
    public void step(boolean held){
        if(state!=1){if(cooldown>0)cooldown--;return;}
        tick++;
        if(held&&!stopped)sound(0);
        stopped=held;
        if(flash>0)flash--; if(burn>0)burn--;
        float speed=4.25f+min(2.3f,distance/9000);
        if(!held)distance+=speed;
        ice-=(held?.022f:.087f)+min(.043f,distance/480000);
        if(distance>=crystal(gems)-23){
            gems++; ice=min(100,ice+18);flash=36;sound(1);
        }
        int first=(int)(distance/780);
        for(int i=first>0?first-1:0;i<=first+1;i++){
            float dx=vent(i)-distance;
            if(dx>-60 && dx<60 && phase(i)<92 && lastHit!=i){
                burn=35;ice-=35;lastHit=i;flash=0;sound(2);
            }
        }
        if(ice<=0){
            state=2;ice=0;stopped=false;cooldown=32;
            if(score()>best)best=score();
            sound(3);
        }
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
    void sky(){
        box(0,0,1280,570,0xff9163);
        oval(985,244,390,390,0xffaa67);oval(985,244,332,332,0xffbe72);
        oval(985,244,278,278,0xffec9e);
        for(int i=0;i<5;i++)pill(795+i*19,259+i*24,390-i*18,5+i*2,0xffb56a);
        for(int i=0;i<7;i++){
            float x=(1400+i*237-distance*.05f%1480)%1480-110;
            pill(x,125+(i*43)%115,80+i*7,8,0xffcb8c);
        }
        for(int i=0;i<9;i++){
            float x=(i*215+1935-distance*.16f%1935)%1935-195;
            int top=322+(i*71)%119;
            box(x,top,146,540-top,0xef7052);
            box(x+18,top-24,94,32,0xef7052);
            box(x+112,top,34,540-top,0xdc5c50);
            box(x-23,top+65,207,475-top,0xe46850);
        }
        for(int i=0;i<7;i++){
            float x=(i*288+2016-distance*.38f%2016)%2016-256;
            oval(x,544,550,168+(i*63)%115,0xad4651);
            int h=80+(i*41)%65;
            square(x,509-h,22,h,10,0x71304a);
            square(x-27,535-h,15,56,7,0x71304a);
            box(x-20,575-h,31,16,0x71304a);
            square(x+38,517-h,15,52,7,0x71304a);
            box(x+19,554-h,28,15,0x71304a);
        }
        box(0,515,1280,205,0x47213c);box(0,515,1280,18,0xffce71);
        box(0,533,1280,28,0xc7513c);box(0,561,1280,9,0x872d40);
        for(int i=0;i<13;i++){
            float x=i*120-distance%120;
            box(x,533,5,25,0x913245);box(x+11,540,49,6,0xf27545);
            box(x-20,567,34,7,0xff703e);box(x+25,586,15,5,0xbe4141);
        }
    }
    void fire(int i){
        float x=235+vent(i)-distance;
        if(x< -80||x>1360)return;
        int t=phase(i), left=period(i)-t;
        boolean hot=t<92;
        int light=hot?0xff5727:left<43?0xffc229:0x79f6c7;
        square(x-56,504,112,42,9,dark);
        for(int a=-2;a<=2;a++)box(x+19*a-5,514,10,20,light);
        if(hot){
            for(int k=0;k<3;k++){
                float h=(k==1?139:88)+wave(t*3+k*14,27);
                float u=x+(k-1)*27;
                oval(u,508-h/2,47,h,0xfd3c26);
                oval(u,507-h*.36f,34,h*.72f,0xff941d);
                oval(u,505-h*.21f,22,h*.42f,0xfff388);
                oval(u+wave(t+k*7,17)-9,492-h-wave(t+k*5,21),9,15,0xffee75);
            }
        }else if(left<43){
            text("!",x,458,42,dark);box(x-44,484,88f*(43-left)/43,7,0xffe364);
        }
    }
    void gem(int i){
        float x=235+crystal(i)-distance,y=448-wave(tick,22);
        for(int j=0;j<12;j++){
            float w=4+4*(j<6?j:11-j);
            box(x-w,y-36+j*6,2*w,7,0xe1ffff);
            if(j>0&&j<11){box(x-w+4,y-36+j*6,w-4,6,0x45f6ff);box(x,y-36+j*6,w-4,6,0x0086d5);}
        }
        star(x+29,y-29,22,0xffffff);star(x-31,y+16,14,blue);
    }
    void hero(){
        float w=39+ice*.64f,x=235,y=515-w;
        oval(x,516,135,16,0x763049);
        if(state==2){oval(x,511,113,16,blue);return;}
        if(stopped){
            oval(x,516,181,14,0xaffbff);
            for(int j=0;j<6;j++)star(x-73+29*j,y-10+wave(j*23+tick,34),17,0xffffff);
        }else{
            for(int j=0;j<5;j++)oval(x-50-(tick*3+27*j)%126,504-wave(tick+j*10,18),12-j,8-j,blue);
        }
        square(x-w/2-3,y-3,w+6,w+6,14,deep);
        square(x-w/2,y,w,w,12,stopped?0xf0ffff:0x88f9ff);
        square(x-w*.45f,y+w*.16f,w*.9f,w*.8f,9,stopped?0x6deaff:0x16b4ed);
        square(x-w*.4f,y+w*.18f,w*.8f,w*.62f,8,stopped?0xadfbff:0x41defa);
        pill(x-w*.37f,y+w*.07f,w*.43f,w*.07f,0xffffff);
        float e=y+w*.49f;
        for(int k=-1;k<=1;k+=2){
            oval(x+k*w*.21f,e,w*.1f,w*(stopped?.05f:.18f),deep);
            oval(x+k*w*.29f,e+w*.14f,w*.13f,w*.065f,0xff91a2);
        }
        oval(x,e+w*.13f,w*.13f,w*.09f,deep);
        if(ice>30)oval(x,e+w*.09f,w*.16f,w*.09f,stopped?0xadfbff:0x41defa);
        if(burn>0)text("-35",x,y-68+burn,26,0x8c1934); else if(flash>0)text("+18",x,y-68+flash,26,deep);
    }
    public void draw(){
        sky();
        int start=(int)(distance/780);
        for(int i=start>0?start-1:0;i<=start+1;i++)fire(i);
        for(int i=gems;crystal(i)-distance<1100;i++)gem(i);
        hero();
        pill(40,35,319,60,dark);text("ICE",88,65,22,milk);
        pill(128,55,202,20,0x784061);
        if(ice>0)pill(128,55,20+1.82f*ice,20,ice<30?0xff6252:blue);
        pill(536,30,208,67,dark);text(score()+" m",640,63,34,milk);
        pill(992,35,246,60,dark);text("BEST   "+best+" m",1115,65,23,milk);
        if(state!=1){
            String title=state==2?"MELTED":state==3?"PAUSED":"ICE MELT";
            text(title,640,206,98,dark);text(title,640,199,98,milk);
            pill(426,284,428,68,dark);
            text(state==2?"HOLD TO RETRY":state==3?"HOLD TO RESUME":"HOLD TO FREEZE",640,318,29,blue);
        }else if(stopped){
            boolean wait=false;
            for(int i=start>0?start-1:0;i<=start+1;i++){
                float dx=vent(i)-distance;
                if(dx>0&&dx<285&&(phase(i)<92||period(i)-phase(i)<43))wait=true;
            }
            pill(452,181,376,60,dark);
            text(wait?"WAIT FOR GREEN":"RELEASE TO SLIDE",640,211,25,wait?0xffcb76:blue);
        }else if(ice<30)text("LOW ICE",197,127,24,dark);
        text(state==2?"CRYSTALS   "+gems+"     /     DISTANCE   "+score()+" m":
            state==0?"Release to slide. Collect blue crystals to grow.":stopped?"Wait for green vents, then let go.":"Hold before the flames. Slide across when clear.",640,649,27,milk);
    }
}

