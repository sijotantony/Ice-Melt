package com.sijot.icemelt;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.media.*;
import android.view.*;

public class Game extends Activity {
    Stage stage;
    MediaPlayer music;
    SoundPool fx;
    int[] sounds=new int[6];
    public void onCreate(Bundle b){
        super.onCreate(b);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        music=MediaPlayer.create(this,R.raw.sunset);
        if(music!=null){music.setLooping(true);music.setVolume(.32f,.32f);}
        fx=new SoundPool.Builder().setMaxStreams(5).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build()).build();
        int[] ids={R.raw.freeze,R.raw.chime,R.raw.hiss,R.raw.melt,R.raw.perfect,R.raw.rush};
        for(int i=0;i<6;i++)sounds[i]=fx.load(this,ids[i],1);
        stage=new Stage();setContentView(stage);
    }
    public void onWindowFocusChanged(boolean focus){
        super.onWindowFocusChanged(focus);
        if(focus)getWindow().getDecorView().setSystemUiVisibility(5894);
    }
    protected void onPause(){
        stage.world.pause();stage.store(); stage.held=false;stage.setKeepScreenOn(false);
        if(music!=null&&music.isPlaying())music.pause();
        super.onPause();
    }
    protected void onResume(){
        super.onResume();stage.calendar();stage.last=0;stage.invalidate();if(music!=null)music.start();
    }
    protected void onDestroy(){fx.release();if(music!=null)music.release();super.onDestroy();}
    final class Stage extends View{
        Canvas canvas;
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        long last;
        double frames;
        boolean held;
        IceWorld world=new IceWorld(){
            public void box(float x,float y,float w,float h,int c){
                p.setColor(0xff000000|c);canvas.drawRect(x,y,x+w,y+h,p);
            }
            public void oval(float x,float y,float w,float h,int c){
                p.setColor(0xff000000|c);canvas.drawOval(x-w/2,y-h/2,x+w/2,y+h/2,p);
            }
            public void text(String s,float x,float y,int size,int c){
                p.setColor(0xff000000|c);p.setTextSize(size);canvas.drawText(s,x,y+size*.35f,p);
            }
            public void sound(int id){fx.play(sounds[id],.55f,.55f,1,0,1);}
        };
        Stage(){
            super(Game.this);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
            world.best=getPreferences(0).getInt("best",0);
            for(int i=0;i<world.save.length;i++)world.save[i]=getPreferences(0).getInt("ice"+i,0);
            calendar();
        }
        long lastDateCheck;
        boolean fast;
        void calendar(){
            java.util.Calendar d=java.util.Calendar.getInstance();
            world.calendar(d.get(1)*10000+(1+d.get(2))*100+d.get(5));
            lastDateCheck=System.currentTimeMillis();
        }
        void store(){
            if(!world.dirty)return;
            android.content.SharedPreferences.Editor prefs=getPreferences(0).edit().putInt("best",world.best);
            for(int i=0;i<world.save.length;i++)prefs.putInt("ice"+i,world.save[i]);
            prefs.apply();world.dirty=false;
        }
        public boolean onTouchEvent(MotionEvent e){
            int a=e.getActionMasked();
            if(a==MotionEvent.ACTION_DOWN){
                calendar();
                if(world.state!=1){
                    float scale=Math.min(getWidth()/1280f,getHeight()/720f);
                    world.touch(640+(e.getX()-getWidth()*.5f)/scale,360+(e.getY()-getHeight()*.5f)/scale);
                    last=System.nanoTime();frames=0;store();
                }
                held=true;setKeepScreenOn(world.state==1);
            }else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL)held=false;
            invalidate();return true;
        }
        protected void onDraw(Canvas c){
            long now=System.nanoTime();
            if(System.currentTimeMillis()-lastDateCheck>=1000)calendar();
            if(last!=0)frames+=60*Math.min(.1,(now-last)*1e-9);
            last=now;
            while(frames>=1){
                int previous=world.state;world.step(held);frames--;
                if(previous==1&&world.state==2){
                    setKeepScreenOn(false);
                }
            }
            store();
            if(fast!=(world.frost>0&&world.state==1)&&music!=null){
                fast=!fast;
                try{music.setPlaybackParams(music.getPlaybackParams().setSpeed(fast?1.24f:1f));}
                catch(IllegalArgumentException | IllegalStateException ignored){}
            }
            c.drawColor(0xff321c42);
            float s=Math.min(getWidth()/1280f,getHeight()/720f);
            c.save();c.translate((getWidth()-1280*s)/2,(getHeight()-720*s)/2);c.scale(s,s);
            float j=world.state==1?(world.shake%2==0?1:-1)*world.shake*.7f:0;
            c.translate(j,-j*.6f);c.clipRect(0,0,1280,720);canvas=c;world.draw();canvas=null;c.restore();
            if(world.state==1||world.cooldown>0)postInvalidateOnAnimation();else if(world.panel==2)postInvalidateDelayed(1000);
        }
    }
}
