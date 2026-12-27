"""Regression checks for the fail-closed activity patch and settings update paths."""
import sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import build
base=""".class public Ldev/rexglue/app/ReXActivity;
.super Lorg/libsdl/app/SDLActivity;

.method public onCreate(Landroid/os/Bundle;)V
    .locals 0
    invoke-super {p0, p1}, Lorg/libsdl/app/SDLActivity;->onCreate(Landroid/os/Bundle;)V
    return-void
.end method
"""
patched=build.add_overlay(base)
for name in ("attach","handleKey","handleBack","detach"):
    assert patched.count("OverlayBridge;->"+name+"(")==1
assert patched.index("->onCreate(")<patched.index("OverlayBridge;->attach(")
for name in ("dispatchKeyEvent(Landroid/view/KeyEvent;)Z","onBackPressed()V","onDestroy()V"):
    assert ".method public "+name in patched
    assert "SDLActivity;->"+name in patched
for bad in (patched,base.replace("SDLActivity;","OtherActivity;"),base.replace("return-void","return-void\n    return-void")):
    try:build.add_overlay(bad)
    except RuntimeError:pass
    else:raise AssertionError("Unexpected original activity accepted")
print("PASS: overlay/ESC/Back/destroy hooks preserve original parent and reject unsupported activities.")
launcher=(build.HERE/"src/dev/rexglue/app/udb/Launcher.java").read_text()
choose=launcher.split("void choose(Options.Row row,Button value){",1)[1].split("void mods()",1)[0]
assert "value.setText(" in choose and "page(" not in choose and "setContentView" not in choose
assert "scrollPositions.put(tab,currentScroll.getScrollY())" in launcher
print("PASS: launcher option save updates existing row rather than rebuilding the screen (source regression).")

# Regression: a visible initial background before any slideshow scheduling; original bytes
# are staged as real drawable resources, and local icon overrides never alter source.
import tempfile
home=launcher.split("void home(){",1)[1].split("int slideResource(",1)[0]
assert home.index("slides[0].setAlpha(1f)")<home.index("deck.postDelayed(slider,6500)")
assert home.index("slides[0].setImageResource(arena)")<home.index("deck.postDelayed(slider,6500)")
assert "onViewAttachedToWindow" in home and "onViewDetachedFromWindow" in home
art=build.HERE/"assets/udb"
with tempfile.TemporaryDirectory() as tmp:
    staged=build.stage_resources(Path(tmp))
    for name in ("arena","fighters"):
        assert (staged/"drawable-nodpi"/("udb_"+name+".png")).read_bytes()==(art/(name+".png")).read_bytes()
    assert (staged/"drawable/udb_icon.xml").is_file()
    assert (staged/"drawable-anydpi-v26/udb_icon.xml").is_file()
with tempfile.TemporaryDirectory() as tmp:
    staged=build.stage_resources(Path(tmp),art/"arena.png")
    assert (staged/"drawable/udb_icon.xml").exists() # legacy fallback
    assert (staged/"drawable-nodpi/udb_icon_art.png").read_bytes()==(art/"arena.png").read_bytes()
    assert "<adaptive-icon" in (staged/"drawable-anydpi-v26/udb_icon.xml").read_text()
    import xml.etree.ElementTree as ET
    root=ET.parse(staged/"drawable/udb_icon_foreground.xml").getroot()
    assert root.tag=="inset"
    ns="{http://schemas.android.com/apk/res/android}"
    l,t,r,b=build.icon_insets(1024,1264)
    assert abs((1-l-r)/(1-t-b)-1024/1264)<1e-6
    assert root.attrib[ns+"drawable"]=="@drawable/udb_icon_art"
    assert (build.HERE/"res/drawable/udb_icon.xml").is_file()
with tempfile.TemporaryDirectory() as tmp:
    bad=Path(tmp)/"invalid.webp";bad.write_bytes(b"not an image")
    try:build.stage_resources(Path(tmp),bad)
    except RuntimeError:pass
    else:raise AssertionError("Invalid local icon accepted")
print("PASS: immediate first background, attach/detach slideshow handling, exact drawable staging, and local icon override.")

print("PASS: adaptive icon selector and aspect-ratio-preserving crop.")
