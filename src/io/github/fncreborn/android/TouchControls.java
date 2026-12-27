// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fncreborn.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;
import java.util.ArrayList;
import static io.github.fncreborn.android.Catalog.*;
import static io.github.fncreborn.android.ControlState.*;

/** All controls and settings live in the existing View; no separate windows or scene captures. */
public final class TouchControls extends View {
    public interface Listener { void onPadState(int buttons,float lx,float ly,float rx,float ry,float lt,float rt); }
    private static final int NONE=0, HOME=1, LIST=2, GLOBAL=3, CONTROL=4, STICKS=5;
    private final Listener listener;
    private final SharedPreferences prefs;
    private final boolean vibrate;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final CombatIcon art=new CombatIcon();
    private final ControlState input=new ControlState();
    private Config config;
    private String backup;
    private int panel=NONE;
    private boolean editing,hidden,scheduled,attached,internalEditor,swallowGesture;
    private Runnable opacityListener,hostMenu;
    private int selected=-1,editPointer=-1,panelPointer=-1;
    private float touchX,touchY,originX,originY,pinchStart,originRadius;
    private boolean moved,pinched;
    private Output last=new Output();
    private final RectF layoutBox=new RectF(),settingsTab=new RectF(),modeTab=new RectF();
    private final RectF drawer=new RectF(),drawerClose=new RectF(),drawerBack=new RectF(),viewport=new RectF();
    private float scroll=0,maxScroll=0,rowHeight=0,panelDownX,panelDownY,scrollOrigin;
    private int panelDownRow=-1;private boolean panelDragged;private Row activeSlider;
    private final ArrayList<Row> rows=new ArrayList<>();
    private static final class Row {
        final String title,sub;final int icon;final Runnable click,detail;final boolean toggle;final float value,min,max;final Value change;
        Row(String t,String s,int icon,Runnable click,Runnable detail,boolean toggle,float value,float min,float max,Value change){
            title=t;sub=s;this.icon=icon;this.click=click;this.detail=detail;this.toggle=toggle;this.value=value;this.min=min;this.max=max;this.change=change;
        }
    }
    private interface Value{void set(float v);}
    public TouchControls(Context context,boolean vibrate,Listener listener){
        super(context);this.vibrate=vibrate;this.listener=listener;
        prefs=context.getSharedPreferences("udb_dream_touch_v41",Context.MODE_PRIVATE);
        config=Config.decode(prefs.getString("layout_v41_single",""));
        setFocusable(false);setWillNotDraw(false);
    }
    private long now(){return SystemClock.uptimeMillis();}
    private float w(){return Math.max(1,getWidth());}
    private float h(){return Math.max(1,getHeight());}
    private float aspect(){return w()/h();}
    private float dp(float n){return n*getResources().getDisplayMetrics().density;}
    private boolean allow(){return config.actions;}
    private Element[] layout(){return config.effective(aspect(),editing,allow());}
    private void toast(String s){Toast.makeText(getContext(),s,Toast.LENGTH_SHORT).show();}
    private void persist(){prefs.edit().putString("layout_v41_single",config.encode()).apply();}
    private void changed(){clearInput();if(!editing)persist();invalidate();}
    public void beginPreviewEdit(){internalEditor=true;setEditing(true);}
    public void commitPreview(){saveLayout();setEditing(false);clearInput();}
    public void releaseAll(){clearInput();}
    /** Installed only for the live Dream overlay, not the launcher preview. */
    public void setHostMenu(Runnable action){hostMenu=action;invalidate();}
    public void openTools(){if(!editing)open(HOME);}
    public boolean backFromTools(){
        if(panel!=NONE){open(NONE);return true;}
        if(editing){if(backup!=null)config=Config.decode(backup);setEditing(false);return true;}
        return false;
    }
    void saveLayout(){persist();backup=config.encode();}
    void resetLayout(){config.reset();changed();}
    boolean isEditing(){return editing;}
    void setEditing(boolean on){
        if(on==editing)return;
        clearInput();editing=on;selected=-1;editPointer=-1;panel=NONE;scroll=0;
        if(on){backup=config.encode();hidden=false;}
        else internalEditor=false;
        invalidate();
    }
    void setOpacityListener(Runnable r){opacityListener=r;}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();attached=true;}
    @Override protected void onDetachedFromWindow(){attached=false;clearInput();super.onDetachedFromWindow();}
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(!focus)clearInput();}
    @Override protected void onVisibilityChanged(View v,int visibility){
        super.onVisibilityChanged(v,visibility);
        if(input!=null&&visibility!=VISIBLE)clearInput();
    }
    private void emit(Output o){
        if(o.mask!=last.mask||o.lx!=last.lx||o.ly!=last.ly||o.rx!=last.rx||o.ry!=last.ry){
            if(listener!=null)listener.onPadState(o.buttons(),o.lx,o.ly,o.rx,o.ry,o.lt(),o.rt());
            last=o;
        }
    }
    private void clearInput(){input.clear();removeCallbacks(frame);scheduled=false;emit(new Output());invalidate();}
    private final Runnable frame=()->{scheduled=false;tick();};
    private void tick(){
        if(editing||hidden||panel!=NONE||!attached||!hasWindowFocus()){clearInput();return;}
        long t=now();emit(input.output(layout(),aspect(),t,allow(),config));invalidate();
        if(input.busy(t)&&!scheduled){scheduled=true;postOnAnimation(frame);}
    }
    private void open(int p){clearInput();panel=p;scroll=0;activeSlider=null;panelPointer=-1;panelDownRow=-1;editPointer=-1;invalidate();}
    private int color(int rgb,float opacity){return (Math.round(255*clamp(opacity,0,1,1))<<24)|(rgb&0xffffff);}
    private void centered(Canvas c,String s,float x,float y,float size,float alpha,int rgb,boolean bold){
        paint.setShader(null);paint.setStyle(Paint.Style.FILL);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(size);
        paint.setTypeface(bold?android.graphics.Typeface.DEFAULT_BOLD:android.graphics.Typeface.DEFAULT);
        paint.setColor(color(rgb,alpha));c.drawText(s,x,y-(paint.ascent()+paint.descent())/2,paint);
    }
    private void left(Canvas c,String s,float x,float y,float size,int rgb,boolean bold,float max){
        paint.setShader(null);paint.setStyle(Paint.Style.FILL);paint.setTextAlign(Paint.Align.LEFT);paint.setTypeface(bold?android.graphics.Typeface.DEFAULT_BOLD:android.graphics.Typeface.DEFAULT);
        paint.setColor(rgb);paint.setTextSize(size);
        if(max>0&&paint.measureText(s)>max)paint.setTextSize(Math.max(dp(8),size*max/paint.measureText(s)));
        c.drawText(s,x,y-(paint.ascent()+paint.descent())/2,paint);
    }
    private void fill(Canvas c,RectF r,int color,float round){paint.setShader(null);paint.setStyle(Paint.Style.FILL);paint.setColor(color);c.drawRoundRect(r,round,round,paint);}
    private void bar(Canvas c,RectF r,String label,boolean accent){
        fill(c,r,accent?0xdd274e49:0xdd192630,dp(5));
        paint.setColor(accent?0xffa5f1c9:0xff8c9eac);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1));c.drawRoundRect(r,dp(5),dp(5),paint);
        centered(c,label,r.centerX(),r.centerY(),dp(10),1,Color.WHITE,true);
    }
    private void setBars(){
        layoutBox.setEmpty();settingsTab.setEmpty();modeTab.setEmpty();
        if(editing){layoutBox.set(dp(8),dp(8),dp(8)+dp(78),dp(40));}
        else {
            // Only a small bottom-center handle is present in gameplay; no top overlay toolbar.
            float half=dp(25);
            settingsTab.set(w()/2-half,h()-dp(20),w()/2+half,h()-dp(2));
            if(!hidden)modeTab.set(w()/2-half-dp(65),h()-dp(20),w()/2-half-dp(4),h()-dp(2));
        }
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);setBars();
        if(!hidden||editing){
            Element[] l=layout();long t=now();
            // Sticks behind buttons. Hit testing uses identical effective geometry.
            for(int pass=0;pass<2;pass++)for(int i=0;i<l.length;i++){
                Element e=l[i];if(!e.visible||(pass==0)!=(ALL[i].kind==STICK))continue;
                float x=e.x*w(),y=e.y*h(),r=e.r*h(),a=config.opacity*e.opacity;
                if(editing)a=Math.max(a,.6f);
                boolean active=input.active(i,t);float dx=0,dy=0;
                if(ALL[i].kind==STICK&&!editing){
 dx=i==LS?last.lx:last.rx;dy=i==LS?last.ly:last.ry;
 if(i==LS?config.lsFloat:config.rsFloat)
   for(Finger finger:input.touches.values())if(finger.i==i){x=finger.startX*w();y=finger.startY*h();break;}
 }
                art.draw(c,i,x,y,r,a,active,dx,dy);
                if(directional(i)){
                    // Both halves of this icon are genuine opposing directional inputs.
                    float d=r*.54f,sy=y+r*.52f,ss=Math.min(dp(13),r*.40f);
                    centered(c,"◀",x-d,sy,ss,Math.max(a,.55f),0xfff3f8ff,true);
                    centered(c,"▶",x+d,sy,ss,Math.max(a,.55f),0xfff3f8ff,true);
                }
                if(i==selected&&editing){paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(0xfff8d68b);c.drawCircle(x,y,r+dp(3),paint);}
                if((config.names||editing)&&(ALL[i].kind==ACTION||ALL[i].kind==STICK||i==15||i==44)){
                    String label=ALL[i].label;float size=Math.min(dp(11),r*.34f);
                    paint.setTextSize(size);paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                    size*=Math.min(1,r*2/Math.max(1,paint.measureText(label)));
                    centered(c,label,x,Math.min(h()-dp(5),y+r+size*.76f),size,a,0xfff7fbff,true);
                }
            }
        }
        if(editing)bar(c,layoutBox,"EDIT TOOLS",true);
        else {
            fill(c,settingsTab,0x9918242d,dp(7));
            centered(c,hidden?"SHOW":hostMenu!=null?"ESC":"•••",settingsTab.centerX(),settingsTab.centerY(),dp(10),.9f,0xffdce7ed,true);
            if(!hidden){fill(c,modeTab,0x9918242d,dp(7));centered(c,config.actions?"FIGHT":"MENU",modeTab.centerX(),modeTab.centerY(),dp(9),.9f,0xffdce7ed,true);}
        }
        if(panel!=NONE)drawPanel(c);
    }

    private void row(String t,String s,Runnable click){rows.add(new Row(t,s,-1,click,null,false,0,0,0,null));}
    private void toggle(String t,String s,boolean on,Runnable click){rows.add(new Row(t,s,-1,click,null,true,on?1:0,0,1,null));}
    private void slider(String name,float value,float min,float max,String suffix,Value setter){
        rows.add(new Row(name,Math.round(value*100)+suffix,-1,null,null,false,value,min,max,setter));
    }
    private String heading(){
        switch(panel){case HOME:return editing?"Edit layout":"Touch controls";case LIST:return "Add / remove controls";
            case GLOBAL:return "Appearance";case CONTROL:return selected<0?"Control":ALL[selected].name;case STICKS:return "Stick tuning";default:return "";}
    }
    private void buildRows(){
        rows.clear();
        if(panel==HOME){
            if(!editing)row("Edit layout","Drag and pinch controls",()->{internalEditor=true;setEditing(true);open(NONE);});
            else {
                row("Return to canvas","Continue moving controls",()->open(NONE));
                row("Save layout","Keep changes and return to game",()->{saveLayout();if(internalEditor)setEditing(false);else open(NONE);toast("Layout saved");});
            }
            row("Add / remove controls","Choose from all 46 controls",()->open(LIST));
            row("Stick tuning","Independent LS / RS sensitivity",()->open(STICKS));
            row("Appearance","Global size, opacity and labels",()->open(GLOBAL));
            toggle("Fight / Menu mode",config.actions?"Fight — special actions enabled":"Menu — standard controls only",config.actions,()->{config.actions=!config.actions;changed();});
            toggle("Center-tap direction",config.right?"Right — tap either half to override":"Left — tap either half to override",config.right,()->{config.right=!config.right;changed();});
            if(editing){
                row("Reset layout","Restore your 17-control default",()->{resetLayout();open(NONE);});
                row("Cancel changes","Restore the layout from before editing",()->{config=Config.decode(backup);if(internalEditor)setEditing(false);else open(NONE);invalidate();});
            }else{
                row("Hide all controls","Tap SHOW at the bottom to restore",()->{hidden=true;open(NONE);});
            }
        }else if(panel==LIST){
            for(int j=0;j<ALL.length;j++){final int i=j;Element e=config.elements[i];
                rows.add(new Row(ALL[i].name,ALL[i].kind==ACTION?"Offline combat move":ALL[i].kind==STICK?"Analog stick":"Controller input",i,
                    ()->{e.visible=!e.visible;changed();},()->{selected=i;open(CONTROL);},true,e.visible?1:0,0,1,null));
            }
        }else if(panel==GLOBAL){
            slider("Global opacity",config.opacity,.12f,1,"%",v->{config.opacity=v;changed();});
            slider("Global size",config.scale,.65f,1.5f,"%",v->{config.scale=v;changed();});
            toggle("Show names","Show labels below combat icons",config.names,()->{config.names=!config.names;changed();});
        }else if(panel==STICKS){
            slider("Left sensitivity",config.lsGain,.55f,2,"%",v->{config.lsGain=v;changed();});
            slider("Left dead zone",config.lsDead,0,.30f,"%",v->{config.lsDead=v;changed();});
            toggle("Left floating origin","Start neutral wherever touched",config.lsFloat,()->{config.lsFloat=!config.lsFloat;changed();});
            slider("Right sensitivity",config.rsGain,.55f,2,"%",v->{config.rsGain=v;changed();});
            slider("Right dead zone",config.rsDead,0,.30f,"%",v->{config.rsDead=v;changed();});
            toggle("Right floating origin","Start neutral wherever touched",config.rsFloat,()->{config.rsFloat=!config.rsFloat;changed();});
            row("Reset stick tuning","115% sensitivity, 8% dead zone",()->{config.resetSticks();changed();});
        }else if(panel==CONTROL&&selected>=0){
            final Element e=config.elements[selected];
            toggle("Visible","Show in the single layout",e.visible,()->{e.visible=!e.visible;changed();});
            slider("Size",e.r,.025f,.19f,"% of H",v->{e.r=v;changed();});
            slider("Opacity",e.opacity,.12f,1,"%",v->{e.opacity=v;changed();});
            slider("Horizontal position",e.x,0,1,"%",v->{e.x=v;changed();});
            slider("Vertical position",e.y,0,1,"%",v->{e.y=v;changed();});
            row("Return to canvas","Close settings and continue",()->open(NONE));
        }
    }
    private void drawPanel(Canvas c){
        buildRows();
        float width=Math.min(w()*.62f,dp(365)),inset=dp(8);
        drawer.set(w()-width-inset,inset,w()-inset,h()-inset);
        float header=Math.min(dp(58),drawer.height()*.22f);
        drawerClose.set(drawer.right-dp(46),drawer.top+dp(6),drawer.right-dp(6),drawer.top+dp(39));
        drawerBack.set(drawer.left+dp(5),drawer.top+dp(6),drawer.left+dp(40),drawer.top+dp(39));
        viewport.set(drawer.left+dp(6),drawer.top+header,drawer.right-dp(6),drawer.bottom-dp(5));
        rowHeight=dp(58);maxScroll=Math.max(0,rows.size()*rowHeight-viewport.height());scroll=clamp(scroll,0,maxScroll,0);
        paint.setStyle(Paint.Style.FILL);paint.setColor(0x6c07090c);c.drawRect(0,0,w(),h(),paint);
        fill(c,drawer,0xff101923,dp(10));paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1.4f));paint.setColor(0xff4b6976);c.drawRoundRect(drawer,dp(10),dp(10),paint);
        left(c,heading(),drawer.left+dp(panel==HOME?17:46),drawer.top+dp(24),dp(16),0xffedf2f8,true,drawer.width()-dp(94));
        if(panel!=HOME)bar(c,drawerBack,"‹",false);
        bar(c,drawerClose,"×",false);
        c.save();c.clipRect(viewport);
        for(int i=0;i<rows.size();i++){
            float top=viewport.top+i*rowHeight-scroll,bottom=top+rowHeight;if(bottom<viewport.top||top>viewport.bottom)continue;
            Row r=rows.get(i);RectF rect=new RectF(viewport.left,top+dp(2),viewport.right,bottom-dp(2));
            fill(c,rect,0xff1a2733,dp(5));
            float x=rect.left+dp(12);
            if(r.icon>=0){art.draw(c,r.icon,x+dp(18),rect.centerY(),dp(20),1,false,0,0);x+=dp(48);}
            float remain=rect.right-x-dp(r.toggle?56:12);
            if(r.change!=null){
                left(c,r.title,x,top+dp(13),dp(12),0xffe7eff5,true,remain-dp(30));
                centered(c,r.sub,rect.right-dp(35),top+dp(13),dp(10),1,0xffa0b7c4,false);
                float x1=rect.left+dp(13),x2=rect.right-dp(13),cy=top+dp(38);
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeWidth(dp(5));paint.setColor(0xff3d5161);c.drawLine(x1,cy,x2,cy,paint);
                float tx=x1+(x2-x1)*(r.value-r.min)/(r.max-r.min);
                paint.setColor(0xff88c6ab);c.drawLine(x1,cy,tx,cy,paint);paint.setStyle(Paint.Style.FILL);paint.setColor(0xffdcebe6);c.drawCircle(tx,cy,dp(7),paint);
            }else{
                left(c,r.title,x,top+dp(18),dp(13),0xffe9f0f6,true,remain);
                left(c,r.sub,x,top+dp(36),dp(9.5f),0xffa8b9c8,false,remain);
                if(r.toggle){
                    RectF chip=new RectF(rect.right-dp(52),rect.centerY()-dp(13),rect.right-dp(8),rect.centerY()+dp(13));
                    fill(c,chip,r.value>0?0xff28614d:0xff394650,dp(6));centered(c,r.value>0?"ON":"OFF",chip.centerX(),chip.centerY(),dp(10),1,r.value>0?0xffb9f5cf:0xffc4cdd3,true);
                }
            }
        }
        c.restore();
        if(maxScroll>0){
            float th=Math.max(dp(20),viewport.height()*viewport.height()/(viewport.height()+maxScroll));
            float y=viewport.top+(viewport.height()-th)*scroll/maxScroll;
            fill(c,new RectF(drawer.right-dp(4),y,drawer.right-dp(2),y+th),0xff6bb29e,dp(1));
        }
    }
    private int rowAt(float y){if(rowHeight<=0)return -1;int i=(int)Math.floor((y-viewport.top+scroll)/rowHeight);return i>=0&&i<rows.size()?i:-1;}
    private void slide(Row r,float x){
        float left=viewport.left+dp(13),right=viewport.right-dp(13);
        float fraction=clamp((x-left)/Math.max(1,right-left),0,1,0);
        r.change.set(r.min+(r.max-r.min)*fraction);invalidate();
    }
    private boolean panelTouch(MotionEvent e){
        int a=e.getActionMasked(),i=e.getActionIndex(),id=e.getPointerId(i);float x=e.getX(i),y=e.getY(i);
        if(a==MotionEvent.ACTION_DOWN){
            if(drawerClose.contains(x,y)){swallowGesture=true;open(NONE);return true;}
            if(panel!=HOME&&drawerBack.contains(x,y)){swallowGesture=true;open(panel==CONTROL?LIST:HOME);return true;}
            if(!drawer.contains(x,y)){swallowGesture=true;open(NONE);return true;}
            panelPointer=id;panelDownX=x;panelDownY=y;scrollOrigin=scroll;panelDragged=false;activeSlider=null;
            panelDownRow=viewport.contains(x,y)?rowAt(y):-1;
            if(panelDownRow>=0&&rows.get(panelDownRow).change!=null&&y-(viewport.top+panelDownRow*rowHeight-scroll)>rowHeight*.40f){activeSlider=rows.get(panelDownRow);slide(activeSlider,x);}
        }else if(a==MotionEvent.ACTION_MOVE){
            int k=e.findPointerIndex(panelPointer);if(k>=0){float dx=e.getX(k)-panelDownX,dy=e.getY(k)-panelDownY;
                if(activeSlider!=null)slide(activeSlider,e.getX(k));else if(Math.abs(dy)>dp(6)){panelDragged=true;scroll=clamp(scrollOrigin-dy,0,maxScroll,0);invalidate();}
            }
        }else if(a==MotionEvent.ACTION_UP){
            if(activeSlider!=null)slide(activeSlider,x);
            else if(!panelDragged&&viewport.contains(x,y)&&panelDownRow>=0&&panelDownRow==rowAt(y)&&panelDownRow<rows.size()){
                Row r=rows.get(panelDownRow);if(r.detail!=null&&x<viewport.right-dp(56))r.detail.run();else if(r.click!=null)r.click.run();
            }
            activeSlider=null;panelPointer=-1;panelDownRow=-1;invalidate();
        }else if(a==MotionEvent.ACTION_CANCEL){activeSlider=null;panelPointer=-1;panelDownRow=-1;}
        return true;
    }
    private float span(MotionEvent e){return e.getPointerCount()>=2?(float)Math.hypot(e.getX(0)-e.getX(1),e.getY(0)-e.getY(1)):0;}
    private boolean toolbar(float x,float y){
        if(editing&&!layoutBox.isEmpty()&&layoutBox.contains(x,y)){swallowGesture=true;open(HOME);return true;}
        if(!editing&&!modeTab.isEmpty()&&modeTab.contains(x,y)){swallowGesture=true;config.actions=!config.actions;changed();return true;}
        if(!editing&&!settingsTab.isEmpty()&&settingsTab.contains(x,y)){
            swallowGesture=true;
            if(hidden){hidden=false;clearInput();}else if(hostMenu!=null){clearInput();hostMenu.run();}else open(HOME);
            return true;
        }
        return false;
    }
    private boolean editTouch(MotionEvent e){
        int a=e.getActionMasked(),i=e.getActionIndex();float x=e.getX(i),y=e.getY(i);
        if(a==MotionEvent.ACTION_DOWN){
            if(toolbar(x,y))return true;
            selected=hit(layout(),x/w(),y/h(),aspect());editPointer=e.getPointerId(i);moved=false;pinched=false;pinchStart=0;touchX=x;touchY=y;
            if(selected>=0){Element p=config.elements[selected];originX=p.x;originY=p.y;originRadius=p.r;}
        }else if(a==MotionEvent.ACTION_POINTER_DOWN&&selected>=0&&e.getPointerCount()==2){
            pinchStart=span(e);originRadius=config.elements[selected].r;pinched=true;moved=true;
        }else if(a==MotionEvent.ACTION_MOVE&&selected>=0&&editPointer>=0){
            Element p=config.elements[selected];
            if(pinched){if(e.getPointerCount()>=2&&pinchStart>0)p.r=clamp(originRadius*span(e)/pinchStart,.025f,.19f,.055f);}
            else {int k=e.findPointerIndex(editPointer);if(k>=0){float dx=e.getX(k)-touchX,dy=e.getY(k)-touchY;
                if(Math.hypot(dx,dy)>dp(5))moved=true;if(moved){p.x=clamp(originX+dx/w(),0,1,.5f);p.y=clamp(originY+dy/h(),0,1,.5f);}
            }}
        }else if(a==MotionEvent.ACTION_UP){int old=selected;boolean valid=editPointer>=0&&e.getPointerId(i)==editPointer;editPointer=-1;if(valid&&old>=0&&!moved&&!pinched)open(CONTROL);}
        else if(a==MotionEvent.ACTION_CANCEL){editPointer=-1;selected=-1;}
        invalidate();return true;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        int action=e.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN)swallowGesture=false;
        if(swallowGesture){if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)swallowGesture=false;return true;}
        setBars();
        if(panel!=NONE)return panelTouch(e);
        if(editing)return editTouch(e);
        int a=e.getActionMasked(),i=e.getActionIndex(),id=e.getPointerId(i);float x=e.getX(i),y=e.getY(i);
        if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN){
            if(a==MotionEvent.ACTION_DOWN&&toolbar(x,y))return true;
            if(!hidden){Element[] l=layout();int control=floatingHit(l,x/w(),y/h(),aspect(),config);
                boolean right=control>=0?actionDirection(control,x/w(),l[control],aspect(),config.right):config.right;
                if(input.press(id,control,x/w(),y/h(),now(),allow(),right)&&vibrate)performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            }
        }else if(a==MotionEvent.ACTION_MOVE){
            for(int j=0;j<e.getPointerCount();j++)input.move(e.getPointerId(j),e.getX(j)/w(),e.getY(j)/h());
        }else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_POINTER_UP)input.release(id);
        else if(a==MotionEvent.ACTION_CANCEL){clearInput();return true;}
        tick();return true;
    }
}
