# Contributing

1. Keep changes scoped to the Android launcher/overlay and its local builder.
2. Do not commit APKs, game files, original game data, proprietary mod packs, save files, signing keys or logs with personal information.
3. Preserve the five original native libraries. Any future engine change belongs in the verified upstream engine source, not an unexplained binary patch.
4. Run `bash tests/run.sh` before submitting a pull request. For UI or input changes, include device model, tested Android version, what was tested, and actual observations; clearly distinguish host tests from physical-device tests.
5. Preserve code license headers and attribution. Declare third-party code/assets and their licenses, and identify AI-generated or AI-assisted contributions in the pull request.
6. Document any changes to native configuration semantics, backup behavior or known limitations. Do not claim unsupported engine features or device test results.

Bug reports should describe the exact base build, device, GPU, Android version, mod, mode, arena/fighters where relevant, controls mode, and reproduction steps. Remove account information, personal paths, save data, keys and proprietary assets from anything you share publicly.
