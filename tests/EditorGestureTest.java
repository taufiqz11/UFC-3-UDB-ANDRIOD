package io.github.fncreborn.android;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.MotionEvent;
import java.lang.reflect.Field;
public class EditorGestureTest {
    static Object get(TouchControls v,String name)throws Exception{Field f=TouchControls.class.getDeclaredField(name);f.setAccessible(true);return f.get(v);}
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    static void tap(TouchControls v,float x,float y){v.onTouchEvent(new MotionEvent(0,x,y));v.onTouchEvent(new MotionEvent(1,x,y));v.onDraw(new Canvas());}
    static int panel(TouchControls v)throws Exception{return (Integer)get(v,"panel");}
    public static void main(String[] a)throws Exception{
        TouchControls v=new TouchControls(new Context(),false,(b,lx,ly,rx,ry,lt,rt)->{});
        v.onAttachedToWindow();v.onDraw(new Canvas());
        check(((RectF)get(v,"layoutBox")).isEmpty(),"no top gameplay toolbar");
        ControlState.Config modeConfig=(ControlState.Config)get(v,"config");
        RectF mode=(RectF)get(v,"modeTab");tap(v,mode.centerX(),mode.centerY());check(!modeConfig.actions,"manual menu mode");
        tap(v,mode.centerX(),mode.centerY());check(modeConfig.actions,"manual fight mode");
        RectF tab=(RectF)get(v,"settingsTab");tap(v,tab.centerX(),tab.centerY());check(panel(v)==1,"bottom handle opens drawer");
        RectF area=(RectF)get(v,"viewport");tap(v,area.centerX(),area.top+20);
        check(v.isEditing()&&panel(v)==0,"edit begins directly on canvas");
        // Tap TAKE; drawer appears. Tap outside on a different control. It must only close.
        tap(v,.095f*2048,.422f*930);check(panel(v)==4,"tap opens control settings");
        tap(v,.148f*2048,.707f*930);check(panel(v)==0,"outside gesture closes without reopening");
        tap(v,.148f*2048,.707f*930);check(panel(v)==4,"next touch can open stick settings");
        RectF close=(RectF)get(v,"drawerClose");tap(v,close.centerX(),close.centerY());check(panel(v)==0,"X returns to canvas");
        // Verify drag after closing settings changes position and does not reopen panel.
        ControlState.Config config=(ControlState.Config)get(v,"config");
        float before=config.elements[16].x;
        v.onTouchEvent(new MotionEvent(0,before*2048,.707f*930));
        v.onTouchEvent(new MotionEvent(2,before*2048+45,.707f*930));
        v.onTouchEvent(new MotionEvent(1,before*2048+45,.707f*930));
        check(config.elements[16].x>before&&panel(v)==0,"drag after close remains on canvas");
        v.setEditing(false);v.onDraw(new Canvas());
        check(((RectF)get(v,"layoutBox")).isEmpty(),"top toolbar hidden after editing");
        final int[] menuCalls={0};v.setHostMenu(()->menuCalls[0]++);
        tap(v,tab.centerX(),tab.centerY());check(menuCalls[0]==1&&panel(v)==0,"ESC opens port menu, not editor");
        v.openTools();check(panel(v)==1,"port menu can open touch tools");
        check(v.backFromTools()&&panel(v)==0,"back closes tools");
        check(!v.backFromTools(),"next back reaches port menu");
        System.out.println("PASS: ESC menu delegation and back from tools.");
        System.out.println("PASS: no top gameplay toolbar; handle; edit canvas; tap outside; close X; next tap; drag.");
    }
}
