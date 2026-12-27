// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fncreborn.android;

import java.util.*;
import static io.github.fncreborn.android.Catalog.*;

final class ControlState {
    static final int LS=16, RS=17, LT=0x100000, RT=0x200000;
    static float clamp(float v,float lo,float hi,float fallback) {
        return Float.isNaN(v)||Float.isInfinite(v)?fallback:Math.max(lo,Math.min(hi,v));
    }
    static final class Element {
        float x,y,r,opacity; boolean visible;
        Element(float[] a){x=a[0];y=a[1];r=a[2];opacity=a[3];visible=a[4]!=0;}
        Element copy(){return new Element(new float[]{x,y,r,opacity,visible?1:0});}
    }
    // Default visible controls and positions are taken from the user's own V4 layout screenshot.
    static final int[] DEFAULT_VISIBLE={0,1,2,3,4,6,12,13,14,15,16,17,22,28,29,38,41};
    static final float[][] DEFAULT_GEOMETRY={
        {.845f,.744f,.101f},{.919f,.535f,.107f},{.753f,.536f,.114f},{.839f,.342f,.108f},
        {.304f,.121f,.093f},{.220f,.251f,.098f},{.249f,.869f,.080f},{.104f,.158f,.088f},
        {.501f,.841f,.048f},{.570f,.839f,.061f},{.148f,.707f,.142f},{.644f,.730f,.123f},
        {.698f,.131f,.115f},{.095f,.422f,.100f},{.397f,.767f,.091f},{.370f,.566f,.074f},{.290f,.673f,.095f}
    };
    static final class Config {
        Element[] elements=new Element[ALL.length];
        boolean names=true,actions=true,right=true;
        float opacity=.72f,scale=1,lsGain=1.15f,rsGain=1.15f,lsDead=.08f,rsDead=.08f;
        boolean lsFloat=true,rsFloat=true;
        Config(){reset();}
        void reset(){
            // The remaining controls retain sensible Fight starting positions, but are hidden.
            for(int i=0;i<ALL.length;i++){elements[i]=new Element(OPTIONAL_DEFAULTS[i]);elements[i].visible=false;}
            for(int j=0;j<DEFAULT_VISIBLE.length;j++){
                float[] g=DEFAULT_GEOMETRY[j];
                elements[DEFAULT_VISIBLE[j]]=new Element(new float[]{g[0],g[1],g[2],1,1});
            }
        }
        void resetSticks(){lsGain=rsGain=1.15f;lsDead=rsDead=.08f;lsFloat=rsFloat=true;}
        String encode(){
            StringBuilder s=new StringBuilder("UDBSINGLE 1 ").append(opacity).append(' ').append(scale)
              .append(' ').append(names?1:0).append(' ').append(actions?1:0).append(' ').append(right?1:0)
              .append(' ').append(lsGain).append(' ').append(rsGain).append(' ').append(lsDead).append(' ').append(rsDead)
              .append(' ').append(lsFloat?1:0).append(' ').append(rsFloat?1:0).append('\n');
            for(Element e:elements)s.append(e.x).append(' ').append(e.y).append(' ')
               .append(e.r).append(' ').append(e.opacity).append(' ').append(e.visible?1:0).append('\n');
            return s.toString();
        }
        static boolean flag(Scanner s){int n=s.nextInt();if(n!=0&&n!=1)throw new IllegalArgumentException();return n==1;}
        static Config decode(String data){
            Config c=new Config();
            if(data==null||data.isEmpty())return c;
            try(Scanner s=new Scanner(data).useLocale(Locale.US)){
                if(!s.next().equals("UDBSINGLE")||s.nextInt()!=1)throw new IllegalArgumentException();
                c.opacity=clamp(s.nextFloat(),.12f,1,.72f);c.scale=clamp(s.nextFloat(),.65f,1.5f,1);
                c.names=flag(s);c.actions=flag(s);c.right=flag(s);
                c.lsGain=clamp(s.nextFloat(),.55f,2,1.15f);c.rsGain=clamp(s.nextFloat(),.55f,2,1.15f);
                c.lsDead=clamp(s.nextFloat(),0,.30f,.08f);c.rsDead=clamp(s.nextFloat(),0,.30f,.08f);
                c.lsFloat=flag(s);c.rsFloat=flag(s);
                for(Element e:c.elements){
                    e.x=clamp(s.nextFloat(),0,1,.5f);e.y=clamp(s.nextFloat(),0,1,.5f);
                    e.r=clamp(s.nextFloat(),.025f,.19f,.055f);e.opacity=clamp(s.nextFloat(),.12f,1,1);e.visible=flag(s);
                }
                if(s.hasNext())throw new IllegalArgumentException();
                return c;
            }catch(RuntimeException e){return new Config();}
        }
        Element[] effective(float aspect,boolean preview,boolean allow){
            Element[] a=new Element[ALL.length];
            for(int i=0;i<a.length;i++){
                Element e=a[i]=elements[i].copy();e.r=clamp(e.r*scale,.025f,.19f,.055f);
                float mx=Math.min(.48f,e.r/Math.max(1,aspect));
                e.x=clamp(e.x,mx,1-mx,.5f);e.y=clamp(e.y,e.r,1-e.r,.5f);
                if(!preview&&ALL[i].kind==ACTION&&!allow)e.visible=false;
            }
            return a;
        }
    }
    static boolean directional(int i){
        return i==28||i==29||i==30||i==38||i==39||i==43||i==45;
    }
    static boolean actionDirection(int i,float x,Element e,float aspect,boolean fallback){
        if(!directional(i))return fallback;
        float dx=(x-e.x)*aspect/e.r;
        return dx<-.12f?false:dx>.12f?true:fallback;
    }
    static int hit(Element[] l,float x,float y,float aspect){
        int found=-1;float best=Float.MAX_VALUE;
        for(int i=0;i<l.length;i++)if(l[i].visible){
            Element e=l[i];float d=(float)Math.hypot((x-e.x)*aspect,y-e.y)/e.r;
            float score=d+(ALL[i].kind==STICK?.25f:0);
            if(d<=1.08f&&score<best){found=i;best=score;}
        }
        return found;
    }
    static int floatingHit(Element[] l,float x,float y,float aspect,Config config){
        int direct=hit(l,x,y,aspect);if(direct>=0)return direct;
        int best=-1;float dist=Float.MAX_VALUE;
        for(int i:new int[]{LS,RS}){
            Element e=l[i];if(!e.visible||!(i==LS?config.lsFloat:config.rsFloat))continue;
            float d=(float)Math.hypot((x-e.x)*aspect,y-e.y)/e.r;
            if(d<=1.65f&&d<dist){best=i;dist=d;}
        }return best;
    }
    static final class Output {
        int mask;float lx,ly,rx,ry;
        void merge(Frame f,boolean right){
            mask|=f.mask;
            if(Math.hypot(rx,ry)<.001){rx=right?f.rx:-f.rx;ry=f.ry;}
        }
        float lt(){return (mask&LT)!=0?1:0;}
        float rt(){return (mask&RT)!=0?1:0;}
        int buttons(){return mask&~(LT|RT);}
    }
    static final class Finger {
        int i;float x,y;final float startX,startY;Frame f;boolean right;
        Finger(int i,float x,float y,Frame f,boolean right){this.i=i;this.x=x;this.y=y;this.startX=x;this.startY=y;this.f=f;this.right=right;}
    }
    final Map<Integer,Finger> touches=new LinkedHashMap<>();
    final boolean[] alternates=new boolean[ALL.length],directions=new boolean[ALL.length];
    final long[] until=new long[ALL.length];
    final Frame[] held=new Frame[ALL.length];
    Frame[] seq;boolean arc,gap,started,seqRight;int index;long at;
    void clear(){touches.clear();Arrays.fill(until,0);Arrays.fill(held,null);seq=null;}
    boolean press(int id,int i,float x,float y,long t,boolean allow,boolean right){
        if(i<0||i>=ALL.length||touches.containsKey(id)||(ALL[i].kind==ACTION&&!allow))return false;
        Def d=ALL[i];if(d.kind==STICK)for(Finger f:touches.values())if(f.i==i)return false;
        Frame frame=null;
        if(directional(i)){
            for(int j=0;j<ALL.length;j++)if(directional(j)){until[j]=0;held[j]=null;}
            Iterator<Finger> it=touches.values().iterator();
            while(it.hasNext())if(directional(it.next().i))it.remove();
            seq=null;
        }
        if(d.seq.length>0){seq=d.seq;arc=d.arc;seqRight=right;index=0;gap=false;started=false;at=t;}
        else if(d.kind!=STICK){frame=alternates[i]?d.alt:d.base;alternates[i]=!alternates[i];until[i]=t+85;held[i]=frame;directions[i]=right;}
        touches.put(id,new Finger(i,x,y,frame,right));return true;
    }
    void move(int id,float x,float y){Finger f=touches.get(id);if(f!=null){f.x=x;f.y=y;}}
    void release(int id){touches.remove(id);}
    boolean active(int i,long now){if(until[i]>now)return true;for(Finger f:touches.values())if(f.i==i)return true;return false;}
    boolean busy(long now){if(!touches.isEmpty()||seq!=null)return true;for(long t:until)if(t>now)return true;return false;}
    Output output(Element[] l,float aspect,long now,boolean allow,Config config){
        Output o=new Output();
        for(Finger f:touches.values())if(l[f.i].visible&&ALL[f.i].kind==STICK){
            Element e=l[f.i];boolean left=f.i==LS;
            boolean floating=left?config.lsFloat:config.rsFloat;
            float gain=left?config.lsGain:config.rsGain,dead=left?config.lsDead:config.rsDead;
            float dx=(f.x-(floating?f.startX:e.x))*aspect/e.r,dy=(f.y-(floating?f.startY:e.y))/e.r;
            float raw=(float)Math.hypot(dx,dy);
            if(raw<=dead){dx=dy=0;}else{
                float mag=clamp((raw-dead)/(1-dead)*gain,0,1,0);
                dx=dx/raw*mag;dy=dy/raw*mag;
            }
            if(f.i==LS){o.lx=dx;o.ly=dy;}else{o.rx=dx;o.ry=dy;}
        }
        if(seq!=null&&arc&&Math.hypot(o.rx,o.ry)>.001)seq=null;
        for(int i=0;i<ALL.length;i++)if(l[i].visible&&(allow||ALL[i].kind!=ACTION)&&until[i]>now&&held[i]!=null)o.merge(held[i],directions[i]);
        for(Finger f:touches.values())if(l[f.i].visible&&f.f!=null&&(allow||ALL[f.i].kind!=ACTION))o.merge(f.f,f.right);
        if(!allow)seq=null;
        if(seq!=null){
            if(!started){started=true;at=now;}
            else if(now-at>=(arc?55:gap?65:100)){
                at=now;
                if(arc)index++;
                else if(gap){gap=false;index++;}else gap=true;
                if(index>=seq.length)seq=null;
            }
            if(seq!=null&&!gap){
                Frame f=seq[index];if(arc){o.rx=seqRight?f.rx:-f.rx;o.ry=f.ry;}else o.merge(f,seqRight);
            }
        }
        return o;
    }
}
