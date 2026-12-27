# V5.1.4 Final — Android launcher and controller source release

**Suggested tag:** v5.1.4-final
**Release type:** Source / local-build release candidate (not an independently tested APK)

## Highlights
- Native Android adaptive icon and roundIcon metadata replace the rectangular cover thumbnail. The supplied local cover keeps its proportions; system UI controls the final rounded shape.
- Local APK filename and installed app label: UFC Undisputed 3. The public project remains the unofficial Dream Battle launcher.
- Original arena and fighter slides restored as drawable resources; first image visible before slideshow starts.
- Optional local launcher icon override uses the supplied PNG, JPEG or WebP; no proprietary cover image included in the public source kit.
- Added TAUFIQ developer attribution and a Support & community page with [Buy Me a Coffee](https://buymeacoffee.com/taufiq11) and [Discord](https://discord.gg/XUmJdzMAr). Donations are optional; no ads or in-app payments.
- Refined Android landscape launcher with scroll-preserving settings, animated tabs, button feedback and cross-fading slideshow.
- In-game ESC / Android Back menu with Resume, Pause/Start, Touch controls, Engine settings, Offline cheats and safe exit request.
- Four built-in offline cheat flags: unlock everything, free shop items, maximum created fighter stats and career auto-training. Launcher/config toggles apply next launch; native Unlocks menu provides live options.
- Final V4.1 single-layout controller integration with 46 available actions, floating analog sticks, manual Fight/Menu mode, flexible editing, and independent stick tuning.
- 46 native configuration keys presented across graphics, performance, gameplay, mods and music.
- Local fighter ratings and user-owned music tools.
- PowerShell/double-click build wrapper for an existing WSL Android toolchain.
- Same V5 Android application ID, version code 155. Preserves the five original Dream native libraries byte-for-byte.

## Build
Download or clone the source, supply the exact local Dream 1.4.3 base and apktool.jar, and run BUILD-FINAL.cmd on Windows with WSL or build.py on Linux. See [docs/BUILD.md](docs/BUILD.md). Back up saves and config and keep the original working APK installed.

## Validation
Host tests passed for controller mappings, mirrored directions, floating activation, manual mode, editor gestures, TOML settings and the mocked SDL adapter. Base identity checks, activity hook fixtures, settings scroll-regression source checks and mocked normal-window-close behavior passed. The maintainer reported positive gameplay results using V5. The V5.1.4 APK still needs an actual Android SDK/NDK build and device test; it is not offered as a verified APK.

## Known limitations
- Exit game asks the existing engine to close normally. It may defer during a save, and the app may return to Android rather than automatically reopen the launcher. If it does not exit, use the native settings Quit game action. Pause/Start sends the gamepad Start input; it is not a renderer freeze.
- The in-game overlay's saved cheat switches are not live runtime status. Use Engine settings → Unlocks for live changes. Original-controls mode exposes the port menu via Android Back or keyboard Escape; use the original Back + Start or F4 for native settings. No unlimited health/stamina or unverified cheats are implemented.
- Requires the exact Dream 1.4.3 local base; other packages (including Krent and PS4 ports) are not supported by this builder.
- Underlying native engine behavior, game timing, regional rulesets and mod compatibility are inherited. This release does not add new engine capabilities or guarantee compatibility with every mod.
- The engine's supported options can be configured, but high graphics settings may be costly on mobile. Frame generation, driver switching and unsupported high-FPS simulation unlocks are not included.
- Fighter listing reads local disc/mod metadata; separately packaged DLC-only fighters are not enumerated. An external custom directory override is not managed by the launcher.
- Local audio files must be user-supplied. No songs or game assets are distributed.
- Action shortcuts are for offline play only. Use original/standard controls online.
- A full build and final device gameplay have not been independently validated here. Report issues with non-sensitive logs and reproduction steps.

## Credits
TAUFIQ — Android build and launcher developer, maintainer and tester. ChatGPT (OpenAI) — AI-assisted programming and documentation contributor. Full upstream authors and dependencies are listed in CREDITS.md.

## License
GPL-3.0 source notices retained; specific mobile files are GPL-3.0-or-later. Original upstream and dependency licenses remain intact. This is an unofficial fan project and contains no game data or base APK.
