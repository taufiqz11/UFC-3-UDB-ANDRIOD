# Changelog

## V5.1.4 — adaptive launcher icon

- Both app icon and roundIcon now reference an Android adaptive drawable; device launcher masks the icon.
- Local cover is cropped proportionally toward the title instead of displayed as a tall rectangle. Its encoded pixels are untouched.
- Same app name, package ID, and engine. Version code 155.

## V5.1.3 — app naming

- Output APK and installed app label renamed to UFC Undisputed 3; same package ID, version code 154.
- Preserves the V5.1.2 background and local app-icon fixes. The public repository remains the unofficial Dream Battle launcher.

## V5.1.2 — background and icon fix

- Preserved the exact earlier arena and fighter artwork, as both normal assets and staged Android drawables.
- Display the first background immediately, even if slideshow is disabled or asynchronous transitions have not started.
- Start slideshow scheduling on actual view attachment; cancel callbacks on detach. Previous art remains visible until crossfade finishes.
- Less opaque home gradient for clearer artwork.
- Optional user-supplied local PNG/JPG/WebP launcher icon, auto-detected by the existing double-click build. The public repository still uses its original icon and excludes local cover images.
- Same V5 package ID, version code 153, no engine or control changes.

## V5.1.1 — credits and community

- Added TAUFIQ as Android build and launcher developer in the app and repository.
- Added a Support & community tab with optional Buy Me a Coffee and Discord links, opened externally.
- Added a GitHub Sponsor button configuration and README links; preserved upstream credits and ChatGPT contributor attribution.
- No ad SDK, tracking, in-app payments, native engine or controller changes.
- Same V5 package ID, version code 152; upgrade requires the same signing key.

## V5.1 Final — launcher usability update

- In-game ESC / Android Back menu with Resume, Start/Pause, Touch controls, Engine settings, Offline cheats and Exit game.
- Native SDL window close request with confirmation and fallback to the engine's own Quit game; no forced process termination.
- Setting changes update only the selected row. Tabs restore their last scroll position; navigation stays in place.
- Button ripple feedback, animated tab transitions, and asynchronously decoded slideshow artwork with crossfades.
- Dedicated launcher and in-game offline cheat options, using four existing engine flags. Live changes remain in the native Unlocks menu.
- Same V5 application ID and higher version code; updates require the same signing key. Existing engine libraries and controller mappings remain unchanged.
- Host checks passed; an actual Android build and device test are still required.

## V5.0 Final — source release

- Added custom launcher, original background slideshow and app icon.
- Added floating stick rendering and wider floating activation, manual Fight/Menu switching, and Save & Exit in the touch editor.
- Integrated verified native configuration names for graphics, performance, gameplay, mods, fighters and local music.
- Added initial settings backup/restore and conservative config editing.
- Added Windows PowerShell wrapper and package integrity checks for five original native libraries.
- Added public contributor and upstream attribution in the launcher credits panel and repository docs.
- Preserved the base game engine; did not change shader execution, memory allocation, the renderer, or recompiler code.

## V4.1 — local prototype (not released in this repository)

- Single layout with 46 available controls, 17 visible by default.
- Mirrored directional actions and independent stick tuning.
- Native SDL3 virtual gamepad adapter, standard-controller fallback, no gameplay top toolbar.

Older engine experiments and alternative-port prototypes are intentionally separate from this final launcher source release.
