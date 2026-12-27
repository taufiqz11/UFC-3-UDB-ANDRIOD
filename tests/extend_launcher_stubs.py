"""Extra Android API-shaped stubs for compile checks; not shipped in APK."""
from pathlib import Path
import sys
root=Path(sys.argv[1])
def upd(name,old,new):
 p=root/name;s=p.read_text();assert old in s;p.write_text(s.replace(old,new))
upd('android/content/SharedPreferences.java','public Editor edit()','public boolean getBoolean(String k,boolean d){return m.containsKey(k)?Boolean.parseBoolean(m.get(k)):d;}public Editor edit()')
upd('android/content/SharedPreferences.java','public void apply()','public Editor putBoolean(String k,boolean v){m.put(k,Boolean.toString(v));return this;}public void apply()')
upd('android/graphics/Typeface.java','public static final Typeface','public static final int BOLD=1;public static final Typeface')
upd('android/widget/Toast.java','LENGTH_SHORT=0','LENGTH_SHORT=0,LENGTH_LONG=1')
upd('android/view/View.java','public static final int VISIBLE=0;','''public static final int VISIBLE=0,INVISIBLE=4;
public interface OnClickListener{void onClick(View v);}
public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){}
public void setVisibility(int x){}public void setBackground(android.graphics.drawable.GradientDrawable d){}public void setBackgroundColor(int c){}
public void setEnabled(boolean b){}public void setAlpha(float a){}public void setOnClickListener(OnClickListener l){}''')
files={
'android/app/Activity.java':'''package android.app;public class Activity extends android.content.Context{
public android.content.res.Resources getResources(){return new android.content.res.Resources();}
public android.content.Intent getIntent(){return new android.content.Intent();}
public <T> T getSystemService(Class<T> c){return null;}
public java.io.File[] getExternalFilesDirs(String s){return new java.io.File[0];}
public String getPackageName(){return "mock";}
public void startActivity(android.content.Intent i){}public void finish(){}public void overridePendingTransition(int a,int b){}
public boolean isFinishing(){return false;}public boolean isDestroyed(){return false;}
public void setContentView(android.view.View v){}public void addContentView(android.view.View v,android.view.ViewGroup.LayoutParams l){}
}''',
'android/content/Intent.java':'''package android.content;public class Intent{public static final String ACTION_VIEW="android.intent.action.VIEW";public Intent(){}public Intent(String s){}public Intent(String s,android.net.Uri u){}public Intent setClassName(Context c,String s){return this;}public Intent putExtra(String k,boolean v){return this;}public Intent putExtra(String k,String[] v){return this;}public boolean getBooleanExtra(String k,boolean d){return d;}}''',
'android/content/ActivityNotFoundException.java':'package android.content;public class ActivityNotFoundException extends RuntimeException{}',
'android/net/Uri.java':'package android.net;public class Uri{public static Uri parse(String s){return new Uri();}}',
'android/os/Environment.java':'package android.os;public class Environment{public static boolean isExternalStorageManager(){return false;}}',
'android/os/Handler.java':'package android.os;public class Handler{public Handler(Looper l){}public boolean post(Runnable r){return true;}public boolean postDelayed(Runnable r,long m){return true;}public void removeCallbacks(Runnable r){}}',
'android/os/Looper.java':'package android.os;public class Looper{public static Looper getMainLooper(){return new Looper();}}',
'android/os/storage/StorageManager.java':'package android.os.storage;public class StorageManager{public java.util.List<StorageVolume> getStorageVolumes(){return java.util.Collections.emptyList();}}',
'android/os/storage/StorageVolume.java':'package android.os.storage;public class StorageVolume{public java.io.File getDirectory(){return null;}}',
'android/provider/Settings.java':'package android.provider;public class Settings{public static final String ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION="",ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION="";}',
'android/util/Log.java':'package android.util;public class Log{public static int i(String a,String b){return 0;}public static int e(String a,String b){return 0;}public static int e(String a,String b,Throwable t){return 0;}}',
'android/view/Gravity.java':'package android.view;public class Gravity{public static final int TOP=1,RIGHT=2;}',
'android/view/ViewGroup.java':'package android.view;public class ViewGroup extends View{public ViewGroup(android.content.Context c){super(c);}public static class LayoutParams{public LayoutParams(int w,int h){}}public void addView(View v){}public void addView(View v,LayoutParams p){}}',
'android/widget/FrameLayout.java':'package android.widget;public class FrameLayout extends android.view.ViewGroup{public FrameLayout(android.content.Context c){super(c);}public static class LayoutParams extends android.view.ViewGroup.LayoutParams{public int topMargin,rightMargin;public LayoutParams(int w,int h){super(w,h);}public LayoutParams(int w,int h,int g){super(w,h);}}}',
'android/widget/LinearLayout.java':'package android.widget;public class LinearLayout extends android.view.ViewGroup{public static final int VERTICAL=1,HORIZONTAL=0;public LinearLayout(android.content.Context c){super(c);}public void setOrientation(int i){}public void setPadding(int a,int b,int c,int d){}public static class LayoutParams extends android.view.ViewGroup.LayoutParams{public int topMargin,rightMargin;public LayoutParams(int a,int b){super(a,b);}public LayoutParams(int a,int b,float x){super(a,b);}}}',
'android/widget/TextView.java':'package android.widget;public class TextView extends android.view.View{public TextView(android.content.Context c){super(c);}public void setText(String s){}public void setTextSize(float f){}public void setTextColor(int c){}public void setTypeface(android.graphics.Typeface t,int style){}public void setLetterSpacing(float s){}}',
'android/widget/Button.java':'package android.widget;public class Button extends TextView{public Button(android.content.Context c){super(c);}public void setAllCaps(boolean b){}public void setMinHeight(int x){}}',
'android/widget/ScrollView.java':'package android.widget;public class ScrollView extends android.view.ViewGroup{public ScrollView(android.content.Context c){super(c);}public void setFillViewport(boolean fill){}}',
'android/graphics/drawable/GradientDrawable.java':'package android.graphics.drawable;public class GradientDrawable{public void setColor(int c){}public void setCornerRadius(float r){}public void setStroke(int w,int c){}}',
}
for n,s in files.items():
 p=root/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
upd("android/graphics/Typeface.java","public static final int BOLD=1;","public static final int BOLD=1,BOLD_ITALIC=3;public static Typeface create(String s,int style){return new Typeface();}")
upd("android/view/Gravity.java","TOP=1,RIGHT=2","TOP=1,RIGHT=2,CENTER_VERTICAL=4,LEFT=8")
upd("android/app/Activity.java","public void setContentView","public void runOnUiThread(Runnable r){}public android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}public void setContentView")
upd("android/view/View.java","public interface OnClickListener","public boolean isAttachedToWindow(){return true;} public boolean post(Runnable r){return true;}public boolean postDelayed(Runnable r,long ms){return true;} public interface OnClickListener")
upd("android/widget/TextView.java","public void setLetterSpacing","public void setGravity(int g){} public void setPadding(int a,int b,int c,int d){} public void setLetterSpacing")
upd("android/widget/LinearLayout.java","public void setOrientation","public void removeAllViews(){}public void setGravity(int g){} public void setOrientation")
upd("android/graphics/drawable/GradientDrawable.java","public void setColor","public enum Orientation{LEFT_RIGHT} public GradientDrawable(){} public GradientDrawable(Orientation o,int[] colors){} public void setColor")
extra={
'android/content/res/AssetManager.java':'package android.content.res;public class AssetManager{public java.io.InputStream open(String n)throws java.io.IOException{return null;}}',
'android/graphics/BitmapFactory.java':'package android.graphics;public class BitmapFactory{public static class Options{public int inSampleSize;}public static Bitmap decodeFile(String f,Options o){return null;}public static Bitmap decodeStream(java.io.InputStream s,Object r,Options o){return null;}}',
'android/widget/ImageView.java':'package android.widget;public class ImageView extends android.view.View{public enum ScaleType{CENTER_CROP}public ImageView(android.content.Context c){super(c);}public void setScaleType(ScaleType s){}public void setImageBitmap(android.graphics.Bitmap b){}}',
'android/text/Editable.java':'package android.text;public interface Editable extends CharSequence{}',
'android/text/TextWatcher.java':'package android.text;public interface TextWatcher{void beforeTextChanged(CharSequence s,int start,int count,int after);void onTextChanged(CharSequence s,int start,int before,int count);void afterTextChanged(Editable e);}',
'android/text/InputType.java':'package android.text;public class InputType{public static final int TYPE_CLASS_NUMBER=2;}',
'android/widget/EditText.java':'package android.widget;public class EditText extends TextView{public EditText(android.content.Context c){super(c);}public void setSingleLine(boolean b){}public void setHint(String s){}public void setHintTextColor(int c){}public void setInputType(int t){}public android.text.Editable getText(){return null;}public void addTextChangedListener(android.text.TextWatcher t){}}',
'android/content/DialogInterface.java':'package android.content;public interface DialogInterface{interface OnClickListener{void onClick(DialogInterface d,int i);}interface OnShowListener{void onShow(DialogInterface d);}}',
'android/app/AlertDialog.java':'''package android.app;public class AlertDialog implements android.content.DialogInterface{
public static final int BUTTON_POSITIVE=-1;public void show(){}public void dismiss(){}public android.widget.Button getButton(int n){return null;}public void setOnShowListener(OnShowListener l){}
public static class Builder{public Builder(Activity a){}public Builder setTitle(String s){return this;}public Builder setMessage(String s){return this;}public Builder setItems(CharSequence[] s,OnClickListener l){return this;}public Builder setView(android.view.View v){return this;}public Builder setPositiveButton(String s,OnClickListener l){return this;}public Builder setNegativeButton(String s,OnClickListener l){return this;}public Builder setNeutralButton(String s,OnClickListener l){return this;}public AlertDialog create(){return new AlertDialog();}public AlertDialog show(){return create();}}}'''
}
for n,s in extra.items():
 p=root/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
upd("android/widget/TextView.java","public void setTypeface(android.graphics.Typeface t,int style)","public void setTypeface(android.graphics.Typeface t){} public void setTypeface(android.graphics.Typeface t,int style)")
upd("android/view/View.java","VISIBLE=0,INVISIBLE=4","VISIBLE=0,INVISIBLE=4,GONE=8")
upd("android/view/View.java","public void setBackground(android.graphics.drawable.GradientDrawable d)","public void setBackground(android.graphics.drawable.Drawable d)")
upd("android/view/View.java","public void setEnabled","public void setClickable(boolean b){}public void setTranslationX(float x){}public void bringToFront(){}public ViewPropertyAnimator animate(){return new ViewPropertyAnimator();}public void setEnabled")
upd("android/graphics/drawable/GradientDrawable.java","class GradientDrawable{","class GradientDrawable extends Drawable{")
upd("android/view/ViewGroup.java","public void addView(View v)","public void removeAllViews(){}public void addView(View v)")
upd("android/widget/ScrollView.java","public void setFillViewport","public int getScrollY(){return 0;}public void scrollTo(int x,int y){}public void setFillViewport")
upd("android/util/DisplayMetrics.java","public float density=1;","public float density=1;public int widthPixels=2048;")
upd("android/graphics/BitmapFactory.java","public int inSampleSize;","public int inSampleSize,outWidth,outHeight;public boolean inJustDecodeBounds;")
for n,s in {
"android/graphics/drawable/Drawable.java":"package android.graphics.drawable;public class Drawable{}",
"android/graphics/drawable/RippleDrawable.java":"package android.graphics.drawable;public class RippleDrawable extends Drawable{public RippleDrawable(android.content.res.ColorStateList c,Drawable d,Drawable m){}}",
"android/content/res/ColorStateList.java":"package android.content.res;public class ColorStateList{public static ColorStateList valueOf(int c){return new ColorStateList();}}",
"android/view/ViewPropertyAnimator.java":"package android.view;public class ViewPropertyAnimator{public void cancel(){}public ViewPropertyAnimator alpha(float a){return this;}public ViewPropertyAnimator translationX(float x){return this;}public ViewPropertyAnimator setDuration(long d){return this;}public ViewPropertyAnimator withEndAction(Runnable r){return this;}public void start(){}}",
"android/view/KeyEvent.java":"package android.view;public class KeyEvent{public static final int KEYCODE_BACK=4,KEYCODE_ESCAPE=111,ACTION_DOWN=0,ACTION_UP=1; public int getKeyCode(){return 0;}public int getAction(){return 0;}public boolean isCanceled(){return false;}}"
}.items():
 p=root/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
upd("android/content/res/Resources.java","public android.util.DisplayMetrics getDisplayMetrics()", "public static class NotFoundException extends RuntimeException{} public int getIdentifier(String n,String t,String p){return 0;}public android.util.DisplayMetrics getDisplayMetrics()")
upd("android/widget/ImageView.java","public void setImageBitmap", "public void setImageResource(int id){}public void setImageBitmap")
upd("android/graphics/BitmapFactory.java","public boolean inJustDecodeBounds;","public boolean inJustDecodeBounds,inScaled;")
upd("android/graphics/BitmapFactory.java","public static Bitmap decodeFile", "public static Bitmap decodeResource(android.content.res.Resources r,int id,Options o){return null;}public static Bitmap decodeFile")
