# Source provenance

## V5 additions included here

- Java launcher, UI and settings editor, roster reader, and overlay host integration.
- V4.1 controller input state, catalog, pictograms and touch editor, carried forward with V5 floating-origin drawing, extended activation and manual Fight/Menu toggle.
- SDL3 JNI adapter, local APK packaging and signing scripts, custom icon, generated launcher images, host tests and documentation.

All final V5 launcher source needed by build.py is in this repository. The GitHub edition adds contributor attribution to the in-app Credits page and public docs. Build scripts are generalized to use local files rather than developer-specific prior-kit folder names. No native-engine behavior was modified for this edition.

## Upstream source (not vendored)

The original supplied project identified itself as [360recomper/UFC3ReX](https://github.com/360recomper/UFC3ReX), based on its v1.4.0 source plus Android 1.4.3 changes. The [ReXGlue SDK](https://github.com/rexglue/rexglue-sdk) source was identified by the supplied Android instructions at nightly-20261002-bd833a2a plus the relevant SDK fixes and Android patches. The native renderer incorporates nefariousjosiah's SvR 2010 recompilation renderer and the re:Blue stack. Full original notices are preserved in licenses/UPSTREAM-CREDITS.md.

The local launcher uses a matching APK rather than attempting to rebuild its engine. The original base's complete build provenance and exact corresponding native source have not been independently reproduced here. These upstream references describe its documented origin and do not certify that a fresh build will be byte-identical.

## Why the base APK and earlier experiments are excluded

The final launcher source is separate from earlier experimental native renderer diagnostics, other-port prototypes and game data. Those older experiments were not integrated into V5 as engine patches. No proprietary game executable, decompiled third-party port source, original UFC game art, mod packs, or binary libraries are bundled or committed.

If a maintainer later intends to distribute a compiled APK that includes the native base, first verify redistribution rights, applicable upstream notices and all relevant source-distribution obligations. Do not infer that the license on this launcher automatically covers externally supplied game binaries.

## V5.1 additions
Original port menu, Android Back/Escape hooks, settings scroll preservation, animation improvements, real offline-cheat configuration rows, and an SDL window-close adapter. The five original native libraries are still not changed.

## V5.1.1 additions
Developer display name TAUFIQ and external support/community links. No other engine or input changes.

## V5.1.2 additions
The original generated arena and fighter artwork is unchanged; the resource builder stages both as drawable resources and the launcher assigns an immediate first slide. Private user-supplied app icon images are optional inputs and intentionally excluded from this repository.

## V5.1.4 additions
Native Android adaptive icon resources and proportional crop layout; the user-provided local artwork stays byte-identical and is not bundled in the public source.
