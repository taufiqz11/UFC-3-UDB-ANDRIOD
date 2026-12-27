# Build and compatibility

This repository builds a new launcher from a user-supplied Dream 1.4.3 Android test APK. The native engine is not rebuilt. It does not download or distribute an APK or game files.

## Requirements

- Linux or Windows with an installed WSL Ubuntu environment.
- Python 3, Java JDK 17+ (including java, javac, keytool).
- Android SDK Platform 34+ and Build Tools 34+ (aapt2, d8, zipalign, apksigner).
- Installed arm64 Android NDK with Linux host binaries.
- Matching SDL3 headers from the same ReXGlue SDK installation used for the original Dream APK.
- Apktool JAR (supply your own local installation from the official Apktool project).
- A local debug signing key (default Android debug-key credentials as expected by this builder). Never commit your key.
- The exact known Dream 1.4.3 base APK, not an arbitrary release or a modified V4.1 APK.

The supplied original APK used for verification had SHA-256:

```
455084326fe782fe32946eca5fe939a92055aa573759c5f5338c88d80ce01e93
```

The stronger functional compatibility check compares the original DEX, manifest and five native libraries rather than relying only on the complete ZIP hash. Run:

```bash
python3 build.py "/path/to/UltimateDreamBattle-1.4.3-test.apk" --check
```

If it fails, do not force the build. A different base would require independent compatibility work. The APK itself is not provided by this repository.

## Windows with WSL

Place the APK and apktool.jar beside Build-Final.ps1. Double-click BUILD-FINAL.cmd or use the following from PowerShell:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\Build-Final.ps1
```

The wrapper uses the already installed WSL SDK and searches known local locations; no additional SDK installation is performed. It does not modify the machine's persistent PowerShell execution policy. To specify existing input files:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\Build-Final.ps1 -BaseApk "C:\path\to\UltimateDreamBattle-1.4.3-test.apk" -ApkToolJar "C:\path\to\apktool.jar"
```

## Optional personal app icon

Put your own `launcher-icon.webp`, `launcher-icon.png`, `launcher-icon.jpg` or `launcher-icon.jpeg` alongside BUILD-FINAL.cmd. The builder stages its exact bytes as the foreground artwork of an adaptive icon, with an aspect-ratio-preserving crop. It also supplies the roundIcon attribute. Android's launcher chooses the final mask, which can be rounded square, circle or another device-specific shape. The image is not altered or committed to source. For an explicit path, use `build.py --icon /path/to/image.webp` together with the base and build options.

The original arena and fighter backgrounds are included as assets and compiled Android drawable resources. The opening image is assigned immediately. Slideshow can be disabled without losing the first image.

Keep any copyrighted cover art local: the repository does not include it or grant redistribution rights.

## Linux / WSL, explicit paths

```bash
python3 build.py "/path/to/UltimateDreamBattle-1.4.3-test.apk" \
  --apktool-jar "/path/to/apktool.jar" \
  --sdk "$HOME/Android/Sdk" \
  --ndk "/path/to/ndk" \
  --sdl-include "/path/to/include" \
  --keystore "/path/to/debug.keystore" \
  --out "UFC Undisputed 3.apk"
```

The SDL include directory contains SDL3/SDL.h. The NDK should contain the matching Linux-host ARM64 compiler. SDK/NDK, SDL headers and the debug key are local prerequisites, not repository content. Flags for those tools may be omitted when auto-detection finds compatible installed paths.

The builder modifies a temporary copy of the Java DEX and adds the new UI, original icon and SDL virtual input and normal-window-close adapter. It signs the new package with your local debug key and validates the output. It never changes the input APK or writes game data while building.

## Install

Transfer the generated `UFC Undisputed 3.apk` to the phone. It updates V5 if signed with the same local key (package com.dreambattle.v50app, version code 155); it remains separate from the original 1.4.3 app. If Android reports a signing mismatch, keep your existing V5 installation and build with the original V5 debug key; do not uninstall just to force the update. Grant requested all-files access. The external game directory expected by the base engine is DreamBattle, with assets/default.xex and shader_cache_vk.bin. This project does not supply them. Keep your original working version and your local saves backed up. Do not run both versions concurrently against the shared data directory.

Run `bash tests/run.sh` for the host tests. The stubs are used only for host tests, never shipped into the Android APK. Android build, signing and physical-device validation remain to be completed for this final source release.
