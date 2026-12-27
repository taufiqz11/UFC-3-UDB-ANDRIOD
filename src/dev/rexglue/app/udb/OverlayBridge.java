// SPDX-License-Identifier: GPL-3.0-or-later
package dev.rexglue.app.udb;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;
import io.github.fncreborn.android.TouchControls;

/** Port menu and input adapter layered over the existing SDL view. */
public final class OverlayBridge {
    private static final String TAG="DreamPort";
    private static native int start();
    private static native void submit(int buttons,float lx,float ly,float rx,float ry,float lt,float rt);
    private static native void stop();
    private static native boolean requestWindowClose();
    private static native int windowCloseStatus();
    private static Session active;
    private OverlayBridge(){}
    public static void attach(Activity a){
        if(active!=null)active.dispose();
        boolean loaded=false;
        try{System.loadLibrary("udb_pad");loaded=true;}
        catch(UnsatisfiedLinkError e){Log.e(TAG,"Adapter load failed",e);}
        active=new Session(a,loaded,a.getIntent().getBooleanExtra("udb_v41",false));
        active.begin();
    }
    public static void detach(Activity a){
        if(active!=null&&active.activity==a){Session s=active;active=null;s.dispose();}
    }
    /** Hook overrides inherited SDLActivity key dispatch, preserving all other keys. */
    public static boolean handleKey(Activity a,KeyEvent event){
        if(active==null||active.activity!=a)return false;
        int key=event.getKeyCode();
        if(key!=KeyEvent.KEYCODE_ESCAPE&&key!=KeyEvent.KEYCODE_BACK)return false;
        if(event.getAction()==KeyEvent.ACTION_UP&&!event.isCanceled())active.back();
        return true;
    }
    /** Legacy Android back is enabled specifically for this overlay. */
    public static boolean handleBack(Activity a){
        if(active==null||active.activity!=a)return false;
        active.back();return true;
    }
    private static void warn(Activity a,String message){Toast.makeText(a,message,Toast.LENGTH_LONG).show();}
    private static final class Session implements View.OnAttachStateChangeListener,PortMenu.Actions {
        final Activity activity;
        final Handler ui=new Handler(Looper.getMainLooper());
        final TouchControls view;
        final PortMenu menu;
        final boolean loaded;
        boolean ready,closed,pulseActive;
        int attempts=0;
        Session(Activity a,boolean loaded,boolean useEnhanced){
            activity=a;this.loaded=loaded;
            view=useEnhanced&&loaded?new TouchControls(a,false,(b,lx,ly,rx,ry,lt,rt)->{
                if(ready&&!closed&&!pulseActive&&!menuOpen())submit(b,lx,ly,rx,ry,lt,rt);
            }):null;
            menu=new PortMenu(a,this);
            if(view!=null)view.setHostMenu(this::openMenu);
            if(useEnhanced&&!loaded)warn(a,"Enhanced pad unavailable. Relaunch with original controls.");
        }
        boolean menuOpen(){return menu!=null&&menu.isOpen();}
        void begin(){
            if(view!=null){
                view.setVisibility(View.INVISIBLE);view.addOnAttachStateChangeListener(this);
                activity.addContentView(view,new FrameLayout.LayoutParams(-1,-1));ui.post(poll);
            }
            // A hidden overlay is present with either controller mode and consumes no game touches until opened.
            activity.addContentView(menu.layer,new FrameLayout.LayoutParams(-1,-1));
        }
        final Runnable poll=new Runnable(){@Override public void run(){
            if(closed||activity.isFinishing()||activity.isDestroyed())return;
            int result=start();
            if(result==1){ready=true;submit(0,0,0,0,0,0,0);restoreVisibility();Log.i(TAG,"Virtual gamepad connected");}
            else if(result==0&&attempts++<300)ui.postDelayed(this,100);
            else warn(activity,result==-2?"SDL header/runtime version mismatch. Relaunch with original controls.":"Touch gamepad unavailable. Relaunch with original controls.");
        }};
        final Runnable releasePulse=()->{
            if(closed||!ready)return;
            submit(0,0,0,0,0,0,0);pulseActive=false;restoreVisibility();
        };
        void clearPad(){
            ui.removeCallbacks(releasePulse);pulseActive=false;
            if(view!=null)view.releaseAll();
            if(ready)submit(0,0,0,0,0,0,0);
        }
        void restoreVisibility(){
            if(view!=null)view.setVisibility(ready&&!menuOpen()&&!pulseActive?View.VISIBLE:View.INVISIBLE);
        }
        void openMenu(){
            if(closed||activity.isFinishing())return;
            clearPad();menu.show();restoreVisibility();
        }
        void back(){
            if(closed)return;
            if(menu.isOpen()){menu.back();return;}
            if(view!=null&&view.backFromTools())return;
            openMenu();
        }
        @Override public boolean padReady(){return ready&&!closed;}
        @Override public void resume(){
            if(closed)return;
            menu.hide();clearPad();restoreVisibility();
        }
        @Override public void controls(){resume();if(view!=null&&ready)view.openTools();}
        void pulse(int mask){
            if(!padReady())return;
            resume();pulseActive=true;restoreVisibility();
            submit(mask,0,0,0,0,0,0);ui.postDelayed(releasePulse,180);
        }
        @Override public void pause(){pulse(1<<6);} // SDL_GAMEPAD_BUTTON_START
        @Override public void nativeSettings(){pulse((1<<4)|(1<<6));} // engine's Back+Start
        @Override public boolean requestClose(){clearPad();return loaded&&requestWindowClose();}
        @Override public int closeStatus(){return loaded?windowCloseStatus():-1;}
        void dispose(){
            if(closed)return;
            ui.removeCallbacks(poll);clearPad();closed=true;menu.hide();
            if(ready){stop();ready=false;}
        }
        @Override public void onViewAttachedToWindow(View v){}
        @Override public void onViewDetachedFromWindow(View v){dispose();}
    }
}
