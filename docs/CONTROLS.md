# Controls

The overlay uses SDL3 gamepad events from Java through the native adapter. It does not modify guest game state or game memory. The full definitions and timed sequences are in src/io/github/fncreborn/android/Catalog.java.

- One layout, 46 available controls, 17 initially visible.
- The bottom button toggles Fight/Menu mode manually. Menu mode disables optional combat shortcuts, leaving standard gamepad controls.
- Tap the small bottom ESC handle to open the game menu, then Touch controls for edit tools; individual controls can be added/removed, resized and repositioned.
- In the launcher, open Controls → Edit buttons and sticks. Save & exit persists the layout.
- Left and right stick floating-origin options are independent. The base moves to the initial touch, with a wider activation region when floating is enabled. Direct button hits have priority.
- Directional action buttons select mirrored input using their left/right halves. Actual move results depend on the game's controls, stance, context and timing.
- Timed combat shortcuts are intended for offline play only. They emit controller sequences rather than changing gameplay logic. Use standard controls online.
- The controls tab can switch back to original controls if the enhanced overlay is unwanted.
- Use the lowest stable graphics configuration and the existing game controller settings when testing.

The mappings are host-tested. Matching every actual in-game move and camera orientation still requires phone testing.


## In-game port menu

Open with the bottom ESC handle, Android Back, or a keyboard Escape key. The game continues in the background unless paused with the Start input. Resume closes the menu and releases held touch inputs; Pause / Start sends one normal gamepad Start pulse. Touch controls opens the existing editor. Exit game confirms, then requests a normal SDL window close. If the engine does not close, use its native Settings → Quit game.

Offline cheats exposes the four existing Dream engine flags: unlock everything, free unlock shop items, maximum created fighter stats (not career), and top-grade auto career training. Saved settings apply on the next launch. For immediate changes, open Engine settings → Unlocks (the same Back + Start shortcut as the original engine). No guest-memory patches or unverified cheat effects are added. Use these only offline.
