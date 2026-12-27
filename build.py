#!/usr/bin/env python3
"""Build the final Dream launcher as a separate app, preserving the stable APK."""
import argparse, hashlib, os, re, shutil, struct, subprocess, sys, tempfile, zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent
DEX_HASH="aa8fe8d13ad0fa75b1a4fffcc053a17d5ed2c14322bf34084586415231be06a9"
MANIFEST_HASH="1ecc58a754c5bbdfd1dc5146716d6115e64f842b15f0d559b00b1aa7f7a2b57c"
BASE_LIBS={
 "lib/arm64-v8a/libSDL3.so":"a236d7dcdf601076cf3cb0fe8ffe5445e7e2c1dc8c52e6e425ddaf838450a5c2",
 "lib/arm64-v8a/libc++_shared.so":"0c52cfab2df0d957d8b346a2bdc5ae8d71feca2591924d77e1cd724d5bf74352",
 "lib/arm64-v8a/librexgpu-xenos.so":"2595bcaab5eaf686ea8404cee25ac509e891353b91de5e97c6b272cf69a81d72",
 "lib/arm64-v8a/librexruntime.so":"5f4bdaada424825cbd4140595507e50fe8b3f6e5db7396988563de5dba7887f4",
 "lib/arm64-v8a/libufc3.so":"2b4820873f5fe12bf5b7111b6fde51feb5c6505f760eb721cffb14e59221372e",
}
BRIDGE="lib/arm64-v8a/libudb_pad.so"
NEW_PACKAGE="com.dreambattle.v50app"
NEW_LABEL="UFC Undisputed 3"
def manifest_attributes(raw):
    """Parse Android binary XML UTF-8/UTF-16 string pools for required fields."""
    def u16(p):return struct.unpack_from("<H",raw,p)[0]
    def u32(p):return struct.unpack_from("<I",raw,p)[0]
    def len8(p):
        b=raw[p]
        return ((((b&127)<<8)|raw[p+1],p+2) if b&128 else (b,p+1))
    strings=[];nodes=[];p=8
    if u16(0)!=3 or u32(4)!=len(raw):raise RuntimeError("Invalid AXML")
    while p<len(raw):
        t,h,n=u16(p),u16(p+2),u32(p+4)
        if h<8 or n<h or p+n>len(raw):raise RuntimeError("Invalid AXML chunk")
        if t==1:
            count,flags,base=u32(p+8),u32(p+16),u32(p+20)
            for i in range(count):
                q=p+base+u32(p+h+4*i)
                if flags&256:
                    _,q=len8(q);sz,q=len8(q);strings.append(raw[q:q+sz].decode("utf-8"))
                else:
                    sz=u16(q);q+=2
                    if sz&0x8000:sz=((sz&0x7fff)<<16)|u16(q);q+=2
                    strings.append(raw[q:q+sz*2].decode("utf-16le"))
        if t==0x102:
            tag=strings[u32(p+20)];start=p+16+u16(p+24);size=u16(p+26);attrs={}
            for i in range(u16(p+28)):
                q=start+i*size;name=strings[u32(q+4)];dtype=raw[q+15];value=u32(q+16)
                attrs[name]=strings[value] if dtype==3 else value
            nodes.append((tag,attrs))
        p+=n
    return nodes

def verify_new_manifest(old,new):
    old_nodes=manifest_attributes(old);new_nodes=manifest_attributes(new)
    # Preserve all functional fields in both activities, features, permissions and SDL metadata.
    for tag in ("uses-sdk","uses-feature","uses-permission","activity","intent-filter","action","category","meta-data"):
        if [a for t,a in old_nodes if t==tag]!=[a for t,a in new_nodes if t==tag]:
            raise RuntimeError("Original Android manifest behavior changed: "+tag)
    app_old=next(a for t,a in old_nodes if t=="application")
    app_new=next(a for t,a in new_nodes if t=="application")
    for k,v in app_old.items():
        if k!="label" and app_new.get(k)!=v:raise RuntimeError("Application attribute changed: "+k)
    if app_new.get("label")!=NEW_LABEL or not isinstance(app_new.get("icon"),int) or not app_new["icon"]:
        raise RuntimeError("Final app label or icon not found")
    if app_new.get("roundIcon")!=app_new.get("icon"):raise RuntimeError("Rounded icon reference mismatch")
    root=next(a for t,a in new_nodes if t=="manifest")
    if root.get("package")!=NEW_PACKAGE:raise RuntimeError("Package mismatch")
    if root.get("versionCode")!=155 or root.get("versionName")!="5.1.4-final" or app_new.get("enableOnBackInvokedCallback")!=0:
        raise RuntimeError("V5.1.4 version or legacy back configuration mismatch")
def digest(b): return hashlib.sha256(b).hexdigest()
def zhash(z,n):
    h=hashlib.sha256()
    with z.open(n) as f:
        for chunk in iter(lambda:f.read(1024*1024),b""): h.update(chunk)
    return h.hexdigest()
def run(*args,capture=False):
    argv=[str(x) for x in args]
    print("+",subprocess.list2cmdline(argv),flush=True)
    return subprocess.run(argv,check=True,text=True,stdout=subprocess.PIPE if capture else None,stderr=subprocess.STDOUT if capture else None).stdout
def version(p):return tuple(int(n) for n in re.findall(r"\d+",p.name))
def first(paths,predicate):
    return next((Path(p).expanduser().resolve() for p in paths if p and predicate(Path(p).expanduser())),None)
def need(path,why):
    if path is None: raise RuntimeError(why)
    return path
def executable(n): return need(shutil.which(n),f"{n} is missing. Install JDK 17/Android build prerequisites.")
def verify_base(apk):
    with zipfile.ZipFile(apk) as z:
        names=z.namelist()
        if len(names)!=len(set(names)):raise RuntimeError("Duplicate APK entries.")
        actual={n:zhash(z,n) for n in names if n.startswith("lib/") and n.endswith(".so")}
        if actual!=BASE_LIBS:raise RuntimeError("Native engine differs from the supplied stable APK. Build stopped.")
        if zhash(z,"classes.dex")!=DEX_HASH or zhash(z,"AndroidManifest.xml")!=MANIFEST_HASH:
            raise RuntimeError("The original Java or manifest differs from the supported APK. Build stopped.")
        if any(re.fullmatch(r"classes[2-9]\d*\.dex",n) for n in names):raise RuntimeError("Unexpected extra DEX.")
        engine=z.read("lib/arm64-v8a/libufc3.so")
        keys=re.findall(r'\b[rb]\("([a-zA-Z0-9_]+)"', (HERE/"src/dev/rexglue/app/udb/Options.java").read_text())
        for key in keys:
            if key.encode()+b"\0" not in engine:
                raise RuntimeError("Unsupported engine setting: "+key)
        print(f"Verified {len(keys)} launcher option names in supplied native engine.",flush=True)
    print("Matched stable Dream 1.4.3: all 5 native libraries, original Java and manifest verified.",flush=True)

def replace_resume(s):
    if ".super Landroid/app/Activity;" not in s:raise RuntimeError("Unexpected SetupActivity superclass.")
    pattern=r"(?m)^\.method [^\n]*\bonResume\(\)V\s*\n[\s\S]*?^\.end method\s*$"
    matches=list(re.finditer(pattern,s))
    if len(matches)!=1:raise RuntimeError("Expected exactly one SetupActivity.onResume method.")
    m=matches[0]
    return s[:m.start()]+""".method protected onResume()V
    .locals 0
    invoke-super {p0}, Landroid/app/Activity;->onResume()V
    invoke-static {p0}, Ldev/rexglue/app/udb/Launcher;->show(Landroid/app/Activity;)V
    return-void
.end method
"""+s[m.end():]

def add_overlay(s):
    if ".super Lorg/libsdl/app/SDLActivity;" not in s:raise RuntimeError("Unexpected ReXActivity superclass.")
    for signature in ("dispatchKeyEvent(", "onBackPressed(", "onDestroy("):
        if any(signature in line for line in s.splitlines() if line.startswith(".method ")):raise RuntimeError("Existing ReXActivity override: "+signature)
    pattern=r"(?m)^\.method [^\n]*\bonCreate\(Landroid/os/Bundle;\)V\s*\n[\s\S]*?^\.end method\s*$"
    matches=list(re.finditer(pattern,s))
    if len(matches)!=1:raise RuntimeError("Expected exactly one ReXActivity.onCreate method.")
    m=matches[0];body=m.group()
    if not re.search(r"invoke-super[^\n]*->onCreate\(Landroid/os/Bundle;\)V",body):
        raise RuntimeError("ReXActivity did not call its original parent.")
    body,n=re.subn(r"(?m)^(\s*)return-void\s*$",r"\1invoke-static/range {p0 .. p0}, Ldev/rexglue/app/udb/OverlayBridge;->attach(Landroid/app/Activity;)V\n\1return-void",body)
    if n!=1:raise RuntimeError("Unexpected ReXActivity return structure.")
    return s[:m.start()]+body+s[m.end():]+"""
.method public dispatchKeyEvent(Landroid/view/KeyEvent;)Z
    .locals 1
    invoke-static {p0, p1}, Ldev/rexglue/app/udb/OverlayBridge;->handleKey(Landroid/app/Activity;Landroid/view/KeyEvent;)Z
    move-result v0
    if-eqz v0, :original
    const/4 v0, 0x1
    return v0
    :original
    invoke-super {p0, p1}, Lorg/libsdl/app/SDLActivity;->dispatchKeyEvent(Landroid/view/KeyEvent;)Z
    move-result v0
    return v0
.end method

.method public onBackPressed()V
    .locals 1
    invoke-static {p0}, Ldev/rexglue/app/udb/OverlayBridge;->handleBack(Landroid/app/Activity;)Z
    move-result v0
    if-nez v0, :done
    invoke-super {p0}, Lorg/libsdl/app/SDLActivity;->onBackPressed()V
    :done
    return-void
.end method

.method public onDestroy()V
    .locals 0
    invoke-static {p0}, Ldev/rexglue/app/udb/OverlayBridge;->detach(Landroid/app/Activity;)V
    invoke-super {p0}, Lorg/libsdl/app/SDLActivity;->onDestroy()V
    return-void
.end method
"""

def patch_smali(stage):
    folder=stage/"smali/dev/rexglue/app"
    for name,fn in [("SetupActivity",replace_resume),("ReXActivity",add_overlay)]:
        p=folder/(name+".smali");p.write_text(fn(p.read_text()),encoding="utf-8")
    print("Patched launcher resume and added overlay, Escape/Back and cleanup hooks around existing SDL activity.")

def icon_image_info(path):
    """Read image dimensions only. No pixel transformations or external dependencies."""
    data=path.read_bytes()
    w=h=0
    if data.startswith(b"\x89PNG\r\n\x1a\n") and len(data)>=24 and data[12:16]==b"IHDR":
        ext=".png";w,h=struct.unpack_from(">II",data,16)
    elif data.startswith(b"\xff\xd8\xff"):
        ext=".jpg";pos=2
        while pos+4<=len(data):
            if data[pos]!=0xff:break
            while pos<len(data) and data[pos]==0xff:pos+=1
            if pos>=len(data):break
            marker=data[pos];pos+=1
            if marker in (0xd8,0xd9,0xda):break
            if marker==0x01 or 0xd0<=marker<=0xd7:continue
            if pos+2>len(data):break
            length=struct.unpack_from(">H",data,pos)[0]
            if length<2 or pos+length>len(data):break
            if marker in (0xc0,0xc1,0xc2,0xc3,0xc5,0xc6,0xc7,0xc9,0xca,0xcb,0xcd,0xce,0xcf) and length>=7:
                h,w=struct.unpack_from(">HH",data,pos+3);break
            pos+=length
    elif len(data)>=12 and data[:4]==b"RIFF" and data[8:12]==b"WEBP":
        ext=".webp";pos=12
        while pos+8<=len(data):
            kind=data[pos:pos+4];length=struct.unpack_from("<I",data,pos+4)[0];pos+=8
            if pos+length>len(data):break
            if kind==b"VP8X" and length>=10:
                w=1+int.from_bytes(data[pos+4:pos+7],"little");h=1+int.from_bytes(data[pos+7:pos+10],"little");break
            if kind==b"VP8 " and length>=10 and data[pos+3:pos+6]==b"\x9d\x01\x2a":
                w,h=struct.unpack_from("<HH",data,pos+6);w&=0x3fff;h&=0x3fff;break
            if kind==b"VP8L" and length>=5 and data[pos]==0x2f:
                bits=struct.unpack_from("<I",data,pos+1)[0];w=(bits&0x3fff)+1;h=((bits>>14)&0x3fff)+1;break
            pos+=length+(length&1)
    else:raise RuntimeError("Local app icon must contain PNG, JPEG or WebP image data.")
    if not (0<w<=4096 and 0<h<=4096 and 1/4<=w/h<=4):
        raise RuntimeError("App icon dimensions are missing or unsupported (maximum 4096 pixels per side; aspect ratio 1:4 to 4:1).")
    return ext,w,h

def icon_insets(w,h):
    # AdaptiveIconDrawable exposes the inner 72/108 square. Fit the smaller
    # image dimension to that square, preserving the supplied art's proportions.
    # For portrait covers, bias the crop upward to keep the title and face.
    viewport=2/3;edge=(1-viewport)/2
    scale=viewport/min(w,h);dw=w*scale;dh=h*scale
    left=edge-(dw-viewport)*0.5;top=edge-(dh-viewport)*0.15
    return left,top,1-left-dw,1-top-dh

def stage_resources(t,icon=None):
    """Stage original backgrounds, and a framework-masked adaptive icon."""
    res=t/"staged-res"
    shutil.copytree(HERE/"res",res)
    nodpi=res/"drawable-nodpi";nodpi.mkdir()
    for name in ("arena","fighters"):
        shutil.copyfile(HERE/"assets"/"udb"/(name+".png"),nodpi/("udb_"+name+".png"))
    if icon is not None:
        icon=Path(icon).expanduser().resolve()
        if not icon.is_file() or icon.stat().st_size>20*1024*1024:
            raise RuntimeError("A local app icon must be an existing PNG/JPG/WebP file below 20 MB.")
        ext,w,h=icon_image_info(icon)
        shutil.copyfile(icon,nodpi/("udb_icon_art"+ext))
        print("Using supplied local app icon with adaptive mask:",icon,flush=True)
    else:
        w=h=108
        shutil.copyfile(res/"drawable"/"udb_icon.xml",res/"drawable"/"udb_icon_art.xml")
    # Leave the old vector as a legacy fallback. All supported devices select
    # this API-26+ adaptive drawable and its system-defined rounded mask.
    left,top,right,bottom=icon_insets(w,h)
    (res/"drawable"/"udb_icon_foreground.xml").write_text(
        '<inset xmlns:android="http://schemas.android.com/apk/res/android" '
        'android:drawable="@drawable/udb_icon_art" '
        f'android:insetLeft="{left*100:.5f}%" android:insetTop="{top*100:.5f}%" '
        f'android:insetRight="{right*100:.5f}%" android:insetBottom="{bottom*100:.5f}%" />\n',encoding="utf-8")
    adaptive=res/"drawable-anydpi-v26";adaptive.mkdir()
    (adaptive/"udb_icon.xml").write_text(
        '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
        '  <background android:drawable="@android:color/black"/>\n'
        '  <foreground android:drawable="@drawable/udb_icon_foreground"/>\n'
        '</adaptive-icon>\n',encoding="utf-8")
    return res

def local_icon(explicit=None):
    if explicit is not None:return explicit
    return next((p for p in (HERE/"launcher-icon.webp",HERE/"launcher-icon.png",HERE/"launcher-icon.jpg",HERE/"launcher-icon.jpeg") if p.is_file()),None)

def build_resources(bt,android,t,icon=None):
    compiled=t/"resources.zip"
    run(bt/"aapt2","compile","--dir",stage_resources(t,icon),"-o",compiled)
    apk=t/"resources.apk"
    run(bt/"aapt2","link","-I",android,"--manifest",HERE/"AndroidManifest.xml",
        "--min-sdk-version","34","--target-sdk-version","34","-o",apk,compiled)
    return apk

def pack(base, modified_dex, overlay_dex, bridge, resources, out):
    with zipfile.ZipFile(base) as source,zipfile.ZipFile(resources) as res,zipfile.ZipFile(out,"w",allowZip64=True) as dest:
        for info in source.infolist():
            n=info.filename
            if n in {"classes.dex","AndroidManifest.xml","resources.arsc"} or n.startswith("res/") or n.upper().startswith("META-INF/"):continue
            if n.startswith("assets/udb/"):raise RuntimeError("Unexpected existing launcher assets")
            with source.open(info) as a,dest.open(info,"w",force_zip64=False) as b:shutil.copyfileobj(a,b,1024*1024)
        for info in res.infolist():
            if info.filename in {"AndroidManifest.xml","resources.arsc"} or info.filename.startswith("res/"):
                dest.writestr(info,res.read(info))
        for f in sorted((HERE/"assets").rglob("*")):
            if f.is_file():dest.write(f,f.relative_to(HERE).as_posix(),compress_type=zipfile.ZIP_DEFLATED)
        dest.write(modified_dex,"classes.dex",compress_type=zipfile.ZIP_DEFLATED)
        dest.write(overlay_dex,"classes2.dex",compress_type=zipfile.ZIP_DEFLATED)
        dest.write(bridge,BRIDGE,compress_type=zipfile.ZIP_DEFLATED)

def assert_output(base,out,resources):
    with zipfile.ZipFile(base) as old,zipfile.ZipFile(out) as z,zipfile.ZipFile(resources) as res:
        names=z.namelist()
        if len(names)!=len(set(names)):raise RuntimeError("Duplicate output entries.")
        libs={n:zhash(z,n) for n in names if n.startswith("lib/") and n.endswith(".so")}
        if {n:h for n,h in libs.items() if n!=BRIDGE}!=BASE_LIBS or BRIDGE not in libs:
            raise RuntimeError("An existing native library was changed or omitted.")
        for n in old.namelist():
            if n in {"classes.dex","AndroidManifest.xml","resources.arsc"} or n.startswith("res/") or n.upper().startswith("META-INF/"):continue
            if zhash(old,n)!=zhash(z,n):raise RuntimeError("Original APK asset changed: "+n)
        for n in res.namelist():
            if n in {"AndroidManifest.xml","resources.arsc"} or n.startswith("res/"):
                if zhash(res,n)!=zhash(z,n):raise RuntimeError("Launcher resource mismatch: "+n)
        for f in (HERE/"assets").rglob("*"):
            if f.is_file() and digest(f.read_bytes())!=zhash(z,f.relative_to(HERE).as_posix()):raise RuntimeError("Launcher asset mismatch")
        if "classes2.dex" not in names or zhash(z,"classes.dex")==DEX_HASH:raise RuntimeError("Launcher changes missing.")
        if z.testzip():raise RuntimeError("APK archive integrity failure.")
def signer(bt,apk):
    report=run(bt/"apksigner","verify","--print-certs",apk,capture=True)
    m=re.findall(r"Signer #\d+ certificate SHA-256 digest: ([\da-fA-F]+)",report or "")
    if len(m)!=1:raise RuntimeError("Could not verify a single APK signer: "+str(report))
    return m[0].lower()
def find_sdl(args):
    if args.sdl_include:
        p=args.sdl_include.expanduser().resolve()
        if (p/"SDL3/SDL.h").is_file():return p
        raise RuntimeError("--sdl-include must point to the include folder containing SDL3/SDL.h.")
    if os.getenv("SDL_INCLUDE"):
        p=Path(os.environ["SDL_INCLUDE"])
        if (p/"SDL3/SDL.h").is_file():return p.resolve()
    for root in [Path.home()/"ufc-build/rexglue-sdk",Path.home()/"ufc-build/Ultimate_Dream_Android_1.4.3"]:
        if root.is_dir():
            for h in root.rglob("SDL3/SDL.h"):
                if h.is_file() and (h.parent/"SDL_joystick.h").is_file():return h.parent.parent.resolve()
    raise RuntimeError("SDL3 headers not found. Run: find ~/ufc-build -path '*/SDL3/SDL.h' ; then pass --sdl-include <its include directory>.")

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("apk",type=Path);p.add_argument("--check",action="store_true")
    p.add_argument("--apktool-jar",type=Path);p.add_argument("--sdk",type=Path);p.add_argument("--ndk",type=Path)
    p.add_argument("--sdl-include",type=Path);p.add_argument("--keystore",type=Path)
    p.add_argument("--icon",type=Path,help="Local PNG/JPEG/WebP app icon; detected automatically as launcher-icon.webp/png/jpg/jpeg.")
    p.add_argument("--out",type=Path,default=HERE/"UFC Undisputed 3.apk")
    a=p.parse_args();apk=a.apk.expanduser().resolve();output=a.out.expanduser().resolve()
    verify_base(apk)
    if a.check:
        print("Separate app ID:",NEW_PACKAGE,"| label:",NEW_LABEL)
        return
    if output.exists() or output==apk:raise RuntimeError("Output already exists; choose a new --out file.")
    sdk=need(first([a.sdk,os.getenv("ANDROID_SDK_ROOT"),os.getenv("ANDROID_HOME"),Path.home()/"Android/Sdk",Path.home()/"Android/sdk"],lambda p:(p/"platforms").is_dir()),"Android SDK missing; pass --sdk.")
    android=need(first(sorted((sdk/"platforms").glob("android-*"),key=version,reverse=True),lambda p:version(p)>=(34,) and (p/"android.jar").is_file()),"Android SDK Platform 34 or later required.")/"android.jar"
    bt=need(first(sorted((sdk/"build-tools").glob("*"),key=version,reverse=True),lambda p:version(p)>=(34,) and all((p/n).is_file() for n in ["d8","zipalign","apksigner","aapt2"])),"Android Build Tools 34+ required.")
    ndk=need(first([a.ndk,os.getenv("ANDROID_NDK_HOME"),os.getenv("ANDROID_NDK_ROOT"),*sorted((sdk/"ndk").glob("*"),key=version,reverse=True)],lambda p:(p/"toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android30-clang++").is_file()),"NDK not found. Specify --ndk /path/to/your/Android/NDK.")
    clang=ndk/"toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android30-clang++"
    sdl=find_sdl(a);print("SDL headers:",sdl,flush=True)
    javac=executable("javac");java=executable("java")
    jar=a.apktool_jar or (Path(os.getenv("APKTOOL_JAR")) if os.getenv("APKTOOL_JAR") else None)
    apktool=[java,"-jar",jar.expanduser().resolve()] if jar else [executable("apktool")]
    run(*apktool,"--version")
    # V5.1.4 uses the established V5 package ID. Use the same key to update V5.
    default=Path.home()/".android/debug.keystore"
    project=Path.home()/"ufc-build/Ultimate_Dream_Android_1.4.3/out"
    candidates=[a.keystore,default]
    if project.is_dir():candidates+=sorted(project.rglob("debug.keystore"))
    if a.keystore:candidates=[a.keystore]
    key=None;key_digest=None
    for candidate in candidates:
        if not candidate or not Path(candidate).expanduser().is_file():continue
        candidate=Path(candidate).expanduser().resolve()
        cert=subprocess.run([executable("keytool"),"-exportcert","-keystore",str(candidate),"-storepass","android","-alias","androiddebugkey"],stdout=subprocess.PIPE,stderr=subprocess.PIPE)
        if cert.returncode==0 and cert.stdout:
            key=candidate;key_digest=digest(cert.stdout);break
    if key is None:raise RuntimeError("Debug key missing. Pass --keystore with the Ubuntu debug.keystore.")
    print("V5.1.4 app ID:",NEW_PACKAGE,flush=True)
    print("Using existing local debug key:",key,flush=True)
    with tempfile.TemporaryDirectory(prefix="dream_final_") as tmp:
        t=Path(tmp);stage=t/"decoded";classes=t/"classes";dex=t/"dex"
        classes.mkdir();dex.mkdir()
        # APKTool only supplies the patched first DEX. Manifest and resources come from the unmodified APK.
        run(*apktool,"d","-r","-f",apk,"-o",stage)
        patch_smali(stage)
        rebuilt=t/"rebuilt.apk";run(*apktool,"b","-f",stage,"-o",rebuilt)
        with zipfile.ZipFile(rebuilt) as z:
            if "classes.dex" not in z.namelist():raise RuntimeError("APKTool produced no DEX.")
            z.extract("classes.dex",t/"patched")
        sources=sorted((HERE/"src").rglob("*.java"))
        run(javac,"-encoding","UTF-8","-source","8","-target","8","-classpath",android,"-d",classes,*sources)
        j=t/"overlay.jar"
        with zipfile.ZipFile(j,"w",zipfile.ZIP_DEFLATED) as z:
            for f in classes.rglob("*.class"):z.write(f,f.relative_to(classes).as_posix())
        run(bt/"d8","--min-api","30","--lib",android,"--output",dex,j)
        if [x.name for x in dex.glob("*.dex")]!=["classes.dex"]:raise RuntimeError("Unexpected D8 output.")
        with zipfile.ZipFile(apk) as z:
            z.extract("lib/arm64-v8a/libSDL3.so",t)
        lib=t/"lib/arm64-v8a";bridge=t/"libudb_pad.so"
        run(clang,"-std=c++17","-O2","-fPIC","-shared","-fvisibility=hidden","-static-libstdc++",
            "-I",sdl,HERE/"native/udb_pad.cpp",lib/"libSDL3.so",
            "-Wl,--no-undefined","-Wl,-soname,libudb_pad.so","-Wl,-z,max-page-size=16384",
            "-Wl,--exclude-libs,ALL","-o",bridge)
        resources=build_resources(bt,android,t,local_icon(a.icon))
        unsigned=t/"unsigned.apk";pack(apk,t/"patched/classes.dex",dex/"classes.dex",bridge,resources,unsigned)
        aligned=t/"aligned.apk"
        # Build Tools 34 supports -p; newer ones support -P 16. The original manifest extracts libs.
        helptext=subprocess.run([str(bt/"zipalign"),"-h"],text=True,stdout=subprocess.PIPE,stderr=subprocess.STDOUT).stdout
        align=["-P","16"] if "-P" in helptext else ["-p"]
        run(bt/"zipalign",*align,"-f","4",unsigned,aligned)
        signed=t/"signed.apk"
        run(bt/"apksigner","sign","--ks",key,"--ks-pass","pass:android","--key-pass","pass:android","--ks-key-alias","androiddebugkey","--out",signed,aligned)
        if signer(bt,signed)!=key_digest:raise RuntimeError("Output signing certificate does not match the selected local key.")
        # Verify Android's own manifest parser sees the new package before delivering.
        if (bt/"aapt").is_file():
            info=run(bt/"aapt","dump","badging",signed,capture=True)
        elif (bt/"aapt2").is_file():
            info=run(bt/"aapt2","dump","badging",signed,capture=True)
        else:raise RuntimeError("No Android manifest verifier (aapt/aapt2).")
        if "package: name='"+NEW_PACKAGE+"'" not in info:raise RuntimeError("Android package verification failed.")
        with zipfile.ZipFile(apk) as original,zipfile.ZipFile(signed) as result:
            verify_new_manifest(original.read("AndroidManifest.xml"),result.read("AndroidManifest.xml"))
        print("Verified final app label, icon, package and unchanged activity/permission metadata.",flush=True)
        assert_output(apk,signed,resources)
        output.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(signed,output)
    print("SUCCESS:",output,flush=True)
    print("All 5 original native libraries verified byte-identical. Original non-UI assets preserved. Final launcher resources and input adapter verified. Game data and configuration never touched during build.",flush=True)
if __name__=="__main__":
    try:main()
    except (OSError,RuntimeError,ValueError,KeyError,subprocess.CalledProcessError,zipfile.BadZipFile) as e:
        print("BUILD STOPPED:",e,file=sys.stderr);sys.exit(1)
