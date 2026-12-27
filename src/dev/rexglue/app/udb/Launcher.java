// SPDX-License-Identifier: GPL-3.0-or-later
package dev.rexglue.app.udb;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import io.github.fncreborn.android.TouchControls;

/** Landscape launcher for the verified stable engine. Settings are opt-in. */
public final class Launcher {
    static final int BG=0xff0c0d11,PANEL=0xff191b22,INK=0xfff1f2f6,MUTE=0xffa2a6b0,ACCENT=0xffe32543,LINE=0xff373b45;
    static final String COFFEE="https://buymeacoffee.com/taufiq11", DISCORD="https://discord.gg/XUmJdzMAr";
    static final String GAME="dev.rexglue.app.ReXActivity", PREF="dream_launcher_v41";
    private Launcher(){}
    static int dp(Activity a,int n){return Math.round(a.getResources().getDisplayMetrics().density*n);}
    private static SharedPreferences prefs(Activity a){return a.getSharedPreferences(PREF,0);}
    private static boolean v41(Activity a){return prefs(a).getBoolean("v41",true);}
    private static List<File> places(Activity a){
        List<File> result=new ArrayList<>();
        if(Environment.isExternalStorageManager()){
            StorageManager sm=a.getSystemService(StorageManager.class);
            if(sm!=null)for(StorageVolume v:sm.getStorageVolumes())if(v.getDirectory()!=null)result.add(new File(v.getDirectory(),"DreamBattle"));
        }
        for(File f:a.getExternalFilesDirs(null))if(f!=null)result.add(f);
        return result;
    }
    private static boolean ready(File f){return new File(f,"assets/default.xex").isFile()&&new File(f,"shader_cache_vk.bin").isFile();}
    static File find(Activity a){for(File f:places(a))if(ready(f))return f;return null;}
    private static File likely(Activity a){List<File> p=places(a);for(File f:p)if(new File(f,"assets").isDirectory())return f;return p.isEmpty()?null:p.get(0);}
    static GradientDrawable rounded(Activity a,int color,int stroke,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(a,radius));if(stroke!=0)d.setStroke(dp(a,1),stroke);return d;
    }
    static TextView text(Activity a,String title,int size,int color,boolean bold){
        TextView t=new TextView(a);t.setText(title);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    static LinearLayout column(Activity a,int padding){LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);int p=dp(a,padding);l.setPadding(p,p,p,p);return l;}
    static void add(Activity a,LinearLayout l,View v,int top){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(a,top);l.addView(v,p);
    }
    static Button button(Activity a,String title,boolean primary,Runnable action){
        Button b=new Button(a);b.setText(title);b.setAllCaps(false);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(INK);
        b.setMinHeight(dp(a,44));style(a,b,primary);b.setOnClickListener(v->action.run());return b;
    }
    static void style(Activity a,Button b,boolean selected){
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffffff),
            rounded(a,selected?ACCENT:PANEL,selected?0:LINE,6),null));
    }
    private static void access(Activity a){
        Intent i=new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,Uri.parse("package:"+a.getPackageName()));
        try{a.startActivity(i);}catch(android.content.ActivityNotFoundException e){a.startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));}
    }
    private static void launch(Activity a){
        if(find(a)==null){show(a);return;}
        Intent i=new Intent().setClassName(a,GAME).putExtra("udb_v41",v41(a));
        i.putExtra("args",new String[]{v41(a)?"--ufc3_touch_controls=off":"--ufc3_touch_controls=auto"});
        a.startActivity(i);a.finish();a.overridePendingTransition(0,0);
    }
    public static void show(Activity a){new Session(a).page("Home");}
    private static final class Session {
        final Activity a; File folder; ConfigStore cfg; String tab="Home"; LinearLayout body,root;
        FrameLayout content; ScrollView currentScroll; boolean previewActive;
        final Map<String,Integer> scrollPositions=new HashMap<>();
        final Map<String,Button> navigation=new LinkedHashMap<>();
        List<RosterReader.Fighter> roster;
        Session(Activity a){this.a=a;}
        void note(String m){Toast.makeText(a,m,Toast.LENGTH_LONG).show();}
        void error(Exception e){new AlertDialog.Builder(a).setTitle("Not changed").setMessage(e.getMessage()).setPositiveButton("OK",null).show();}
        void confirm(String title,String message,Runnable action){new AlertDialog.Builder(a).setTitle(title).setMessage(message).setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->action.run()).show();}
        void section(String title,String desc){add(a,body,text(a,title,24,INK,true),0);if(!desc.isEmpty())add(a,body,text(a,desc,13,MUTE,false),6);}
        void page(String name){
            if(a.isFinishing()||a.isDestroyed())return;
            boolean switching=!name.equals(tab)||root==null||previewActive;
            if(currentScroll!=null&&!previewActive)scrollPositions.put(tab,currentScroll.getScrollY());
            tab=name;folder=find(a);cfg=folder==null?null:new ConfigStore(new File(folder,"ufc3.toml"));
            boolean needsAttach=root==null||previewActive;previewActive=false;
            if(root==null){
                root=new LinearLayout(a);root.setOrientation(LinearLayout.HORIZONTAL);root.setBackgroundColor(BG);
                LinearLayout rail=column(a,10);rail.setBackgroundColor(0xff111218);
                root.addView(rail,new LinearLayout.LayoutParams(dp(a,148),-1));
                TextView brand=text(a,"DREAM\nBATTLE",22,INK,true);brand.setLetterSpacing(.02f);add(a,rail,brand,3);
                add(a,rail,text(a,"ANDROID  /  V5.1.4",10,ACCENT,true),3);
                ScrollView navScroll=new ScrollView(a);LinearLayout nav=column(a,0);navScroll.addView(nav);
                rail.addView(navScroll,new LinearLayout.LayoutParams(-1,0,1));
                for(String page:new String[]{"Home","Graphics","Performance","Gameplay","Cheats","Mods","Fighters","Music","Controls","Setup","Support","Credits"}){
                    Button b=button(a,page,page.equals(name),()->{if(!page.equals(tab))page(page);});
                    b.setTextSize(13);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);b.setPadding(dp(a,10),0,0,0);b.setMinHeight(dp(a,36));add(a,nav,b,4);
                    navigation.put(page,b);
                }
                content=new FrameLayout(a);root.addView(content,new LinearLayout.LayoutParams(0,-1,1));
            }
            for(Map.Entry<String,Button> e:navigation.entrySet())style(a,e.getValue(),e.getKey().equals(name));
            content.animate().cancel();content.setAlpha(1f);content.setTranslationX(0);
            content.removeAllViews();currentScroll=null;body=null;
            if(name.equals("Home"))home();
            else {
                ScrollView scroll=new ScrollView(a);currentScroll=scroll;scroll.setFillViewport(true);body=column(a,18);scroll.addView(body);content.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
                switch(name){
                    case "Graphics":section("Graphics","Native Vulkan renderer • changes apply on the next launch.");options(Options.GRAPHICS);break;
                    case "Performance":section("Performance","Leave your current values intact for smooth gameplay. This release runs at 60 FPS simulation.");options(Options.PERFORMANCE);break;
                    case "Gameplay":section("Gameplay","Real Dream engine options; combat modifiers require compatible mod data.");options(Options.GAMEPLAY);break;
                    case "Cheats":section("Offline cheats","Built-in Dream options • apply on next launch. No game-memory patches.");options(Options.CHEATS);break;
                    case "Mods":mods();break;
                    case "Controls":controls();break;
                    case "Fighters":fighters();break;
                    case "Music":music();break;
                    case "Setup":setup();break;
                    case "Support":support();break;
                    case "Credits":credits();break;
                }
                int saved=scrollPositions.getOrDefault(name,0);
                if(saved>0) scroll.post(()->{if(currentScroll==scroll)scroll.scrollTo(0,saved);});
            }
            if(needsAttach)a.setContentView(root);
            if(switching){
                content.setAlpha(.76f);content.setTranslationX(dp(a,9));
                content.animate().alpha(1f).translationX(0f).setDuration(180).start();
            }
        }
        void home(){
            final FrameLayout deck=new FrameLayout(a);
            deck.setBackgroundColor(BG);content.addView(deck,new FrameLayout.LayoutParams(-1,-1));
            final ImageView[] slides={new ImageView(a),new ImageView(a)};
            for(ImageView image:slides){
                image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setAlpha(0f);
                deck.addView(image,new FrameLayout.LayoutParams(-1,-1));
            }
            // The opening image is assigned synchronously, BEFORE attaching the launcher.
            // It must not depend on a posted animation, an asset worker or the slideshow preference.
            slides[0].setAlpha(1f);
            int arena=slideResource("udb/arena.png");
            boolean initialLoaded=false;
            if(arena!=0){
                try{slides[0].setImageResource(arena);initialLoaded=true;}
                catch(android.content.res.Resources.NotFoundException ex){android.util.Log.e("DreamLauncher","Arena resource missing",ex);}
            }
            if(!initialLoaded){
                Bitmap first=decodeSlide("udb/arena.png");
                if(first==null)first=decodeSlide("udb/fighters.png");
                if(first!=null){slides[0].setImageBitmap(first);initialLoaded=true;}
                else android.util.Log.e("DreamLauncher","Both bundled backgrounds could not be decoded");
            }
            View shade=new View(a);
            shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xe90c0d11,0x960c0d11,0x180c0d11}));
            content.addView(shade,new FrameLayout.LayoutParams(-1,-1));
            final ArrayList<String> paths=new ArrayList<>(Arrays.asList("udb/arena.png","udb/fighters.png"));
            if(folder!=null){File[] f=new File(folder,"launcher_slides").listFiles();if(f!=null){Arrays.sort(f);for(File p:f)if(p.isFile()&&p.length()<20*1024*1024&&p.getName().toLowerCase(Locale.ROOT).matches(".*\\.(jpg|jpeg|png|webp)"))paths.add(p.getAbsolutePath());}}
            final int[] epoch={0},front={0};
            final Runnable slider=new Runnable(){int index=1;public void run(){
                if(!deck.isAttachedToWindow()||a.isFinishing()||a.isDestroyed()||!prefs(a).getBoolean("slideshow",true))return;
                final String path=paths.get(index++%paths.size());final Runnable next=this;final int token=epoch[0];
                new Thread(()->{
                    Bitmap b=decodeSlide(path);
                    a.runOnUiThread(()->{
                        if(token!=epoch[0]||!deck.isAttachedToWindow()||a.isFinishing()||a.isDestroyed())return;
                        if(b!=null){
                            int slot=1-front[0];ImageView incoming=slides[slot];ImageView previous=slides[front[0]];
                            incoming.animate().cancel();incoming.setImageBitmap(b);
                            incoming.setAlpha(0f);incoming.bringToFront();
                            // Keep previous fully visible until the next artwork has faded in.
                            front[0]=slot;
                            incoming.animate().alpha(1f).setDuration(480).withEndAction(()->{
                                if(token==epoch[0]&&previous!=slides[front[0]])previous.setAlpha(0f);
                            }).start();
                        }
                        deck.postDelayed(next,6500);
                    });
                },"udb-slide-decode").start();
            }};
            // Start only after a real window attachment; stop invalidated callbacks on detach.
            deck.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
                @Override public void onViewAttachedToWindow(View v){deck.removeCallbacks(slider);deck.postDelayed(slider,6500);}
                @Override public void onViewDetachedFromWindow(View v){
                    epoch[0]++;deck.removeCallbacks(slider);
                    for(ImageView image:slides)image.animate().cancel();
                    // Keep the currently selected image fully visible across a window reattachment.
                    slides[front[0]].setAlpha(1f);slides[1-front[0]].setAlpha(0f);
                }
            });
            if(deck.isAttachedToWindow())deck.postDelayed(slider,6500);
            ScrollView scroll=new ScrollView(a);scroll.setFillViewport(true);LinearLayout hero=column(a,24);hero.setGravity(Gravity.CENTER_VERTICAL);scroll.addView(hero);
            content.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
            TextView eyebrow=text(a,"ULTIMATE",29,ACCENT,true);eyebrow.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD_ITALIC));add(a,hero,eyebrow,0);
            TextView title=text(a,"DREAM BATTLE",42,INK,true);title.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD_ITALIC));add(a,hero,title,0);
            add(a,hero,text(a,folder!=null?"Ready  •  Stable Dream 1.4.3 engine":"Game files not found",14,folder!=null?0xffbce7c9:0xffffd19b,true),8);
            Button play=button(a,"▶   PLAY",true,()->launch(a));play.setEnabled(folder!=null);play.setAlpha(folder!=null?1:.45f);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(a,230),dp(a,54));p.topMargin=dp(a,22);hero.addView(play,p);
            if(folder==null)add(a,hero,button(a,"Game setup",false,()->page("Setup")),10);
        }
        int slideResource(String path){
            String name="udb/arena.png".equals(path)?"udb_arena":"udb/fighters.png".equals(path)?"udb_fighters":null;
            return name==null?0:a.getResources().getIdentifier(name,"drawable",a.getPackageName());
        }
        Bitmap decodeSlide(String path){
            int res=slideResource(path);
            if(res!=0){
                try{BitmapFactory.Options opt=new BitmapFactory.Options();opt.inScaled=false;
                    Bitmap image=BitmapFactory.decodeResource(a.getResources(),res,opt);if(image!=null)return image;
                }catch(RuntimeException ex){android.util.Log.e("DreamLauncher","Drawable decode failed: "+path,ex);}
            }
            // Fallback to the identical original asset, also supports user-owned slideshow files.
            try{
                BitmapFactory.Options opt=new BitmapFactory.Options();opt.inJustDecodeBounds=true;
                try(InputStream in=path.startsWith("/")?new FileInputStream(path):a.getAssets().open(path)){BitmapFactory.decodeStream(in,null,opt);}
                if(opt.outWidth<=0||opt.outHeight<=0)return null;
                opt.inSampleSize=1;while(Math.max(opt.outWidth,opt.outHeight)/opt.inSampleSize>1800)opt.inSampleSize*=2;
                opt.inJustDecodeBounds=false;
                try(InputStream in=path.startsWith("/")?new FileInputStream(path):a.getAssets().open(path)){return BitmapFactory.decodeStream(in,null,opt);}
            }catch(Exception ex){android.util.Log.e("DreamLauncher","Slide decode failed: "+path,ex);return null;}
        }
        void options(Options.Row[] rows){
            if(cfg==null){add(a,body,text(a,"Connect your game folder in Setup first.",15,MUTE,false),12);return;}
            for(Options.Row row:rows){
                String raw;try{raw=cfg.get(row.key);}catch(IOException e){raw="Unreadable";}
                LinearLayout item=column(a,10);item.setBackground(rounded(a,PANEL,LINE,6));
                TextView label=text(a,row.name,16,INK,true);add(a,item,label,0);
                add(a,item,text(a,row.description,12,MUTE,false),3);
                Button value=button(a,row.display(raw)+"   ›",false,()->{});
                value.setOnClickListener(v->choose(row,value));value.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);add(a,item,value,6);add(a,body,item,9);
            }
        }
        void choose(Options.Row row,Button value){
            final ConfigStore target=cfg;
            new AlertDialog.Builder(a).setTitle(row.name).setItems(row.labels,(d,i)->{
                Runnable save=()->{try{target.set(row.key,row.values[i]);value.setText(row.labels[i]+"   ›");note("Saved · next game launch");}catch(IOException e){error(e);}};
                if(row.key.equals("ufc3_career_fights")||row.key.equals("ufc3_roster_cap")||row.key.equals("mods_enabled"))confirm(row.name,row.description,save);else save.run();
            }).setNegativeButton("Cancel",null).show();
        }
        void mods(){
            section("Mod pack","Uses your existing assets and mod files. No game files are copied or replaced.");
            if(folder!=null)add(a,body,text(a,new File(folder,"mods/DAT/hud/v80").exists()?"Dream pack venue marker detected.":"No Dream pack venue marker detected. Other mods can still be installed.",14,MUTE,false),8);
            options(Options.MODS);
        }
        void controls(){
            section("Touch controls","One editable layout. FIGHT / MENU switches modes; ESC opens the game menu.");
            add(a,body,button(a,v41(a)?"Using enhanced controls · switch to original":"Using original controls · switch to enhanced",false,()->{prefs(a).edit().putBoolean("v41",!v41(a)).apply();page("Controls");}),12);
            add(a,body,button(a,"Edit buttons and sticks",true,()->preview()),12);
            add(a,body,text(a,"46 available controls, 17 initially visible. Adjust each button, opacity, size, position, sensitivity, dead zone and floating origin. Save changes in Edit Tools.",14,MUTE,false),8);
        }
        void preview(){
            if(currentScroll!=null)scrollPositions.put(tab,currentScroll.getScrollY());previewActive=true;
            FrameLayout frame=new FrameLayout(a);frame.setBackgroundColor(BG);TouchControls view=new TouchControls(a,false,null);
            frame.addView(view,new FrameLayout.LayoutParams(-1,-1));Button exit=button(a,"Save & exit",false,()->{view.commitPreview();page("Controls");});
            FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(dp(a,105),dp(a,42),Gravity.TOP|Gravity.RIGHT);p.topMargin=dp(a,8);p.rightMargin=dp(a,8);frame.addView(exit,p);
            a.setContentView(frame);view.beginPreviewEdit();
        }
        void setup(){
            section("Game setup","Same folder discovery as the stable version.");
            File candidate=folder!=null?folder:likely(a);
            add(a,body,text(a,candidate==null?"No game folder accessible":candidate.getAbsolutePath(),13,MUTE,false),10);
            if(candidate!=null){add(a,body,text(a,(new File(candidate,"assets/default.xex").isFile()?"✓ ":"○ ")+"assets/default.xex",14,INK,false),8);add(a,body,text(a,(new File(candidate,"shader_cache_vk.bin").isFile()?"✓ ":"○ ")+"shader_cache_vk.bin",14,INK,false),5);}
            if(!Environment.isExternalStorageManager())add(a,body,button(a,"Allow game folder access",true,()->access(a)),12);
            add(a,body,button(a,"Refresh",false,()->page("Setup")),8);
            add(a,body,button(a,prefs(a).getBoolean("slideshow",true)?"Slideshow: On":"Slideshow: Off",false,()->{prefs(a).edit().putBoolean("slideshow",!prefs(a).getBoolean("slideshow",true)).apply();page("Setup");}),8);
            add(a,body,text(a,"Optional local photos: put JPG, PNG or WebP files in DreamBattle/launcher_slides. The included artwork is original.",13,MUTE,false),6);
            if(cfg!=null&&cfg.backup().isFile())add(a,body,button(a,"Restore initial graphics / gameplay config",false,()->confirm("Restore initial config","Replaces ufc3.toml with the backup made before your first edit. Current settings will be lost.",()->{try{cfg.restore();note("Settings restored");page("Setup");}catch(IOException e){error(e);}})),12);
            add(a,body,text(a,"V5.1.4 updates V5 when signed with the same key. Do not run two Dream versions at once; they may share the game data and save directory.",13,MUTE,false),12);
        }
        void fighters(){
            section("Fighters","Search the roster from your local disc or mod files. Ratings edit individual fighter IDs.");
            if(folder==null)return;final File game=folder;TextView state=text(a,"Reading local roster…",14,MUTE,false);add(a,body,state,10);
            final LinearLayout target=body;
            new Thread(()->{try{List<RosterReader.Fighter> result=RosterReader.load(game);a.runOnUiThread(()->{
                if(body!=target||!tab.equals("Fighters")||a.isFinishing())return;
                roster=result;state.setText(result.size()+" playable roster entries");
                EditText search=new EditText(a);search.setSingleLine(true);search.setHint("Search name or fighter ID");search.setTextColor(INK);search.setHintTextColor(MUTE);add(a,target,search,8);
                LinearLayout results=column(a,0);add(a,target,results,8);
                Runnable fill=()->{results.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);int count=0;
                    for(RosterReader.Fighter f:result){if(!f.toString().toLowerCase(Locale.ROOT).contains(q))continue;if(count++>=80){add(a,results,text(a,"Refine your search to show more.",13,MUTE,false),8);break;}add(a,results,button(a,f.toString()+(RosterReader.edit(game,f).isFile()?"  • edited":""),false,()->editFighter(game,f)),4);}
                };search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){fill.run();}public void afterTextChanged(Editable e){}});fill.run();
            });}catch(IOException e){a.runOnUiThread(()->state.setText("Roster unavailable: "+e.getMessage()));}}).start();
        }
        void editFighter(File game,RosterReader.Fighter f){
            try{
                int[] current=RosterReader.current(game,f);String old=ConfigStore.value(ConfigStore.read(RosterReader.edit(game,f)),"overall");
                LinearLayout fields=column(a,12);ScrollView scroll=new ScrollView(a);scroll.addView(fields);EditText[] edits=new EditText[23];
                for(int i=0;i<23;i++){add(a,fields,text(a,i==22?"Overall (stock "+f.overall+")":RosterReader.RATINGS[i]+" (stock "+f.ratings[i]+")",13,BG,true),6);EditText e=new EditText(a);e.setSingleLine(true);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);e.setText(i==22?(old==null?String.valueOf(f.overall):old):String.valueOf(current[i]));edits[i]=e;add(a,fields,e,0);}
                AlertDialog dialog=new AlertDialog.Builder(a).setTitle(f.toString()).setView(scroll).setNegativeButton("Cancel",null).setNeutralButton("Restore stock",(d,w)->confirm("Restore stock","Remove this fighter's edit file?",()->{try{Files.deleteIfExists(RosterReader.edit(game,f).toPath());page("Fighters");}catch(IOException e){error(e);}})).setPositiveButton("Save",null).create();
                dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{int[] r=new int[22];for(int i=0;i<22;i++)r[i]=Integer.parseInt(edits[i].getText().toString());RosterReader.save(game,f,r,Integer.parseInt(edits[22].getText().toString()));dialog.dismiss();page("Fighters");note("Fighter edit saved");}catch(Exception e){error(e);}}));dialog.show();
            }catch(IOException e){error(e);}
        }
        void music(){
            section("Music","Use only your own audio files. Place them in DreamBattle/mods/music.");
            options(Options.SOUND);if(folder==null)return;
            File dir=new File(folder,"mods/music");File[] files=dir.listFiles(p->p.isFile()&&p.getName().toLowerCase(Locale.ROOT).matches(".*\\.(mp3|wav|m4a|aac|flac|ogg)")&&!p.getName().matches(".*[\\r\\n].*"));
            if(files==null||files.length==0){add(a,body,text(a,"No local music files found.",14,MUTE,false),10);return;}
            Arrays.sort(files);String[] names=new String[files.length];for(int i=0;i<files.length;i++)names[i]=files[i].getName();
            add(a,body,button(a,"Create menu playlist from local songs",false,()->confirm("Menu playlist","Replace menu_playlist.toml with all "+files.length+" local tracks? An existing playlist is backed up.",()->{
                StringBuilder s=new StringBuilder("use = true\nshuffle = true\ninclude_game = true\nvolume = 0.8\n");
                for(String n:names)s.append("\n[[song]]\nfile = ").append(ConfigStore.quoted(n)).append('\n');
                try{backupWrite(new File(dir,"menu_playlist.toml"),s.toString());cfg.set("ufc3_menu_jukebox","true");note("Playlist saved");}catch(IOException e){error(e);}
            })),12);
            add(a,body,button(a,"Assign a walkout song by fighter ID",false,()->{
                EditText id=new EditText(a);id.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);id.setHint("Fighter ID (from Fighters tab)");
                new AlertDialog.Builder(a).setTitle("Walkout fighter").setView(id).setNegativeButton("Cancel",null).setPositiveButton("Choose song",(d,w)->{
                    String key=id.getText().toString().trim();if(!key.matches("[1-9][0-9]{0,4}")){note("Enter a valid fighter ID");return;}
                    new AlertDialog.Builder(a).setTitle("Song for fighter "+key).setItems(names,(dd,i)->{
                        try{File f=new File(dir,"fighter_music.toml");String before=ConfigStore.read(f);
                            // Engine supports repeated [[track]] blocks. Existing assignments retained;
                            // later track entries override earlier mappings.
                            String after=before+(before.endsWith("\n")?"":"\n")+"\n[[track]]\nfile = "+ConfigStore.quoted(names[i])+"\nfighters = ["+key+"]\n";
                            backupWrite(f,after);cfg.set("ufc3_fighter_music","true");note("Walkout song saved");
                        }catch(IOException e){error(e);}
                    }).show();
                }).show();
            }),8);
        }
        void backupWrite(File f,String s)throws IOException{File bak=new File(f.getParentFile(),f.getName()+".udb-backup");if(f.exists()&&!bak.exists())Files.copy(f.toPath(),bak.toPath());ConfigStore.write(f,s);}
        void openExternal(String url){
            try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
            catch(android.content.ActivityNotFoundException | SecurityException e){note("No app can open this link. "+url);}
        }
        void support(){
            section("Support & community","Dream Battle Android • independent fan project");
            LinearLayout coffee=column(a,14);
            coffee.setBackground(rounded(a,PANEL,LINE,8));
            add(a,coffee,text(a,"BUY ME A COFFEE",19,INK,true),0);
            add(a,coffee,text(a,"If you enjoy the Android launcher, you can optionally support TAUFIQ's development and testing. All launcher features stay available without a donation.",13,MUTE,false),5);
            add(a,coffee,button(a,"Support TAUFIQ   ↗",true,()->openExternal(COFFEE)),12);
            add(a,body,coffee,12);
            LinearLayout community=column(a,14);
            community.setBackground(rounded(a,PANEL,LINE,8));
            add(a,community,text(a,"DISCORD COMMUNITY",19,INK,true),0);
            add(a,community,text(a,"Join for announcements, help with setup, compatibility reports and control feedback.",13,MUTE,false),5);
            add(a,community,button(a,"Join Discord server   ↗",false,()->openExternal(DISCORD)),12);
            add(a,body,community,10);
            add(a,body,text(a,"Links open externally. No payment, advertisements or account tracking inside the launcher.",12,MUTE,false),12);
        }
        void credits(){
            section("Credits","Dream Battle Android • Final launcher");
            add(a,body,text(a,"ANDROID BUILD AND LAUNCHER\nTAUFIQ — Android launcher developer and project maintainer; integration, controls design and device testing\nAI-assisted contributor: ChatGPT (OpenAI) — launcher, controller overlay, build tools, tests and docs\n\nUpstream Dream / UFC3ReX: 360recomper, YucaGuapo and contributors\nReXGlue SDK: Tom Clay and contributors\nXenia: Ben Vanik and contributors\nNative renderer: nefariousjosiah / SvR 2010, re:Blue and plume contributors\nSDL • Vulkan • SIMDe • AMD FidelityFX\nOriginal arena and fighter artwork generated with OpenAI image generation.\n\nUnofficial fan project. No game data or music is included. Use your own game copy and mods. Full credits and licences in the source repository.",15,INK,false),12);
            add(a,body,button(a,"Support & community",false,()->page("Support")),12);
        }
    }
}
