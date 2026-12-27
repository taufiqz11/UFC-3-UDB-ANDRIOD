// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fncreborn.android;

import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import static io.github.fncreborn.android.Catalog.*;

/** Original scalable pictograms, no artwork extracted from any game or other port. */
final class CombatIcon {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final Paint bitmapPaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Bitmap[][] cache=new Bitmap[ALL.length][2];
    private final RectF dest=new RectF();
    private static final int SILVER=0xffe9eff4, SHADOW=0xff16202a;
    private int alpha=255;
    private int withAlpha(int c){return (Math.round(((c>>>24)&255)*alpha/255f)<<24)|(c&0xffffff);}
    private void solid(int color){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(withAlpha(color));}
    private void stroke(int color,float width){p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(withAlpha(color));}
    private void poly(Canvas c,int color,float... v){
        path.reset();path.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)path.lineTo(v[i],v[i+1]);path.close();solid(color);c.drawPath(path,p);
    }
    private void chain(Canvas c,int color,float width,float... v){
        path.reset();path.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)path.lineTo(v[i],v[i+1]);stroke(color,width);c.drawPath(path,p);
    }
    private void circle(Canvas c,float x,float y,float r,int color){solid(color);c.drawCircle(x,y,r,p);}
    private void rect(Canvas c,float l,float t,float r,float b,float rad,int color){solid(color);c.drawRoundRect(new RectF(l,t,r,b),rad,rad,p);}
    private void bevelPath(float r){
        float d=r*.43f;path.reset();path.moveTo(-d,-r);path.lineTo(d,-r);path.lineTo(r,-d);path.lineTo(r,d);path.lineTo(d,r);path.lineTo(-d,r);path.lineTo(-r,d);path.lineTo(-r,-d);path.close();
    }
    private void gem(Canvas c,int color,boolean active){
        bevelPath(49);solid(SHADOW);c.drawPath(path,p);
        bevelPath(47);p.setShader(new LinearGradient(-35,-48,35,48,withAlpha(0xffc9d4df),withAlpha(0xff4f5d69),Shader.TileMode.CLAMP));c.drawPath(path,p);
        bevelPath(41);p.setShader(new LinearGradient(0,-42,0,42,withAlpha(active?bright(color):color),withAlpha(0xff10121a),Shader.TileMode.CLAMP));c.drawPath(path,p);
        bevelPath(39);stroke(active?0xffe5f9ff:0xff66717d,1.3f);c.drawPath(path,p);
        chain(c,0xffe7edf2,1.5f,-17,-46,17,-46,45,-17);
    }
    private static int bright(int c){return 0xff000000|(Math.min(255,((c>>16)&255)+45)<<16)|(Math.min(255,((c>>8)&255)+45)<<8)|Math.min(255,(c&255)+45);}
    static int family(int i){
        if(i==22||i==37)return 0xff235a87; // defence
        if(i==20||i==21||i==24||i==27)return 0xffa26324; // kicks
        if(i==23||i==28||i==29||i==30||i==31||i==38||i==39||i==43||i==45)return 0xff6843a0; // grappling
        if(i>=32&&i<=35)return 0xff952a35; // combo
        if(i==18||i==19||i==25||i==26||i==36)return 0xff9a5340; // punching
        if(i==40||i==41||i==42)return 0xff2e7774; // technique
        if(i==0)return 0xff286e58;if(i==1)return 0xff923e47;if(i==2)return 0xff32678f;if(i==3)return 0xff9b792a;
        return 0xff465867;
    }
    private void label(Canvas c,String s,float x,float y,float size){
        solid(SILVER);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size);p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        c.drawText(s,x,y-(p.ascent()+p.descent())/2,p);
    }
    private void glove(Canvas c,float x,float y,float size,float angle){
        c.save();c.translate(x,y);c.rotate(angle);c.scale(size,size);
        rect(c,-13,-12,13,14,7,0xffb9c5cf);
        rect(c,-9,6,10,19,3,0xff6f818f);
        rect(c,-16,-8,-8,6,4,0xffe1e7eb);
        rect(c,-10,-13,9,-3,4,SILVER);
        chain(c,0xff53616c,2,-6,7,7,7);
        chain(c,0xff53616c,1.5f,2,-8,2,-4);
        c.restore();
    }
    private void kick(Canvas c,float x,float y,float size,float angle){
        c.save();c.translate(x,y);c.rotate(angle);c.scale(size,size);
        chain(c,0xff91a4b4,13,-18,-17,-2,0,18,-8);
        chain(c,SILVER,9,-18,-17,-2,0,18,-8);
        chain(c,SILVER,7,18,-8,23,-16);
        c.restore();
    }
    private void arrow(Canvas c,float x,float y,float angle,float size){
        c.save();c.translate(x,y);c.rotate(angle);c.scale(size,size);
        chain(c,SILVER,4,-13,0,13,0);chain(c,SILVER,4,5,-8,13,0,5,8);c.restore();
    }
    private void shield(Canvas c,boolean low){
        poly(c,0xff9ab3ca,0,-24,23,-17,20,6,12,17,0,26,-12,17,-20,6,-23,-17);
        poly(c,SILVER,0,-21,19,-15,16,4,9,14,0,21);
        chain(c,0xff56697b,2,0,-21,0,21);
        if(low)arrow(c,0,30,90,.75f);
    }
    private void person(Canvas c,float x,float y,float lean,boolean crouch,float size){
        c.save();c.translate(x,y);c.rotate(lean);c.scale(size,size);
        circle(c,0,-20,6,SILVER);
        chain(c,SILVER,6,0,-12,0,6);
        chain(c,SILVER,5,-13,-2,0,-8,13,-2);
        if(crouch){chain(c,SILVER,6,0,6,-13,15,-5,21);chain(c,SILVER,6,0,6,10,15,20,13);}
        else {chain(c,SILVER,6,0,6,-10,22);chain(c,SILVER,6,0,6,10,22);}
        c.restore();
    }
    private void grapple(Canvas c,int i){
        if(i==31){person(c,0,3,0,true,1);arrow(c,23,-12,-90,.85f);return;}
        if(i==23){glove(c,-9,-1,.8f,-32);glove(c,10,2,.7f,145);return;}
        if(i==30||i==28||i==38){person(c,12,-1,7,false,.82f);person(c,-12,9,42,true,.78f);if(i==38)arrow(c,-1,26,90,.6f);return;}
        person(c,-11,0,-14,false,.80f);person(c,12,-1,13,false,.80f);
        if(i==39)chain(c,0xfff9d789,3,-10,-15,0,-23,11,-15);
        else chain(c,0xff9ab3ca,3,-8,-4,8,-4);
    }
    private void symbol(Canvas c,int i){
        switch(i){
            case 8:arrow(c,0,0,-90,1.3f);return;case 9:arrow(c,0,0,90,1.3f);return;
            case 10:arrow(c,0,0,180,1.3f);return;case 11:arrow(c,0,0,0,1.3f);return;
            case 14:arrow(c,0,0,180,1.5f);return;
            case 15:rect(c,-13,-21,-4,21,3,SILVER);rect(c,4,-21,13,21,3,SILVER);return;
            case 18:glove(c,0,0,1.22f,-90);arrow(c,13,-19,0,.65f);return;
            case 19:glove(c,0,0,1.22f,90);arrow(c,-13,-19,180,.65f);return;
            case 20:kick(c,0,0,1.1f,15);return;
            case 21:kick(c,0,0,1.1f,-25);arrow(c,16,20,0,.65f);return;
            case 22:shield(c,false);return;case 37:shield(c,true);return;
            case 24:kick(c,-1,0,1.1f,0);arrow(c,-18,-15,0,.65f);return;
            case 25:glove(c,-2,1,1.05f,35);chain(c,SILVER,4,-23,15,-25,-6,-12,-24,9,-24);return;
            case 26:glove(c,0,-2,1.02f,0);arrow(c,22,0,-90,.80f);return;
            case 27:kick(c,0,-2,1.1f,-38);arrow(c,17,-18,-90,.65f);return;
            case 36:glove(c,0,5,1.1f,-90);arrow(c,0,-21,90,.7f);return;
            case 23:case 28:case 29:case 30:case 31:case 38:case 39:grapple(c,i);return;
            case 32:case 33:case 34:case 35:
                if(i==35){glove(c,-15,0,.67f,30);kick(c,16,0,.63f,-35);}
                else {glove(c,-17,4,.63f,-70);glove(c,8,4,.63f,70);
                    if(i==33)arrow(c,24,-16,-130,.54f);if(i==34)kick(c,19,-16,.45f,-10);}
                arrow(c,0,24,0,.85f);return;
            case 40:poly(c,SILVER,6,-25,-17,4,-1,4,-7,26,19,-6,4,-6);return;
            case 41:poly(c,SILVER,0,-25,6,-8,24,-7,10,5,14,23,0,13,-14,23,-10,5,-24,-7,-6,-8);return;
            case 42:person(c,0,0,0,false,1);arrow(c,24,0,0,.5f);arrow(c,-24,0,180,.5f);return;
            case 43:chain(c,SILVER,5,-23,10,-23,-11,-9,-24,10,-24,23,-10);arrow(c,23,-3,90,.8f);return;
            case 44:rect(c,-17,-15,17,15,4,SILVER);rect(c,-12,-9,12,9,2,0xff405263);return;
            case 45:arrow(c,0,-10,180,1.25f);arrow(c,0,10,0,1.25f);return;
            default:label(c,ALL[i].label,0,0,ALL[i].label.length()>2?18:27);
        }
    }
    void draw(Canvas c,int i,float x,float y,float r,float a,boolean active,float dx,float dy){
        alpha=Math.max(0,Math.min(255,Math.round(a*255)));
        if(alpha==0||r<=0)return;
        int drawAlpha=alpha;
        int slot=active?1:0;
        Bitmap cached=cache[i][slot];
        if(cached==null){
            // Cache only icons actually displayed. No per-frame bitmap allocation.
            cached=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);
            Canvas b=new Canvas(cached);alpha=255;b.translate(72,72);b.scale(72f/49,72f/49);
            gem(b,family(i),active);
            if(ALL[i].kind!=STICK)symbol(b,i);
            cache[i][slot]=cached;
        }
        bitmapPaint.setAlpha(drawAlpha);
        dest.set(x-r,y-r,x+r,y+r);
        c.drawBitmap(cached,null,dest,bitmapPaint);
        if(ALL[i].kind==STICK){
            alpha=drawAlpha;c.save();c.translate(x,y);c.scale(r/49,r/49);
            float sx=dx*25,sy=dy*25;
            circle(c,sx,sy,20,0xff101922);circle(c,sx,sy,18,0xffa7b5c0);
            circle(c,sx,sy,14,0xff536575);circle(c,sx-3,sy-4,8,0xff7d8f9c);c.restore();
        }
    }
}
