// SPDX-License-Identifier: GPL-3.0-or-later
package dev.rexglue.app.udb;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.File;
import java.io.IOException;

/** A lightweight in-activity overlay. It never changes SDL window focus or pauses the renderer. */
final class PortMenu {
    interface Actions {
        boolean padReady();
        void resume();
        void pause();
        void controls();
        void nativeSettings();
        boolean requestClose();
        int closeStatus();
    }
    private final Activity activity;
    private final Actions actions;
    final FrameLayout layer;
    private final LinearLayout panel;
    private String page="main";
    private boolean open=false,closing=false;
    private int generation=0;
    PortMenu(Activity a,Actions callbacks){
        activity=a;actions=callbacks;
        layer=new FrameLayout(a);
        layer.setBackgroundColor(0x99070a10);layer.setClickable(true);
        layer.setOnClickListener(v->{if(!closing)actions.resume();});
        int width=Math.min(Launcher.dp(a,370),Math.round(a.getResources().getDisplayMetrics().widthPixels*.65f));
        ScrollView scroll=new ScrollView(a);
        scroll.setBackgroundColor(0xff11141b);scroll.setFillViewport(true);scroll.setClickable(true);
        panel=Launcher.column(a,16);scroll.addView(panel);
        layer.addView(scroll,new FrameLayout.LayoutParams(width,-1,Gravity.RIGHT));
        layer.setVisibility(View.GONE);
    }
    boolean isOpen(){return open;}
    void show(){
        if(open)return;
        open=true;closing=false;generation++;page="main";
        draw();
        layer.animate().cancel();layer.setAlpha(0f);layer.setVisibility(View.VISIBLE);
        layer.animate().alpha(1f).setDuration(140).start();
    }
    void hide(){
        generation++;open=false;closing=false;layer.animate().cancel();layer.setAlpha(1);layer.setVisibility(View.GONE);
    }
    void back(){
        if(!open)return;
        if(closing)return;
        if(page.equals("main"))actions.resume();else showPage("main");
    }
    private void showPage(String name){page=name;draw();}
    private void heading(String title,String subtitle){
        Launcher.add(activity,panel,Launcher.text(activity,title,24,Launcher.INK,true),0);
        if(!subtitle.isEmpty())Launcher.add(activity,panel,Launcher.text(activity,subtitle,12,Launcher.MUTE,false),5);
    }
    private Button row(String label,boolean primary,Runnable callback){
        Button b=Launcher.button(activity,label,primary,callback);
        b.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);b.setPadding(Launcher.dp(activity,14),0,Launcher.dp(activity,10),0);
        Launcher.add(activity,panel,b,8);return b;
    }
    private void draw(){
        panel.removeAllViews();
        switch(page){
            case "cheats":cheats();break;
            case "quit":quit();break;
            default:
                heading("GAME MENU","Dream Battle • The game continues behind this menu");
                row("Resume game",true,actions::resume);
                if(actions.padReady()){
                    row("Pause / Start",false,actions::pause);
                    row("Touch controls",false,actions::controls);
                    row("Engine settings",false,actions::nativeSettings);
                }
                row("Offline cheats",false,()->showPage("cheats"));
                row("Exit game",false,()->showPage("quit"));
                break;
        }
    }
    private void cheats(){
        heading("OFFLINE CHEATS","Saved settings for the next launch. For immediate changes, open Engine settings → Unlocks.");
        File folder=Launcher.find(activity);
        if(folder==null){Launcher.add(activity,panel,Launcher.text(activity,"Game folder unavailable.",14,Launcher.MUTE,false),8);}
        else{
            ConfigStore config=new ConfigStore(new File(folder,"ufc3.toml"));
            for(Options.Row opt:Options.CHEATS){
                String raw=null;boolean readable=true;
                try{raw=config.get(opt.key);}catch(IOException ex){readable=false;}
                final boolean on="true".equals(raw);
                final boolean known=readable&&(raw==null||"true".equals(raw)||"false".equals(raw));
                Launcher.add(activity,panel,Launcher.text(activity,opt.name,14,Launcher.INK,true),10);
                Launcher.add(activity,panel,Launcher.text(activity,opt.description,12,Launcher.MUTE,false),2);
                Button toggle=row(known?(on?"ON   ·   Tap to disable":"OFF   ·   Tap to enable"):"Unavailable",on,()->{});
                toggle.setOnClickListener(v->{
                    if(!known)return;
                    try{
                        // Re-read immediately before saving; never silently change a live flag.
                        String current=config.get(opt.key);
                        if(current!=null&&!current.equals("true")&&!current.equals("false"))throw new IOException("Unrecognized value");
                        boolean next=!"true".equals(current);
                        config.set(opt.key,Boolean.toString(next));
                        toggle.setText(next?"ON   ·   Tap to disable":"OFF   ·   Tap to enable");
                        Launcher.style(activity,toggle,next);
                        Toast.makeText(activity,"Saved for next launch",Toast.LENGTH_SHORT).show();
                    }catch(IOException e){Toast.makeText(activity,"Not changed: "+e.getMessage(),Toast.LENGTH_LONG).show();}
                });
                toggle.setEnabled(known);
            }
        }
        if(actions.padReady())row("Live cheats · Engine settings → Unlocks",false,actions::nativeSettings);
        row("Back",false,()->showPage("main"));
    }
    private void quit(){
        heading("EXIT GAME","Finish any ongoing save before exiting. The port requests the engine's normal window close; it does not force-stop the process.");
        row("Cancel",false,()->showPage("main"));
        row("Exit game",true,()->{
            if(closing)return;
            closing=actions.requestClose();
            if(!closing){failedClose();return;}
            final int request=++generation;
            panel.removeAllViews();heading("CLOSING GAME","Waiting for the engine. Do not force-stop during a save.");
            pollClose(request,0);
        });
    }
    private void pollClose(int token,int ticks){
        if(!open||token!=generation||activity.isFinishing()||activity.isDestroyed())return;
        int status=actions.closeStatus();
        if(status<0||ticks>=24){failedClose();return;}
        // Engine can defer closing while a save completes. Never kill or repeatedly post the event.
        layer.postDelayed(()->pollClose(token,ticks+1),1000);
    }
    private void failedClose(){
        closing=false;generation++;
        panel.removeAllViews();
        heading("EXIT REQUEST","If the engine did not close, use its own Settings → Quit game. No forced exit was attempted.");
        if(actions.padReady())row("Open native Quit menu",true,actions::nativeSettings);
        else Launcher.add(activity,panel,Launcher.text(activity,"With original controls, press Back + Start together or F4 on a keyboard, then choose Quit game.",13,Launcher.MUTE,false),12);
        row("Resume game",false,actions::resume);
    }
}
