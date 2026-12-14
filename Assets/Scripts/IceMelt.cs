using UnityEngine;

public sealed class IceMelt : MonoBehaviour {
    sealed class Stage : IceWorld {
        public Texture2D disc;
        public GUIStyle label;
        public AudioSource effects;
        public AudioClip[] clips=new AudioClip[6];
        void tint(int c){GUI.color=new Color32((byte)(c>>16),(byte)(c>>8),(byte)c,255);}
        public override void box(float x,float y,float w,float h,int c){
            tint(c);GUI.DrawTexture(new Rect(x,y,w,h),Texture2D.whiteTexture);
        }
        public override void oval(float x,float y,float w,float h,int c){
            tint(c);GUI.DrawTexture(new Rect(x-w/2,y-h/2,w,h),disc);
        }
        public override void text(string s,float x,float y,int size,int c){
            tint(c);label.fontSize=size;GUI.Label(new Rect(x-640,y-size,1280,size*2),s,label);
        }
        public override void sound(int i){effects.PlayOneShot(clips[i],.55f);}
    }
    Stage world=new Stage();
    AudioSource music;
    float elapsed;
    void Awake(){
        Application.targetFrameRate=60;
        world.best=PlayerPrefs.GetInt("IceBest");
        for(int j=0;j<world.save.Length;j++)world.save[j]=PlayerPrefs.GetInt("IceData"+j);
        Calendar();
        world.disc=new Texture2D(128,128,TextureFormat.RGBA32,false);
        for(int y=0;y<128;y++)for(int x=0;x<128;x++){
            float dx=x-63.5f,dy=y-63.5f;
            world.disc.SetPixel(x,y,new Color(1,1,1,Mathf.Clamp01(64-Mathf.Sqrt(dx*dx+dy*dy))));
        }
        world.disc.Apply(false,true);
        world.effects=gameObject.AddComponent<AudioSource>();
        string[] names={"freeze","chime","hiss","melt","perfect","rush"};
        for(int i=0;i<6;i++) world.clips[i]=Resources.Load<AudioClip>("IceAudio/"+names[i]);
        music=gameObject.AddComponent<AudioSource>();
        music.clip=Resources.Load<AudioClip>("IceAudio/sunset");
        music.volume=.32f;music.loop=true;music.Play();
    }
    void Calendar(){
        var now=System.DateTime.Now;
        world.calendar(now.Year*10000+now.Month*100+now.Day);
    }
    void Store(){
        if(!world.dirty)return;
        PlayerPrefs.SetInt("IceBest",world.best);
        for(int j=0;j<world.save.Length;j++)PlayerPrefs.SetInt("IceData"+j,world.save[j]);
        PlayerPrefs.Save();world.dirty=false;
    }
    void OnApplicationPause(bool paused){if(paused){world.pause();Store();}}
    void OnDestroy(){Destroy(world.disc);}
    void OnApplicationFocus(bool focus){
        if(!focus){world.pause();Store();if(music)music.Pause();}
        else if(music)music.UnPause();
    }
    void Update(){
        bool held=Input.GetMouseButton(0)||Input.GetKey(KeyCode.Space)||Input.touchCount>0;
        bool down=Input.GetMouseButtonDown(0)||Input.GetKeyDown(KeyCode.Space)||
            (Input.touchCount>0&&Input.GetTouch(0).phase==TouchPhase.Began);
        if(down||Time.frameCount%120==0)Calendar();
        if(down&&world.state!=1){
            float s=Mathf.Min(Screen.width/1280f,Screen.height/720f);
            Vector2 pos=Input.touchCount>0?Input.GetTouch(0).position:(Vector2)Input.mousePosition;
            if(Input.GetKeyDown(KeyCode.Space))pos=new Vector2(Screen.width/2,Screen.height/2);
            world.touch(640+(pos.x-Screen.width*.5f)/s,360-(pos.y-Screen.height*.5f)/s);
        }
        elapsed+=Mathf.Min(Time.deltaTime,.1f)*60;
        while(elapsed>=1){
            world.step(held);elapsed--;

        }
        music.pitch=world.frost>0&&world.state==1?1.24f:1f;
        Store();
    }
    void OnGUI(){
        if(Event.current.type!=EventType.Repaint)return;
        if(world.label==null){
            world.label=new GUIStyle(GUI.skin.label){alignment=TextAnchor.MiddleCenter,fontStyle=FontStyle.Bold};
            world.label.normal.textColor=Color.white;
        }
        var matrix=GUI.matrix;var tint=GUI.color;
        world.box(0,0,Screen.width,Screen.height,0x321c42);
        float s=Mathf.Min(Screen.width/1280f,Screen.height/720f);
        GUI.matrix=Matrix4x4.TRS(new Vector3((Screen.width-1280*s)/2,(Screen.height-720*s)/2,0),Quaternion.identity,new Vector3(s,s,1));
        float j=world.state==1?(world.shake%2==0?1:-1)*world.shake*.7f:0;
        GUI.BeginGroup(new Rect(j,-j*.6f,1280,720));world.draw();GUI.EndGroup();
        GUI.color=tint;GUI.matrix=matrix;
    }
}

