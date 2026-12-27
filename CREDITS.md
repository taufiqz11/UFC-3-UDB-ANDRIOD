# Credits and attribution

## This repository

- **TAUFIQ** — Android build and launcher developer, project lead, integration, requested control design, feature selection, testing and feedback.
- **ChatGPT (OpenAI)** — AI-assisted contributor for the V4.1 and V5 launcher/controller work, settings integration, packaging scripts, source tests, diagnostics and documentation.
- Original controller pictograms are drawn by the overlay code; the V5 arena and anonymous fighter entrance backgrounds were generated for this project using OpenAI image generation. No UFC game artwork or other port UI artwork is bundled in this repository.

## Support & community

- [Buy TAUFIQ a coffee](https://buymeacoffee.com/taufiq11) — optional support for the launcher.
- [Dream Battle Discord](https://discord.gg/XUmJdzMAr) — community and help.

## Original Dream Battle / UFC3ReX and Android base

The upstream attribution below comes from the supplied original source (retained verbatim in [licenses/UPSTREAM-CREDITS.md](licenses/UPSTREAM-CREDITS.md)). This repository does not claim authorship of that engine.

| Project / contributor | Original contribution |
| --- | --- |
| [360recomper / UFC3ReX contributors](https://github.com/360recomper/UFC3ReX) | Existing game recompilation project and source |
| **YucaGuapo** | Original project lead, testing, fixes and modding research (as credited upstream) |
| **Original Android port contributors** | Android 1.4.3 platform integration. Individual identities are not established by the source provided to us; no attribution is invented. |
| [Tom Clay and ReXGlue SDK contributors](https://github.com/rexglue/rexglue-sdk) | Recompiler tooling and runtime |
| [Ben Vanik and Xenia contributors](https://xenia.jp) | Runtime/emulation foundations |
| [nefariousjosiah](https://github.com/nefariousjosiah/WWE-SVR2010-RECOMP) | SmackDown vs. Raw 2010 native renderer used by the upstream project |
| [zolaware and re:Blue contributors](https://github.com/zolaware/reblue) | Renderer core |
| [plume contributors](https://github.com/zolaware/plume) | Rendering hardware layer |
| [reblue-XenosRecomp contributors](https://github.com/zolaware/reblue-XenosRecomp) | Shader-recompilation tools |
| [monscriser and UFC3MONS contributors](https://github.com/monscriser/UFC3MONS) | Upstream adaptive frame-rate implementation |
| [terrornoize](https://github.com/terrornoize/UFC3ReX-Enhanced) | Upstream native-renderer VRAM fixes |
| **juanarchy** | Credited upstream for mod-pack cage art and data; those files are not part of this release |
| **Kenney** | Upstream PlayStation button-prompt assets (not included in the V5 generated touch artwork) |
| **SDL contributors** | SDL3 virtual controller input and multimedia |
| **Khronos and Vulkan contributors** | Vulkan headers and loader |
| **AMD and GPUOpen/FidelityFX contributors** | Existing renderer sharpening and upscaling support |
| **SIMDe, FFmpeg, libmspack, Dear ImGui, fmt, spdlog, toml++, xxHash, zstd, miniz and other dependency authors** | Upstream runtime and tools |

This is not a Krent/Xendroid engine port, and the release does not bundle any Krent binaries or decompiled sources. Earlier comparison and prototyping work is not represented as code from those developers. No ownership or endorsement is implied.

See the full upstream list and license notices in [licenses/](licenses/). These are informational notices for the dependencies inherited from the external base; the final repository itself contains only the launcher/overlay, local packaging tools, original artwork and host tests. The corresponding native engine source and its licensing must be supplied or obtained separately if redistributing a built binary.
