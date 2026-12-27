# Ultimate Dream Battle — Android Launcher V5.1.4

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)
[![Platform: Android ARM64](https://img.shields.io/badge/platform-Android%20ARM64-green.svg)](docs/BUILD.md)
[![Release status: source kit](https://img.shields.io/badge/release-V5.1.4%20source%20kit-important.svg)](RELEASE_NOTES.md)

![Original cinematic MMA arena artwork used in the launcher](assets/udb/arena.png)

**An unofficial, open-source Android launcher and touchscreen-controller overlay for the Dream Battle Android 1.4.3 recompilation project.** V5.1.4 builds on the working V4.1 controller implementation and preserves the supplied Dream native engine without changing its five original libraries.

> **Scope:** This release contains the V5.1.4 launcher, controller source and local APK packaging tools. It is not a standalone game, not an independent Xbox 360 emulator, and does not include the underlying game executable, game data, mods, DLC, copyrighted music, shader cache, a base APK, or a signed release APK. You need your own legally obtained copy and the exact supported local Android base. Do not expect arbitrary versions or other ports to work.

## Features

| Area | Features |
| --- | --- |
| Launcher | Original landscape dark/red UI, app icon, original arena and fighter artwork displayed immediately, cross-fading slideshow, animated tabs, persistent settings scroll, Home, Graphics, Performance, Gameplay, Cheats, Mods, Fighters, Music, Controls, Setup, Support and Credits |
| In-game menu | Bottom ESC handle, Android Back or keyboard Escape; resume, Start/pause, touch editor, native settings, offline cheats and save-aware exit |
| Cheats | Unlock everything, free shop items, maximum CAF stats and career auto-training; next-launch settings or live via the native Unlocks menu |
| Controls | 46 available controller actions (17 visible by default), actual SDL gamepad events, floating LS/RS bases, wider floating activation region, manual Fight/Menu switching, mirrored directional actions, finite offline combo shortcuts |
| Editor | One customizable control layout; add/remove, drag, pinch resize, opacity, labels, individual stick sensitivity and dead zone, reset, save/cancel |
| Graphics | Native-engine settings for resolution, AMD FSR/bilinear scaling, sharpness, aspect ratio, MSAA, anisotropic filtering, shadows, reflections, depth of field and post-processing |
| Performance | Vertical sync, adaptive game speed, rendering frame cap, pipeline precache and texture pool; no unsupported high-FPS unlock or frame generation |
| Gameplay and mods | Supported cut and bleeding modifiers, roster capacity, mod switches, unlocks, career settings and a reversible config backup |
| Fighters and music | Read local disc/mod roster data, edit 22 fighter ratings and overall by ID, manage user-supplied tracks and walkout assignments |
| Stability | Preserve the five original native libraries byte-for-byte; original-controls fallback; no automatic graphics changes at startup; separate application ID |

The custom combat shortcuts are intended for **offline play only**. The launcher does not verify every online/session state. Use standard controls for online play.

## Get started

### Windows (with an existing Ubuntu/WSL Android build toolchain)

1. Download or clone the source repository and open its root.
2. Supply your own **UltimateDreamBattle-1.4.3-test.apk** (the exact supported original APK, not the prior V4.1 modified output) and **apktool.jar** in the repository root.
3. Double-click `BUILD-FINAL.cmd`, or from PowerShell run:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\Build-Final.ps1
   ```

4. After the build reports SUCCESS, transfer the generated `UFC Undisputed 3.apk` to your phone. The installed app is labeled UFC Undisputed 3 (unofficial fan launcher). The app uses package ID `com.dreambattle.v50app` and updates V5 using the same signing key; it installs separately from the original 1.4.3 version.
5. Grant file access when prompted, and use your existing **DreamBattle** game folder with `assets/default.xex` and `shader_cache_vk.bin`. Back up your saves and configuration first.

**Important:** This requires the matching installed SDK/NDK, Java, SDL3 headers and a local debug keystore from the existing Android build workflow. If those prerequisites are missing, the double-click script is not a complete installer. See [build instructions and exact compatibility checks](docs/BUILD.md).

### Linux / WSL

```bash
python3 build.py "/path/to/UltimateDreamBattle-1.4.3-test.apk" --check
python3 build.py "/path/to/UltimateDreamBattle-1.4.3-test.apk" \
  --apktool-jar "/path/to/apktool.jar" \
  --sdk "$HOME/Android/Sdk"
```

See [BUILD.md](docs/BUILD.md) for non-standard SDK, NDK, SDL and signing paths.

## Personal app icon

For your local build, place your own `launcher-icon.webp`, `launcher-icon.png`, or `launcher-icon.jpg` next to BUILD-FINAL.cmd. The builder uses that image automatically as artwork inside a native Android adaptive icon, preserving its proportions with an upward-biased crop. Android applies the device's launcher icon mask; no source edits are required. Without a local image, the original public-source icon remains. Local icons are excluded from Git, and the public kit contains no official game cover artwork. See [build instructions](docs/BUILD.md).

## Preview artwork

![Original fighter entrance artwork used in the rotating launcher slideshow](assets/udb/fighters.png)

These are the actual two bundled generated background assets, not screenshots or a claim of completed device rendering.

## Testing and release status

- The exact supplied 1.4.3 base's original DEX, manifest and five library hashes were checked.
- The controller logic, all 46 mappings, seven mirrored action inputs, manual mode, floating region, layout editor gestures, configuration save/restore and mocked SDL bridge passed host tests.
- All 46 exposed setting names were found in the matching native library.
- The builder checks that all five original native libraries remain byte-identical; the inherited repacker was tested with synthetic fixtures.
- The maintainer reported positive results with V5. V5.1 added host-checked key hooks and SDL close-event selection/failure handling. The V5.1.4 build **has not been compiled, signed or tested on a physical Android device in the assistant's environment**. Treat this as a final source release candidate, not a guaranteed stable binary.

Run the host tests with:

```bash
bash tests/run.sh
```

Some advanced options depend on the engine/device and may not have a visible effect. Higher resolution or memory settings may reduce performance. This launcher cannot implement rulesets, mod compatibility or renderer capabilities absent from its base. Read [known limitations](RELEASE_NOTES.md) before changing settings.

## Source layout

```text
src/dev/rexglue/app/udb/        Launcher, configuration, roster, overlay bridge
src/io/github/fncreborn/android/  Controller catalog, input state, icons, editor
native/udb_pad.cpp            SDL3 virtual gamepad and normal-window-close adapter
res/                         Original launcher icon
assets/udb/                  Original generated background art
build.py                     Local APK builder and integrity checks
tests/                       Host tests and API-shaped mocks
docs/                        Build, controls, publishing and provenance
licenses/                    Preserved upstream attribution and notices
```

The detailed source origins, including the original Dream/UFC3ReX project, are in [source provenance](docs/SOURCE_PROVENANCE.md). The final source kit is not the entire native engine source tree; obtain the upstream source and exact Android changes independently.

## Support & community

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-TAUFIQ-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/taufiq11)
[![Discord](https://img.shields.io/badge/Discord-Join_the_community-5865F2?logo=discord&logoColor=white)](https://discord.gg/XUmJdzMAr)

Optional donations support Android launcher development and testing. All launcher features remain available without a donation. The launcher opens both links externally; no advertising SDK, tracking or in-app payments are bundled. Only the original launcher development is being supported, not the sale or redistribution of game data or game mods.

More details: [Support and community](docs/SUPPORT.md).

## Credits

- **TAUFIQ** — Android build and launcher developer, project maintainer, control requirements, integration, user testing and feedback.
- **ChatGPT (OpenAI)** — AI-assisted contributor: Android launcher, control overlay and editor, settings integration, in-game menu and scroll/animation improvements, local build tooling, mock tests, original generated art and documentation.
- **360recomper and YucaGuapo**, UFC3ReX and Dream Battle contributors — original project and upstream game recompilation work.
- Original Android port contributors, ReXGlue SDK, Tom Clay and contributors, Xenia, Ben Vanik and contributors, nefariousjosiah, re:Blue, plume, XenosRecomp, SDL, Vulkan, SIMDe, AMD and the remaining dependency contributors.

See [CONTRIBUTORS.md](CONTRIBUTORS.md), [CREDITS.md](CREDITS.md) and the preserved [upstream credits](licenses/UPSTREAM-CREDITS.md).

## License and disclaimer

The launcher source files retain the GNU GPL version 3 notices; the new mobile source is marked GPL-3.0-or-later. See [LICENSE](LICENSE), [upstream licensing](licenses/UPSTREAM-LICENSE.txt), and [third-party notices](licenses/). Individual upstream components retain their respective licenses. This repository makes no claim to ownership of upstream game code, game assets, names, or trademarks.

Unofficial fan project. Not affiliated with, sponsored by, or endorsed by EA, THQ, UFC, Microsoft or any other rights holder. No original game data is included. Use only legally obtained game files, mods and music. Do not upload copyrighted base APKs, proprietary game files, or signing keys to this repository.
