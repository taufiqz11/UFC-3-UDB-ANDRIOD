// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fncreborn.android;
import static io.github.fncreborn.android.ControlState.*;
import static io.github.fncreborn.android.Catalog.*;
public class CoreTest {
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    static int id(String s){for(int i=0;i<ALL.length;i++)if(ALL[i].label.equals(s))return i;throw new AssertionError(s);}
    static Element[] layout(Config c){for(Element e:c.elements)e.visible=true;return c.effective(2,true,true);}
    public static void main(String[] args){
        check(ALL.length==46,"46 controls");
        Config floating=new Config();for(Element e:floating.elements)e.visible=false;floating.elements[LS].visible=true;
        Element[] fl=floating.effective(2,false,true);Element ls=fl[LS];
        float edge=ls.x+1.4f*ls.r/2;
        check(hit(fl,edge,ls.y,2)<0&&floatingHit(fl,edge,ls.y,2,floating)==LS,"expanded floating region");
        floating.lsFloat=false;check(floatingHit(fl,edge,ls.y,2,floating)<0,"fixed origin no expanded region");
        Config c=new Config();
        int count=0;for(int i=0;i<ALL.length;i++){
            boolean expected=false;for(int j:DEFAULT_VISIBLE)if(i==j)expected=true;
            check(c.elements[i].visible==expected,"default visibility "+ALL[i].label);
            if(c.elements[i].visible)count++;
        }
        check(count==17&&c.actions,"17 requested visible controls");
        check(!c.elements[id("REV")].visible,"optional reversal available but hidden");
        c.elements[5].x=.37f;c.elements[5].opacity=.49f;c.elements[5].visible=true;
        c.scale=1.2f;c.lsGain=1.4f;c.rsDead=.16f;c.rsFloat=false;
        Config copy=Config.decode(c.encode());check(c.encode().equals(copy.encode()),"config round trip");
        check(Config.decode("bad").elements[0].visible,"invalid data defaults");
        check(Config.decode("UDBTOUCH 3 0.72").elements[id("TAKE")].visible,"legacy profile not imported");
        c.scale=1;c.lsFloat=c.rsFloat=false;c.lsGain=c.rsGain=1;c.lsDead=c.rsDead=.08f;
        Element[] l=layout(c);ControlState s=new ControlState();
        check(!s.press(1,id("JAB"),0,0,100,false,true),"disabled action");
        int a=id("A");check(s.press(1,a,0,0,100,true,true),"press A");s.release(1);
        check(s.output(l,2,140,true,c).buttons()==1,"minimum hold");
        check(s.output(l,2,185,true,c).buttons()==0,"release");
        s.press(1,id("LT"),0,0,200,true,true);s.press(2,id("RB"),0,0,200,true,true);
        Output o=s.output(l,2,200,true,c);check(o.lt()==1&&o.buttons()==0x400,"trigger split and multi-touch");s.clear();
        s.press(1,id("1-2 H"),0,0,1000,true,true);s.release(1);
        check(s.output(l,2,1000,true,c).buttons()==4,"combo jab");
        check(s.output(l,2,1100,true,c).buttons()==0,"combo gap");
        check(s.output(l,2,1165,true,c).buttons()==8,"combo cross");
        check(s.output(l,2,1265,true,c).buttons()==0,"combo gap 2");
        check(s.output(l,2,1330,true,c).buttons()==0x204,"combo hook");
        check(s.output(l,2,1430,true,c).buttons()==0,"combo final gap");
        check(s.output(l,2,1495,true,c).buttons()==0&&!s.busy(1495),"finite combo complete");
        s.press(1,id("TRANS"),0,0,2000,true,false);s.release(1);
        o=s.output(l,2,2000,true,c);check(o.rx==0&&o.ry==-1,"arc start");
        o=s.output(l,2,2055,true,c);check(o.rx<-.7f&&o.ry<-.7f,"mirrored diagonal");
        o=s.output(l,2,2110,true,c);check(o.rx==-1&&o.ry==0,"arc finish");
        check(s.output(l,2,2165,true,c).rx==0,"arc neutral");
        s.press(1,id("REV"),0,0,3000,true,true);s.release(1);
        check(s.output(l,2,3000,true,c).rx==-1,"reversal start");
        s.press(2,RS,l[RS].x+l[RS].r/2,l[RS].y,3001,true,true);
        check(s.output(l,2,3001,true,c).rx>.9f&&s.seq==null,"manual stick cancels arc");
        s.clear();
        s.press(3,id("BODY P"),0,0,4000,true,true);
        check(s.output(l,2,4000,true,c).buttons()==4,"first alternate");s.clear();
        s.press(3,id("BODY P"),0,0,4200,true,true);
        check(s.output(l,2,4200,true,c).buttons()==8,"second alternate");s.clear();
        check(!s.busy(4200),"cancel clears");
        // All six sequence controls fully complete; all other mapped controls yield valid signals.
        for(int i=0;i<ALL.length;i++){
            if(ALL[i].kind==STICK)continue;
            s.clear();s.press(1,i,l[i].x,l[i].y,5000,true,true);
            o=s.output(l,2,5000,true,c);
            check((o.mask&~0x307fdf)==0,"known emitter mask: "+ALL[i].label);
            check(o.mask!=0||Math.abs(o.rx)+Math.abs(o.ry)>0||ALL[i].seq.length>0,"nonempty map: "+ALL[i].label);
            s.release(1);for(int t=5100;t<6000;t+=100)s.output(l,2,t,true,c);
            check(!s.busy(6000),"no stuck actions: "+ALL[i].label);
        }
        // Every split directional action selects both horizontally mirrored inputs.
        for(int i:new int[]{28,29,30,38,39,43,45})for(boolean right:new boolean[]{false,true}){
            s.clear();Element e=l[i];float x=e.x+(right?1:-1)*e.r*.6f/2;
            check(hit(l,x,e.y,2)>=0,"direction hit");
            boolean selected=actionDirection(i,x,e,2,!right);
            check(selected==right,"direction split "+ALL[i].label);
            check(actionDirection(i,e.x,e,2,right)==right,"center direction fallback");
            s.press(1,i,x,e.y,7000,true,selected);s.release(1);
            o=s.output(l,2,7000,true,c);
            if(i==43){s.output(l,2,7055,true,c);o=s.output(l,2,7110,true,c);}
            if(i==45){check(o.rx==(right?-1:1),"reversal opposing start");o=s.output(l,2,7055,true,c);}
            check(o.rx==(right?1:-1),"mirror endpoint "+ALL[i].label);
            if(i==28||i==30||i==38)check(o.lt()==1,"takedown trigger");
            s.clear();check(s.output(l,2,7200,true,c).rx==0,"neutral after clear");
        }
        // Fast direction changes must not retain an old opposite pulse.
        s.press(1,28,0,0,7300,true,true);s.release(1);
        s.press(2,29,0,0,7320,true,false);s.release(2);
        o=s.output(l,2,7320,true,c);check(o.rx==-1&&o.lt()==0,"new direction wins");
        s.clear();
        // Floating origin, independent gain/dead zone, full-range clamp, and release.
        c.lsFloat=c.rsFloat=true;c.lsGain=1;c.rsGain=1.6f;c.lsDead=.08f;c.rsDead=.20f;
        Element left=l[LS],right=l[RS];
        float lx=left.x+left.r*.25f/2,rx=right.x-right.r*.25f/2;
        s.press(10,LS,lx,left.y,8000,true,true);s.press(11,RS,rx,right.y,8000,true,true);
        o=s.output(l,2,8000,true,c);check(o.lx==0&&o.rx==0,"floating starts neutral");
        s.move(10,lx+left.r*.15f/2,left.y);s.move(11,rx+right.r*.15f/2,right.y);
        o=s.output(l,2,8010,true,c);check(o.lx>0&&o.rx==0,"independent dead zone");
        s.move(10,lx+left.r*.5f/2,left.y);s.move(11,rx+right.r*.5f/2,right.y);
        o=s.output(l,2,8020,true,c);check(o.rx>o.lx&&o.lx>.4f,"independent gain");
        s.move(10,lx-left.r*3/2,left.y);s.move(11,rx,right.y-right.r*3);
        o=s.output(l,2,8030,true,c);check(o.lx<-.999f&&o.ry<-.999f,"full range both axes");
        s.release(10);s.release(11);o=s.output(l,2,8040,true,c);check(o.lx==0&&o.ry==0,"stick neutral after release");
        c.reset();check(c.elements[id("TAKE")].visible&&!c.elements[id("REV")].visible,"reset requested layout");
        float aspect=2048f/930;
        Element[] requested=c.effective(aspect,false,true);
        for(int id:new int[]{28,29,38}){
            Element e=requested[id];
            for(int direction:new int[]{-1,1}){
                float x=e.x+direction*.54f*e.r/aspect,y=e.y+.52f*e.r;
                check(hit(requested,x,y,aspect)==id,"visible arrow hit "+ALL[id].label);
            }
        }
        System.out.println("PASS: 17 default / 46 available controls; all mappings; persistence; 7 mirrored actions; rapid direction switch; independent stick tuning; release.");
    }
}
